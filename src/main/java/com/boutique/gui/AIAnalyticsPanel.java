package com.boutique.gui;

import com.boutique.ai.SalesPredictor;
import com.boutique.model.Product;
import com.boutique.model.User;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

public class AIAnalyticsPanel extends JPanel {
    private SalesPredictor salesPredictor;
    private User currentUser;
    private JTable trendingTable;
    private DefaultTableModel trendingTableModel;
    private JLabel predictedRevenueLabel;
    private JTextArea insightsArea;
    
    public AIAnalyticsPanel(User currentUser) {
        this.currentUser = currentUser;
        salesPredictor = new SalesPredictor(currentUser);
        initializeComponents();
        loadAnalytics();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.PRIMARY_BLUE);
        JLabel titleLabel = new JLabel("AI Analytics & Predictions");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top panel with metrics
        JPanel metricsPanel = createMetricsPanel();
        
        // Center panel with trending products
        JPanel trendingPanel = createTrendingPanel();
        
        // Bottom panel with insights
        JPanel insightsPanel = createInsightsPanel();
        
        mainPanel.add(metricsPanel, BorderLayout.NORTH);
        mainPanel.add(trendingPanel, BorderLayout.CENTER);
        mainPanel.add(insightsPanel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);
        
        // Predicted Revenue Card
        JPanel revenueCard = new JPanel(new BorderLayout());
        revenueCard.setBackground(ModernTheme.SUCCESS_GREEN);
        revenueCard.setBorder(BorderFactory.createRaisedBevelBorder());
        
        JLabel revenueTitle = new JLabel("Predicted Revenue (30 days)", SwingConstants.CENTER);
        revenueTitle.setForeground(Color.WHITE);
        revenueTitle.setFont(new Font("Arial", Font.BOLD, 14));
        
        predictedRevenueLabel = new JLabel("₹0.00", SwingConstants.CENTER);
        predictedRevenueLabel.setForeground(Color.WHITE);
        predictedRevenueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        
        revenueCard.add(revenueTitle, BorderLayout.NORTH);
        revenueCard.add(predictedRevenueLabel, BorderLayout.CENTER);
        
        // Refresh Button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("Refresh Analytics");
        refreshButton.setBackground(Color.BLACK);
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.addActionListener(new RefreshAnalyticsActionListener());
        
        // Add hover effect
        refreshButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(40, 40, 40));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(Color.BLACK);
            }
        });
        
        buttonPanel.add(refreshButton);
        
        panel.add(revenueCard);
        panel.add(new JPanel()); // Spacer
        panel.add(buttonPanel);
        
        return panel;
    }
    
    private JPanel createTrendingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Trending Products"));
        panel.setBackground(Color.WHITE);
        
        String[] columnNames = {"Rank", "Product Name", "Category", "Trending Score", "Total Sold", "Current Stock"};
        trendingTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        trendingTable = new JTable(trendingTableModel);
        trendingTable.setRowHeight(25);
        trendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Color code rows based on trending score
        trendingTable.setDefaultRenderer(Object.class, new TrendingTableCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(trendingTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInsightsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("AI Insights & Recommendations"));
        panel.setBackground(Color.WHITE);
        
        insightsArea = new JTextArea(6, 50);
        insightsArea.setEditable(false);
        insightsArea.setBackground(new Color(248, 249, 250));
        insightsArea.setFont(new Font("Arial", Font.PLAIN, 12));
        insightsArea.setLineWrap(true);
        insightsArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(insightsArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void loadAnalytics() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Get AI insights
                Map<String, Object> insights = salesPredictor.generateInsights();
                
                // Update predicted revenue
                Double predictedRevenue = (Double) insights.get("predictedRevenue");
                predictedRevenueLabel.setText(String.format("₹%.2f", predictedRevenue != null ? predictedRevenue : 0.0));
                
                // Update trending products table
                @SuppressWarnings("unchecked")
                List<Product> trendingProducts = (List<Product>) insights.get("trendingProducts");
                updateTrendingTable(trendingProducts);
                
                // Update insights text
                updateInsightsText(insights);
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error loading analytics: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    private void updateTrendingTable(List<Product> trendingProducts) {
        trendingTableModel.setRowCount(0);
        
        for (int i = 0; i < trendingProducts.size(); i++) {
            Product product = trendingProducts.get(i);
            Object[] row = {
                i + 1, // Rank
                product.getProductName(),
                product.getCategoryName(),
                String.format("%.2f", product.getTrendingScore()),
                product.getTotalSold(),
                product.getQuantity()
            };
            trendingTableModel.addRow(row);
        }
    }
    
    private void updateInsightsText(Map<String, Object> insights) {
        StringBuilder sb = new StringBuilder();
        
        @SuppressWarnings("unchecked")
        List<Product> trendingProducts = (List<Product>) insights.get("trendingProducts");
        @SuppressWarnings("unchecked")
        List<Product> lowStockTrending = (List<Product>) insights.get("lowStockTrending");
        
        sb.append("📈 TRENDING ANALYSIS:\n");
        if (!trendingProducts.isEmpty()) {
            sb.append("• Top trending product: ").append(trendingProducts.get(0).getProductName())
              .append(" (Score: ").append(String.format("%.2f", trendingProducts.get(0).getTrendingScore())).append(")\n");
        }
        
        sb.append("\n🚨 STOCK ALERTS:\n");
        if (!lowStockTrending.isEmpty()) {
            sb.append("• ").append(lowStockTrending.size()).append(" trending products are running low on stock!\n");
            for (Product product : lowStockTrending) {
                sb.append("  - ").append(product.getProductName()).append(" (").append(product.getQuantity()).append(" left)\n");
            }
        } else {
            sb.append("• All trending products have adequate stock levels.\n");
        }
        
        sb.append("\n💡 RECOMMENDATIONS:\n");
        sb.append("• Focus marketing efforts on top trending products\n");
        sb.append("• Restock low-inventory trending items immediately\n");
        sb.append("• Consider expanding inventory for high-performing categories\n");
        sb.append("• Monitor seasonal trends for better forecasting\n");
        
        insightsArea.setText(sb.toString());
    }
    
    private class RefreshAnalyticsActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Show loading message
            insightsArea.setText("Refreshing analytics data...");
            predictedRevenueLabel.setText("Calculating...");
            
            // Refresh in background thread
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    // Simulate some processing time
                    Thread.sleep(1000);
                    return null;
                }
                
                @Override
                protected void done() {
                    loadAnalytics();
                }
            };
            worker.execute();
        }
    }
    
    // Custom cell renderer for trending table
    private class TrendingTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected) {
                // Color code based on rank
                if (row == 0) {
                    c.setBackground(new Color(255, 215, 0, 50)); // Gold for #1
                } else if (row == 1) {
                    c.setBackground(new Color(192, 192, 192, 50)); // Silver for #2
                } else if (row == 2) {
                    c.setBackground(new Color(205, 127, 50, 50)); // Bronze for #3
                } else {
                    c.setBackground(Color.WHITE);
                }
            }
            
            return c;
        }
    }
}