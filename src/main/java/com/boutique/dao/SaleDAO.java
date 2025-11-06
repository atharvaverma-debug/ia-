package com.boutique.dao;

import com.boutique.database.DatabaseConnection;
import com.boutique.model.Sale;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {
    
    public boolean addSale(Sale sale) {
        String sql = "INSERT INTO sales (product_id, user_id, product_name, quantity_sold, unit_price, total_amount) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, sale.getProductId());
            pstmt.setInt(2, sale.getUserId());
            pstmt.setString(3, sale.getProductName());
            pstmt.setInt(4, sale.getQuantitySold());
            pstmt.setBigDecimal(5, sale.getUnitPrice());
            pstmt.setBigDecimal(6, sale.getTotalAmount());
            
            int result = pstmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Sale> getAllSales(int userId) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE user_id = ? ORDER BY sale_date DESC LIMIT 50";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getInt("sale_id"));
                sale.setProductId(rs.getInt("product_id"));
                sale.setUserId(rs.getInt("user_id"));
                sale.setProductName(rs.getString("product_name"));
                sale.setQuantitySold(rs.getInt("quantity_sold"));
                sale.setUnitPrice(rs.getBigDecimal("unit_price"));
                sale.setTotalAmount(rs.getBigDecimal("total_amount"));
                sale.setSaleDate(rs.getTimestamp("sale_date").toLocalDateTime());
                
                sales.add(sale);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return sales;
    }
    
    public List<Sale> getSalesByProduct(int productId, int userId) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE product_id = ? AND user_id = ? ORDER BY sale_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setInt(2, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getInt("sale_id"));
                sale.setProductId(rs.getInt("product_id"));
                sale.setProductName(rs.getString("product_name"));
                sale.setQuantitySold(rs.getInt("quantity_sold"));
                sale.setUnitPrice(rs.getBigDecimal("unit_price"));
                sale.setTotalAmount(rs.getBigDecimal("total_amount"));
                sale.setSaleDate(rs.getTimestamp("sale_date").toLocalDateTime());
                
                sales.add(sale);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return sales;
    }
    
    public List<Sale> getSalesByProductAndDateRange(int productId, int userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM sales WHERE product_id = ? AND user_id = ? AND sale_date BETWEEN ? AND ? ORDER BY sale_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            pstmt.setInt(2, userId);
            pstmt.setTimestamp(3, Timestamp.valueOf(startDate));
            pstmt.setTimestamp(4, Timestamp.valueOf(endDate));
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setSaleId(rs.getInt("sale_id"));
                sale.setProductId(rs.getInt("product_id"));
                sale.setProductName(rs.getString("product_name"));
                sale.setQuantitySold(rs.getInt("quantity_sold"));
                sale.setUnitPrice(rs.getBigDecimal("unit_price"));
                sale.setTotalAmount(rs.getBigDecimal("total_amount"));
                sale.setSaleDate(rs.getTimestamp("sale_date").toLocalDateTime());
                
                sales.add(sale);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return sales;
    }
}