package com.boutique.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {
    private int productId;
    private String productName;
    private int userId;
    private int categoryId;
    private String categoryName; // For display purposes
    private BigDecimal costPrice;
    private BigDecimal retailPrice;
    private int quantity;
    private String barcode;
    private String status; // in-stock, low-stock, out-of-stock
    private String imagePath; // Path to product image
    private LocalDateTime dateAdded;
    private LocalDateTime lastUpdated;
    private int totalSold; // For AI analytics
    private double trendingScore; // AI calculated trending score
    
    // Constructors
    public Product() {}
    
    public Product(String productName, int categoryId, BigDecimal costPrice, 
                   BigDecimal retailPrice, int quantity, String barcode, String status, String imagePath) {
        this.productName = productName;
        this.categoryId = categoryId;
        this.costPrice = costPrice;
        this.retailPrice = retailPrice;
        this.quantity = quantity;
        this.barcode = barcode;
        this.status = status;
        this.imagePath = imagePath;
        this.dateAdded = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
        this.totalSold = 0;
        this.trendingScore = 0.0;
    }
    
    // Getters and Setters
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }
    
    public BigDecimal getRetailPrice() { return retailPrice; }
    public void setRetailPrice(BigDecimal retailPrice) { this.retailPrice = retailPrice; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    
    public LocalDateTime getDateAdded() { return dateAdded; }
    public void setDateAdded(LocalDateTime dateAdded) { this.dateAdded = dateAdded; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    
    public int getTotalSold() { return totalSold; }
    public void setTotalSold(int totalSold) { this.totalSold = totalSold; }
    
    public double getTrendingScore() { return trendingScore; }
    public void setTrendingScore(double trendingScore) { this.trendingScore = trendingScore; }
}