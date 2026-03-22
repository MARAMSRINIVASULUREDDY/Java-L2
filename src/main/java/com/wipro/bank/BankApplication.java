package com.wipro.bank;

import com.wipro.bank.dao.BankDAO;
import com.wipro.bank.util.DateUtil;
import com.wipro.bank.util.ValidationUtil;

import java.util.Scanner;

/**
 * Main application class for the Wipro Bank Management System.
 * Provides a console-based user interface to interact with the banking features.
 */
public class BankApplication {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BankDAO bankDAO = new BankDAO();

    public static void main(String[] args) {
        boolean exit = false;
        System.out.println("==========================================");
        System.out.println("       Wipro Bank Management System       ");
        System.out.println("==========================================");

        // Keep showing the menu until the user chooses to exit
        while (!exit) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Create Customer\n2. Bank Transfer\n3. Report\n4. Exit");
            System.out.print("Choose an option: ");

            switch (scanner.nextLine()) {
                case "1": handleCreateCustomer(); break;
                case "2": handleBankTransfer(); break;
                case "3": bankDAO.generateReport(); break;
                case "4": 
                    exit = true; 
                    System.out.println("Exiting Application. Goodbye!"); 
                    break;
                default: System.err.println("Invalid option.");
            }
        }
        scanner.close();
    }

    /**
     * Prompts the user for customer details, validates them, and creates a new bank account.
     */
    private static void handleCreateCustomer() {
        System.out.println("\nFormat: Name, DOB(DD-MM-YYYY), Email, Phone, AccountType, Status, Balance");
        System.out.print("Enter details (or 'back'): ");
        String input = scanner.nextLine();
        if (input.trim().equalsIgnoreCase("back")) return;

        // Split the input string by commas, ignoring extra spaces
        String[] details = input.split("\\s*,\\s*");
        try {
            // Validate input before sending to DAO
            ValidationUtil.validateCustomerInput(details);
            bankDAO.createCustomer(details[0], DateUtil.parseDOB(details[1]), details[2], details[3], 
                                   details[4], details[5], Integer.parseInt(details[6]));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Prompts the user for transfer details, validates them, and processes the fund transfer.
     */
    private static void handleBankTransfer() {
        System.out.println("\nFormat: <From Account_NO>, <To Account_NO>, <AMOUNT>");
        System.out.print("Enter details (or type '#' to go back): ");
        String input = scanner.nextLine();
        if (input.trim().equalsIgnoreCase("#")) return;

        // Split the input string by commas
        String[] details = input.split("\\s*,\\s*");
        try {
            // Validate input before performing transfer
            ValidationUtil.validateTransferInput(details);
            bankDAO.transferFunds(Long.parseLong(details[0]), Long.parseLong(details[1]), Integer.parseInt(details[2]));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
