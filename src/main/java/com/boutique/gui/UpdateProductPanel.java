package com.boutique.gui;

import com.boutique.dao.ProductDAO;
import com.boutique.dao.CategoryDAO;
import com.boutique.model.Product;
import com.boutique.model.Category;
import com.boutique.model.User;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import javax.imageio.ImageIO;

public class UpdateProductPanel extends JPanel {
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private User currentUser;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField productNameField;
    private JComboBox<Category> categoryComboBox;
    private JTextField costPriceField;
    private JTextField retailPriceField;
    private JTextField quantityField;
    private JComboBox<String> statusComboBox;
    private JLabel imageLabel;
    private JButton selectImageButton;
    private JButton refreshButton;
    private JButton updateButton;
    private JButton clearButton;
    private String selectedImagePath;
    private Product selectedProduct;
    
    public UpdateProductPanel(User currentUser) {
        this.currentUser = currentUser;
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        initializeComponents();
        loadProducts();
        loadCategories();
    }
    
    /**
     * Select a product by ID - called from ProductPanel
     */
    public void selectProductById(int productId) {
        // Find the product in the table
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ((Integer) tableModel.getValueAt(i, 0) == productId) {
                productTable.setRowSelectionInterval(i, i);
                loadSelectedProduct(i);
                break;
            }
        }
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        
        // Header
        JPanel headerPanel = ModernTheme.createModernHeader("Update Product", ModernTheme.PRIMARY_BLUE);
        
        // Add refresh button to header
        refreshButton = ModernTheme.createModernButton("Refresh", ModernTheme.ButtonStyle.SECONDARY);
        refreshButton.addActionListener(e -> {
            loadProducts();
            loadCategories();
            clearForm();
        });
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        // Main panel with split layout
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        splitPane.setBackground(new Color(248, 249, 250));
        
        // Left panel - Product list
        JPanel leftPanel = createProductListPanel();
        
        // Right panel - Update form
        JPanel rightPanel = createUpdateFormPanel();
        
        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel createProductListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ModernTheme.CARD_BACKGROUND);
        panel.setBorder(ModernTheme.createCardBorder());
        
        JLabel titleLabel = new JLabel("Select Product to Update");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        // Table
        String[] columnNames = {"ID", "Product Name", "Category", "Quantity", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        productTable = new JTable(tableModel);
        productTable.setRowHeight(35);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productTable.setBackground(ModernTheme.CARD_BACKGROUND);
        productTable.setForeground(ModernTheme.TEXT_PRIMARY);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        productTable.getTableHeader().setBackground(ModernTheme.BACKGROUND_LIGHT);
        productTable.getTableHeader().setForeground(ModernTheme.TEXT_PRIMARY);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.setSelectionBackground(ModernTheme.PRIMARY_BLUE);
        productTable.setSelectionForeground(ModernTheme.TEXT_PRIMARY);
        productTable.setGridColor(ModernTheme.BORDER_COLOR);
        
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow >= 0) {
                    loadSelectedProduct(selectedRow);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(ModernTheme.BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(ModernTheme.CARD_BACKGROUND);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createUpdateFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ModernTheme.CARD_BACKGROUND);
        panel.setBorder(ModernTheme.createCardBorder());
        
        JLabel titleLabel = new JLabel("Update Product Details");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Image panel
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel imagePanel = createImagePanel();
        formPanel.add(imagePanel, gbc);
        
        gbc.gridwidth = 1;
        
        // Product Name
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Product Name:"), gbc);
        gbc.gridx = 1;
        productNameField = createModernTextField();
        formPanel.add(productNameField, gbc);
        
        // Category
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryComboBox = createModernComboBox();
        formPanel.add(categoryComboBox, gbc);
        
        // Cost Price
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createLabel("Cost Price (₹):"), gbc);
        gbc.gridx = 1;
        costPriceField = createModernTextField();
        formPanel.add(costPriceField, gbc);
        
        // Retail Price
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createLabel("Retail Price (₹):"), gbc);
        gbc.gridx = 1;
        retailPriceField = createModernTextField();
        formPanel.add(retailPriceField, gbc);
        
        // Quantity
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        quantityField = createModernTextField();
        formPanel.add(quantityField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(createLabel("Status:"), gbc);
        gbc.gridx = 1;
        statusComboBox = new JComboBox<>(new String[]{"in-stock", "low-stock", "out-of-stock"});
        styleComboBox(statusComboBox);
        formPanel.add(statusComboBox, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = createButtonPanel();
        formPanel.add(buttonPanel, gbc);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(ModernTheme.CARD_BACKGROUND);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(150, 150));
        imageLabel.setBorder(ModernTheme.createRoundedBorder(8));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imageLabel.setText("<html><center>No Image<br><small>Select product first</small></center></html>");
        imageLabel.setForeground(ModernTheme.TEXT_MUTED);
        
        selectImageButton = ModernTheme.createModernButton("Change Image", ModernTheme.ButtonStyle.SECONDARY);
        selectImageButton.addActionListener(new SelectImageActionListener());
        selectImageButton.setEnabled(false);
        
        panel.add(imageLabel, BorderLayout.CENTER);
        panel.add(selectImageButton, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(ModernTheme.TEXT_PRIMARY);
        return label;
    }
    
    private JTextField createModernTextField() {
        JTextField field = ModernTheme.createModernTextField();
        field.setColumns(15);
        field.setEnabled(false);
        return field;
    }
    
    private JComboBox<Category> createModernComboBox() {
        JComboBox<Category> comboBox = new JComboBox<>();
        ModernTheme.applyComboBoxStyle(comboBox);
        comboBox.setEnabled(false);
        
        // Fix dropdown field display - make it taller and more visible
        comboBox.setPreferredSize(new Dimension(300, 45));
        comboBox.setMinimumSize(new Dimension(250, 45));
        comboBox.setMaximumSize(new Dimension(350, 45));
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Set border and background for better visibility
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernTheme.INPUT_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(ModernTheme.TEXT_PRIMARY);
        
        // Custom renderer to ensure proper display
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (value instanceof Category) {
                    Category category = (Category) value;
                    setText(category.getCategoryName());
                    setToolTipText(category.getDescription());
                }
                
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                
                if (isSelected) {
                    setBackground(ModernTheme.PRIMARY_BLUE);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(Color.WHITE);
                    setForeground(ModernTheme.TEXT_PRIMARY);
                }
                
                return this;
            }
        });
        
        return comboBox;
    }
    
    private void styleComboBox(JComboBox<?> comboBox) {
        ModernTheme.applyComboBoxStyle(comboBox);
        
        // Fix status dropdown field display - make it taller and more visible
        comboBox.setPreferredSize(new Dimension(300, 45));
        comboBox.setMinimumSize(new Dimension(250, 45));
        comboBox.setMaximumSize(new Dimension(350, 45));
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Set border and background for better visibility
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ModernTheme.INPUT_BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(ModernTheme.TEXT_PRIMARY);
        
        // Custom renderer for status dropdown
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (value != null) {
                    String status = value.toString();
                    setText(status);
                    
                    // Color code the status
                    if (!isSelected) {
                        switch (status) {
                            case "in-stock":
                                setForeground(ModernTheme.SUCCESS_GREEN);
                                break;
                            case "low-stock":
                                setForeground(ModernTheme.WARNING_ORANGE);
                                break;
                            case "out-of-stock":
                                setForeground(ModernTheme.ERROR_RED);
                                break;
                            default:
                                setForeground(ModernTheme.TEXT_PRIMARY);
                        }
                    }
                }
                
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                
                if (isSelected) {
                    setBackground(ModernTheme.PRIMARY_BLUE);
                    setForeground(Color.WHITE);
                } else if (!isSelected) {
                    setBackground(Color.WHITE);
                }
                
                return this;
            }
        });
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        updateButton = createCustomButton("Update Product", Color.BLACK);
        updateButton.addActionListener(new UpdateProductActionListener());
        updateButton.setEnabled(false);
        
        clearButton = createCustomButton("Clear Selection", Color.BLACK);
        clearButton.addActionListener(e -> clearForm());
        
        panel.add(updateButton);
        panel.add(clearButton);
        
        return panel;
    }
    
    private JButton createCustomButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.BLACK);
        button.setBackground(Color.BLACK);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(40, 40, 40));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(Color.BLACK);
                }
            }
        });
        
        return button;
    }
    
    private void loadProducts() {
        tableModel.setRowCount(0);
        List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
        
        for (Product product : products) {
            Object[] row = {
                product.getProductId(),
                product.getProductName(),
                product.getCategoryName() != null ? product.getCategoryName() : "No Category",
                product.getQuantity(),
                product.getStatus()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadCategories() {
        categoryComboBox.removeAllItems();
        List<Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
        
        for (Category category : categories) {
            categoryComboBox.addItem(category);
        }
    }
    
    private void loadSelectedProduct(int row) {
        int productId = (Integer) tableModel.getValueAt(row, 0);
        
        // Find the product in the list
        List<Product> products = productDAO.getAllProducts(currentUser.getUserId());
        selectedProduct = products.stream()
            .filter(p -> p.getProductId() == productId)
            .findFirst()
            .orElse(null);
        
        if (selectedProduct != null) {
            productNameField.setText(selectedProduct.getProductName());
            costPriceField.setText(selectedProduct.getCostPrice().toString());
            retailPriceField.setText(selectedProduct.getRetailPrice().toString());
            quantityField.setText(String.valueOf(selectedProduct.getQuantity()));
            statusComboBox.setSelectedItem(selectedProduct.getStatus());
            
            // Set category
            for (int i = 0; i < categoryComboBox.getItemCount(); i++) {
                Category category = categoryComboBox.getItemAt(i);
                if (category.getCategoryId() == selectedProduct.getCategoryId()) {
                    categoryComboBox.setSelectedIndex(i);
                    break;
                }
            }
            
            // Load image
            loadProductImage(selectedProduct.getImagePath());
            selectedImagePath = selectedProduct.getImagePath();
            
            // Enable form fields
            enableFormFields(true);
        }
    }
    
    private void loadProductImage(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            imageLabel.setIcon(null);
            imageLabel.setText("<html><center>No Image<br><small>Click to add image</small></center></html>");
            return;
        }
        
        try {
            File imageFile = new File(imagePath);
            if (imageFile.exists()) {
                BufferedImage image = ImageIO.read(imageFile);
                if (image != null) {
                    Image scaledImage = image.getScaledInstance(130, 130, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImage));
                    imageLabel.setText("");
                }
            }
        } catch (Exception e) {
            imageLabel.setIcon(null);
            imageLabel.setText("<html><center>Image Error<br><small>Click to change</small></center></html>");
        }
    }
    
    /**
     * Refresh categories - called when new categories are added
     */
    public void refreshCategories() {
        loadCategories();
    }
    
    private void enableFormFields(boolean enabled) {
        productNameField.setEnabled(enabled);
        categoryComboBox.setEnabled(enabled);
        costPriceField.setEnabled(enabled);
        retailPriceField.setEnabled(enabled);
        quantityField.setEnabled(enabled);
        statusComboBox.setEnabled(enabled);
        selectImageButton.setEnabled(enabled);
        updateButton.setEnabled(enabled);
    }
    
    private void clearForm() {
        selectedProduct = null;
        productNameField.setText("");
        costPriceField.setText("");
        retailPriceField.setText("");
        quantityField.setText("");
        statusComboBox.setSelectedIndex(0);
        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
        imageLabel.setIcon(null);
        imageLabel.setText("<html><center>No Image<br><small>Select product first</small></center></html>");
        selectedImagePath = null;
        
        enableFormFields(false);
        productTable.clearSelection();
    }
    
    private String saveImage(File sourceFile) {
        try {
            Path imagesDir = Paths.get("images");
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
            }
            
            String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
            Path targetPath = imagesDir.resolve(fileName);
            
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            return targetPath.toString();
            
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Failed to save image: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    private class SelectImageActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif", "bmp"));
            
            int result = fileChooser.showOpenDialog(UpdateProductPanel.this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                
                try {
                    BufferedImage image = ImageIO.read(selectedFile);
                    if (image != null) {
                        Image scaledImage = image.getScaledInstance(130, 130, Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaledImage));
                        imageLabel.setText("");
                        
                        selectedImagePath = saveImage(selectedFile);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(UpdateProductPanel.this, 
                        "Failed to load image: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private class UpdateProductActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedProduct == null) return;
            
            String productName = productNameField.getText().trim();
            Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
            String costPriceText = costPriceField.getText().trim();
            String retailPriceText = retailPriceField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            
            if (productName.isEmpty()) {
                showError("Please enter product name.");
                return;
            }
            
            if (selectedCategory == null) {
                showError("Please select a category.");
                return;
            }
            
            BigDecimal costPrice, retailPrice;
            int quantity;
            
            try {
                costPrice = new BigDecimal(costPriceText);
                retailPrice = new BigDecimal(retailPriceText);
                quantity = Integer.parseInt(quantityText);
                
                if (costPrice.compareTo(BigDecimal.ZERO) < 0 || 
                    retailPrice.compareTo(BigDecimal.ZERO) < 0 || 
                    quantity < 0) {
                    throw new NumberFormatException("Negative values not allowed");
                }
                
                if (retailPrice.compareTo(costPrice) <= 0) {
                    showError("Retail price must be higher than cost price.");
                    return;
                }
                
            } catch (NumberFormatException ex) {
                showError("Please enter valid numeric values for prices and quantity.");
                return;
            }
            
            // Update product
            selectedProduct.setProductName(productName);
            selectedProduct.setCategoryId(selectedCategory.getCategoryId());
            selectedProduct.setCostPrice(costPrice);
            selectedProduct.setRetailPrice(retailPrice);
            selectedProduct.setQuantity(quantity);
            selectedProduct.setStatus(status);
            selectedProduct.setImagePath(selectedImagePath);
            
            if (productDAO.updateProduct(selectedProduct)) {
                showSuccess("Product updated successfully!");
                loadProducts();
                clearForm();
                
                // Refresh dashboard
                Container parent = getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).refreshDashboard();
                }
            } else {
                showError("Failed to update product.");
            }
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}