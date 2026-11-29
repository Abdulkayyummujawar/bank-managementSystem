package account;

/**
 * AccountType (Module 5: enum).
 *
 * Restricts an account to a fixed set of values, which prevents
 * invalid types such as "SAVINGZ" from ever being stored.
 */
public enum AccountType {
    SAVINGS,
    CURRENT;

    /**
     * Converts user text to an enum constant.
     * Returns null when the text is not a valid account type,
     * so the caller can show a friendly message instead of crashing.
     */
    public static AccountType fromString(String text) {
        if (text == null) {
            return null;
        }
        for (AccountType type : AccountType.values()) {   // Module 5: enum values()
            if (type.name().equalsIgnoreCase(text.trim())) {
                return type;
            }
        }
        return null;
    }
}
