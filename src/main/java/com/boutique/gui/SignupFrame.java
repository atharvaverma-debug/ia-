package com.boutique.gui;

import com.boutique.dao.UserDAO;
import com.boutique.model.User;
import com.boutique.util.ResponsiveUtils;
import com.boutique.util.ModernTheme;
import org.apache.commons.validator.routines.EmailValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SignupFrame extends JFrame {
    private JTextField usernameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private JButton togglePasswordButton;
    private JButton toggleConfirmPasswordButton;
    private boolean passwordVisible = false;
    private boolean confirmPasswordVisible = false;
    private UserDAO userDAO;
    
    public SignupFrame() {
        userDAO = new UserDAO();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("Boutique Inventory - Sign Up");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Make window responsive
        Dimension windowSize = ResponsiveUtils.getResponsiveDimension(500, 600);
        setSize(windowSize);
        setMinimumSize(new Dimension(400, 500));
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Set dark theme colors
        Color darkBackground = ModernTheme.BACKGROUND_LIGHT;
        Color cardBackground = ModernTheme.CARD_BACKGROUND;
        Color textColor = ModernTheme.TEXT_PRIMARY;
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(darkBackground);
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.PRIMARY_BLUE);
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel titleLabel = new JLabel("Create New Account");
        titleLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(cardBackground);
        formPanel.setBorder(ModernTheme.createCardBorder());
        
        GridBagConstraints gbc = ResponsiveUtils.getResponsiveGridBagConstraints();
        
        // Username field
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(textColor);
        usernameLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        usernameField = ModernTheme.createModernTextField();
        ResponsiveUtils.makeComponentResponsive(usernameField);
        formPanel.add(usernameField, gbc);
        
        // Email field
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(textColor);
        emailLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.PLAIN, 14));
        formPanel.add(emailLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        emailField = ModernTheme.createModernTextField();
        ResponsiveUtils.makeComponentResponsive(emailField);
        formPanel.add(emailField, gbc);
        
        // Password field
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(textColor);
        passwordLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setBackground(cardBackground);
        
        passwordField = new JPasswordField();
        ModernTheme.applyPasswordFieldStyle(passwordField);
        ResponsiveUtils.makeComponentResponsive(passwordField);
        
        togglePasswordButton = new JButton("○");
        togglePasswordButton.setPreferredSize(new Dimension(40, 40));
        togglePasswordButton.setBackground(Color.BLACK);
        togglePasswordButton.setForeground(Color.BLACK);
        togglePasswordButton.setBorder(BorderFactory.createEmptyBorder());
        togglePasswordButton.setFocusPainted(false);
        togglePasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePasswordButton.setToolTipText("Show/Hide Password");
        togglePasswordButton.addActionListener(e -> togglePasswordVisibility());
        
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(togglePasswordButton, BorderLayout.EAST);
        formPanel.add(passwordPanel, gbc);
        
        // Confirm password field
        gbc.gridx = 0; gbc.gridy = 6;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setForeground(textColor);
        confirmPasswordLabel.setFont(ResponsiveUtils.getResponsiveFont("Segoe UI", Font.PLAIN, 14));
        formPanel.add(confirmPasswordLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        JPanel confirmPasswordPanel = new JPanel(new BorderLayout());
        confirmPasswordPanel.setBackground(cardBackground);
        
        confirmPasswordField = new JPasswordField();
        ModernTheme.applyPasswordFieldStyle(confirmPasswordField);
        ResponsiveUtils.makeComponentResponsive(confirmPasswordField);
        
        toggleConfirmPasswordButton = new JButton("○");
        toggleConfirmPasswordButton.setPreferredSize(new Dimension(40, 40));
        toggleConfirmPasswordButton.setBackground(Color.BLACK);
        toggleConfirmPasswordButton.setForeground(Color.BLACK);
        toggleConfirmPasswordButton.setBorder(BorderFactory.createEmptyBorder());
        toggleConfirmPasswordButton.setFocusPainted(false);
        toggleConfirmPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleConfirmPasswordButton.setToolTipText("Show/Hide Password");
        toggleConfirmPasswordButton.addActionListener(e -> toggleConfirmPasswordVisibility());
        
        confirmPasswordPanel.add(confirmPasswordField, BorderLayout.CENTER);
        confirmPasswordPanel.add(toggleConfirmPasswordButton, BorderLayout.EAST);
        formPanel.add(confirmPasswordPanel, gbc);
        
        // Button panel
        ResponsiveUtils.ScreenSize screenSize = ResponsiveUtils.getCurrentScreenSize();
        JPanel buttonPanel = new JPanel(screenSize == ResponsiveUtils.ScreenSize.SMALL ? 
            new GridLayout(2, 1, 5, 5) : new FlowLayout());
        buttonPanel.setBackground(cardBackground);
        
        JButton signupButton = ModernTheme.createModernButton("Sign Up", ModernTheme.ButtonStyle.SUCCESS);
        ResponsiveUtils.makeComponentResponsive(signupButton);
        signupButton.addActionListener(new SignupActionListener());
        
        JButton backButton = ModernTheme.createModernButton("Back to Login", ModernTheme.ButtonStyle.SECONDARY);
        ResponsiveUtils.makeComponentResponsive(backButton);
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        
        buttonPanel.add(signupButton);
        buttonPanel.add(backButton);
        
        gbc.gridx = 0; gbc.gridy = 8;
        formPanel.add(buttonPanel, gbc);
        
        // Wrap form panel in a container with padding
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setBackground(darkBackground);
        containerPanel.setBorder(new EmptyBorder(20, 40, 40, 40));
        containerPanel.add(formPanel, BorderLayout.CENTER);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Add scroll pane for small screens
        if (ResponsiveUtils.getCurrentScreenSize() == ResponsiveUtils.ScreenSize.SMALL) {
            JScrollPane scrollPane = ResponsiveUtils.createResponsiveScrollPane(containerPanel);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
        } else {
            mainPanel.add(containerPanel, BorderLayout.CENTER);
        }
        
        add(mainPanel);
        
        // Enter key listener
        getRootPane().setDefaultButton(signupButton);
    }
    
    private void togglePasswordVisibility() {
        if (passwordVisible) {
            passwordField.setEchoChar('•');
            togglePasswordButton.setText("○");
            togglePasswordButton.setToolTipText("Show Password");
            passwordVisible = false;
        } else {
            passwordField.setEchoChar((char) 0);
            togglePasswordButton.setText("●");
            togglePasswordButton.setToolTipText("Hide Password");
            passwordVisible = true;
        }
    }
    
    private void toggleConfirmPasswordVisibility() {
        if (confirmPasswordVisible) {
            confirmPasswordField.setEchoChar('•');
            toggleConfirmPasswordButton.setText("○");
            toggleConfirmPasswordButton.setToolTipText("Show Password");
            confirmPasswordVisible = false;
        } else {
            confirmPasswordField.setEchoChar((char) 0);
            toggleConfirmPasswordButton.setText("●");
            toggleConfirmPasswordButton.setToolTipText("Hide Password");
            confirmPasswordVisible = true;
        }
    }
    
    private class SignupActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String role = "user"; // Default role for all users
            
            // Validation
            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Please fill in all fields.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!EmailValidator.getInstance().isValid(email)) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Please enter a valid email address.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Password must be at least 6 characters long.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Passwords do not match.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if username or email already exists
            if (userDAO.isUsernameExists(username)) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Username already exists. Please choose a different username.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (userDAO.isEmailExists(email)) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Email already exists. Please use a different email address.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create user
            User user = new User(username, email, password, role);
            
            if (userDAO.registerUser(user)) {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Account created successfully! You can now login.", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(SignupFrame.this, 
                    "Failed to create account. Please try again.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}