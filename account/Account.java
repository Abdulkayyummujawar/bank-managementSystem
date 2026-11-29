package account;

import customer.Customer;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

/**
 * Account (Module 2: class + constructor, Module 3: implements interface).
 *
 * A single bank account. The account number can never change (final field),
 * while the balance changes through deposit() and withdraw().
 */
public class Account implements TransactionOperations {

    // Module 2: static member shared by every Account object.
    private static int accountCount = 0;

    // Module 2: final field - assigned once in the constructor, never changed.
    private final int accountNumber;

    private Customer customer;
    private AccountType accountType;
    private double balance;

    /**
     * Constructor.
     *
     * @throws InvalidAmountException when the account number is not positive
     */
    public Account(int accountNumber, Customer customer, AccountType accountType)
            throws InvalidAmountException {

        if (accountNumber <= 0) {
            throw new InvalidAmountException("Account number must be a positive number.");
        }
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.accountType = accountType;
        this.balance = 0.0;

        accountCount++;   // Module 2: static counter of accounts created
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    /**
     * Module 2: static method to read the shared counter.
     */
    public static int getAccountCount() {
        return accountCount;
    }

    /**
     * Adds money. Zero or negative amounts are rejected (Module 4: throw).
     */
    @Override
    public void deposit(double amount) throws InvalidAmountException {
        if (amount <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance += amount;
    }

    /**
     * Removes money. Zero/negative amounts and amounts above the balance are rejected.
     */
    @Override
    public void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (amount > balance) {
            throw new InsufficientBalanceException(
                    String.format("Insufficient balance. Available balance: Rs.%.2f", balance));
        }
        balance -= amount;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    /**
     * Prints the full account details.
     * Calls the overridden Customer.display() (Module 3: overriding in action).
     */
    public void displayDetails() {
        System.out.println("Account Number : " + accountNumber);
        customer.display();
        System.out.println("Account Type   : " + accountType);
        System.out.println("Balance        : Rs." + String.format("%.2f", balance));
    }

    @Override
    public String toString() {
        return "Account[" + accountNumber + ", " + customer.getName() + ", " + accountType + "]";
    }
}
