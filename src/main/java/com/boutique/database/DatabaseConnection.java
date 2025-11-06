package com.boutique.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Database configuration - Update these values according to your MySQL setup
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/";
    private static final String DATABASE_NAME = "boutique_inventory";
    private static final String USERNAME = "root"; // MUST match your Workbench username
    private static final String PASSWORD = "12345678"; // MUST match your Workbench password - UPDATE THIS!
    
    // CRITICAL: This password MUST match your MySQL Workbench connection exactly
    // To find your Workbench password: Right-click connection → Edit Connection → Check password
    
    // Auto-refresh feature for MySQL Workbench synchronization
    private static final int AUTO_REFRESH_INTERVAL = 30000; // 30 seconds
    private static java.util.Timer refreshTimer;
    
    private static Connection connection = null;
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String fullUrl = URL + DATABASE_NAME + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&createDatabaseIfNotExist=true&autoReconnect=true&useUnicode=true&characterEncoding=UTF-8";
                System.out.println("Attempting to connect to database...");
                System.out.println("URL: " + fullUrl);
                System.out.println("Username: " + USERNAME);
                connection = DriverManager.getConnection(fullUrl, USERNAME, PASSWORD);
                System.out.println("✓ Database connection established successfully");
                
                // Start auto-refresh timer for Workbench synchronization
                startAutoRefreshTimer();
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found", e);
            } catch (SQLException e) {
                System.err.println("✗ Failed to connect to database: " + e.getMessage());
                System.err.println("✗ Error code: " + e.getErrorCode());
                System.err.println("✗ SQL State: " + e.getSQLState());
                throw e;
            }
        }
        return connection;
    }
    
    /**
     * Start auto-refresh timer to keep connection alive and sync with Workbench
     */
    private static void startAutoRefreshTimer() {
        if (refreshTimer != null) {
            refreshTimer.cancel();
        }
        
        refreshTimer = new java.util.Timer("DatabaseAutoRefresh", true);
        refreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                try {
                    if (connection != null && !connection.isClosed()) {
                        // Execute a simple query to keep connection alive
                        connection.createStatement().execute("SELECT 1");
                        System.out.println("🔄 Database connection refreshed for Workbench sync");
                    }
                } catch (SQLException e) {
                    System.out.println("⚠️ Auto-refresh failed: " + e.getMessage());
                    // Try to reconnect
                    try {
                        connection = null;
                        getConnection();
                    } catch (SQLException reconnectException) {
                        System.err.println("❌ Failed to reconnect: " + reconnectException.getMessage());
                    }
                }
            }
        }, AUTO_REFRESH_INTERVAL, AUTO_REFRESH_INTERVAL);
    }
    
    public static void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Create database if it doesn't exist and connect
            createDatabaseIfNotExists();
            Connection dbConn = getConnection();
            createTables(dbConn);
            System.out.println("Database initialized successfully!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            System.err.println("Make sure MySQL is running and credentials are correct.");
            e.printStackTrace();
        }
    }
    
    private static void createDatabaseIfNotExists() throws SQLException {
        try {
            // Connect without specifying database to create it if needed
            String serverUrl = URL + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&autoReconnect=true&useUnicode=true&characterEncoding=UTF-8";
            Connection serverConn = DriverManager.getConnection(serverUrl, USERNAME, PASSWORD);
            Statement stmt = serverConn.createStatement();
            
            // Create database if it doesn't exist
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME);
            System.out.println("✓ Database '" + DATABASE_NAME + "' created/verified successfully");
            stmt.close();
            serverConn.close();
            
        } catch (SQLException e) {
            System.err.println("Error creating database: " + e.getMessage());
            throw e;
        }
    }
    
    private static void createTables(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        
        // Create users table
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "email VARCHAR(100) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "role ENUM('admin', 'user') DEFAULT 'user'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "last_login TIMESTAMP NULL," +
                "reset_token VARCHAR(255) NULL," +
                "reset_token_expiry TIMESTAMP NULL" +
                ")";
        
        // Create categories table
        String createCategoriesTable = "CREATE TABLE IF NOT EXISTS categories (" +
                "category_id INT AUTO_INCREMENT PRIMARY KEY," +
                "category_name VARCHAR(100) UNIQUE NOT NULL," +
                "user_id INT NOT NULL," +
                "description TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE," +
                "UNIQUE KEY unique_category_per_user (category_name, user_id)" +
                ")";
        
        // Create products table with image support and AI fields
        String createProductsTable = "CREATE TABLE IF NOT EXISTS products (" +
                "product_id INT AUTO_INCREMENT PRIMARY KEY," +
                "product_name VARCHAR(200) NOT NULL," +
                "category_id INT," +
                "user_id INT NOT NULL," +
                "cost_price DECIMAL(10,2) NOT NULL," +
                "retail_price DECIMAL(10,2) NOT NULL," +
                "quantity INT NOT NULL DEFAULT 0," +
                "barcode VARCHAR(50) UNIQUE NOT NULL," +
                "status ENUM('in-stock', 'low-stock', 'out-of-stock') DEFAULT 'in-stock'," +
                "image_path VARCHAR(500)," +
                "total_sold INT DEFAULT 0," +
                "trending_score DOUBLE DEFAULT 0.0," +
                "date_added TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE SET NULL," +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                ")";
        
        // Create sales table for AI analytics
        String createSalesTable = "CREATE TABLE IF NOT EXISTS sales (" +
                "sale_id INT AUTO_INCREMENT PRIMARY KEY," +
                "product_id INT NOT NULL," +
                "user_id INT NOT NULL," +
                "product_name VARCHAR(200) NOT NULL," +
                "quantity_sold INT NOT NULL," +
                "unit_price DECIMAL(10,2) NOT NULL," +
                "total_amount DECIMAL(10,2) NOT NULL," +
                "sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE," +
                "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                ")";
        
        stmt.executeUpdate(createUsersTable);
        stmt.executeUpdate(createCategoriesTable);
        stmt.executeUpdate(createProductsTable);
        stmt.executeUpdate(createSalesTable);
        
        // Handle existing database schema - add user_id column to categories table if missing
        try {
            ResultSet rs = conn.getMetaData().getColumns(null, null, "categories", "user_id");
            if (!rs.next()) {
                // Column doesn't exist, add it
                String addColumn = "ALTER TABLE categories ADD COLUMN user_id INT NOT NULL DEFAULT 1 AFTER category_name";
                stmt.executeUpdate(addColumn);
                System.out.println("✓ Added user_id column to categories table");
                
                // Update existing categories to have a valid user_id
                String updateExisting = "UPDATE categories SET user_id = (SELECT MIN(user_id) FROM users LIMIT 1) WHERE user_id IS NULL OR user_id = 0";
                stmt.executeUpdate(updateExisting);
                System.out.println("✓ Updated existing categories with valid user_id");
                
                // Add foreign key constraint
                String addForeignKey = "ALTER TABLE categories ADD CONSTRAINT fk_categories_user_id " +
                                     "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE";
                stmt.executeUpdate(addForeignKey);
                System.out.println("✓ Added foreign key constraint for categories.user_id");
            } else {
                System.out.println("✓ user_id column already exists in categories table");
            }
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error checking/adding user_id column to categories: " + e.getMessage());
        }
        
        // Handle existing database schema - add user_id column to products table if missing
        try {
            ResultSet rs = conn.getMetaData().getColumns(null, null, "products", "user_id");
            if (!rs.next()) {
                // Column doesn't exist, add it
                String addColumn = "ALTER TABLE products ADD COLUMN user_id INT NOT NULL DEFAULT 1 AFTER category_id";
                stmt.executeUpdate(addColumn);
                System.out.println("✓ Added user_id column to products table");
                
                // Update existing products to have a valid user_id
                String updateExisting = "UPDATE products SET user_id = (SELECT MIN(user_id) FROM users LIMIT 1) WHERE user_id IS NULL OR user_id = 0";
                stmt.executeUpdate(updateExisting);
                System.out.println("✓ Updated existing products with valid user_id");
                
                // Add foreign key constraint
                String addForeignKey = "ALTER TABLE products ADD CONSTRAINT fk_products_user_id " +
                                     "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE";
                stmt.executeUpdate(addForeignKey);
                System.out.println("✓ Added foreign key constraint for products.user_id");
            } else {
                System.out.println("✓ user_id column already exists in products table");
            }
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error checking/adding user_id column to products: " + e.getMessage());
        }
        
        // Insert default categories for the first user
        try {
            // Get the first user ID
            ResultSet userRs = stmt.executeQuery("SELECT MIN(user_id) as first_user FROM users");
            int firstUserId = 1; // Default fallback
            if (userRs.next() && userRs.getInt("first_user") > 0) {
                firstUserId = userRs.getInt("first_user");
            }
            userRs.close();
            
            // Insert default categories for the first user
            String insertDefaultCategories = "INSERT IGNORE INTO categories (category_name, user_id, description) VALUES " +
                    "('Sarees', " + firstUserId + ", 'Traditional Indian sarees')," +
                    "('Salwars', " + firstUserId + ", 'Salwar kameez and suits')," +
                    "('Jewelry', " + firstUserId + ", 'Fashion jewelry and accessories')," +
                    "('Face Masks', " + firstUserId + ", 'Beauty and skincare masks')," +
                    "('Shawls', " + firstUserId + ", 'Shawls and wraps')," +
                    "('Belts', " + firstUserId + ", 'Fashion belts and accessories')," +
                    "('Hair Accessories', " + firstUserId + ", 'Hair clips, bands, and accessories')," +
                    "('Other', " + firstUserId + ", 'Miscellaneous items')";
            
            stmt.executeUpdate(insertDefaultCategories);
            System.out.println("✓ Default categories created for user " + firstUserId);
        } catch (SQLException e) {
            System.out.println("Note: Could not create default categories (this is normal if users don't exist yet): " + e.getMessage());
        }
        
        stmt.close();
    }
    
    public static void closeConnection() {
        try {
            if (refreshTimer != null) {
                refreshTimer.cancel();
                refreshTimer = null;
            }
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean testConnection() {
        try {
            Connection testConn = getConnection();
            if (testConn != null && !testConn.isClosed()) {
                System.out.println("✓ Database connection successful");
                System.out.println("✓ Connected to: " + testConn.getMetaData().getURL());
                System.out.println("✓ Database: " + testConn.getMetaData().getDatabaseProductName() + 
                                 " " + testConn.getMetaData().getDatabaseProductVersion());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed: " + e.getMessage());
            System.err.println("✗ Error code: " + e.getErrorCode());
            System.err.println("✗ SQL State: " + e.getSQLState());
            
            // Provide helpful troubleshooting information
            if (e.getMessage().contains("Access denied")) {
                System.err.println("\n💡 Troubleshooting tips:");
                System.err.println("   - Check username and password in DatabaseConnection.java");
                System.err.println("   - Current username: " + USERNAME);
                System.err.println("   - Try: mysql -u " + USERNAME + " -p");
            } else if (e.getMessage().contains("Connection refused")) {
                System.err.println("\n💡 Troubleshooting tips:");
                System.err.println("   - Make sure MySQL server is running");
                System.err.println("   - Check if MySQL is listening on port 3306");
                System.err.println("   - Try: brew services start mysql (macOS) or sudo systemctl start mysql (Linux)");
            }
        }
        return false;
    }
}