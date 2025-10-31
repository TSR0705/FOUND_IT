package com.foundit.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Test application for theme switching
 */
public class ThemeTest extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create a simple UI with a button to toggle themes
        Button toggleButton = new Button("Toggle Theme");
        Button primaryButton = new Button("Primary Button");
        primaryButton.getStyleClass().add("button");
        
        VBox root = new VBox(10);
        root.getChildren().addAll(toggleButton, primaryButton);
        root.setStyle("-fx-padding: 20px;");

        Scene scene = new Scene(root, 300, 200);
        
        // Apply the current theme
        ThemeManager.applyTheme(scene);
        
        // Set up theme toggle
        toggleButton.setOnAction(e -> {
            ThemeManager.toggleTheme(scene);
            toggleButton.setText(ThemeManager.isDarkTheme() ? "Switch to Light" : "Switch to Dark");
        });

        primaryStage.setTitle("Theme Test");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}