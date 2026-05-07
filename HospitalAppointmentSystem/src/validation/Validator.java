package validation;

import exception.ValidationException;
import java.util.regex.Pattern;

/**
 * Input validation utilities using regex and business rules.
 * Demonstrates static methods, Exception Handling.
 */
public final class Validator {
    private Validator() {}

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern PASSWORD_PATTERN =
        Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&#]).{8,}$");

    public static void validateNotEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName, fieldName + " cannot be empty.");
        }
    }

    public static void validateEmail(String email) throws ValidationException {
        validateNotEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Email", "Invalid email format. Example: user@example.com");
        }
    }

    public static void validatePhone(String phone) throws ValidationException {
        validateNotEmpty(phone, "Phone");
        String cleaned = phone.trim().replaceAll("[\\s\\-]", "");
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            throw new ValidationException("Phone", "Invalid phone number. Enter 10-digit mobile number starting with 6-9.");
        }
    }

    public static void validatePassword(String password) throws ValidationException {
        validateNotEmpty(password, "Password");
        if (password.length() < 8) {
            throw new ValidationException("Password", "Password must be at least 8 characters.");
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new ValidationException("Password",
                "Password must have: uppercase, lowercase, digit, and special character (@$!%*?&#).");
        }
    }

    public static void validateAge(String ageStr) throws ValidationException {
        validateNotEmpty(ageStr, "Age");
        try {
            int age = Integer.parseInt(ageStr.trim());
            if (age < 1 || age > 120) {
                throw new ValidationException("Age", "Age must be between 1 and 120.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Age", "Age must be a valid number.");
        }
    }

    public static void validateExperience(String expStr) throws ValidationException {
        validateNotEmpty(expStr, "Experience");
        try {
            int exp = Integer.parseInt(expStr.trim());
            if (exp < 0 || exp > 60) {
                throw new ValidationException("Experience", "Experience must be between 0 and 60 years.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Experience", "Experience must be a valid number.");
        }
    }

    public static void validateFee(String feeStr) throws ValidationException {
        validateNotEmpty(feeStr, "Consultation Fee");
        try {
            double fee = Double.parseDouble(feeStr.trim());
            if (fee < 0) {
                throw new ValidationException("Consultation Fee", "Fee cannot be negative.");
            }
        } catch (NumberFormatException e) {
            throw new ValidationException("Consultation Fee", "Fee must be a valid number.");
        }
    }

    public static void validatePasswordMatch(String p1, String p2) throws ValidationException {
        if (!p1.equals(p2)) {
            throw new ValidationException("Confirm Password", "Passwords do not match.");
        }
    }

    /** Returns true if string is null or blank */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
