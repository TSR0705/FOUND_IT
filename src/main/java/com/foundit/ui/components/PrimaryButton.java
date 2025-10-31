package com.foundit.ui.components;

import javafx.scene.control.Button;

/**
 * A styled primary button with consistent styling across the application
 */
public class PrimaryButton extends Button {
    
    public PrimaryButton() {
        super();
        initializeStyle();
    }
    
    public PrimaryButton(String text) {
        super(text);
        initializeStyle();
    }
    
    private void initializeStyle() {
        this.getStyleClass().add("button");
        // Ensure it has the primary button styling
        this.setStyle(
            "-fx-background-color: #4CAF50; " +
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
                "-fx-background-color: #45a049; " +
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
                "-fx-background-color: #4CAF50; " +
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