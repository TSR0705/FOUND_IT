package com.foundit.ui.components;

import javafx.scene.control.Button;

/**
 * A styled secondary button with consistent styling across the application
 */
public class SecondaryButton extends Button {
    
    public SecondaryButton() {
        super();
        initializeStyle();
    }
    
    public SecondaryButton(String text) {
        super(text);
        initializeStyle();
    }
    
    private void initializeStyle() {
        this.getStyleClass().add("button");
        this.getStyleClass().add("button-secondary");
        // Ensure it has the secondary button styling
        this.setStyle(
            "-fx-background-color: #2196F3; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 20px; " +
            "-fx-border-radius: 20px; " +
            "-fx-padding: 8px 16px; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 1, 1); " +
            "-fx-cursor: hand;"
        );
        
        // Add hover effect
        this.setOnMouseEntered(e -> {
            this.setStyle(
                "-fx-background-color: #0b7dda; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 20px; " +
                "-fx-border-radius: 20px; " +
                "-fx-padding: 8px 16px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 6, 0, 1, 1); " +
                "-fx-cursor: hand;"
            );
        });
        
        this.setOnMouseExited(e -> {
            this.setStyle(
                "-fx-background-color: #2196F3; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 20px; " +
                "-fx-border-radius: 20px; " +
                "-fx-padding: 8px 16px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 1, 1); " +
                "-fx-cursor: hand;"
            );
        });
    }
}