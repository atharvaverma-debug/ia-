package com.boutique.util;

import javax.swing.*;
import java.awt.*;

public class ResponsiveUtils {
    
    // Screen size categories
    public enum ScreenSize {
        SMALL(800, 600),    // Mobile/small screens
        MEDIUM(1200, 800),  // Tablets
        LARGE(1920, 1080);  // Desktop
        
        private final int width;
        private final int height;
        
        ScreenSize(int width, int height) {
            this.width = width;
            this.height = height;
        }
        
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
    
    /**
     * Get current screen size category based on screen dimensions
     */
    public static ScreenSize getCurrentScreenSize() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = screenSize.width;
        int height = screenSize.height;
        
        if (width <= 800 || height <= 600) {
            return ScreenSize.SMALL;
        } else if (width <= 1200 || height <= 800) {
            return ScreenSize.MEDIUM;
        } else {
            return ScreenSize.LARGE;
        }
    }
    
    /**
     * Get responsive font size based on screen size
     */
    public static Font getResponsiveFont(String fontName, int style, int baseSize) {
        ScreenSize screenSize = getCurrentScreenSize();
        int fontSize = baseSize;
        
        switch (screenSize) {
            case SMALL:
                fontSize = (int) (baseSize * 0.8);
                break;
            case MEDIUM:
                fontSize = (int) (baseSize * 0.9);
                break;
            case LARGE:
                fontSize = baseSize;
                break;
        }
        
        // Use Inter font if available, fallback to system fonts
        String[] fontFallbacks = {"Inter", "SF Pro Display", "Segoe UI", "Helvetica Neue", "Arial", fontName};
        
        for (String font : fontFallbacks) {
            try {
                Font testFont = new Font(font, style, Math.max(fontSize, 10));
                if (testFont.getFamily().equals(font)) {
                    return testFont;
                }
            } catch (Exception e) {
                // Continue to next font
            }
        }
        
        // Final fallback
        return new Font(Font.SANS_SERIF, style, Math.max(fontSize, 10));
    }
    
    /**
     * Get responsive dimension based on screen size
     */
    public static Dimension getResponsiveDimension(int baseWidth, int baseHeight) {
        ScreenSize screenSize = getCurrentScreenSize();
        double scaleFactor = 1.0;
        
        switch (screenSize) {
            case SMALL:
                scaleFactor = 0.7;
                break;
            case MEDIUM:
                scaleFactor = 0.85;
                break;
            case LARGE:
                scaleFactor = 1.0;
                break;
        }
        
        return new Dimension(
            (int) (baseWidth * scaleFactor),
            (int) (baseHeight * scaleFactor)
        );
    }
    
    /**
     * Get responsive insets based on screen size
     */
    public static Insets getResponsiveInsets(int top, int left, int bottom, int right) {
        ScreenSize screenSize = getCurrentScreenSize();
        double scaleFactor = 1.0;
        
        switch (screenSize) {
            case SMALL:
                scaleFactor = 0.5;
                break;
            case MEDIUM:
                scaleFactor = 0.75;
                break;
            case LARGE:
                scaleFactor = 1.0;
                break;
        }
        
        return new Insets(
            (int) (top * scaleFactor),
            (int) (left * scaleFactor),
            (int) (bottom * scaleFactor),
            (int) (right * scaleFactor)
        );
    }
    
    /**
     * Configure component for responsive behavior
     */
    public static void makeComponentResponsive(JComponent component) {
        component.setMinimumSize(new Dimension(100, 25));
        component.setPreferredSize(null); // Let layout manager decide
        
        if (component instanceof JTextField || component instanceof JPasswordField) {
            component.setPreferredSize(getResponsiveDimension(200, 35));
        } else if (component instanceof JButton) {
            component.setPreferredSize(getResponsiveDimension(120, 40));
        }
    }
    
    /**
     * Get responsive grid layout based on screen size
     */
    public static GridBagConstraints getResponsiveGridBagConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        ScreenSize screenSize = getCurrentScreenSize();
        
        switch (screenSize) {
            case SMALL:
                gbc.insets = new Insets(8, 8, 8, 8);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 1.0;
                break;
            case MEDIUM:
                gbc.insets = new Insets(12, 12, 12, 12);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 0.8;
                break;
            case LARGE:
                gbc.insets = new Insets(15, 15, 15, 15);
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.weightx = 0.6;
                break;
        }
        
        return gbc;
    }
    
    /**
     * Create responsive scroll pane
     */
    public static JScrollPane createResponsiveScrollPane(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        ScreenSize screenSize = getCurrentScreenSize();
        if (screenSize == ScreenSize.SMALL) {
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        }
        
        return scrollPane;
    }
}