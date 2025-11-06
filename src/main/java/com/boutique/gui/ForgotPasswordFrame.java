package com.boutique.gui;

import com.boutique.dao.UserDAO;
import com.boutique.util.ModernTheme;
import org.apache.commons.validator.routines.EmailValidator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ForgotPasswordFrame extends JFrame {
    private JTextField emailField;
    private JTextField tokenField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JButton sendTokenButton;
    private JButton resetPasswordButton;
    private UserDAO userDAO;
    private String currentToken;
    private JPanel formPanel;
    
    public ForgotPasswordFrame() {
        userDAO = new UserDAO();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("Boutique Inventory - Forgot Password");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ModernTheme.BACKGROUND_LIGHT);
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(ModernTheme.PRIMARY_BLUE);
        JLabel titleLabel = new JLabel("Reset Password");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);
        
        // Form panel
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Email field
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        emailField = new JTextField(15);
        formPanel.add(emailField, gbc);
        
        // Send token button
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        sendTokenButton = new JButton("Send Reset Token");
        sendTokenButton.setBackground(Color.BLACK);
        sendTokenButton.setForeground(Color.BLACK);
        sendTokenButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        sendTokenButton.setFocusPainted(false);
        sendTokenButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendTokenButton.addActionListener(new SendTokenActionListener());
        formPanel.add(sendTokenButton, gbc);
        
        // Token field (initially hidden)
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel tokenLabel = new JLabel("Reset Token:");
        tokenLabel.setVisible(false);
        formPanel.add(tokenLabel, gbc);
        
        gbc.gridx = 1;
        tokenField = new JTextField(15);
        tokenField.setVisible(false);
        formPanel.add(tokenField, gbc);
        
        // New password field (initially hidden)
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel newPasswordLabel = new JLabel("New Password:");
        newPasswordLabel.setVisible(false);
        formPanel.add(newPasswordLabel, gbc);
        
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(15);
        newPasswordField.setVisible(false);
        formPanel.add(newPasswordField, gbc);
        
        // Confirm password field (initially hidden)
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordLabel.setVisible(false);
        formPanel.add(confirmPasswordLabel, gbc);
        
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(15);
        confirmPasswordField.setVisible(false);
        formPanel.add(confirmPasswordField, gbc);
        
        // Reset password button (initially hidden)
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        resetPasswordButton = new JButton("Reset Password");
        resetPasswordButton.setBackground(Color.BLACK);
        resetPasswordButton.setForeground(Color.BLACK);
        resetPasswordButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        resetPasswordButton.setFocusPainted(false);
        resetPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetPasswordButton.setVisible(false);
        resetPasswordButton.addActionListener(new ResetPasswordActionListener());
        formPanel.add(resetPasswordButton, gbc);
        
        // Close button
        gbc.gridy = 6;
        JButton closeButton = new JButton("Close");
        closeButton.setBackground(Color.BLACK);
        closeButton.setForeground(Color.BLACK);
        closeButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> dispose());
        formPanel.add(closeButton, gbc);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private class SendTokenActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String email = emailField.getText().trim();
            
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Please enter your email address.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!EmailValidator.getInstance().isValid(email)) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Please enter a valid email address.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            currentToken = userDAO.generateResetToken(email);
            
            if (currentToken != null) {
                // In a real application, you would send this token via email
                // For demo purposes, we'll show it in a dialog
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Reset token generated: " + currentToken + "\n\n" +
                    "In a real application, this would be sent to your email.", 
                    "Token Generated", JOptionPane.INFORMATION_MESSAGE);
                
                // Show the reset form
                showResetForm();
            } else {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Email address not found in our system.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showResetForm() {
        // Make all reset form components visible
        Component[] components = formPanel.getComponents();
        for (Component component : components) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                if (label.getText().contains("Reset Token") || 
                    label.getText().contains("New Password") || 
                    label.getText().contains("Confirm Password")) {
                    label.setVisible(true);
                }
            }
        }
        
        tokenField.setVisible(true);
        newPasswordField.setVisible(true);
        confirmPasswordField.setVisible(true);
        resetPasswordButton.setVisible(true);
        
        revalidate();
        repaint();
    }
    
    private class ResetPasswordActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String token = tokenField.getText().trim();
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            
            if (token.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Please fill in all fields.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (newPassword.length() < 6) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Password must be at least 6 characters long.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Passwords do not match.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (userDAO.resetPassword(token, newPassword)) {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Password reset successfully! You can now login with your new password.", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(ForgotPasswordFrame.this, 
                    "Invalid or expired reset token.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}