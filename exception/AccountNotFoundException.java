package exception;

/**
 * AccountNotFoundException (Module 4: custom checked exception).
 *
 * Thrown when an account number does not exist in the registry.
 */
public class AccountNotFoundException extends Exception {

    public AccountNotFoundException(String message) {
        super(message);
    }
}
