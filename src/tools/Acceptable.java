package tools;

// Provides regular expression patterns and validation for input fields
public interface Acceptable {
    // Pattern for customer ID (e.g., C0001)
    String CUS_ID = "^[CcGgKk]\\d{4}$";
    // Pattern for name (2-25 characters)
    String NAME = "^.{2,25}$";
    // Pattern for Vietnamese phone numbers (03, 05, 07, 08, 09 + 8 digits)
    String PHONE = "^(03|05|07|08|09)\\d{8}$";
    // Pattern for email addresses
    String EMAIL = "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$";
    // Pattern for positive integers
    String POS_INT = "^[1-9]\\d*$";

    /**
     * Validates data against a regex pattern
     */
    static boolean isValid(String data, String pattern) {
        if (data == null) return false;
        return data.matches(pattern);
    }
}
