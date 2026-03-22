package com.wipro.bank.dao;

import com.wipro.bank.util.DBUtil;
import com.wipro.bank.util.DateUtil;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data Access Object (DAO) class that handles all database operations 
 * such as creating customers, transferring funds, and generating reports.
 */
public class BankDAO {
    
    public void createCustomer(String name, java.time.LocalDate dob, String email, String phone, 
                               String accType, String accStatus, int balance) {
        String insertCustomer = "INSERT INTO CUSTOMER (NAME, DOB, EMAIL, PHONE) VALUES (?, ?, ?, ?)";
        String insertAccount = "INSERT INTO ACCOUNT (ACCOUNT_NO, ACCOUNT_TYPE, CUSTOMER_ID, ACCOUNT_STATUS, UPDATED_TIMESTAMP, BALANCE) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            // Disable auto-commit to manage transaction manually
            conn.setAutoCommit(false); 

            try (PreparedStatement custStmt = conn.prepareStatement(insertCustomer, Statement.RETURN_GENERATED_KEYS)) {
                // 1. Insert Customer Record
                custStmt.setString(1, name);
                custStmt.setDate(2, Date.valueOf(dob));
                custStmt.setString(3, email);
                custStmt.setString(4, phone);
                custStmt.executeUpdate();

                // Get the auto-generated Customer ID
                ResultSet rs = custStmt.getGeneratedKeys();
                int customerId = 0;
                if (rs.next()) customerId = rs.getInt(1);

                // 2. Generate Account Number and Insert Account Record
                long accountNo = DateUtil.generateAccountNumber();
                try (PreparedStatement accStmt = conn.prepareStatement(insertAccount)) {
                    accStmt.setLong(1, accountNo);
                    accStmt.setString(2, accType);
                    accStmt.setInt(3, customerId);
                    accStmt.setString(4, accStatus);
                    accStmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                    accStmt.setInt(6, balance);
                    accStmt.executeUpdate();
                }

                // Commit the transaction if both inserts are successful
                conn.commit();
                System.out.println("Customer successfully created! Account Number: " + accountNo);
            } catch (SQLException e) {
                // Rollback any changes if something goes wrong
                conn.rollback();
                System.err.println("Transaction failed. Changes rolled back. Error: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
    }

    public void transferFunds(long fromAcc, long toAcc, int amount) {
        String checkBalanceStr = "SELECT BALANCE, CUSTOMER_ID FROM ACCOUNT WHERE ACCOUNT_NO = ?";
        String updateBalanceStr = "UPDATE ACCOUNT SET BALANCE = BALANCE + ?, UPDATED_TIMESTAMP = ? WHERE ACCOUNT_NO = ?";
        String insertTxStr = "INSERT INTO TRANSACTION_DETAILS (ACCOUNT_NO, CUSTOMER_ID, AMOUNT, TRANSACTION_TYPE, UPDATED_TIMESTAMP) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkBalanceStr);
                 PreparedStatement updateStmt = conn.prepareStatement(updateBalanceStr);
                 PreparedStatement txStmt = conn.prepareStatement(insertTxStr)) {

                // 1. Check if source account exists and has enough balance
                checkStmt.setLong(1, fromAcc);
                ResultSet rsFrom = checkStmt.executeQuery();
                if (!rsFrom.next() || rsFrom.getInt("BALANCE") < amount) {
                    System.err.println("Transfer failed: Insufficient funds or invalid source account.");
                    return;
                }
                int fromCustId = rsFrom.getInt("CUSTOMER_ID");

                // 2. Check if destination account exists
                checkStmt.setLong(1, toAcc);
                ResultSet rsTo = checkStmt.executeQuery();
                if (!rsTo.next()) {
                    System.err.println("Transfer failed: Destination account does not exist.");
                    return;
                }
                int toCustId = rsTo.getInt("CUSTOMER_ID");

                Timestamp now = Timestamp.valueOf(LocalDateTime.now());

                // 3. Deduct amount from source account
                updateStmt.setInt(1, -amount);
                updateStmt.setTimestamp(2, now);
                updateStmt.setLong(3, fromAcc);
                updateStmt.executeUpdate();

                // 4. Add amount to destination account
                updateStmt.setInt(1, amount);
                updateStmt.setTimestamp(2, now);
                updateStmt.setLong(3, toAcc);
                updateStmt.executeUpdate();

                // 5. Log the DEBIT transaction
                txStmt.setLong(1, fromAcc);
                txStmt.setInt(2, fromCustId);
                txStmt.setInt(3, amount);
                txStmt.setString(4, "DEBIT");
                txStmt.setTimestamp(5, now);
                txStmt.addBatch();

                // 6. Log the CREDIT transaction
                txStmt.setLong(1, toAcc);
                txStmt.setInt(2, toCustId);
                txStmt.setInt(3, amount);
                txStmt.setString(4, "CREDIT");
                txStmt.setTimestamp(5, now);
                txStmt.addBatch();

                // Execute logs and commit the transaction
                txStmt.executeBatch();
                conn.commit();
                System.out.println("Successfully transferred amount: " + amount);

            } catch (SQLException e) {
                // Rollback if any part of the transfer fails
                conn.rollback();
                System.err.println("Database error during transfer. Rolled back. " + e.getMessage());
            }
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
    }

    public void generateReport() {
        // Query to get customer and account details along with the latest transaction type
        String query = "SELECT c.NAME, a.ACCOUNT_NO, a.BALANCE, a.UPDATED_TIMESTAMP, " +
                       "(SELECT TRANSACTION_TYPE FROM TRANSACTION_DETAILS t WHERE t.ACCOUNT_NO = a.ACCOUNT_NO ORDER BY t.UPDATED_TIMESTAMP DESC LIMIT 1) as LAST_TX " +
                       "FROM CUSTOMER c JOIN ACCOUNT a ON c.ID = a.CUSTOMER_ID LIMIT ? OFFSET ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            int offset = 0;
            int limit = 5;
            boolean continueReport = true;

            while (continueReport) {
                // Implement pagination using LIMIT and OFFSET
                stmt.setInt(1, limit);
                stmt.setInt(2, offset);
                ResultSet rs = stmt.executeQuery();

                System.out.printf("%-5s %-20s %-20s %-10s %-25s %-15s\n", "S.No", "Customer Name", "Account Number", "Balance", "Last Updated", "Last Transaction");
                System.out.println("---------------------------------------------------------------------------------------------------------");

                int count = 0;
                while (rs.next()) {
                    count++;
                    String txType = rs.getString("LAST_TX");
                    String displayTx = (txType != null) ? (txType.equalsIgnoreCase("CREDIT") ? "Credited" : "Withdrawn") : "None";
                    
                    System.out.printf("%-5d %-20s %-20d %-10d %-25s %-15s\n",
                            (offset + count), rs.getString("NAME"), rs.getLong("ACCOUNT_NO"),
                            rs.getInt("BALANCE"), DateUtil.formatReportDate(rs.getTimestamp("UPDATED_TIMESTAMP").toLocalDateTime()), displayTx);
                }

                if (count == 0 && offset == 0) {
                    System.out.println("No records found.");
                    break;
                } else if (count < limit) {
                    System.out.println("\n--- End of Records ---");
                    break;
                }

                System.out.println("\nPress [ENTER] to view next 5 records, or type 'Q' to quit...");
                if (scanner.nextLine().trim().equalsIgnoreCase("Q")) continueReport = false;
                else offset += limit;
                scanner.close();
            }
        } catch (SQLException e) {
            System.err.println("Error generating report: " + e.getMessage());
        }
    }
}
