package com.foundit.ui.components;

import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

/**
 * A styled card pane with consistent styling for displaying content
 */
public class CardPane extends VBox {
    
    public CardPane() {
        super();
        initializeStyle();
    }
    
    public CardPane(double spacing) {
        super(spacing);
        initializeStyle();
    }
    
    private void initializeStyle() {
        this.getStyleClass().add("card");
        this.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 10px; " +
            "-fx-border-radius: 10px; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 2, 2); " +
            "-fx-padding: 15px; " +
            "-fx-border-color: #eee; " +
            "-fx-border-width: 1px;"
        );
        this.setPadding(new Insets(15));
        
        // Add hover effect
        this.setOnMouseEntered(e -> {
            this.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 10px; " +
                "-fx-border-radius: 10px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 3, 3); " +
                "-fx-padding: 15px; " +
                "-fx-border-color: #eee; " +
                "-fx-border-width: 1px;"
            );
        });
        
        this.setOnMouseExited(e -> {
            this.setStyle(
                "-fx-background-color: white; " +
                "-fx-background-radius: 10px; " +
                "-fx-border-radius: 10px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 2, 2); " +
                "-fx-padding: 15px; " +
                "-fx-border-color: #eee; " +
                "-fx-border-width: 1px;"
            );
        });
    }
}