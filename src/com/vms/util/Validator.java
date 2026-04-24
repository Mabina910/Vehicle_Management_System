package com.vms.util;

import java.util.regex.Pattern;

/**
 * Validator - Input validation utilities
 * Used across signup, form submissions, etc.
 */
public class Validator {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_REGEX = "^(97|98)[0-9]{8}$"; // Nepal format
    private static final String PASSWORD_REGEX = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) return false;
        return Pattern.matches(EMAIL_REGEX, email.trim());
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isBlank()) return false;
        return Pattern.matches(PHONE_REGEX, phone.trim());
    }

    /**
     * Password must be 8+ chars, with uppercase, lowercase, digit, special char
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isBlank()) return false;
        return Pattern.matches(PASSWORD_REGEX, password);
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isPositiveNumber(String value) {
        try {
            return Double.parseDouble(value) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static String getPasswordStrength(String password) {
        if (password == null || password.length() < 6) return "Weak";
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*\\d.*")) score++;
        if (password.matches(".*[@#$%^&+=!].*")) score++;
        if (score <= 2) return "Weak";
        if (score <= 3) return "Medium";
        return "Strong";
    }

    public static String sanitize(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("[<>\"'%;()&+]", "");
    }
}
