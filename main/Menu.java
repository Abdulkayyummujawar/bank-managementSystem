package main;

import java.util.Scanner;

import account.Account;
import account.AccountType;
import customer.Customer;
import exception.AccountNotFoundException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

/**
 * Menu (Module 1: Scanner, switch, while loop; Module 4: try / multi-catch / finally).
 *
 * Runs the console version of the Bank Management System.
 * The graphical version starts from ui.BankApp.
 */
public class Menu {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final Registry<Account> ACCOUNTS = new Registry<>();

    public static void main(String[] args) {
        boolean running = true;

        // Module 1: while loop around a switch menu with an Exit option
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1:
                        createAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        balanceEnquiry();
                        break;
                    case 5:
                        displayAllAccounts();
                        break;
                    case 6:
                        running = false;
                        System.out.println("Thank you for using Bank Management System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please enter a number from 1 to 6.");
                        break;
                }
            } catch (InvalidAmountException | InsufficientBalanceException | AccountNotFoundException e) {
                // Module 4: multi-catch handles all three custom exceptions in one place
                System.out.println("Error: " + e.getMessage());
            } finally {
                // Module 4: finally always runs, so every action is followed by a blank line
                System.out.println();
            }
        }
        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println("===== Bank Management System =====");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Balance Enquiry / Account Details");
        System.out.println("5. Display All Accounts");
        System.out.println("6. Exit");
    }

    /**
     * Creates an account with a user-supplied, unique account number.
     */
    private static void createAccount() throws InvalidAmountException {
        int accountNumber = readInt("Enter account number: ");

        if (ACCOUNTS.exists(accountNumber)) {
            System.out.println("Error: Account number " + accountNumber + " already exists.");
            return;
        }

        String name = readText("Enter customer name: ");

        String typeText = readText("Enter account type (SAVINGS/CURRENT): ");
        AccountType accountType = AccountType.fromString(typeText);
        if (accountType == null) {
            System.out.println("Error: Invalid account type. Please type SAVINGS or CURRENT.");
            return;
        }

        Account account = new Account(accountNumber, new Customer(name), accountType);
        if (ACCOUNTS.add(account)) {
            System.out.println("Account created successfully.");
            account.displayDetails();
        } else {
            System.out.println("Error: Account could not be created.");
        }
    }

    private static void deposit() throws AccountNotFoundException, InvalidAmountException {
        int accountNumber = readInt("Enter account number: ");
        Account account = ACCOUNTS.find(accountNumber);

        double amount = readDouble("Enter deposit amount: ");
        account.deposit(amount);

        System.out.println("Deposit successful.");
        System.out.printf("Balance: Rs.%.2f%n", account.getBalance());
    }

    private static void withdraw()
            throws AccountNotFoundException, InvalidAmountException, InsufficientBalanceException {

        int accountNumber = readInt("Enter account number: ");
        Account account = ACCOUNTS.find(accountNumber);

        double amount = readDouble("Enter withdrawal amount: ");
        account.withdraw(amount);

        System.out.println("Withdrawal successful.");
        System.out.printf("Balance: Rs.%.2f%n", account.getBalance());
    }

    private static void balanceEnquiry() throws AccountNotFoundException {
        int accountNumber = readInt("Enter account number: ");
        ACCOUNTS.find(accountNumber).displayDetails();
    }

    private static void displayAllAccounts() {
        System.out.println("----- Accounts: " + ACCOUNTS.size() + " -----");
        if (ACCOUNTS.size() == 0) {
            System.out.println("No accounts have been created yet.");
            return;
        }
        for (Account account : ACCOUNTS.getAll()) {
            account.displayDetails();
            System.out.println("--------------------------------");
        }
    }

    // ---------- input helpers (Module 1: validation, Module 5: wrapper classes) ----------

    /**
     * Reads an integer until the user types one, so non-numeric input
     * never crashes the program.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(input);           // Module 5: wrapper class
            } catch (NumberFormatException e) {
                System.out.println("Invalid input \"" + input + "\" - please enter a whole number.");
            }
        }
    }

    /**
     * Reads a decimal number until the user types one.
     */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            try {
                return Double.parseDouble(input);         // Module 5: wrapper class
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount \"" + input + "\" - please enter a number.");
            }
        }
    }

    /**
     * Reads a non-empty line of text.
     */
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }
}
