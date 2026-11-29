"use strict";

/* ------------------------------------------------------------------ *
 * Model - mirrors the Java classes (Account, Customer, Registry).     *
 * The registry lives in memory for the session, exactly like the      *
 * Java version where accounts survive only while the program runs.    *
 * ------------------------------------------------------------------ */

var customerCount = 0; // static counter, like Customer.customerCount

function Customer(name, address, phone) {
  this.name = name;
  this.address = address;
  this.phone = phone;
  customerCount += 1;
  this.customerId = "C" + String(customerCount).padStart(3, "0");
}

function Account(accountNumber, customer, accountType) {
  if (accountNumber <= 0) {
    throw new Error("Account number must be a positive number.");
  }
  this.accountNumber = accountNumber;
  this.customer = customer;
  this.accountType = accountType;
  this.balance = 0;
}

Account.prototype.deposit = function (amount) {
  if (amount <= 0) {
    throw new Error("Deposit amount must be greater than zero.");
  }
  this.balance += amount;
};

Account.prototype.withdraw = function (amount) {
  if (amount <= 0) {
    throw new Error("Withdrawal amount must be greater than zero.");
  }
  if (amount > this.balance) {
    throw new Error("Insufficient balance. Available balance: Rs." + money(this.balance));
  }
  this.balance -= amount;
};

function Registry() {
  this.accounts = [];
}

Registry.prototype.exists = function (accountNumber) {
  return this.accounts.some(function (a) { return a.accountNumber === accountNumber; });
};

Registry.prototype.add = function (account) {
  if (!account || this.exists(account.accountNumber)) {
    return false;
  }
  this.accounts.push(account);
  return true;
};

Registry.prototype.find = function (accountNumber) {
  var found = this.accounts.find(function (a) { return a.accountNumber === accountNumber; });
  if (!found) {
    throw new Error("Account number " + accountNumber + " was not found.");
  }
  return found;
};

Registry.prototype.size = function () {
  return this.accounts.length;
};

Registry.prototype.getAll = function () {
  return this.accounts;
};

function money(value) {
  return value.toFixed(2);
}

/* ------------------------------------------------------------------ *
 * Application state                                                   *
 * ------------------------------------------------------------------ */

var registry = new Registry();
var currentAccount = null;
var sortKey = null;
var sortDir = 1;

/* ------------------------------------------------------------------ *
 * DOM helpers                                                         *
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

function createAccount() {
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

  if (registry.exists(accountNumber)) {
    showError("Account number " + accountNumber + " already exists. Please choose a different number.", title);
    return;
  }

  var address = byId("acc-address").value.trim();
  var phone = byId("acc-phone").value.trim();
  var accountType = byId("acc-type").value;

  try {
    var customer = new Customer(
      name,
      address === "" ? "Not provided" : address,
      phone === "" ? "Not provided" : phone
    );
    var account = new Account(accountNumber, customer, accountType);

    if (!registry.add(account)) {
      showError("The account could not be added to the registry.", title);
      return;
    }

    clearForm();
    refreshAccounts();
    setStatus("Account " + accountNumber + " created for " + name + " (" + accountType + ").");
    showModal(
      "Account Created",
      "Account created successfully.\n\n" +
        "Account number : " + accountNumber + "\n" +
        "Customer       : " + name + "\n" +
        "Customer ID    : " + customer.customerId + "\n" +
        "Account type   : " + accountType + "\n" +
        "Balance        : Rs.0.00"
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

function loadAccount() {
  var title = "Transaction failed";
  var text = byId("txn-number").value.trim();

  if (!/^[+-]?\d+$/.test(text)) {
    showError("Account number must be a whole number, for example 1001.", title);
    return;
  }

  var number = parseInt(text, 10);

  try {
    currentAccount = registry.find(number);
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

function doDeposit() {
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
    currentAccount.deposit(amount);
    byId("txn-amount").value = "";
    renderDetails(currentAccount);
    refreshAccounts();
    setStatus(
      "Deposited Rs." + money(amount) + " into account " + currentAccount.accountNumber +
        ". Balance: Rs." + money(currentAccount.balance)
    );
  } catch (error) {
    showError(error.message, title);
  }
}

function doWithdraw() {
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
    currentAccount.withdraw(amount);
    byId("txn-amount").value = "";
    renderDetails(currentAccount);
    refreshAccounts();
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

function refreshAccounts() {
  renderTable();

  var total = registry.getAll().reduce(function (sum, account) {
    return sum + account.balance;
  }, 0);

  byId("summary").textContent =
    "Accounts: " + registry.size() + "     Total money held: Rs." + money(total);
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
  var rows = registry.getAll().slice();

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
