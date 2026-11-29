package account;

import exception.InsufficientBalanceException;
import exception.InvalidAmountException;

/**
 * TransactionOperations (Module 3: interface).
 *
 * Any class that behaves like a bank account must implement these methods.
 * The custom checked exceptions are declared here so the implementation
 * can use "throw" and callers must use "throws" / "try-catch".
 */
public interface TransactionOperations {

    void deposit(double amount) throws InvalidAmountException;

    void withdraw(double amount) throws InvalidAmountException, InsufficientBalanceException;

    double getBalance();
}
