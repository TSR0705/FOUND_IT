package com.foundit.ui;

import com.foundit.ui.components.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Test application for the component library
 */
public class ComponentTest extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create a VBox to hold all components
        VBox root = new VBox(20);
        root.setStyle("-fx-padding: 20px;");

        // Add title
        root.getChildren().add(new Label("Component Library Test"));

        // Test PrimaryButton
        PrimaryButton primaryButton = new PrimaryButton("Primary Button");
        primaryButton.setOnAction(e -> System.out.println("Primary button clicked!"));
        root.getChildren().add(primaryButton);

        // Test SecondaryButton
        SecondaryButton secondaryButton = new SecondaryButton("Secondary Button");
        secondaryButton.setOnAction(e -> System.out.println("Secondary button clicked!"));
        root.getChildren().add(secondaryButton);

        // Test RoundedTextField
        RoundedTextField textField = new RoundedTextField();
        textField.setPromptText("Enter text here");
        root.getChildren().add(textField);

        // Test IconButton
        IconButton iconButton = new IconButton("Icon Button");
        // iconButton.setIcon("/path/to/icon.png"); // Uncomment and provide actual icon path
        iconButton.setOnAction(e -> System.out.println("Icon button clicked!"));
        root.getChildren().add(iconButton);

        // Test CardPane
        CardPane card = new CardPane();
        card.getChildren().addAll(
            new Label("Card Title"),
            new Label("This is a card component with consistent styling.")
        );
        root.getChildren().add(card);

        // Create scene and stage
        Scene scene = new Scene(root, 400, 500);
        
        // Load CSS if available
        try {
            String cssPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.err.println("Could not load CSS: " + e.getMessage());
        }

        primaryStage.setTitle("Component Library Test");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}