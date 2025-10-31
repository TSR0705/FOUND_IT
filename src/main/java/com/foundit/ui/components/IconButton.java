package com.foundit.ui.components;

import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * A button with an icon, useful for toolbars and action buttons
 */
public class IconButton extends Button {
    private ImageView iconView;
    
    public IconButton() {
        super();
        initializeStyle();
    }
    
    public IconButton(String text) {
        super(text);
        initializeStyle();
    }
    
    public IconButton(String text, String iconPath) {
        super(text);
        initializeStyle();
        setIcon(iconPath);
    }
    
    private void initializeStyle() {
        this.getStyleClass().add("button");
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
    
    public void setIcon(String iconPath) {
        try {
            Image icon = new Image(iconPath, 16, 16, true, true);
            if (iconView == null) {
                iconView = new ImageView(icon);
                this.setGraphic(iconView);
            } else {
                iconView.setImage(icon);
            }
        } catch (Exception e) {
            System.err.println("Could not load icon: " + iconPath);
            e.printStackTrace();
        }
    }
    
    public void setIconSize(double width, double height) {
        if (iconView != null) {
            iconView.setFitWidth(width);
            iconView.setFitHeight(height);
        }
    }
}