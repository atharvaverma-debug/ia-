package com.boutique.gui;

import com.boutique.dao.ProductDAO;
import com.boutique.model.Product;
import com.boutique.model.User;
import com.boutique.util.ResponsiveUtils;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class ProductPanel extends JPanel {
    private ProductDAO productDAO;
    private User currentUser;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public ProductPanel(User currentUser) {
        this.currentUser = currentUser;
        productDAO = new ProductDAO();
        initializeComponents();
        loadProducts();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.PRIMARY_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        JLabel titleLabel = new JLabel("Product Management");
        titleLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Search panel
        JPanel searchPanel = createSearchPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        
        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.add(searchPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedSoftBevelBorder(),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        
        JLabel searchLabel = new JLabel("Search Products:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(17, 24, 39));
        
        searchField = new JTextField(25);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        searchField.setBackground(Color.WHITE);
        
        JButton searchButton = createModernButton("Search", new Color(220, 38, 127)); // Magenta
        searchButton.addActionListener(new SearchActionListener());
        
        JButton refreshButton = createModernButton("Refresh", Color.BLACK);
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadProducts();
        });
        
        panel.add(searchLabel);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(searchField);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(searchButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(refreshButton);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedSoftBevelBorder(),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        JLabel titleLabel = new JLabel("Products List");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(17, 24, 39));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        String[] columnNames = {"Image", "ID", "Product Name", "Category", "Cost Price", "Retail Price", "Quantity", "Status", "Trending Score"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return ImageIcon.class;
                return String.class;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setRowHeight(60);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        productTable.getTableHeader().setBackground(new Color(249, 250, 251));
        productTable.getTableHeader().setForeground(new Color(107, 114, 128));
        productTable.setGridColor(new Color(229, 231, 235));
        productTable.setSelectionBackground(new Color(239, 246, 255));
        productTable.setSelectionForeground(new Color(17, 24, 39));
        
        // Disable editing by setting cursor to default
        productTable.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        
        // Set custom renderer for image column
        productTable.getColumnModel().getColumn(0).setCellRenderer(new ImageTableCellRenderer());
        productTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        
        // Set custom renderer for status column
        productTable.getColumnModel().getColumn(7).setCellRenderer(new StatusTableCellRenderer());
        
        // Make table responsive
        ResponsiveUtils.ScreenSize screenSize = ResponsiveUtils.getCurrentScreenSize();
        if (screenSize == ResponsiveUtils.ScreenSize.SMALL) {
            productTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            productTable.getColumnModel().getColumn(0).setPreferredWidth(60);
            productTable.getColumnModel().getColumn(1).setPreferredWidth(50);
            productTable.getColumnModel().getColumn(2).setPreferredWidth(120);
            productTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        }
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(new Color(248, 249, 250));
        
        JButton editButton = createModernButton("Edit Selected", ModernTheme.PRIMARY_BLUE);
        editButton.addActionListener(new EditProductActionListener());
        
        JButton deleteButton = createModernButton("Delete Selected", Color.BLACK);
        deleteButton.addActionListener(new DeleteProductActionListener());
        
        JButton exportButton = createModernButton("Export to CSV", Color.BLACK);
        exportButton.addActionListener(e -> {
            try {
                com.boutique.dao.ProductDAO productDAO = new com.boutique.dao.ProductDAO();
                java.util.List<com.boutique.model.Product> products = productDAO.getAllProducts(currentUser.getUserId());
                
                if (products.isEmpty()) {
                    JOptionPane.showMessageDialog(ProductPanel.this, 
                        "No products found to export.", 
                        "Export Info", 
                        JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                
                com.boutique.util.CSVExporter.exportProducts(products, ProductPanel.this);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ProductPanel.this, 
                    "Error exporting products: " + ex.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(exportButton);
        
        return panel;
    }
    
    private JButton createModernButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.BLACK);
        button.setBackground(Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(40, 40, 40));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.BLACK);
            }
        });
        
        return button;
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
        
        for (Product product : products) {
            ImageIcon imageIcon = loadProductImage(product.getImagePath());
            
            Object[] row = {
                imageIcon,
                product.getProductId(),
                product.getProductName(),
                product.getCategoryName() != null ? product.getCategoryName() : "No Category",
                "₹" + product.getCostPrice(),
                "₹" + product.getRetailPrice(),
                product.getQuantity(),
                product.getStatus(),
                String.format("%.2f", product.getTrendingScore())
            };
            tableModel.addRow(row);
        }
    }
    
    private ImageIcon loadProductImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return createPlaceholderImage();
        }
        
        try {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                BufferedImage image = ImageIO.read(imageFile);
                if (image != null) {
                    Image scaledImage = image.getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    return new ImageIcon(scaledImage);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return createPlaceholderImage();
    }
    
    private ImageIcon createPlaceholderImage() {
        BufferedImage placeholder = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = placeholder.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(229, 231, 235));
        g2d.fillRect(0, 0, 50, 50);
        g2d.setColor(new Color(107, 114, 128));
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 8));
        g2d.drawString("No", 18, 25);
        g2d.drawString("Image", 12, 35);
        g2d.dispose();
        return new ImageIcon(placeholder);
    }
    
    private class SearchActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String searchTerm = searchField.getText().trim();
            
            if (searchTerm.isEmpty()) {
                loadProducts();
                return;
            }
            
            tableModel.setRowCount(0);
           List<Product> products = productDAO.searchProducts(searchTerm, currentUser.getUserId());
            
            for (Product product : products) {
                ImageIcon imageIcon = loadProductImage(product.getImagePath());
                
                Object[] row = {
                    imageIcon,
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategoryName() != null ? product.getCategoryName() : "No Category",
                    "₹" + product.getCostPrice(),
                    "₹" + product.getRetailPrice(),
                    product.getQuantity(),
                    product.getStatus(),
                    String.format("%.2f", product.getTrendingScore())
                };
                tableModel.addRow(row);
            }
        }
    }
    
    private class DeleteProductActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = productTable.getSelectedRow();
            
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(ProductPanel.this, 
                    "Please select a product to delete.", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int productId = (Integer) tableModel.getValueAt(selectedRow, 1);
            String productName = (String) tableModel.getValueAt(selectedRow, 2);
            
            int result = JOptionPane.showConfirmDialog(ProductPanel.this, 
                "Are you sure you want to delete product: " + productName + "?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
               if (productDAO.deleteProduct(productId, currentUser.getUserId())) {
                    JOptionPane.showMessageDialog(ProductPanel.this, 
                        "Product deleted successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                    
                    // Refresh dashboard
                    Container parent = getParent();
                    while (parent != null && !(parent instanceof MainFrame)) {
                        parent = parent.getParent();
                    }
                    if (parent instanceof MainFrame) {
                        ((MainFrame) parent).refreshDashboard();
                    }
                } else {
                    JOptionPane.showMessageDialog(ProductPanel.this, 
                        "Failed to delete product.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private class EditProductActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = productTable.getSelectedRow();
            
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(ProductPanel.this, 
                    "Please select a product to edit.", 
                    "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int productId = (Integer) tableModel.getValueAt(selectedRow, 1);
            
            // Find the MainFrame and switch to update product panel
            Container parent = getParent();
            while (parent != null && !(parent instanceof MainFrame)) {
                parent = parent.getParent();
            }
            if (parent instanceof MainFrame) {
                MainFrame mainFrame = (MainFrame) parent;
                
                // Get the content panel with CardLayout
                JPanel contentPanel = null;
                Component[] components = mainFrame.getContentPane().getComponents();
                for (Component comp : components) {
                    if (comp instanceof JPanel) {
                        JPanel panel = (JPanel) comp;
                        if (panel.getLayout() instanceof CardLayout) {
                            contentPanel = panel;
                            break;
                        }
                    }
                }
                
                if (contentPanel != null) {
                    // Find the UpdateProductPanel and set the selected product
                    Component[] panelComponents = contentPanel.getComponents();
                    for (Component comp : panelComponents) {
                        if (comp instanceof UpdateProductPanel) {
                            UpdateProductPanel updatePanel = (UpdateProductPanel) comp;
                            updatePanel.selectProductById(productId);
                            break;
                        }
                    }
                    
                    // Switch to update panel
                    CardLayout cardLayout = (CardLayout) contentPanel.getLayout();
                    cardLayout.show(contentPanel, "UpdateProduct");
                } else {
                    JOptionPane.showMessageDialog(ProductPanel.this, 
                        "Unable to access update panel.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    /**
     * Refresh the product list - called when products are updated
     */
    public void refreshProducts() {
        loadProducts();
    }
    
    /**
     * Get the selected product ID
     */
    public int getSelectedProductId() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            return (Integer) tableModel.getValueAt(selectedRow, 1);
        }
        return -1;
    }
    
    // Custom cell renderer for images
    private class ImageTableCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            JLabel label = new JLabel();
            
            if (value instanceof ImageIcon) {
                label.setIcon((ImageIcon) value);
                label.setText("");
            } else {
                label.setIcon(null);
                label.setText("");
            }
            
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(table.getBackground());
            }
            
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setOpaque(true);
            return label;
        }
    }
    
    // Custom cell renderer for status
    private class StatusTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (!isSelected && value != null) {
                String status = value.toString();
                switch (status) {
                    case "in-stock":
                        c.setBackground(new Color(220, 252, 231));
                        c.setForeground(new Color(22, 163, 74));
                        break;
                    case "low-stock":
                        c.setBackground(new Color(254, 243, 199));
                        c.setForeground(new Color(217, 119, 6));
                        break;
                    case "out-of-stock":
                        c.setBackground(new Color(254, 226, 226));
                        c.setForeground(new Color(220, 38, 38));
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(new Color(17, 24, 39));
                }
            }
            
            setHorizontalAlignment(CENTER);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            return c;
        }
    }
}