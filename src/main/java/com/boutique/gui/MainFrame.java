package com.boutique.gui;

import com.boutique.model.User;
import com.boutique.util.ResponsiveUtils;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JPanel sidebarPanel;
    private JButton selectedButton;
    
    public MainFrame(User user) {
        this.currentUser = user;
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("Boutique Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1200, 800));
        
        // Set background
        getContentPane().setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Create main layout
        setLayout(new BorderLayout());
        
        // Create sidebar
        createSidebar();
        
        // Create main content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Add different panels
        contentPanel.add(new DashboardPanel(currentUser), "Dashboard");
        contentPanel.add(new CategoryPanel(currentUser), "Categories");
        contentPanel.add(new ProductPanel(currentUser), "Products");
        contentPanel.add(new AddProductPanel(currentUser), "AddProduct");
        contentPanel.add(new UpdateProductPanel(currentUser), "UpdateProduct");
        
        add(sidebarPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        
        // Show dashboard by default
        cardLayout.show(contentPanel, "Dashboard");
        
        // Load dashboard data immediately
        SwingUtilities.invokeLater(() -> {
            refreshDashboard();
        });
    }
    
    /**
     * Get a specific panel by name
     */
    public JPanel getPanel(String panelName) {
        Component[] components = contentPanel.getComponents();
        for (Component comp : components) {
            if (comp.getName() != null && comp.getName().equals(panelName)) {
                return (JPanel) comp;
            }
        }
        return null;
    }
    
    private void createSidebar() {
        sidebarPanel = ModernTheme.createSidebarPanel();
        sidebarPanel.setLayout(new BorderLayout());
        sidebarPanel.setPreferredSize(new Dimension(280, getHeight()));
        
        // Logo/Brand section
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(30, 25, 30, 25));
        
        JLabel logoLabel = new JLabel("Boutique");
        logoLabel.setFont(new Font("Inter", Font.BOLD, 26));
        logoLabel.setForeground(ModernTheme.TEXT_WHITE);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        logoPanel.add(logoLabel);
        
        // Menu items panel
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Create menu items
        JButton dashboardBtn = createSidebarButton("■", "Dashboard", "Dashboard");
        JButton productsBtn = createSidebarButton("▢", "View Products", "Products");
        JButton categoriesBtn = createSidebarButton("◈", "Manage Categories", "Categories");
        JButton addProductBtn = createSidebarButton("+", "Add New Product", "AddProduct");
        JButton updateProductBtn = createSidebarButton("◯", "Update Products", "UpdateProduct");
        
        // Set dashboard as selected by default
        selectedButton = dashboardBtn;
        setButtonSelected(dashboardBtn, true);
        
        menuPanel.add(dashboardBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(productsBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(categoriesBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(addProductBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(updateProductBtn);
        
        // Export section
        JLabel exportLabel = new JLabel("EXPORT DATA");
        exportLabel.setFont(new Font("Inter", Font.BOLD, 12));
        exportLabel.setForeground(new Color(156, 163, 175));
        exportLabel.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        menuPanel.add(exportLabel);
        
        JButton exportProductsBtn = createSidebarButton("↓", "Export Products", "ExportProducts");
        JButton exportCategoriesBtn = createSidebarButton("↓", "Export Categories", "ExportCategories");
        
        menuPanel.add(exportProductsBtn);
        menuPanel.add(Box.createVerticalStrut(5));
        menuPanel.add(exportCategoriesBtn);
        
        // User section at bottom
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
        userPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 30, 25));
        
        JButton logoutBtn = new JButton("← Logout");
        logoutBtn.setFont(new Font("Inter", Font.PLAIN, 14));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(220, 38, 38));
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 38, 38), 1),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirmResult = JOptionPane.showConfirmDialog(MainFrame.this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirmResult == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        
        // Add hover effect to logout button
        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(185, 28, 28));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(220, 38, 38));
            }
        });
        
        userPanel.add(logoutBtn, BorderLayout.CENTER);
        
        sidebarPanel.add(logoPanel, BorderLayout.NORTH);
        sidebarPanel.add(menuPanel, BorderLayout.CENTER);
        sidebarPanel.add(userPanel, BorderLayout.SOUTH);
    }
    
    private JButton createSidebarButton(String icon, String text, String panelName) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
        button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Icon label
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Inter", Font.PLAIN, 16));
        iconLabel.setForeground(Color.WHITE);
        iconLabel.setPreferredSize(new Dimension(30, 20));
        
        // Text label
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        textLabel.setForeground(Color.WHITE);
        textLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        button.add(iconLabel, BorderLayout.WEST);
        button.add(textLabel, BorderLayout.CENTER);
        
        // Add click action
        button.addActionListener(e -> {
            // Handle export actions differently
            if (panelName.equals("ExportProducts")) {
                handleExportProducts();
            } else if (panelName.equals("ExportCategories")) {
                handleExportCategories();
            } else {
                // Update selected button
                if (selectedButton != null) {
                    setButtonSelected(selectedButton, false);
                }
                selectedButton = button;
                setButtonSelected(button, true);
                
                // Switch panel
                cardLayout.show(contentPanel, panelName);
            }
        });
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button != selectedButton) {
                    button.setBackground(ModernTheme.SECONDARY_BLUE);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button != selectedButton) {
                    button.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
                }
            }
        });
        
        return button;
    }
    
    private void setButtonSelected(JButton button, boolean selected) {
        if (selected) {
            button.setBackground(ModernTheme.SECONDARY_BLUE);
            // Add left border indicator
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, Color.WHITE),
                BorderFactory.createEmptyBorder(15, 21, 15, 25)
            ));
        } else {
            button.setBackground(ModernTheme.SIDEBAR_BACKGROUND);
            button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        }
    }
    
    private void handleExportProducts() {
        try {
            com.boutique.dao.ProductDAO productDAO = new com.boutique.dao.ProductDAO();
            java.util.List<com.boutique.model.Product> products = productDAO.getAllProducts(currentUser.getUserId());
            
            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(MainFrame.this, 
                    "No products found to export.", 
                    "Export Info", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            com.boutique.util.CSVExporter.exportProducts(products, contentPanel);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(MainFrame.this, 
                "Error exporting products: " + e.getMessage(), 
                "Export Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleExportCategories() {
        try {
            com.boutique.dao.CategoryDAO categoryDAO = new com.boutique.dao.CategoryDAO();
            java.util.List<com.boutique.model.Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
            
            if (categories.isEmpty()) {
                JOptionPane.showMessageDialog(MainFrame.this, 
                    "No categories found to export.", 
                    "Export Info", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            com.boutique.util.CSVExporter.exportCategories(categories, contentPanel);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(MainFrame.this, 
                "Error exporting categories: " + e.getMessage(), 
                "Export Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void refreshDashboard() {
        Component[] components = contentPanel.getComponents();
        for (Component component : components) {
            if (component instanceof DashboardPanel) {
                ((DashboardPanel) component).refreshDashboard();
                break;
            }
        }
    }
}