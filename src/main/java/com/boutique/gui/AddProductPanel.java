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

public class AddProductPanel extends JPanel {
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private User currentUser;
    private JTextField productNameField;
    private JComboBox<Category> categoryComboBox;
    private JTextField costPriceField;
    private JTextField retailPriceField;
    private JTextField quantityField;
    private JComboBox<String> statusComboBox;
    private JLabel imageLabel;
    private JButton selectImageButton;
    private String selectedImagePath;
    
    public AddProductPanel(User currentUser) {
        this.currentUser = currentUser;
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        initializeComponents();
        loadCategories();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        
        // Header
        JPanel headerPanel = ModernTheme.createModernHeader("Add New Product", ModernTheme.PRIMARY_BLUE);
        
        // Form panel
        JPanel formPanel = createFormPanel();
        
        // Wrap form in scroll pane
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(248, 249, 250));
        
        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = ModernTheme.createModernCard();
        panel.setLayout(new GridBagLayout());
        
        // Center the form panel
        JPanel containerPanel = new JPanel(new GridBagLayout());
        containerPanel.setBackground(new Color(248, 249, 250));
        containerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints containerGbc = new GridBagConstraints();
        containerGbc.gridx = 0;
        containerGbc.gridy = 0;
        containerGbc.anchor = GridBagConstraints.CENTER;
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Product Image
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel imagePanel = createImagePanel();
        panel.add(imagePanel, gbc);
        
        gbc.gridwidth = 1;
        
        // Product Name
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createLabel("Product Name:"), gbc);
        
        gbc.gridx = 1;
        productNameField = createModernTextField();
        panel.add(productNameField, gbc);
        
        // Category
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createLabel("Category:"), gbc);
        
        gbc.gridx = 1;
        categoryComboBox = createModernComboBox();
        panel.add(categoryComboBox, gbc);
        
        // Cost Price
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createLabel("Cost Price (₹):"), gbc);
        
        gbc.gridx = 1;
        costPriceField = createModernTextField();
        panel.add(costPriceField, gbc);
        
        // Retail Price
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createLabel("Retail Price (₹):"), gbc);
        
        gbc.gridx = 1;
        retailPriceField = createModernTextField();
        panel.add(retailPriceField, gbc);
        
        // Quantity
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createLabel("Quantity:"), gbc);
        
        gbc.gridx = 1;
        quantityField = createModernTextField();
        panel.add(quantityField, gbc);
        
        // Product Status
        gbc.gridx = 0; gbc.gridy = 6;
        panel.add(createLabel("Status:"), gbc);
        
        gbc.gridx = 1;
        statusComboBox = new JComboBox<>(new String[]{"in-stock", "low-stock", "out-of-stock"});
        styleComboBox(statusComboBox);
        panel.add(statusComboBox, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel buttonPanel = createButtonPanel();
        panel.add(buttonPanel, gbc);
        
        containerPanel.add(panel, containerGbc);
        return containerPanel;
    }
    
    private JPanel createImagePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        imageLabel = new JLabel();
        imageLabel.setPreferredSize(new Dimension(200, 200));
        imageLabel.setBorder(ModernTheme.createRoundedBorder(8));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imageLabel.setText("<html><center>No Image Selected<br><small>Click button to select</small></center></html>");
        imageLabel.setForeground(ModernTheme.TEXT_MUTED);
        imageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        selectImageButton = ModernTheme.createModernButton("Select Image", ModernTheme.ButtonStyle.SECONDARY);
        selectImageButton.addActionListener(new SelectImageActionListener());
        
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
        field.setColumns(20);
        return field;
    }
    
    private JComboBox<Category> createModernComboBox() {
        JComboBox<Category> comboBox = new JComboBox<>();
        ModernTheme.applyComboBoxStyle(comboBox);
        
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
        
        JButton addButton = createCustomButton("Add Product", Color.BLACK);
        addButton.addActionListener(new AddProductActionListener());
        
        JButton clearButton = createCustomButton("Clear Form", Color.BLACK);
        clearButton.addActionListener(e -> clearForm());
        
        panel.add(addButton);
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
    
    private void loadCategories() {
        categoryComboBox.removeAllItems();
        System.out.println("Loading categories...");
        List<Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
        System.out.println("Found " + categories.size() + " categories");
        
        for (Category category : categories) {
            System.out.println("Adding category: " + category.getCategoryName() + " (ID: " + category.getCategoryId() + ")");
            categoryComboBox.addItem(category);
        }
        
        if (categories.isEmpty()) {
            System.out.println("WARNING: No categories found! Adding default category...");
            // Add a default category if none exist
            Category defaultCategory = new Category("General", currentUser.getUserId(), "Default category");
            if (categoryDAO.addCategory(defaultCategory)) {
                System.out.println("Default category added successfully");
                loadCategories(); // Reload categories
            } else {
                System.out.println("Failed to add default category");
            }
        }
    }
    
    /**
     * Refresh categories - called when new categories are added
     */
    public void refreshCategories() {
        loadCategories();
    }
    
    private void clearForm() {
        productNameField.setText("");
        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
        costPriceField.setText("");
        retailPriceField.setText("");
        quantityField.setText("");
        statusComboBox.setSelectedIndex(0);
        imageLabel.setIcon(null);
        imageLabel.setText("<html><center>No Image Selected<br><small>Click button to select</small></center></html>");
        selectedImagePath = null;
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
            
            int result = fileChooser.showOpenDialog(AddProductPanel.this);
            
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                
                try {
                    BufferedImage image = ImageIO.read(selectedFile);
                    if (image != null) {
                        Image scaledImage = image.getScaledInstance(180, 180, Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaledImage));
                        imageLabel.setText("");
                        
                        selectedImagePath = saveImage(selectedFile);
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(AddProductPanel.this, 
                        "Failed to load image: " + ex.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private class AddProductActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Add Product button clicked - starting validation...");
            
            String productName = productNameField.getText().trim();
            Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
            String costPriceText = costPriceField.getText().trim();
            String retailPriceText = retailPriceField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String status = (String) statusComboBox.getSelectedItem();
            
            System.out.println("Product Name: " + productName);
            System.out.println("Selected Category: " + (selectedCategory != null ? selectedCategory.getCategoryName() : "null"));
            System.out.println("Cost Price: " + costPriceText);
            System.out.println("Retail Price: " + retailPriceText);
            System.out.println("Quantity: " + quantityText);
            System.out.println("Status: " + status);
            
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
                System.out.println("Number format error: " + ex.getMessage());
                return;
            }
            
            // Generate a simple barcode (timestamp-based)
            String barcode = "BC" + System.currentTimeMillis();
            System.out.println("Generated barcode: " + barcode);
            
            Product product = new Product(productName, selectedCategory.getCategoryId(), 
                                        costPrice, retailPrice, quantity, barcode, status, selectedImagePath);
            
            product.setUserId(currentUser.getUserId());
            System.out.println("Product created with userId: " + currentUser.getUserId());
            System.out.println("Attempting to add product to database...");
            
            if (productDAO.addProduct(product)) {
                System.out.println("Product added successfully to database!");
                showSuccess("Product added successfully!");
                clearForm();
                
                // Refresh dashboard if it exists
                Container parent = getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).refreshDashboard();
                }
            } else {
                System.out.println("Failed to add product to database!");
                showError("Failed to add product.");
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