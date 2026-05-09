package com.recruitment.business.validators;

import com.recruitment.constants.ApplicationConstants;

/**
 * Password Validator
 * Validates password strength according to business rules
 */
public class PasswordValidator {
    
    /**
     * Validate password strength
     * @param password Password to validate
     * @return true if password meets all requirements
     */
    public boolean isValid(String password) {
        if (password == null) {
            return false;
        }

        // Check minimum length
        if (password.length() < ApplicationConstants.MIN_PASSWORD_LENGTH) {
            return false;
        }

        // Check for at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            return false;
        }

        // Check for at least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            return false;
        }

        // Check for at least one digit
        if (!password.matches(".*\\d.*")) {
            return false;
        }

        // Check for at least one special character
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            return false;
        }

        return true;
    }

    /**
     * Get password validation error message
     * @param password Password to validate
     * @return Error message or null if valid
     */
    public String getValidationMessage(String password) {
        if (password == null) {
            return "Password cannot be null";
        }

        if (password.length() < ApplicationConstants.MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + ApplicationConstants.MIN_PASSWORD_LENGTH + " characters long";
        }

        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter";
        }

        if (!password.matches(".*[a-z].*")) {
            return "Password must contain at least one lowercase letter";
        }

        if (!password.matches(".*\\d.*")) {
            return "Password must contain at least one digit";
        }

        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            return "Password must contain at least one special character";
        }

        return null; // Valid password
    }
}