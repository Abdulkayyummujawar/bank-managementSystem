"use strict";

/* ------------------------------------------------------------------ *
 * Bank Management System - Express + MongoDB backend                  *
 *                                                                     *
 * Serves the static web/ folder and exposes the REST API under        *
 * /api/accounts. The connection string is read from .env              *
 * (MONGODB_URI).                                                      *
 *                                                                     *
 * Money is stored as an integer number of paise (balancePaise) so     *
 * arithmetic stays exact; the API exposes rupees as a number.         *
 * ------------------------------------------------------------------ */

require("dotenv").config();

var path = require("path");
var express = require("express");
var MongoClient = require("mongodb").MongoClient;

var PORT = process.env.PORT || 3000;
var MONGODB_URI = process.env.MONGODB_URI;
var DB_NAME = process.env.DB_NAME || "bank";

if (!MONGODB_URI) {
  console.error(
    "MONGODB_URI is not set.\n" +
      "Copy .env.example to .env and paste your MongoDB connection string, then run `npm start` again."
  );
  process.exit(1);
}

var app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, "web")));

var accounts; // "accounts" collection
var counters; // "counters" collection (used for customer ids)

/* ------------------------------------------------------------------ *
 * Helpers                                                             *
 * ------------------------------------------------------------------ */

// Integer paise -> rupees (e.g. 123456 -> 1234.56)
function toRupees(paise) {
  return Number((paise / 100).toFixed(2));
}

// User supplied rupees -> integer paise (e.g. "1200.50" -> 120050)
function toPaise(rupees) {
  return Math.round(Number(rupees) * 100);
}

// Database document -> shape the web UI expects.
function toAccount(doc) {
  return {
    accountNumber: doc.accountNumber,
    accountType: doc.accountType,
    balance: toRupees(doc.balancePaise),
    customer: {
      name: doc.customerName,
      customerId: doc.customerId,
      address: doc.address,
      phone: doc.phone
    }
  };
}

// Reads the driver's findOneAndUpdate result across driver versions.
function unwrap(result) {
  return result && result.value !== undefined ? result.value : result;
}

// Sequential customer id: C001, C002, ...
async function nextCustomerId() {
  var result = await counters.findOneAndUpdate(
    { _id: "customerId" },
    { $inc: { seq: 1 } },
    { upsert: true, returnDocument: "after" }
  );
  var doc = unwrap(result);
  return "C" + String(doc.seq).padStart(3, "0");
}

function clean(value) {
  return typeof value === "string" && value.trim() !== "" ? value.trim() : "Not provided";
}

/* ------------------------------------------------------------------ *
 * Routes                                                              *
 * ------------------------------------------------------------------ */

app.get("/api/accounts", async function (req, res) {
  try {
    var docs = await accounts.find({}).sort({ accountNumber: 1 }).toArray();
    res.json(docs.map(toAccount));
  } catch (err) {
    res.status(500).json({ error: "Could not load accounts." });
  }
});

app.get("/api/accounts/:number", async function (req, res) {
  var number = Number(req.params.number);

  if (!Number.isInteger(number)) {
    return res.status(400).json({ error: "Account number must be a whole number, for example 1001." });
  }

  try {
    var doc = await accounts.findOne({ accountNumber: number });
    if (!doc) {
      return res.status(404).json({ error: "Account number " + number + " was not found." });
    }
    res.json(toAccount(doc));
  } catch (err) {
    res.status(500).json({ error: "Could not load the account." });
  }
});

app.post("/api/accounts", async function (req, res) {
  var body = req.body || {};
  var number = Number(body.accountNumber);
  var name = typeof body.name === "string" ? body.name.trim() : "";
  var accountType = body.accountType === "CURRENT" ? "CURRENT" : "SAVINGS";

  if (!Number.isInteger(number) || number <= 0) {
    return res.status(400).json({ error: "Account number must be a positive whole number, for example 1001." });
  }
  if (name === "") {
    return res.status(400).json({ error: "Please enter the customer name." });
  }

  try {
    var doc = {
      accountNumber: number,
      customerId: await nextCustomerId(),
      customerName: name,
      address: clean(body.address),
      phone: clean(body.phone),
      accountType: accountType,
      balancePaise: 0,
      createdAt: new Date()
    };

    await accounts.insertOne(doc);
    res.status(201).json(toAccount(doc));
  } catch (err) {
    if (err && err.code === 11000) {
      return res
        .status(409)
        .json({ error: "Account number " + number + " already exists. Please choose a different number." });
    }
    res.status(500).json({ error: "Could not create the account." });
  }
});

app.post("/api/accounts/:number/deposit", async function (req, res) {
  var number = Number(req.params.number);
  var paise = toPaise(req.body && req.body.amount);

  if (!Number.isInteger(number)) {
    return res.status(400).json({ error: "Account number must be a whole number, for example 1001." });
  }
  if (!Number.isFinite(paise) || paise <= 0) {
    return res.status(400).json({ error: "Deposit amount must be greater than zero." });
  }

  try {
    var doc = unwrap(
      await accounts.findOneAndUpdate(
        { accountNumber: number },
        { $inc: { balancePaise: paise } },
        { returnDocument: "after" }
      )
    );

    if (!doc) {
      return res.status(404).json({ error: "Account number " + number + " was not found." });
    }
    res.json(toAccount(doc));
  } catch (err) {
    res.status(500).json({ error: "Could not complete the deposit." });
  }
});

app.post("/api/accounts/:number/withdraw", async function (req, res) {
  var number = Number(req.params.number);
  var paise = toPaise(req.body && req.body.amount);

  if (!Number.isInteger(number)) {
    return res.status(400).json({ error: "Account number must be a whole number, for example 1001." });
  }
  if (!Number.isFinite(paise) || paise <= 0) {
    return res.status(400).json({ error: "Withdrawal amount must be greater than zero." });
  }

  try {
    // Atomic and overdraft-proof: the update only matches while the balance covers it.
    var doc = unwrap(
      await accounts.findOneAndUpdate(
        { accountNumber: number, balancePaise: { $gte: paise } },
        { $inc: { balancePaise: -paise } },
        { returnDocument: "after" }
      )
    );

    if (!doc) {
      var existing = await accounts.findOne({ accountNumber: number });
      if (!existing) {
        return res.status(404).json({ error: "Account number " + number + " was not found." });
      }
      return res.status(400).json({
        error: "Insufficient balance. Available balance: Rs." + toRupees(existing.balancePaise).toFixed(2)
      });
    }
    res.json(toAccount(doc));
  } catch (err) {
    res.status(500).json({ error: "Could not complete the withdrawal." });
  }
});

/* ------------------------------------------------------------------ *
 * Start                                                               *
 * ------------------------------------------------------------------ */

async function start() {
  var client = new MongoClient(MONGODB_URI);
  await client.connect();

  var db = client.db(DB_NAME);

  accounts = db.collection("accounts");
  counters = db.collection("counters");

  // Unique account numbers are also enforced by the database, not just the UI.
  await accounts.createIndex({ accountNumber: 1 }, { unique: true });

  app.listen(PORT, function () {
    console.log("Bank Management System listening on http://localhost:" + PORT);
  });
}

start().catch(function (err) {
  console.error("Could not connect to MongoDB:", err.message);
  process.exit(1);
});
