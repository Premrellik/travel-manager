package com.example.validation;

import java.util.Calendar;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-()]{7,25}$");

    public static String trim(String text) {
        return text == null ? "" : text.trim();
    }

    public static ValidationResult validateRequired(String text, String fieldName) {
        String trimmed = trim(text);
        if (trimmed.isEmpty()) {
            return ValidationResult.error(fieldName + " is required.");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validateDriverAge(String ageStr) {
        String trimmed = trim(ageStr);
        if (trimmed.isEmpty()) {
            return ValidationResult.error("Age is required.");
        }
        try {
            int age = Integer.parseInt(trimmed);
            if (age < 18 || age > 80) {
                return ValidationResult.error("Age must be between 18 and 80.");
            }
            return ValidationResult.success();
        } catch (NumberFormatException e) {
            return ValidationResult.error("Age must be a valid whole number.");
        }
    }

    public static ValidationResult validateOwnerAge(String ageStr) {
        String trimmed = trim(ageStr);
        if (trimmed.isEmpty()) {
            // Optional field
            return ValidationResult.success();
        }
        try {
            int age = Integer.parseInt(trimmed);
            if (age < 18 || age > 120) {
                return ValidationResult.error("Age must be between 18 and 120.");
            }
            return ValidationResult.success();
        } catch (NumberFormatException e) {
            return ValidationResult.error("Age must be a valid whole number.");
        }
    }

    public static ValidationResult validateExperience(String expStr, String ageStr) {
        String trimmed = trim(expStr);
        if (trimmed.isEmpty()) {
            return ValidationResult.error("Driving experience is required.");
        }
        try {
            int exp = Integer.parseInt(trimmed);
            if (exp < 0 || exp > 60) {
                return ValidationResult.error("Experience cannot be negative (max 60 years).");
            }
            // Check if experience exceeds age minus 16
            String trimmedAge = trim(ageStr);
            if (!trimmedAge.isEmpty()) {
                try {
                    int age = Integer.parseInt(trimmedAge);
                    if (exp > (age - 16) && age >= 18) {
                        return ValidationResult.error("Experience cannot exceed driving years (age minus 16).");
                    }
                } catch (NumberFormatException ignored) {}
            }
            return ValidationResult.success();
        } catch (NumberFormatException e) {
            return ValidationResult.error("Experience must be a valid whole number.");
        }
    }

    public static ValidationResult validatePhone(String phoneStr) {
        String trimmed = trim(phoneStr);
        if (trimmed.isEmpty()) {
            return ValidationResult.error("Phone number is required.");
        }
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.error("Invalid phone format (allowed: digits, +, -, spaces, ()).");
        }
        // Count actual numeric digits
        int digitCount = 0;
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isDigit(trimmed.charAt(i))) {
                digitCount++;
            }
        }
        if (digitCount < 7) {
            return ValidationResult.error("Phone number must contain at least 7 digits.");
        }
        return ValidationResult.success();
    }

    public static ValidationResult validateModelYear(String yearStr) {
        String trimmed = trim(yearStr);
        if (trimmed.isEmpty()) {
            return ValidationResult.error("Model year is required.");
        }
        try {
            int year = Integer.parseInt(trimmed);
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            int maxYear = currentYear + 1; // Future year beyond +1 is rejected
            if (year < 1980 || year > maxYear) {
                return ValidationResult.error("Model year must be between 1980 and " + maxYear + ".");
            }
            return ValidationResult.success();
        } catch (NumberFormatException e) {
            return ValidationResult.error("Model year must be a valid 4-digit year.");
        }
    }

    private static final Pattern VEHICLE_REG_PATTERN = Pattern.compile("^[A-Za-z0-9\\-\\s]{3,20}$");

    public static String normalizeRegistrationNumber(String regNum) {
        String trimmed = trim(regNum);
        return trimmed.toUpperCase(java.util.Locale.US);
    }

    public static ValidationResult validateVehicleRegistrationNumber(String regNum) {
        String trimmed = trim(regNum);
        if (trimmed.isEmpty()) {
            return ValidationResult.error("Vehicle registration number is required.");
        }
        if (!VEHICLE_REG_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.error("Registration number must be 3-20 characters (letters, numbers, hyphens).");
        }
        return ValidationResult.success();
    }
}
