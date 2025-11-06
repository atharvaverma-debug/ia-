package com.boutique.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Modern theme constants and utilities for consistent UI styling
 * Updated to minimalistic design with clean aesthetics
 */
public class ModernTheme {
    
    // Color Palette - Minimalistic Theme
    public static final Color PRIMARY_BLUE = new Color(37, 99, 235);       // Modern blue
    public static final Color SECONDARY_BLUE = new Color(59, 130, 246);    // Light blue
    public static final Color SURFACE_GRAY = new Color(107, 114, 128);     // Light gray
    public static final Color ACCENT_GRAY = new Color(156, 163, 175);      // Very light gray
    
    // Background Colors
    public static final Color BACKGROUND_LIGHT = new Color(249, 250, 251); // Very light background
    public static final Color CARD_BACKGROUND = Color.WHITE;               // White cards
    public static final Color SIDEBAR_BACKGROUND = PRIMARY_BLUE;           // Blue sidebar
    
    // Dark theme colors (for compatibility)
    public static final Color PRIMARY_DARK = new Color(31, 41, 55);        // Dark gray
    public static final Color SECONDARY_DARK = new Color(55, 65, 81);      // Medium dark gray
    public static final Color SURFACE_DARK = new Color(75, 85, 99);        // Light dark gray
    
    // Accent Colors
    public static final Color ACCENT_INDIGO = new Color(99, 102, 241);     // Indigo-500
    public static final Color SUCCESS_GREEN = new Color(34, 197, 94);      // Green-500
    public static final Color WARNING_ORANGE = new Color(249, 115, 22);    // Orange-500
    public static final Color ERROR_RED = new Color(239, 68, 68);          // Red-500
    public static final Color INFO_CYAN = new Color(6, 182, 212);          // Cyan-500
    
    // Additional accent colors for compatibility
    public static final Color PRIMARY_TEAL = new Color(20, 184, 166);       // Teal-500
    public static final Color SECONDARY_TEAL = new Color(45, 212, 191);     // Teal-400
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(17, 24, 39);        // Dark gray
    public static final Color TEXT_SECONDARY = new Color(107, 114, 128);   // Medium gray
    public static final Color TEXT_MUTED = new Color(156, 163, 175);       // Light gray
    public static final Color TEXT_WHITE = Color.WHITE;                    // White text for dark backgrounds
    
    // Button Colors
    public static final Color BUTTON_PRIMARY = Color.BLACK;
    public static final Color BUTTON_PRIMARY_HOVER = new Color(40, 40, 40);
    public static final Color BUTTON_SUCCESS = Color.BLACK;
    public static final Color BUTTON_WARNING = Color.BLACK;
    public static final Color BUTTON_DANGER = Color.BLACK;
    
    // Border Colors
    public static final Color BORDER_COLOR = new Color(229, 231, 235);     // Light border
    public static final Color BORDER_FOCUS = ACCENT_INDIGO;                // Focus border
    
    // Input Field Colors
    public static final Color INPUT_BACKGROUND = Color.WHITE;
    public static final Color INPUT_BORDER = new Color(209, 213, 219);
    public static final Color INPUT_FOCUS_BORDER = ACCENT_INDIGO;
    
    /**
     * Create SVG-style icon labels
     */
    public static JLabel createSVGIcon(String text, Color color) {
        JLabel icon = new JLabel(text);
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        icon.setForeground(color);
        return icon;
    }
    
    /**
     * Create a modern styled button with consistent theme
     */
    public static JButton createModernButton(String text, ButtonStyle style) {
        JButton button = new JButton(text);
        applyButtonStyle(button, style);
        return button;
    }
    
    /**
     * Apply modern button styling
     */
    public static void applyButtonStyle(JButton button, ButtonStyle style) {
        button.setFont(new Font("Inter", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(createRoundedBorder(8));
        
        Color backgroundColor, hoverColor;
        Color textColor = Color.BLACK; // Force all button text to be black
        
        switch (style) {
            case PRIMARY:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
                break;
            case SECONDARY:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
                break;
            case SUCCESS:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
                break;
            case WARNING:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
                break;
            case DANGER:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
                break;
            default:
                backgroundColor = Color.BLACK;
                hoverColor = new Color(40, 40, 40);
        }
        
        button.setBackground(backgroundColor);
        button.setForeground(textColor);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(hoverColor);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(backgroundColor);
                }
            }
        });
    }
    
    /**
     * Create a modern styled text field
     */
    public static JTextField createModernTextField() {
        JTextField field = new JTextField();
        applyTextFieldStyle(field);
        return field;
    }
    
    /**
     * Apply modern text field styling
     */
    public static void applyTextFieldStyle(JTextField field) {
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(createInputBorder());
        
        // Add focus effects
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(createFocusInputBorder());
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(createInputBorder());
            }
        });
    }
    
    /**
     * Apply modern password field styling
     */
    public static void applyPasswordFieldStyle(JPasswordField field) {
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(createInputBorder());
        
        // Add focus effects
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(createFocusInputBorder());
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(createInputBorder());
            }
        });
    }
    
    /**
     * Create a modern styled combo box
     */
    public static void applyComboBoxStyle(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Inter", Font.PLAIN, 14));
        comboBox.setBackground(INPUT_BACKGROUND);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setBorder(createInputBorder());
    }
    
    /**
     * Create a modern card panel
     */
    public static JPanel createModernCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(createCardBorder());
        return card;
    }
    
    /**
     * Create a modern sidebar panel
     */
    public static JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BACKGROUND);
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        return sidebar;
    }
    
    /**
     * Create a modern header panel
     */
    public static JPanel createModernHeader(String title, Color backgroundColor) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(backgroundColor != null ? backgroundColor : BACKGROUND_LIGHT);
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Inter", Font.BOLD, 28));
        titleLabel.setForeground(backgroundColor == SIDEBAR_BACKGROUND ? TEXT_WHITE : TEXT_PRIMARY);
        header.add(titleLabel, BorderLayout.WEST);
        
        return header;
    }
    
    /**
     * Create rounded border
     */
    public static Border createRoundedBorder(int radius) {
        return BorderFactory.createCompoundBorder(
            new RoundedBorder(radius, BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        );
    }
    
    /**
     * Create input field border
     */
    public static Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
            new RoundedBorder(6, INPUT_BORDER),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        );
    }
    
    /**
     * Create focused input field border
     */
    public static Border createFocusInputBorder() {
        return BorderFactory.createCompoundBorder(
            new RoundedBorder(6, INPUT_FOCUS_BORDER, 2),
            BorderFactory.createEmptyBorder(11, 15, 11, 15)
        );
    }
    
    /**
     * Create card border with shadow effect
     */
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
    }
    
    /**
     * Create sidebar menu item
     */
    public static JButton createSidebarMenuItem(String text, String icon) {
        JButton button = new JButton(icon + "  " + text);
        button.setFont(new Font("Inter", Font.PLAIN, 14));
        button.setForeground(TEXT_WHITE);
        button.setBackground(SIDEBAR_BACKGROUND);
        button.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(SECONDARY_BLUE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SIDEBAR_BACKGROUND);
            }
        });
        
        return button;
    }
    
    /**
     * Button style enumeration
     */
    public enum ButtonStyle {
        PRIMARY, SECONDARY, SUCCESS, WARNING, DANGER
    }
    
    /**
     * Custom rounded border implementation
     */
    public static class RoundedBorder implements Border {
        private int radius;
        private Color color;
        private int thickness;
        
        public RoundedBorder(int radius, Color color) {
            this(radius, color, 1);
        }
        
        public RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }
        
        @Override
        public boolean isBorderOpaque() {
            return false;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }
    }
}