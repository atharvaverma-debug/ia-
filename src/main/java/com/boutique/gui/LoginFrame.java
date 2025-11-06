package com.boutique.gui;

import com.boutique.dao.UserDAO;
import com.boutique.model.User;
import com.boutique.util.LoginPreferences;
import com.boutique.util.ResponsiveUtils;
import com.boutique.util.ModernTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeCheckBox;
    private JButton togglePasswordButton;
    private boolean passwordVisible = false;
    private UserDAO userDAO;
    private LoginPreferences loginPreferences;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        loginPreferences = new LoginPreferences();
        initializeComponents();
        loadSavedCredentials();
    }
    
    private void initializeComponents() {
        setTitle("Boutique Inventory - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Make window responsive
        Dimension windowSize = ResponsiveUtils.getResponsiveDimension(500, 600);
        setSize(windowSize);
        setMinimumSize(new Dimension(400, 500));
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Set background
        getContentPane().setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Header panel with logo
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        headerPanel.setBorder(new EmptyBorder(40, 40, 30, 40));
        
        JLabel logoLabel = new JLabel("MEVN");
        logoLabel.setFont(new Font("Inter", Font.BOLD, 36));
        logoLabel.setForeground(Color.BLACK);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel titleLabel = new JLabel("Boutique Inventory System");
        titleLabel.setFont(new Font("Inter", Font.PLAIN, 18));
        titleLabel.setForeground(ModernTheme.TEXT_SECONDARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        headerPanel.setLayout(new BorderLayout());
        headerPanel.add(logoLabel, BorderLayout.CENTER);
        headerPanel.add(titleLabel, BorderLayout.SOUTH);
        
        // Form panel
        JPanel formPanel = ModernTheme.createModernCard();
        formPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Login title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Inter", Font.BOLD, 26));
        loginTitle.setForeground(ModernTheme.TEXT_PRIMARY);
        loginTitle.setHorizontalAlignment(SwingConstants.CENTER);
        loginTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        formPanel.add(loginTitle, gbc);
        
        gbc.gridwidth = 1;
        
        // Username field
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        JLabel usernameLabel = new JLabel("Username or Email");
        usernameLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        usernameLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        usernameField = ModernTheme.createModernTextField();
        usernameField.setPreferredSize(new Dimension(300, 45));
        formPanel.add(usernameField, gbc);
        
        // Password field
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(ModernTheme.TEXT_PRIMARY);
        passwordLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setBackground(ModernTheme.CARD_BACKGROUND);
        
        passwordField = new JPasswordField();
        ModernTheme.applyPasswordFieldStyle(passwordField);
        passwordField.setPreferredSize(new Dimension(300, 45));
        
        togglePasswordButton = new JButton("○");
        togglePasswordButton.setPreferredSize(new Dimension(45, 45));
        togglePasswordButton.setBackground(ModernTheme.INPUT_BACKGROUND);
        togglePasswordButton.setForeground(ModernTheme.TEXT_SECONDARY);
        togglePasswordButton.setBorder(BorderFactory.createEmptyBorder());
        togglePasswordButton.setFocusPainted(false);
        togglePasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        togglePasswordButton.setToolTipText("Show/Hide Password");
        togglePasswordButton.addActionListener(e -> togglePasswordVisibility());
        
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(togglePasswordButton, BorderLayout.EAST);
        formPanel.add(passwordPanel, gbc);
        
        // Remember me checkbox
        gbc.gridx = 0; gbc.gridy = 5;
        rememberMeCheckBox = new JCheckBox("Remember me");
        rememberMeCheckBox.setBackground(ModernTheme.CARD_BACKGROUND);
        rememberMeCheckBox.setForeground(ModernTheme.TEXT_PRIMARY);
        rememberMeCheckBox.setFont(new Font("Inter", Font.PLAIN, 14));
        rememberMeCheckBox.setFocusPainted(false);
        formPanel.add(rememberMeCheckBox, gbc);
        
        // Login button
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.insets = new Insets(25, 15, 15, 15);
        JButton loginButton = ModernTheme.createModernButton("Sign In", ModernTheme.ButtonStyle.PRIMARY);
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.addActionListener(new LoginActionListener());
        formPanel.add(loginButton, gbc);
        
        // Sign up button
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 15, 15, 15);
        JButton signupButton = ModernTheme.createModernButton("Create Account", ModernTheme.ButtonStyle.SECONDARY);
        signupButton.setPreferredSize(new Dimension(300, 45));
        signupButton.addActionListener(e -> {
            new SignupFrame().setVisible(true);
            dispose();
        });
        formPanel.add(signupButton, gbc);
        
        // Forgot password button
        gbc.gridy = 8;
        JButton forgotPasswordButton = new JButton("Reset Password");
        forgotPasswordButton.setFont(new Font("Inter", Font.PLAIN, 14));
        forgotPasswordButton.setForeground(Color.BLACK);
        forgotPasswordButton.setBackground(ModernTheme.CARD_BACKGROUND);
        forgotPasswordButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        forgotPasswordButton.setFocusPainted(false);
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.addActionListener(e -> {
            new ForgotPasswordFrame().setVisible(true);
        });
        formPanel.add(forgotPasswordButton, gbc);
        
        // Wrap form panel in a container with padding
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        containerPanel.setBorder(new EmptyBorder(20, 40, 40, 40));
        containerPanel.add(formPanel, BorderLayout.CENTER);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(containerPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Enter key listener
        getRootPane().setDefaultButton(loginButton);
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
    
    private void loadSavedCredentials() {
        String[] credentials = loginPreferences.getSavedCredentials();
        if (credentials != null) {
            usernameField.setText(credentials[0]);
            passwordField.setText(credentials[1]);
            rememberMeCheckBox.setSelected(true);
        }
    }
    
    private class LoginActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Please enter both username and password.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            User user = userDAO.loginUser(username, password);
            
            if (user != null) {
                // Save credentials if remember me is checked
                if (rememberMeCheckBox.isSelected()) {
                    loginPreferences.saveCredentials(username, password);
                } else {
                    loginPreferences.clearCredentials();
                }
                
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Login successful! Welcome " + user.getUsername(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                new MainFrame(user).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(LoginFrame.this, 
                    "Invalid username/email or password.", 
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}