package com.boutique;

import com.boutique.database.DatabaseConnection;
import com.boutique.gui.LoginFrame;

import javax.swing.*;

public class BoutiqueInventoryApp {
    public static void main(String[] args) {
        System.out.println("Starting Boutique Inventory Management System...");
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("✓ Look and feel set successfully");
        } catch (Exception e) {
            System.err.println("✗ Failed to set look and feel: " + e.getMessage());
        }

        // Test database connection first
        System.out.println("\n=== Database Connection Test ===");
        if (DatabaseConnection.testConnection()) {
            System.out.println("✓ Database connection test passed");
        } else {
            System.err.println("✗ Database connection test failed");
            
            // Show error dialog
            JOptionPane.showMessageDialog(null, 
                "Database connection failed!\n\n" +
                "Please check:\n" +
                "1. MySQL service is running\n" +
                "   - macOS: brew services start mysql\n" +
                "   - Windows: Start MySQL service from Services\n" +
                "   - Linux: sudo systemctl start mysql\n\n" +
                "2. Update password in DatabaseConnection.java:\n" +
                "   - Current password is set to empty string\n" +
                "   - Change PASSWORD = \"\" to your MySQL root password\n\n" +
                "3. Test connection manually:\n" +
                "   - mysql -u root -p\n\n" +
                "The application will continue, but features may not work.",
                "Database Connection Error", 
                JOptionPane.ERROR_MESSAGE);
        }

        // Initialize database
        System.out.println("\n=== Database Initialization ===");
        DatabaseConnection.initializeDatabase();

        // Start the application
        System.out.println("\n=== Starting GUI ===");
        SwingUtilities.invokeLater(() -> {
            try {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                System.out.println("✓ Login frame displayed successfully");
            } catch (Exception e) {
                System.err.println("✗ Failed to start GUI: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
}