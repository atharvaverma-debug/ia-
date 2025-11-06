package com.boutique.database;

import java.sql.*;

public class ConnectionTester {
    public static void main(String[] args) {
        System.out.println("=== MySQL Connection Tester ===\n");
        
        // Test different connection scenarios
        testConnection("", "No password");
        testConnection("password", "With 'password'");
        testConnection("root", "With 'root'");
        testConnection("mysql", "With 'mysql'");
        
        // Test the actual connection from DatabaseConnection class
        System.out.println("\n=== Testing DatabaseConnection class ===");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✓ DatabaseConnection.getConnection() works!");
                
                // Test if we can create a table
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS connection_test (id INT, name VARCHAR(50))");
                stmt.executeUpdate("INSERT INTO connection_test VALUES (1, 'test')");
                
                ResultSet rs = stmt.executeQuery("SELECT * FROM connection_test");
                if (rs.next()) {
                    System.out.println("✓ Can create tables and insert data");
                    System.out.println("✓ Test record: " + rs.getInt("id") + ", " + rs.getString("name"));
                }
                
                // Clean up
                stmt.executeUpdate("DROP TABLE connection_test");
                System.out.println("✓ Test table cleaned up");
                
                rs.close();
                stmt.close();
            }
        } catch (Exception e) {
            System.out.println("✗ DatabaseConnection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testConnection(String password, String description) {
        System.out.println("Testing connection: " + description);
        try {
            String url = "jdbc:mysql://127.0.0.1:3306/boutique_inventory?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            Connection conn = DriverManager.getConnection(url, "root", password);
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("   ✓ SUCCESS with password: '" + password + "'");
                System.out.println("   → Update DatabaseConnection.java: PASSWORD = \"" + password + "\";");
                conn.close();
                return;
            }
        } catch (SQLException e) {
            System.out.println("   ✗ Failed: " + e.getMessage());
        }
    }
}