package com.boutique.gui;

import com.boutique.dao.ProductDAO;
import com.boutique.dao.CategoryDAO;
import com.boutique.model.Product;
import com.boutique.model.Category;
import com.boutique.model.User;
import com.boutique.util.ResponsiveUtils;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.util.List;

public class DashboardPanel extends JPanel {
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private User currentUser;
    private JTable recentProductsTable;
    private DefaultTableModel recentProductsModel;
    private JLabel totalOrdersLabel;
    private JLabel pendingOrdersLabel;
    private JLabel deliveredOrdersLabel;
    private JLabel returnOrdersLabel;
    private JLabel totalProductsValueLabel;
    private JLabel lowStockValueLabel;
    private JLabel inStockValueLabel;
    private JLabel outOfStockValueLabel;
    private JPanel inventoryBarsPanel;
    
    public DashboardPanel(User currentUser) {
        this.currentUser = currentUser;
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        initializeComponents();
        refreshDashboard();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Header with greeting and date
        JPanel headerPanel = createHeaderPanel();
        
        // Main content with grid layout
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        
        // Top section with stats and recent activity
        JPanel topSection = new JPanel(new BorderLayout(20, 0));
        topSection.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Stats cards
        JPanel statsPanel = createStatsPanel();
        
        topSection.add(statsPanel, BorderLayout.CENTER);
        
        // Bottom section with charts and tables
        JPanel bottomSection = new JPanel(new GridLayout(1, 2, 20, 0));
        bottomSection.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Recently added products
        JPanel recentProductsPanel = createRecentProductsPanel();
        
        // Inventory levels (placeholder for now)
        JPanel inventoryPanel = createInventoryPanel();
        
        bottomSection.add(recentProductsPanel);
        bottomSection.add(inventoryPanel);
        
        mainPanel.add(topSection, BorderLayout.NORTH);
        mainPanel.add(bottomSection, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 20, 30));
        
        // Left side - greeting
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 36));
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        
        JLabel greetingLabel = new JLabel(getTimeBasedGreeting() + ", " + currentUser.getUsername());
        greetingLabel.setFont(new Font("Inter", Font.PLAIN, 16));
        greetingLabel.setForeground(ModernTheme.TEXT_SECONDARY);
        
        leftPanel.add(titleLabel, BorderLayout.NORTH);
        leftPanel.add(greetingLabel, BorderLayout.CENTER);
        
        // Right side - date and actions
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        JLabel dateLabel = new JLabel(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        dateLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        dateLabel.setForeground(ModernTheme.TEXT_SECONDARY);
        dateLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        dateLabel.setOpaque(true);
        dateLabel.setBackground(Color.WHITE);
        
        rightPanel.add(dateLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Get time-based greeting
     */
    private String getTimeBasedGreeting() {
        LocalTime now = LocalTime.now();
        if (now.isBefore(LocalTime.of(12, 0))) {
            return "Good Morning";
        } else if (now.isBefore(LocalTime.of(17, 0))) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        panel.setPreferredSize(new Dimension(480, 300));
        
        // Create stat cards with beautified text instead of icons
        JPanel totalCard = createStatCard("TOTAL", "0", "PRODUCTS", ModernTheme.ACCENT_INDIGO);
        totalProductsValueLabel = getValueLabelFromCard(totalCard);

        JPanel lowStockCard = createStatCard("LOW IN STOCK", "0", "ITEMS", ModernTheme.WARNING_ORANGE);
        lowStockValueLabel = getValueLabelFromCard(lowStockCard);

        JPanel inStockCard = createStatCard("IN STOCK", "0", "ITEMS", ModernTheme.SUCCESS_GREEN);
        inStockValueLabel = getValueLabelFromCard(inStockCard);

        JPanel outOfStockCard = createStatCard("OUT OF STOCK", "0", "ITEMS", ModernTheme.ERROR_RED);
        outOfStockValueLabel = getValueLabelFromCard(outOfStockCard);
        
        panel.add(totalCard);
        panel.add(lowStockCard);
        panel.add(inStockCard);
        panel.add(outOfStockCard);
        
        return panel;
    }
    
    /**
     * Helper method to extract the value label from a stat card
     */
    private JLabel getValueLabelFromCard(JPanel card) {
        // Navigate through the card structure to find the value label
        Component textPanel = card.getComponent(1); // Get the text panel
        if (textPanel instanceof JPanel) {
            Component valueLabel = ((JPanel) textPanel).getComponent(0); // Get the value label
            if (valueLabel instanceof JLabel) {
                return (JLabel) valueLabel;
            }
        }
        return null;
    }
    
    private JPanel createStatCard(String headerText, String value, String label, Color accentColor) {
        JPanel card = ModernTheme.createModernCard();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(220, 160)); // Increased height to prevent text cutoff
        
        // Header text with colored background
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        JLabel headerLabel = new JLabel(headerText);
        headerLabel.setFont(new Font("Inter", Font.BOLD, 14));
        headerLabel.setForeground(accentColor);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15)); // Increased padding
        
        headerPanel.add(headerLabel);
        
        // Value and label
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        textPanel.setBorder(BorderFactory.createEmptyBorder(8, 15, 18, 15)); // Increased bottom padding
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Inter", Font.BOLD, 28));
        valueLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
        valueLabel.setVerticalAlignment(SwingConstants.CENTER);
        valueLabel.setPreferredSize(new Dimension(180, 45)); // Increased height
        
        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Inter", Font.PLAIN, 12));
        labelText.setForeground(ModernTheme.TEXT_SECONDARY);
        labelText.setHorizontalAlignment(SwingConstants.LEFT);
        labelText.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); // Increased top padding
        labelText.setPreferredSize(new Dimension(180, 30)); // Increased height for better text display
        
        textPanel.add(valueLabel, BorderLayout.NORTH);
        textPanel.add(labelText, BorderLayout.CENTER);
        
        card.add(headerPanel, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        
        // Add subtle hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(248, 250, 252));
                card.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(ModernTheme.CARD_BACKGROUND);
                card.repaint();
            }
        });
        
        return card;
    }
    
    private JPanel createRecentProductsPanel() {
        JPanel panel = ModernTheme.createModernCard();
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Recent Products");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        String[] columnNames = {"ITEM NAME", "CATEGORY", "QUANTITY", "PRICE", "DATE ADDED"};
        recentProductsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        recentProductsTable = new JTable(recentProductsModel);
        recentProductsTable.setRowHeight(45);
        recentProductsTable.setBackground(ModernTheme.CARD_BACKGROUND);
        recentProductsTable.setForeground(ModernTheme.TEXT_PRIMARY);
        recentProductsTable.setFont(new Font("Inter", Font.PLAIN, 13));
        recentProductsTable.getTableHeader().setFont(new Font("Inter", Font.BOLD, 12));
        recentProductsTable.getTableHeader().setBackground(ModernTheme.CARD_BACKGROUND);
        recentProductsTable.getTableHeader().setForeground(ModernTheme.TEXT_SECONDARY);
        recentProductsTable.setGridColor(new Color(243, 244, 246));
        recentProductsTable.setShowGrid(false);
        recentProductsTable.setIntercellSpacing(new Dimension(0, 1));
        
        JScrollPane scrollPane = new JScrollPane(recentProductsTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(ModernTheme.CARD_BACKGROUND);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInventoryPanel() {
        JPanel panel = ModernTheme.createModernCard();
        panel.setLayout(new BorderLayout());
        
        JLabel titleLabel = new JLabel("Stock Overview");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 20));
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Create inventory level bars
        inventoryBarsPanel = new JPanel();
        inventoryBarsPanel.setLayout(new BoxLayout(inventoryBarsPanel, BoxLayout.Y_AXIS));
        inventoryBarsPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        // Add some initial content
        JLabel loadingLabel = new JLabel("📊 Loading stock data...");
        loadingLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        loadingLabel.setForeground(ModernTheme.TEXT_SECONDARY);
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        inventoryBarsPanel.add(loadingLabel);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(inventoryBarsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInventoryBar(String count, String label, int percentage, Color color) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(ModernTheme.CARD_BACKGROUND);
        
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        JLabel countLabel = new JLabel(count);
        countLabel.setFont(new Font("Inter", Font.BOLD, 18));
        countLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        
        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Inter", Font.PLAIN, 13));
        labelText.setForeground(ModernTheme.TEXT_SECONDARY);
        
        textPanel.add(countLabel, BorderLayout.NORTH);
        textPanel.add(labelText, BorderLayout.CENTER);
        
        // Progress bar
        JPanel barContainer = new JPanel(new BorderLayout());
        barContainer.setBackground(ModernTheme.CARD_BACKGROUND);
        barContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JPanel barBackground = new JPanel();
        barBackground.setBackground(new Color(243, 244, 246));
        barBackground.setPreferredSize(new Dimension(0, 8));
        barBackground.setLayout(new BorderLayout());
        
        JPanel barFill = new JPanel();
        barFill.setBackground(color);
        barFill.setPreferredSize(new Dimension((int)(200 * percentage / 100.0), 8));
        
        barBackground.add(barFill, BorderLayout.WEST);
        barContainer.add(barBackground, BorderLayout.CENTER);
        
        container.add(textPanel, BorderLayout.CENTER);
        container.add(barContainer, BorderLayout.SOUTH);
        
        return container;
    }
    
    public void refreshDashboard() {
        SwingUtilities.invokeLater(() -> {
            System.out.println("=== Dashboard Refresh Started ===");
            List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
            List<Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
            
            System.out.println("Loaded " + products.size() + " products from database");
            
            int totalProducts = products.size();
            int lowStockCount = (int) products.stream().filter(p -> "low-stock".equals(p.getStatus())).count();
            int outOfStockCount = (int) products.stream().filter(p -> "out-of-stock".equals(p.getStatus())).count();
            int inStockCount = totalProducts - lowStockCount - outOfStockCount;
            
            System.out.println("Dashboard stats updated:");
            System.out.println("- Total Products: " + totalProducts);
            System.out.println("- Low Stock: " + lowStockCount);
            System.out.println("- In Stock: " + inStockCount);
            System.out.println("- Out of Stock: " + outOfStockCount);
            
            // Update stat cards with real data - using the new label references
            if (totalProductsValueLabel != null) {
                totalProductsValueLabel.setText(String.valueOf(totalProducts));
                System.out.println("Updated total products label: " + totalProducts);
            } else {
                System.out.println("ERROR: totalProductsValueLabel is null!");
            }
            
            if (lowStockValueLabel != null) {
                lowStockValueLabel.setText(String.valueOf(lowStockCount));
                System.out.println("Updated low stock label: " + lowStockCount);
            } else {
                System.out.println("ERROR: lowStockValueLabel is null!");
            }
            
            if (inStockValueLabel != null) {
                inStockValueLabel.setText(String.valueOf(inStockCount));
                System.out.println("Updated in stock label: " + inStockCount);
            } else {
                System.out.println("ERROR: inStockValueLabel is null!");
            }
            
            if (outOfStockValueLabel != null) {
                outOfStockValueLabel.setText(String.valueOf(outOfStockCount));
                System.out.println("Updated out of stock label: " + outOfStockCount);
            } else {
                System.out.println("ERROR: outOfStockValueLabel is null!");
            }
            
            // Force UI refresh
            repaint();
            revalidate();
            
            // Update recent products table
            recentProductsModel.setRowCount(0);
            
            // Sort products by date added (most recent first)
            products.sort((p1, p2) -> p2.getDateAdded().compareTo(p1.getDateAdded()));
            
            for (int i = 0; i < Math.min(products.size(), 5); i++) {
                Product product = products.get(i);
                
                Object[] row = {
                    product.getProductName(),
                    product.getCategoryName() != null ? product.getCategoryName() : "No Category",
                    product.getQuantity(),
                    "₹" + product.getRetailPrice(),
                    product.getDateAdded().toLocalDate().toString()
                };
                recentProductsModel.addRow(row);
            }
            
            // If no products exist, show a helpful message
            if (products.isEmpty()) {
                Object[] emptyRow = {
                    "No products yet",
                    "Start by adding products",
                    "-",
                    "-",
                    "Click 'Add New Product' to begin"
                };
                recentProductsModel.addRow(emptyRow);
            }
            
            // Update inventory levels with real data
            updateInventoryLevels(products);
            
            System.out.println("=== Dashboard Refresh Completed ===");
        });
    }
    
    /**
     * Update inventory levels with real product data
     */
    private void updateInventoryLevels(List<Product> products) {
        // Clear existing inventory bars
        inventoryBarsPanel.removeAll();
        
        if (products.isEmpty()) {
            // Show empty state
            JLabel emptyLabel = new JLabel("📦 No inventory data yet");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setForeground(ModernTheme.TEXT_SECONDARY);
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            inventoryBarsPanel.add(emptyLabel);
            
            JLabel helpLabel = new JLabel("Add products to see stock overview");
            helpLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            helpLabel.setForeground(ModernTheme.TEXT_MUTED);
            helpLabel.setHorizontalAlignment(SwingConstants.CENTER);
            inventoryBarsPanel.add(Box.createVerticalStrut(10));
            inventoryBarsPanel.add(helpLabel);
        } else {
            // Calculate real inventory statistics
            int totalItems = products.stream().mapToInt(Product::getQuantity).sum();
            int inStockItems = products.stream()
                .filter(p -> "in-stock".equals(p.getStatus()))
                .mapToInt(Product::getQuantity).sum();
            int lowStockItems = products.stream()
                .filter(p -> "low-stock".equals(p.getStatus()))
                .mapToInt(Product::getQuantity).sum();
            int outOfStockItems = products.stream()
                .filter(p -> "out-of-stock".equals(p.getStatus()))
                .mapToInt(Product::getQuantity).sum();
            
            // Calculate total inventory value
            BigDecimal totalValue = products.stream()
                .map(p -> p.getRetailPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // Calculate percentages for progress bars
            int totalItemsForPercentage = Math.max(totalItems, 1); // Avoid division by zero
            int inStockPercentage = (int) ((double) inStockItems / totalItemsForPercentage * 100);
            int lowStockPercentage = (int) ((double) lowStockItems / totalItemsForPercentage * 100);
            int outOfStockPercentage = (int) ((double) outOfStockItems / totalItemsForPercentage * 100);
            
            // Create inventory bars with real data
            inventoryBarsPanel.add(createInventoryBar(
                totalItems + " Units", 
                "Total Inventory", 
                100, 
                ModernTheme.ACCENT_INDIGO
            ));
            inventoryBarsPanel.add(Box.createVerticalStrut(15));
            
            inventoryBarsPanel.add(createInventoryBar(
                "₹" + String.format("%.0f", totalValue.doubleValue()), 
                "Inventory Value", 
                Math.min(100, Math.max(10, 85)), 
                ModernTheme.SUCCESS_GREEN
            ));
            inventoryBarsPanel.add(Box.createVerticalStrut(15));
            
            if (lowStockItems > 0) {
                inventoryBarsPanel.add(createInventoryBar(
                    lowStockItems + " Units", 
                    "Low Stock Alert", 
                    Math.min(100, Math.max(5, lowStockPercentage * 2)), 
                    ModernTheme.WARNING_ORANGE
                ));
                inventoryBarsPanel.add(Box.createVerticalStrut(15));
            }
            
            if (outOfStockItems > 0 || products.stream().anyMatch(p -> "out-of-stock".equals(p.getStatus()))) {
                long outOfStockProducts = products.stream().filter(p -> "out-of-stock".equals(p.getStatus())).count();
                inventoryBarsPanel.add(createInventoryBar(
                    (int)outOfStockProducts + " Products", 
                    "Need Restocking", 
                    Math.min(100, Math.max(5, (int)(outOfStockProducts * 20))), 
                    ModernTheme.ERROR_RED
                ));
            }
        }
        
        // Refresh the panel
        inventoryBarsPanel.revalidate();
        inventoryBarsPanel.repaint();
    }
}