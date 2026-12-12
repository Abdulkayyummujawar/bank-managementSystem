"use strict";

/* ------------------------------------------------------------------ *
 * Bank Management System - web UI                                     *
 *                                                                     *
 * All data lives in MongoDB; this file talks to the Express backend   *
 * under /api/accounts. If you open this page without the server       *
 * running, requests will fail.                                        *
 * ------------------------------------------------------------------ */

/* ------------------------------------------------------------------ *
 * Helpers                                                             *
 * ------------------------------------------------------------------ */

function byId(id) {
  return document.getElementById(id);
}

function setStatus(message) {
  byId("status").textContent = message;
}

function showModal(title, message) {
  byId("modal-title").textContent = title;
  byId("modal-message").textContent = message;
  byId("modal").classList.remove("is-hidden");
  byId("modal-ok").focus();
}

function hideModal() {
  byId("modal").classList.add("is-hidden");
}

function showError(message, title) {
  setStatus("Error: " + message);
  showModal(title, message);
}

function money(value) {
  return Number(value).toFixed(2);
}

// Small fetch wrapper: sends/reads JSON and turns a non-2xx response
// into a normal Error carrying the server's message.
async function api(url, options) {
  options = options || {};

  var init = { method: options.method || "GET" };
  if (options.body !== undefined) {
    init.headers = { "Content-Type": "application/json" };
    init.body = JSON.stringify(options.body);
  }

  var response = await fetch(url, init);

  var data = null;
  try {
    data = await response.json();
  } catch (err) {
    data = null;
  }

  if (!response.ok) {
    throw new Error((data && data.error) || "Request failed (" + response.status + ").");
  }
  return data;
}

/* ------------------------------------------------------------------ *
 * Application state                                                   *
 * ------------------------------------------------------------------ */

var accounts = [];
var currentAccount = null;
var sortKey = null;
var sortDir = 1;

/* ------------------------------------------------------------------ *
 * Tabs                                                                *
 * ------------------------------------------------------------------ */

document.querySelectorAll(".tab").forEach(function (button) {
  button.addEventListener("click", function () {
    document.querySelectorAll(".tab").forEach(function (b) { b.classList.remove("is-active"); });
    document.querySelectorAll(".panel").forEach(function (p) { p.classList.remove("is-active"); });
    button.classList.add("is-active");
    byId("panel-" + button.dataset.tab).classList.add("is-active");
    if (button.dataset.tab === "accounts") {
      refreshAccounts();
    }
  });
});

/* ------------------------------------------------------------------ *
 * Screen 1: Create Account                                            *
 * ------------------------------------------------------------------ */

byId("create-form").addEventListener("submit", function (event) {
  event.preventDefault();
  createAccount();
});

byId("clear-form").addEventListener("click", clearForm);

async function createAccount() {
  var title = "Cannot create account";
  var numberText = byId("acc-number").value.trim();
  var name = byId("acc-name").value.trim();

  if (numberText === "") {
    showError("Please enter an account number.", title);
    return;
  }
  if (name === "") {
    showError("Please enter the customer name.", title);
    return;
  }
  if (!/^[+-]?\d+$/.test(numberText)) {
    showError("Account number must be a whole number, for example 1001.", title);
    return;
  }

  var accountNumber = parseInt(numberText, 10);

  try {
    var account = await api("/api/accounts", {
      method: "POST",
      body: {
        accountNumber: accountNumber,
        name: name,
        address: byId("acc-address").value.trim(),
        phone: byId("acc-phone").value.trim(),
        accountType: byId("acc-type").value
      }
    });

    clearForm();
    await refreshAccounts();
    setStatus("Account " + accountNumber + " created for " + name + " (" + account.accountType + ").");
    showModal(
      "Account Created",
      "Account created successfully.\n\n" +
        "Account number : " + account.accountNumber + "\n" +
        "Customer       : " + account.customer.name + "\n" +
        "Customer ID    : " + account.customer.customerId + "\n" +
        "Account type   : " + account.accountType + "\n" +
        "Balance        : Rs." + money(account.balance)
    );
  } catch (error) {
    showError(error.message, title);
  }
}

function clearForm() {
  byId("acc-number").value = "";
  byId("acc-name").value = "";
  byId("acc-address").value = "";
  byId("acc-phone").value = "";
  byId("acc-type").selectedIndex = 0;
  byId("acc-number").focus();
}

/* ------------------------------------------------------------------ *
 * Screen 2: Transactions                                              *
 * ------------------------------------------------------------------ */

byId("find-account").addEventListener("click", loadAccount);
byId("deposit").addEventListener("click", doDeposit);
byId("withdraw").addEventListener("click", doWithdraw);

async function loadAccount() {
  var title = "Transaction failed";
  var text = byId("txn-number").value.trim();

  if (!/^[+-]?\d+$/.test(text)) {
    showError("Account number must be a whole number, for example 1001.", title);
    return;
  }

  var number = parseInt(text, 10);

  try {
    currentAccount = await api("/api/accounts/" + number);
    renderDetails(currentAccount);
    byId("deposit").disabled = false;
    byId("withdraw").disabled = false;
    setStatus("Loaded account " + number + " for " + currentAccount.customer.name + ".");
  } catch (error) {
    currentAccount = null;
    renderDetails(null);
    byId("deposit").disabled = true;
    byId("withdraw").disabled = true;
    showError(error.message, title);
  }
}

async function doDeposit() {
  var title = "Transaction failed";
  if (currentAccount === null) {
    showError("Find an account before making a transaction.", title);
    return;
  }
  var amount = readAmount();
  if (amount === null) {
    return;
  }

  try {
    currentAccount = await api("/api/accounts/" + currentAccount.accountNumber + "/deposit", {
      method: "POST",
      body: { amount: amount }
    });
    byId("txn-amount").value = "";
    renderDetails(currentAccount);
    await refreshAccounts();
    setStatus(
      "Deposited Rs." + money(amount) + " into account " + currentAccount.accountNumber +
        ". Balance: Rs." + money(currentAccount.balance)
    );
  } catch (error) {
    showError(error.message, title);
  }
}

async function doWithdraw() {
  var title = "Transaction failed";
  if (currentAccount === null) {
    showError("Find an account before making a transaction.", title);
    return;
  }
  var amount = readAmount();
  if (amount === null) {
    return;
  }

  try {
    currentAccount = await api("/api/accounts/" + currentAccount.accountNumber + "/withdraw", {
      method: "POST",
      body: { amount: amount }
    });
    byId("txn-amount").value = "";
    renderDetails(currentAccount);
    await refreshAccounts();
    setStatus(
      "Withdrew Rs." + money(amount) + " from account " + currentAccount.accountNumber +
        ". Balance: Rs." + money(currentAccount.balance)
    );
  } catch (error) {
    showError(error.message, title);
  }
}

function readAmount() {
  var title = "Transaction failed";
  var text = byId("txn-amount").value.trim();

  if (text === "") {
    showError("Please enter an amount.", title);
    return null;
  }
  if (!/^[+-]?(\d+(\.\d*)?|\.\d+)$/.test(text)) {
    showError("Amount must be a number, for example 5000 or 1200.50.", title);
    return null;
  }
  return parseFloat(text);
}

function renderDetails(account) {
  var area = byId("txn-details");

  if (account === null) {
    area.textContent = 'No account loaded.\n\nEnter an account number and press "Find Account".';
    return;
  }

  var customer = account.customer;
  area.textContent =
    "Account number : " + account.accountNumber + "\n" +
    "Customer       : " + customer.name + "  (" + customer.customerId + ")\n" +
    "Address        : " + customer.address + "\n" +
    "Phone          : " + customer.phone + "\n" +
    "Account type   : " + account.accountType + "\n" +
    "Balance        : Rs." + money(account.balance);
}

/* ------------------------------------------------------------------ *
 * Screen 3: Accounts                                                  *
 * ------------------------------------------------------------------ */

byId("refresh").addEventListener("click", refreshAccounts);

document.querySelectorAll("#accounts-table thead th").forEach(function (header) {
  header.addEventListener("click", function () {
    var key = header.dataset.key;
    if (sortKey === key) {
      sortDir = -sortDir;
    } else {
      sortKey = key;
      sortDir = 1;
    }
    renderTable();
  });
});

async function refreshAccounts() {
  try {
    accounts = await api("/api/accounts");
  } catch (error) {
    showError(error.message, "Could not load accounts");
    return;
  }

  renderTable();

  var total = accounts.reduce(function (sum, account) {
    return sum + account.balance;
  }, 0);

  byId("summary").textContent =
    "Accounts: " + accounts.length + "     Total money held: Rs." + money(total);
}

function valueOf(account, key) {
  switch (key) {
    case "number":
      return account.accountNumber;
    case "name":
      return account.customer.name;
    case "customerId":
      return account.customer.customerId;
    case "type":
      return account.accountType;
    case "balance":
      return account.balance;
    default:
      return "";
  }
}

function renderTable() {
  var rows = accounts.slice();

  if (sortKey !== null) {
    rows.sort(function (a, b) {
      var left = valueOf(a, sortKey);
      var right = valueOf(b, sortKey);
      if (left < right) {
        return -sortDir;
      }
      if (left > right) {
        return sortDir;
      }
      return 0;
    });
  }

  var body = byId("accounts-body");
  body.textContent = "";

  rows.forEach(function (account) {
    var tr = document.createElement("tr");

    addCell(tr, account.accountNumber, "num");
    addCell(tr, account.customer.name, "");
    addCell(tr, account.customer.customerId, "");
    addCell(tr, account.accountType, "");
    addCell(tr, money(account.balance), "num");

    body.appendChild(tr);
  });
}

function addCell(row, text, className) {
  var td = document.createElement("td");
  td.textContent = text;
  if (className) {
    td.className = className;
  }
  row.appendChild(td);
}

/* ------------------------------------------------------------------ *
 * Modal                                                               *
 * ------------------------------------------------------------------ */

byId("modal-ok").addEventListener("click", hideModal);
byId("modal").addEventListener("click", function (event) {
  if (event.target === byId("modal")) {
    hideModal();
  }
});
document.addEventListener("keydown", function (event) {
  if (event.key === "Escape") {
    hideModal();
  }
});

/* ------------------------------------------------------------------ *
 * Start                                                               *
 * ------------------------------------------------------------------ */

renderDetails(null);
refreshAccounts();
