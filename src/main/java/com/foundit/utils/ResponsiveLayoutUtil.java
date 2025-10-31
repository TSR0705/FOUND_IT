package com.foundit.utils;

import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class ResponsiveLayoutUtil {
    // Breakpoint for mobile layout
    public static final int MOBILE_BREAKPOINT = 720;
    
    /**
     * Check if the current window width is less than the mobile breakpoint
     * @param window The window to check
     * @return true if window width is less than mobile breakpoint, false otherwise
     */
    public static boolean isMobileLayout(Window window) {
        return window != null && window.getWidth() < MOBILE_BREAKPOINT;
    }
    
    /**
     * Convert an HBox to a VBox for mobile layout
     * @param hbox The HBox to convert
     * @return VBox with the same children as the HBox
     */
    public static VBox convertHBoxToVBox(HBox hbox) {
        VBox vbox = new VBox(hbox.getSpacing());
        vbox.getChildren().addAll(hbox.getChildren());
        vbox.setAlignment(hbox.getAlignment());
        vbox.setFillWidth(hbox.isFillHeight());
        vbox.setPadding(hbox.getPadding());
        vbox.getStyleClass().addAll(hbox.getStyleClass());
        
        // Copy style properties
        vbox.setStyle(hbox.getStyle());
        
        return vbox;
    }
    
    /**
     * Convert a VBox to an HBox for desktop layout
     * @param vbox The VBox to convert
     * @return HBox with the same children as the VBox
     */
    public static HBox convertVBoxToHBox(VBox vbox) {
        HBox hbox = new HBox(vbox.getSpacing());
        hbox.getChildren().addAll(vbox.getChildren());
        hbox.setAlignment(vbox.getAlignment());
        hbox.setFillHeight(vbox.isFillWidth());
        hbox.setPadding(vbox.getPadding());
        hbox.getStyleClass().addAll(vbox.getStyleClass());
        
        // Copy style properties
        hbox.setStyle(vbox.getStyle());
        
        return hbox;
    }
    
    /**
     * Apply responsive layout to a node based on window width
     * @param node The node to apply responsive layout to
     * @param window The window to check width against
     */
    public static void applyResponsiveLayout(Node node, Window window) {
        if (node instanceof HBox) {
            HBox hbox = (HBox) node;
            if (isMobileLayout(window)) {
                // Convert to VBox for mobile
                VBox vbox = convertHBoxToVBox(hbox);
                // In a real implementation, we would replace the node in its parent
                // This is a simplified version for demonstration
            }
        } else if (node instanceof VBox) {
            VBox vbox = (VBox) node;
            if (!isMobileLayout(window)) {
                // Convert to HBox for desktop
                HBox hbox = convertVBoxToHBox(vbox);
                // In a real implementation, we would replace the node in its parent
                // This is a simplified version for demonstration
            }
        }
    }
}