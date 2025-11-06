package com.boutique.util;

import com.boutique.model.Product;
import com.boutique.model.Category;
import com.boutique.model.Sale;
import com.boutique.model.User;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CSVExporter {
    
    /**
     * Export products to CSV file
     */
    public static boolean exportProducts(List<Product> products, JComponent parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Products to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        
        // Set default filename with timestamp
        String defaultName = "products_export_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".csv";
        fileChooser.setSelectedFile(new java.io.File(defaultName));
        
        int result = fileChooser.showSaveDialog(parent);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            
            // Ensure .csv extension
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            
            try (FileWriter writer = new FileWriter(file)) {
                // Write CSV header
                writer.append("Product ID,Product Name,Category,Cost Price,Retail Price,Quantity,Status,Barcode,Total Sold,Trending Score,Date Added,Last Updated\n");
                
                // Write product data
                for (Product product : products) {
                    writer.append(String.valueOf(product.getProductId())).append(",");
                    writer.append(escapeCSV(product.getProductName())).append(",");
                    writer.append(escapeCSV(product.getCategoryName() != null ? product.getCategoryName() : "No Category")).append(",");
                    writer.append(String.valueOf(product.getCostPrice())).append(",");
                    writer.append(String.valueOf(product.getRetailPrice())).append(",");
                    writer.append(String.valueOf(product.getQuantity())).append(",");
                    writer.append(escapeCSV(product.getStatus())).append(",");
                    writer.append(escapeCSV(product.getBarcode())).append(",");
                    writer.append(String.valueOf(product.getTotalSold())).append(",");
                    writer.append(String.format("%.2f", product.getTrendingScore())).append(",");
                    writer.append(product.getDateAdded() != null ? product.getDateAdded().toString() : "").append(",");
                    writer.append(product.getLastUpdated() != null ? product.getLastUpdated().toString() : "").append("\n");
                }
                
                JOptionPane.showMessageDialog(parent, 
                    "Products exported successfully to:\n" + file.getAbsolutePath(), 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                return true;
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, 
                    "Failed to export products:\n" + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Export categories to CSV file
     */
    public static boolean exportCategories(List<Category> categories, JComponent parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Categories to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        
        // Set default filename with timestamp
        String defaultName = "categories_export_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".csv";
        fileChooser.setSelectedFile(new java.io.File(defaultName));
        
        int result = fileChooser.showSaveDialog(parent);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            
            // Ensure .csv extension
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            
            try (FileWriter writer = new FileWriter(file)) {
                // Write CSV header
                writer.append("Category ID,Category Name,Description,Created At,Updated At\n");
                
                // Write category data
                for (Category category : categories) {
                    writer.append(String.valueOf(category.getCategoryId())).append(",");
                    writer.append(escapeCSV(category.getCategoryName())).append(",");
                    writer.append(escapeCSV(category.getDescription())).append(",");
                    writer.append(category.getCreatedAt() != null ? category.getCreatedAt().toString() : "").append(",");
                    writer.append(category.getUpdatedAt() != null ? category.getUpdatedAt().toString() : "").append("\n");
                }
                
                JOptionPane.showMessageDialog(parent, 
                    "Categories exported successfully to:\n" + file.getAbsolutePath(), 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                return true;
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, 
                    "Failed to export categories:\n" + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Export sales to CSV file
     */
    public static boolean exportSales(List<Sale> sales, JComponent parent) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Sales to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        
        // Set default filename with timestamp
        String defaultName = "sales_export_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".csv";
        fileChooser.setSelectedFile(new java.io.File(defaultName));
        
        int result = fileChooser.showSaveDialog(parent);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            java.io.File file = fileChooser.getSelectedFile();
            
            // Ensure .csv extension
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new java.io.File(file.getAbsolutePath() + ".csv");
            }
            
            try (FileWriter writer = new FileWriter(file)) {
                // Write CSV header
                writer.append("Sale ID,Product Name,Quantity Sold,Unit Price,Total Amount,Sale Date\n");
                
                // Write sales data
                for (Sale sale : sales) {
                    writer.append(String.valueOf(sale.getSaleId())).append(",");
                    writer.append(escapeCSV(sale.getProductName())).append(",");
                    writer.append(String.valueOf(sale.getQuantitySold())).append(",");
                    writer.append(String.valueOf(sale.getUnitPrice())).append(",");
                    writer.append(String.valueOf(sale.getTotalAmount())).append(",");
                    writer.append(sale.getSaleDate() != null ? sale.getSaleDate().toString() : "").append("\n");
                }
                
                JOptionPane.showMessageDialog(parent, 
                    "Sales exported successfully to:\n" + file.getAbsolutePath(), 
                    "Export Successful", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                return true;
                
            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent, 
                    "Failed to export sales:\n" + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Escape CSV special characters
     */
    private static String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        
        // If the value contains comma, quote, or newline, wrap it in quotes
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            // Escape existing quotes by doubling them
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        
        return value;
    }
}