package com.foundit.controllers;

import com.foundit.ui.Main;
import com.foundit.ui.components.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for demonstrating the reusable components
 */
public class ComponentDemoController {

    @FXML
    private HBox buttonContainer;

    @FXML
    private VBox textFieldContainer;

    @FXML
    private VBox cardContainer;

    @FXML
    private void initialize() {
        // Add buttons to the button container
        addButtonDemo();
        
        // Add text fields to the text field container
        addTextFieldDemo();
        
        // Add cards to the card container
        addCardDemo();
    }

    private void addButtonDemo() {
        // Create primary button
        PrimaryButton primaryButton = new PrimaryButton("Primary Button");
        primaryButton.setOnAction(e -> {
            System.out.println("Primary button clicked!");
        });

        // Create secondary button
        SecondaryButton secondaryButton = new SecondaryButton("Secondary Button");
        secondaryButton.setOnAction(e -> {
            System.out.println("Secondary button clicked!");
        });

        // Create icon button
        IconButton iconButton = new IconButton("Icon Button");
        // For demo purposes, we'll use a placeholder - in a real app you'd use an actual icon
        // iconButton.setIcon("/path/to/icon.png");

        // Add buttons to container
        buttonContainer.getChildren().addAll(primaryButton, secondaryButton, iconButton);
    }

    private void addTextFieldDemo() {
        // Create rounded text fields
        RoundedTextField nameField = new RoundedTextField();
        nameField.setPromptText("Enter your name");

        RoundedTextField emailField = new RoundedTextField();
        emailField.setPromptText("Enter your email");

        // Add text fields to container
        textFieldContainer.getChildren().addAll(
            new Label("Name:"), 
            nameField, 
            new Label("Email:"), 
            emailField
        );
    }

    private void addCardDemo() {
        // Create a card with some content
        CardPane card1 = new CardPane();
        card1.getChildren().addAll(
            new Label("Card 1"),
            new Label("This is a demonstration of the CardPane component.")
        );

        // Create another card
        CardPane card2 = new CardPane(10); // 10px spacing
        card2.getChildren().addAll(
            new Label("Card 2"),
            new Label("Cards have hover effects and consistent styling.")
        );

        // Add cards to container
        cardContainer.getChildren().addAll(card1, card2);
    }

    /**
     * Navigate back to home screen
     */
    @FXML
    private void handleBack() {
        Main.getSceneManager().switchToHome();
    }
}