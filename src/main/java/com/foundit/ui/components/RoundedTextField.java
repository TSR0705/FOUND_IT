package com.foundit.ui.components;

import javafx.scene.control.TextField;

/**
 * A styled text field with rounded corners and consistent styling
 */
public class RoundedTextField extends TextField {
    
    public RoundedTextField() {
        super();
        initializeStyle();
    }
    
    public RoundedTextField(String text) {
        super(text);
        initializeStyle();
    }
    
    private void initializeStyle() {
        this.getStyleClass().add("text-field");
        this.setStyle(
            "-fx-border-color: #ccc; " +
            "-fx-border-radius: 10px; " +
            "-fx-background-radius: 10px; " +
            "-fx-padding: 6px 10px; " +
            "-fx-background-color: white;"
        );
        
        // Add focus effect
        this.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                this.setStyle(
                    "-fx-border-color: #4CAF50; " +
                    "-fx-border-radius: 10px; " +
                    "-fx-background-radius: 10px; " +
                    "-fx-padding: 6px 10px; " +
                    "-fx-background-color: white; " +
                    "-fx-effect: dropshadow(gaussian, rgba(76, 175, 80, 0.3), 6, 0, 0, 0);"
                );
            } else {
                this.setStyle(
                    "-fx-border-color: #ccc; " +
                    "-fx-border-radius: 10px; " +
                    "-fx-background-radius: 10px; " +
                    "-fx-padding: 6px 10px; " +
                    "-fx-background-color: white;"
                );
            }
        });
    }
}