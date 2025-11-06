package com.boutique.ai;

import com.boutique.dao.ProductDAO;
import com.boutique.dao.SaleDAO;
import com.boutique.model.Product;
import com.boutique.model.Sale;
import com.boutique.model.User;
import org.apache.commons.math3.stat.regression.SimpleRegression;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class SalesPredictor {
    private ProductDAO productDAO;
    private SaleDAO saleDAO;
    private User currentUser;
    
    public SalesPredictor(User currentUser) {
        this.productDAO = new ProductDAO();
        this.saleDAO = new SaleDAO();
        this.currentUser = currentUser;
    }
    
    /**
     * Predicts sales for the next 30 days based on historical data
     */
    public Map<Integer, Double> predictSales() {
        Map<Integer, Double> predictions = new HashMap<>();
        List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
        
        for (Product product : products) {
            double prediction = predictProductSales(product.getProductId(), currentUser.getUserId());
            predictions.put(product.getProductId(), prediction);
        }
        
        return predictions;
    }
    
    /**
     * Predicts sales for a specific product using linear regression
     */
    private double predictProductSales(int productId, int userId) {
        List<Sale> sales = saleDAO.getSalesByProduct(productId, userId);
        
        if (sales.size() < 2) {
            return 0.0; // Not enough data for prediction
        }
        
        // Prepare data for regression
        SimpleRegression regression = new SimpleRegression();
        LocalDateTime baseDate = sales.get(0).getSaleDate();
        
        // Group sales by day and sum quantities
        Map<Long, Integer> dailySales = sales.stream()
            .collect(Collectors.groupingBy(
                sale -> ChronoUnit.DAYS.between(baseDate, sale.getSaleDate()),
                Collectors.summingInt(Sale::getQuantitySold)
            ));
        
        // Add data points to regression
        for (Map.Entry<Long, Integer> entry : dailySales.entrySet()) {
            regression.addData(entry.getKey().doubleValue(), entry.getValue().doubleValue());
        }
        
        // Predict for next 30 days
        long daysSinceBase = ChronoUnit.DAYS.between(baseDate, LocalDateTime.now());
        double prediction = regression.predict(daysSinceBase + 30);
        
        return Math.max(0, prediction); // Ensure non-negative prediction
    }
    
    /**
     * Calculates trending score for products based on recent sales velocity
     */
    public void calculateTrendingScores() {
        List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        
        for (Product product : products) {
            List<Sale> recentSales = saleDAO.getSalesByProductAndDateRange(
                product.getProductId(), currentUser.getUserId(), thirtyDaysAgo, LocalDateTime.now());
            
            List<Sale> lastWeekSales = saleDAO.getSalesByProductAndDateRange(
                product.getProductId(), currentUser.getUserId(), sevenDaysAgo, LocalDateTime.now());
            
            double trendingScore = calculateTrendingScore(recentSales, lastWeekSales);
            product.setTrendingScore(trendingScore);
            productDAO.updateTrendingScore(product.getProductId(), currentUser.getUserId(), trendingScore);
        }
    }
    
    /**
     * Calculates trending score based on sales velocity and recency
     */
    private double calculateTrendingScore(List<Sale> recentSales, List<Sale> lastWeekSales) {
        if (recentSales.isEmpty()) return 0.0;
        
        // Calculate total sales in last 30 days
        int totalRecentSales = recentSales.stream()
            .mapToInt(Sale::getQuantitySold)
            .sum();
        
        // Calculate total sales in last 7 days
        int totalLastWeekSales = lastWeekSales.stream()
            .mapToInt(Sale::getQuantitySold)
            .sum();
        
        // Calculate velocity (sales per day)
        double recentVelocity = totalRecentSales / 30.0;
        double lastWeekVelocity = totalLastWeekSales / 7.0;
        
        // Trending score considers both overall sales and recent acceleration
        double baseScore = recentVelocity * 10; // Base score from overall velocity
        double accelerationBonus = Math.max(0, (lastWeekVelocity - recentVelocity) * 20);
        
        return baseScore + accelerationBonus;
    }
    
    /**
     * Gets top trending products
     */
    public List<Product> getTrendingProducts(int limit) {
        calculateTrendingScores();
        
        return productDAO.getAllProducts(currentUser.getUserId()).stream()
            .sorted((p1, p2) -> Double.compare(p2.getTrendingScore(), p1.getTrendingScore()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    /**
     * Generates sales insights and recommendations
     */
    public Map<String, Object> generateInsights() {
        Map<String, Object> insights = new HashMap<>();
        
        // Get trending products
        List<Product> trendingProducts = getTrendingProducts(5);
        insights.put("trendingProducts", trendingProducts);
        
        // Get sales predictions
        Map<Integer, Double> predictions = predictSales();
        insights.put("salesPredictions", predictions);
        
        // Calculate total predicted revenue
        double totalPredictedRevenue = 0.0;
        for (Product product : productDAO.getAllProducts(currentUser.getUserId())) {
            Double prediction = predictions.get(product.getProductId());
            if (prediction != null) {
                totalPredictedRevenue += prediction * product.getRetailPrice().doubleValue();
            }
        }
        insights.put("predictedRevenue", totalPredictedRevenue);
        
        // Get low stock alerts for trending products
        List<Product> lowStockTrending = trendingProducts.stream()
            .filter(p -> p.getQuantity() < 10)
            .collect(Collectors.toList());
        insights.put("lowStockTrending", lowStockTrending);
        
        return insights;
    }
}