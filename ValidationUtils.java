package util;

import java.util.regex.Pattern;

/**
 * Utility class for input validation.
 */
public class ValidationUtils {

    // Email regex pattern - validates standard email format
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Validates if the given string is a valid email format.
     * 
     * @param email The email string to validate
     * @return true if valid email format, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates if username meets requirements.
     * Username must be 3-20 characters and alphanumeric.
     * 
     * @param username The username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        String trimmed = username.trim();
        return trimmed.length() >= 3 && trimmed.length() <= 20
                && trimmed.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Validates if password meets minimum requirements.
     * Password must be at least 4 characters.
     * 
     * @param password The password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }
}
