package com.boutique.dao;

import com.boutique.database.DatabaseConnection;
import com.boutique.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO products (product_name, category_id, user_id, cost_price, retail_price, quantity, barcode, status, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        System.out.println("ProductDAO.addProduct() called");
        System.out.println("SQL: " + sql);
        System.out.println("Product details:");
        System.out.println("  - Name: " + product.getProductName());
        System.out.println("  - Category ID: " + product.getCategoryId());
        System.out.println("  - User ID: " + product.getUserId());
        System.out.println("  - Cost Price: " + product.getCostPrice());
        System.out.println("  - Retail Price: " + product.getRetailPrice());
        System.out.println("  - Quantity: " + product.getQuantity());
        System.out.println("  - Barcode: " + product.getBarcode());
        System.out.println("  - Status: " + product.getStatus());
        System.out.println("  - Image Path: " + product.getImagePath());
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            System.out.println("Database connection obtained successfully");
            
            pstmt.setString(1, product.getProductName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setInt(3, product.getUserId());
            pstmt.setBigDecimal(4, product.getCostPrice());
            pstmt.setBigDecimal(5, product.getRetailPrice());
            pstmt.setInt(6, product.getQuantity());
            pstmt.setString(7, product.getBarcode());
            pstmt.setString(8, product.getStatus());
            pstmt.setString(9, product.getImagePath());
            
            System.out.println("PreparedStatement parameters set, executing update...");
            int result = pstmt.executeUpdate();
            System.out.println("Update result: " + result + " rows affected");
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("SQLException in ProductDAO.addProduct():");
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Product> getAllProducts(int userId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name " +
                    "FROM products p " +
                    "LEFT JOIN categories c ON p.category_id = c.category_id " +
                    "WHERE p.user_id = ? " +
                    "ORDER BY p.product_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setUserId(rs.getInt("user_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setCostPrice(rs.getBigDecimal("cost_price"));
                product.setRetailPrice(rs.getBigDecimal("retail_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setBarcode(rs.getString("barcode"));
                product.setStatus(rs.getString("status"));
                product.setImagePath(rs.getString("image_path"));
                product.setDateAdded(rs.getTimestamp("date_added").toLocalDateTime());
                product.setLastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                product.setTotalSold(rs.getInt("total_sold"));
                product.setTrendingScore(rs.getDouble("trending_score"));
                
                // Auto-update status based on quantity
                updateProductStatus(product);
                
                products.add(product);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return products;
    }
    
    /**
     * Auto-update product status based on quantity
     */
    private void updateProductStatus(Product product) {
        String newStatus;
        if (product.getQuantity() == 0) {
            newStatus = "out-of-stock";
        } else if (product.getQuantity() <= 10) {
            newStatus = "low-stock";
        } else {
            newStatus = "in-stock";
        }
        
        if (!newStatus.equals(product.getStatus())) {
            product.setStatus(newStatus);
            updateProductStatusInDB(product.getProductId(), product.getUserId(), newStatus);
        }
    }
    
    /**
     * Update product status in database
     */
    private void updateProductStatusInDB(int productId, int userId, String status) {
        String sql = "UPDATE products SET status = ? WHERE product_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, userId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET product_name = ?, category_id = ?, cost_price = ?, retail_price = ?, quantity = ?, barcode = ?, status = ?, image_path = ? WHERE product_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getProductName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setBigDecimal(3, product.getCostPrice());
            pstmt.setBigDecimal(4, product.getRetailPrice());
            pstmt.setInt(5, product.getQuantity());
            pstmt.setString(6, product.getBarcode());
            pstmt.setString(7, product.getStatus());
            pstmt.setString(8, product.getImagePath());
            pstmt.setInt(9, product.getProductId());
            pstmt.setInt(10, product.getUserId());
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                updateProductStatus(product);
            }
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateTrendingScore(int productId, int userId, double trendingScore) {
        String sql = "UPDATE products SET trending_score = ? WHERE product_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, trendingScore);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, userId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateProductSales(int productId, int userId, int quantitySold) {
        String sql = "UPDATE products SET total_sold = total_sold + ?, quantity = quantity - ? WHERE product_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantitySold);
            pstmt.setInt(2, quantitySold);
            pstmt.setInt(3, productId);
            pstmt.setInt(4, userId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteProduct(int productId, int userId) {
        String sql = "DELETE FROM products WHERE product_id = ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setInt(2, userId);
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean isBarcodeExists(String barcode, int excludeId, int userId) {
        String sql = "SELECT COUNT(*) FROM products WHERE barcode = ? AND product_id != ? AND user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, barcode);
            pstmt.setInt(2, excludeId);
            pstmt.setInt(3, userId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    public Product getProductById(int productId, int userId) {
        String sql = "SELECT p.*, c.category_name " +
                    "FROM products p " +
                    "LEFT JOIN categories c ON p.category_id = c.category_id " +
                    "WHERE p.product_id = ? AND p.user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setInt(2, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setUserId(rs.getInt("user_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setCostPrice(rs.getBigDecimal("cost_price"));
                product.setRetailPrice(rs.getBigDecimal("retail_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setBarcode(rs.getString("barcode"));
                product.setStatus(rs.getString("status"));
                product.setImagePath(rs.getString("image_path"));
                product.setDateAdded(rs.getTimestamp("date_added").toLocalDateTime());
                product.setLastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                product.setTotalSold(rs.getInt("total_sold"));
                product.setTrendingScore(rs.getDouble("trending_score"));
                
                return product;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public List<Product> searchProducts(String searchTerm, int userId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name " +
                    "FROM products p " +
                    "LEFT JOIN categories c ON p.category_id = c.category_id " +
                    "WHERE (p.product_name LIKE ? OR p.barcode LIKE ? OR c.category_name LIKE ?) AND p.user_id = ? " +
                    "ORDER BY p.product_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setInt(4, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setProductName(rs.getString("product_name"));
                product.setCategoryId(rs.getInt("category_id"));
                product.setUserId(rs.getInt("user_id"));
                product.setCategoryName(rs.getString("category_name"));
                product.setCostPrice(rs.getBigDecimal("cost_price"));
                product.setRetailPrice(rs.getBigDecimal("retail_price"));
                product.setQuantity(rs.getInt("quantity"));
                product.setBarcode(rs.getString("barcode"));
                product.setStatus(rs.getString("status"));
                product.setImagePath(rs.getString("image_path"));
                product.setDateAdded(rs.getTimestamp("date_added").toLocalDateTime());
                product.setLastUpdated(rs.getTimestamp("last_updated").toLocalDateTime());
                product.setTotalSold(rs.getInt("total_sold"));
                product.setTrendingScore(rs.getDouble("trending_score"));
                
                products.add(product);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return products;
    }
}