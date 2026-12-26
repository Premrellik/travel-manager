package com.example.validation;

import androidx.annotation.Nullable;

public class ValidationResult {
    private final boolean valid;
    @Nullable
    private final String errorMessage;

    private ValidationResult(boolean valid, @Nullable String errorMessage) {
        this.valid = valid;
        this.errorMessage = errorMessage;
    }

    public static ValidationResult success() {
        return new ValidationResult(true, null);
    }

    public static ValidationResult error(String errorMessage) {
        return new ValidationResult(false, errorMessage);
    }

    public boolean isValid() {
        return valid;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }
}
