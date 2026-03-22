package com.wipro.bank.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class to manage database connections.
 * It reads database credentials dynamically from the application.properties file.
 */
public class DBUtil {
    private static final Properties props = new Properties();

    static {
        // Load properties file once when the class is initialized in memory
        try (InputStream input = DBUtil.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                System.err.println("Warning: application.properties file not found!");
            }
        } catch (Exception e) {
            System.err.println("Error loading properties: " + e.getMessage());
        }
    }

    /**
     * Establishes and returns a connection to the database.
     * @return Connection object
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url", "jdbc:mysql://localhost:3306/wipro_bank_db"),
                props.getProperty("db.user", "root"),
                props.getProperty("db.password")
        );
    }
}
