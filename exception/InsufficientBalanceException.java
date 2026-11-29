package exception;

/**
 * InsufficientBalanceException (Module 4: custom checked exception).
 *
 * Thrown when a withdrawal is larger than the available balance.
 */
public class InsufficientBalanceException extends Exception {

    public InsufficientBalanceException(String message) {
        super(message);
    }
}
