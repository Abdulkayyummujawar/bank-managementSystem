# Bank Management System (Java, OOP mini project)

3rd-semester Java Programming mini project. **No external libraries** - only the JDK
(`java.util` for the console version and `javax.swing` for the GUI).

The project has **two front ends over the same model classes**:

| Front end | Entry point | Look |
|---|---|---|
| Graphical (Swing) | `java ui.BankApp` | Window with header, 3 tabs, status bar |
| Console | `java main.Menu` | Text menu in the terminal |

## Folder structure

```
bank-management-system/
├── account/
│   ├── Account.java
│   ├── AccountType.java
│   └── TransactionOperations.java
├── customer/
│   ├── Person.java
│   └── Customer.java
├── exception/
│   ├── AccountNotFoundException.java
│   ├── InsufficientBalanceException.java
│   └── InvalidAmountException.java
├── main/
│   ├── Menu.java              <- console entry point
│   └── Registry.java
└── ui/
    ├── BankApp.java           <- graphical entry point
    ├── MainFrame.java         <- window, header, tabs, status bar
    ├── CreateAccountPanel.java
    ├── TransactionPanel.java
    ├── AccountsPanel.java
    ├── AccountTableModel.java
    └── UiTheme.java
```

## Compile

Run from inside the `bank-management-system` folder:

```bash
javac account/*.java customer/*.java exception/*.java main/*.java ui/*.java
```

Requires JDK 8 or newer.

## Run

Graphical version:

```bash
java ui.BankApp
```

Console version:

```bash
java main.Menu
```

Remove the generated `.class` files with:

```bash
find . -name "*.class" -delete
```

## The graphical interface

One window, three tabs, and a status bar along the bottom that reports the last action.

**1. Create Account** - account number, customer name, optional address and phone,
and an account type drop-down (`SAVINGS` / `CURRENT`). A duplicate account number,
a non-numeric number or an empty name is refused with a dialog and a message in the
status bar. On success a confirmation dialog shows the new account and its
`Rs.0.00` opening balance.

**2. Transactions** - type an account number and press **Find Account** to load it.
The panel then shows the customer name, id, address, phone, type and balance.
Enter an amount and press **Deposit** or **Withdraw**. A withdrawal larger than the
balance produces an `InsufficientBalanceException`, shown as
"Error: Insufficient balance. Available balance: Rs.3800.00".

**3. Accounts** - every account in a sortable table (click a column header) with
account number, customer name, customer id, type and balance, plus a footer with the
number of accounts and the total money held. It refreshes automatically after any
transaction.

The same `Account`, `Customer`, `Registry` and exception classes drive both the
window and the console, so no rule is duplicated.

## Sample console session

```
===== Bank Management System =====
1. Create Account
2. Deposit
3. Withdraw
4. Balance Enquiry / Account Details
5. Display All Accounts
6. Exit
Enter your choice: 1
Enter account number: 1001
Enter customer name: Atmanand Kardigudda
Enter account type (SAVINGS/CURRENT): SAVINGS
Account created successfully.
Account Number : 1001
Customer ID    : C001
Customer Name  : Atmanand Kardigudda
Address        : Not provided
Phone          : Not provided
Account Type   : SAVINGS
Balance        : Rs.0.00

...
Enter your choice: 2
Enter account number: 1001
Enter deposit amount: 5000
Deposit successful.
Balance: Rs.5000.00

...
Enter your choice: 3
Enter account number: 1001
Enter withdrawal amount: 1200
Withdrawal successful.
Balance: Rs.3800.00

...
Enter your choice: 3
Enter account number: 1001
Enter withdrawal amount: 9999
Error: Insufficient balance. Available balance: Rs.3800.00

...
Enter your choice: 6
Thank you for using Bank Management System. Goodbye!
```

## Syllabus concepts used

| Module | Concept | Where |
|---|---|---|
| 1 | Scanner, ArrayList, switch, while, input validation | `main/Menu.java`, `main/Registry.java` |
| 2 | Classes, constructors, static members, final fields, encapsulation | `account/Account.java`, `customer/Customer.java` |
| 3 | Abstract class, inheritance, interface, packages, method overriding | `customer/Person.java`, `customer/Customer.java`, `account/TransactionOperations.java` |
| 4 | Custom checked exceptions, throw/throws, try-catch, multi-catch, finally | `exception/*`, `account/Account.java`, `main/Menu.java`, `ui/TransactionPanel.java` |
| 5 | Enum, wrapper classes, generics, GUI with Swing | `account/AccountType.java`, `main/Registry.java`, `ui/*` |
