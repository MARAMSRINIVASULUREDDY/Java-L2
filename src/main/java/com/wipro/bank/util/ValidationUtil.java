package com.wipro.bank.util;

/**
 * Utility class to validate user inputs before processing them.
 */
public class ValidationUtil {
    public static void validateCustomerInput(String[] inputs) throws IllegalArgumentException {
        // Ensure the correct number of arguments are provided
        if (inputs == null || inputs.length != 7) {
            throw new IllegalArgumentException("Invalid input format. Expected exactly 7 fields.");
        }
        // Basic email check
        if (!inputs[2].contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        // Ensure phone number contains only digits
        if (!inputs[3].trim().matches("\\d+")) {
            throw new IllegalArgumentException("Phone number must contain only numeric digits.");
        }
        // Case-insensitive regex check for allowed account types
        if (!inputs[4].trim().matches("(?i)^(Current|Savings|DMAT)$")) {
            throw new IllegalArgumentException("Account type must be Current, Savings, or DMAT.");
        }
        // Case-insensitive regex check for allowed account statuses
        if (!inputs[5].trim().matches("(?i)^(Active|Inactive|Suspended)$")) {
            throw new IllegalArgumentException("Account status must be Active, Inactive, or Suspended.");
        }
        try {
            // Verify that balance is a valid integer number
            Integer.parseInt(inputs[6].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Balance must be a valid number.");
        }
    }

    public static void validateTransferInput(String[] inputs) throws IllegalArgumentException {
        if (inputs == null || inputs.length != 3) {
            throw new IllegalArgumentException("Invalid input format. Expected 3 fields.");
        }
        try {
            // Ensure all inputs are valid numbers
            Long.parseLong(inputs[0].trim());
            Long.parseLong(inputs[1].trim());
            int amount = Integer.parseInt(inputs[2].trim());
            
            if (amount <= 0) {
                throw new IllegalArgumentException("Transfer amount must be greater than zero.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Account numbers and Amount must be numeric.");
        }
    }
}
