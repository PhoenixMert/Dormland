package com.dormland.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Simple class to test database connectivity
 */
public class TestDatabaseConnection {

    private static final String DB_URL = "jdbc:postgresql://eyjhegleboldaosulepc.supabase.co:6543/postgres?preferQueryMode=simple";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "egmdormland06!";

    public static void main(String[] args) {
        System.out.println("Testing connection to Supabase database...");

        try {
            // Test basic connection
            System.out.println("Attempting to connect to: " + DB_URL);
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("✅ Successfully connected to database!");

            // Test a simple query
            System.out.println("Testing a simple query...");
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM students")) {
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    System.out.println("✅ Query successful! Found " + rs.getInt(1) + " students in the database.");
                }
            }

            // Close connection
            conn.close();
            System.out.println("Connection closed.");

        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
