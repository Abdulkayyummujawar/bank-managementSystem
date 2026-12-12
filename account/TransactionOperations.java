package account;

import java.math.BigDecimal;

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

    void deposit(BigDecimal amount) throws InvalidAmountException;

    void withdraw(BigDecimal amount) throws InvalidAmountException, InsufficientBalanceException;

    BigDecimal getBalance();
}
