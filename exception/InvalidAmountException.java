package exception;

/**
 * InvalidAmountException (Module 4: custom checked exception).
 *
 * Thrown when an amount is zero, negative, or otherwise unusable.
 * It extends Exception, so the compiler forces callers to handle it.
 */
public class InvalidAmountException extends Exception {

    public InvalidAmountException(String message) {
        super(message);
    }
}
