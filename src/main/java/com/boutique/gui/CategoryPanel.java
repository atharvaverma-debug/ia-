package com.boutique.gui;

import com.boutique.dao.CategoryDAO;
import com.boutique.model.Category;
import com.boutique.model.User;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class CategoryPanel extends JPanel {
    private CategoryDAO categoryDAO;
    private User currentUser;
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    private JTextField categoryNameField;
    private JTextArea descriptionArea;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private Category selectedCategory;
    
    public CategoryPanel(User currentUser) {
        this.currentUser = currentUser;
        categoryDAO = new CategoryDAO();
        initializeComponents();
        loadCategories();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.PRIMARY_BLUE);
        JLabel titleLabel = new JLabel("Category Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = createFormPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        
        // Main content panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Category Information"));
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Category ID (auto-generated, display only)
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Category ID:"), gbc);
        
        gbc.gridx = 1;
        JLabel categoryIdLabel = new JLabel("Auto-generated");
        categoryIdLabel.setForeground(Color.GRAY);
        panel.add(categoryIdLabel, gbc);
        
        // Category Name
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Category Name:"), gbc);
        
        gbc.gridx = 1;
        categoryNameField = new JTextField(20);
        panel.add(categoryNameField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1;
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        panel.add(descScrollPane, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);
        
        addButton = createSpecialButton("Add Category", Color.BLACK);
        addButton.addActionListener(new AddCategoryActionListener());
        
        updateButton = createSpecialButton("Update Category", Color.BLACK);
        updateButton.setEnabled(false);
        updateButton.addActionListener(new UpdateCategoryActionListener());
        
        deleteButton = createSpecialButton("Delete Category", Color.BLACK);
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(new DeleteCategoryActionListener());
        
        JButton clearButton = createSpecialButton("Clear", Color.BLACK);
        clearButton.addActionListener(e -> clearForm());
        
        JButton exportButton = createSpecialButton("Export to CSV", Color.BLACK);
        exportButton.addActionListener(e -> {
            try {
                java.util.List<Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
                
                if (categories.isEmpty()) {
                    JOptionPane.showMessageDialog(CategoryPanel.this, 
                        "No categories found to export.", 
                        "Export Info", 
                        JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                
                com.boutique.util.CSVExporter.exportCategories(categories, CategoryPanel.this);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Error exporting categories: " + ex.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exportButton);
        
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Categories List"));
        panel.setBackground(Color.WHITE);
        
        String[] columnNames = {"ID", "Category Name", "Description", "Created At"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        categoryTable = new JTable(tableModel);
        categoryTable.setRowHeight(25);
        categoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = categoryTable.getSelectedRow();
                if (selectedRow >= 0) {
                    loadSelectedCategory(selectedRow);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(categoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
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
    
    private JButton createSpecialButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(Color.BLACK);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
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
        tableModel.setRowCount(0);
        List<Category> categories = categoryDAO.getAllCategories(currentUser.getUserId());
        
        for (Category category : categories) {
            Object[] row = {
                category.getCategoryId(),
                category.getCategoryName(),
                category.getDescription(),
                category.getCreatedAt().toLocalDate()
            };
            tableModel.addRow(row);
        }
    }
    
    private void loadSelectedCategory(int row) {
        int categoryId = (Integer) tableModel.getValueAt(row, 0);
        String categoryName = (String) tableModel.getValueAt(row, 1);
        String description = (String) tableModel.getValueAt(row, 2);
        
        selectedCategory = new Category();
        selectedCategory.setCategoryId(categoryId);
        selectedCategory.setCategoryName(categoryName);
        selectedCategory.setDescription(description);
        
        categoryNameField.setText(categoryName);
        descriptionArea.setText(description);
        
        addButton.setEnabled(false);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }
    
    private void clearForm() {
        categoryNameField.setText("");
        descriptionArea.setText("");
        selectedCategory = null;
        
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        
        categoryTable.clearSelection();
    }
    
    private class AddCategoryActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String categoryName = categoryNameField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (categoryName.isEmpty()) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Please enter category name.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (categoryDAO.isCategoryNameExists(categoryName, 0, currentUser.getUserId())) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Category name already exists.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Category category = new Category(categoryName, currentUser.getUserId(), description);
            
            if (categoryDAO.addCategory(category)) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Category added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadCategories();
                
                // Refresh category dropdowns in other panels
                refreshCategoryDropdowns();
            } else {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Failed to add category.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Refresh category dropdowns in other panels
     */
    private void refreshCategoryDropdowns() {
        Container parent = getParent();
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof MainFrame) {
            MainFrame mainFrame = (MainFrame) parent;
            
            // Get the content panel with CardLayout
            Component[] components = mainFrame.getContentPane().getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panel = (JPanel) comp;
                    if (panel.getLayout() instanceof CardLayout) {
                        // Find and refresh AddProductPanel and UpdateProductPanel
                        Component[] panelComponents = panel.getComponents();
                        for (Component panelComp : panelComponents) {
                            if (panelComp instanceof AddProductPanel) {
                                ((AddProductPanel) panelComp).refreshCategories();
                            } else if (panelComp instanceof UpdateProductPanel) {
                                ((UpdateProductPanel) panelComp).refreshCategories();
                            }
                        }
                        break;
                    }
                }
            }
        }
    }
    
    private class UpdateCategoryActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedCategory == null) return;
            
            String categoryName = categoryNameField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (categoryName.isEmpty()) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Please enter category name.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (categoryDAO.isCategoryNameExists(categoryName, selectedCategory.getCategoryId(), currentUser.getUserId())) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Category name already exists.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            selectedCategory.setCategoryName(categoryName);
            selectedCategory.setDescription(description);
            
            if (categoryDAO.updateCategory(selectedCategory)) {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Category updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadCategories();
                
                // Refresh category dropdowns in other panels
                refreshCategoryDropdowns();
            } else {
                JOptionPane.showMessageDialog(CategoryPanel.this, 
                    "Failed to update category.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private class DeleteCategoryActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedCategory == null) return;
            
            int result = JOptionPane.showConfirmDialog(CategoryPanel.this, 
                "Are you sure you want to delete this category?\n" +
                "This will set all products in this category to have no category.", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
            
            if (result == JOptionPane.YES_OPTION) {
                if (categoryDAO.deleteCategory(selectedCategory.getCategoryId(), currentUser.getUserId())) {
                    JOptionPane.showMessageDialog(CategoryPanel.this, 
                        "Category deleted successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadCategories();
                    
                    // Refresh category dropdowns in other panels
                    refreshCategoryDropdowns();
                } else {
                    JOptionPane.showMessageDialog(CategoryPanel.this, 
                        "Failed to delete category.", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}