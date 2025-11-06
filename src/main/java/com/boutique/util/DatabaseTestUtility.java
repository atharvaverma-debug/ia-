package com.boutique.util;

import com.boutique.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseTestUtility {
    
    public static void main(String[] args) {
        System.out.println("=== Database Connection Test Utility ===\n");
        
        // Test 1: Basic connection
        System.out.println("1. Testing basic database connection...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("   ✓ Connection successful!");
                System.out.println("   ✓ Database URL: " + conn.getMetaData().getURL());
                System.out.println("   ✓ Database Product: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("   ✓ Driver Version: " + conn.getMetaData().getDriverVersion());
            } else {
                System.out.println("   ✗ Connection failed - null or closed connection");
                return;
            }
        } catch (Exception e) {
            System.out.println("   ✗ Connection failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        
        // Test 2: Check if tables exist
        System.out.println("\n2. Checking if tables exist...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            
            // Check users table
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
                if (rs.next()) {
                    System.out.println("   ✓ Users table exists with " + rs.getInt(1) + " records");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("   ✗ Users table doesn't exist or error: " + e.getMessage());
            }
            
            // Check categories table
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM categories");
                if (rs.next()) {
                    System.out.println("   ✓ Categories table exists with " + rs.getInt(1) + " records");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("   ✗ Categories table doesn't exist or error: " + e.getMessage());
            }
            
            // Check products table
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products");
                if (rs.next()) {
                    System.out.println("   ✓ Products table exists with " + rs.getInt(1) + " records");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("   ✗ Products table doesn't exist or error: " + e.getMessage());
            }
            
            stmt.close();
        } catch (Exception e) {
            System.out.println("   ✗ Error checking tables: " + e.getMessage());
        }
        
        // Test 3: Test user insertion
        System.out.println("\n3. Testing user insertion...");
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            
            // Try to insert a test user
            String testInsert = "INSERT INTO users (username, email, password, role) VALUES " +
                              "('test_user_" + System.currentTimeMillis() + "', " +
                              "'test@example.com', 'test123', 'user')";
            
            int result = stmt.executeUpdate(testInsert);
            if (result > 0) {
                System.out.println("   ✓ Test user insertion successful");
                
                // Clean up - delete the test user
                stmt.executeUpdate("DELETE FROM users WHERE email = 'test@example.com'");
                System.out.println("   ✓ Test user cleaned up");
            } else {
                System.out.println("   ✗ Test user insertion failed");
            }
            
            stmt.close();
        } catch (Exception e) {
            System.out.println("   ✗ Error testing user insertion: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== Test Complete ===");
        System.out.println("If all tests passed, the database should work correctly.");
        System.out.println("If any tests failed, check your MySQL configuration.");
    }
}