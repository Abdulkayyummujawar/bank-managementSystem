package account;

import java.math.BigDecimal;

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

    // Module 2: final field - assigned once in the constructor, never changed.
    private final int accountNumber;

    private Customer customer;
    private AccountType accountType;

    // BigDecimal is used for money so that amounts stay exact.
    private BigDecimal balance;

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
        this.balance = BigDecimal.ZERO;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    /**
     * Adds money. Zero or negative amounts are rejected (Module 4: throw).
     */
    @Override
    public void deposit(BigDecimal amount) throws InvalidAmountException {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException("Deposit amount must be greater than zero.");
        }
        balance = balance.add(amount);
    }

    /**
     * Removes money. Zero/negative amounts and amounts above the balance are rejected.
     */
    @Override
    public void withdraw(BigDecimal amount) throws InvalidAmountException, InsufficientBalanceException {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
        }
        if (amount.compareTo(balance) > 0) {
            throw new InsufficientBalanceException(
                    String.format("Insufficient balance. Available balance: Rs.%.2f", balance));
        }
        balance = balance.subtract(amount);
    }

    @Override
    public BigDecimal getBalance() {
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
