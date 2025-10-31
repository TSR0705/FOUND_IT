package com.foundit.controllers;

import com.foundit.ui.Main;
import com.foundit.ui.components.PrimaryButton;
import com.foundit.ui.components.SecondaryButton;
import com.foundit.ui.components.RoundedTextField;
import com.foundit.utils.NotificationPopup;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

/**
 * Enhanced Login Controller demonstrating the use of reusable components
 * This is an example of how to integrate the component library into existing controllers
 */
public class EnhancedLoginController {

    @FXML
    private VBox inputContainer;

    @FXML
    private VBox buttonContainer;

    // Programmatic components
    private RoundedTextField emailField;
    private PasswordField passwordField;
    private PrimaryButton loginButton;
    private SecondaryButton registerButton;

    @FXML
    private void initialize() {
        // Create enhanced components
        createEnhancedComponents();
        
        // Add components to containers
        addComponentsToLayout();
    }

    /**
     * Create enhanced UI components using the component library
     */
    private void createEnhancedComponents() {
        // Create rounded text field for email
        emailField = new RoundedTextField();
        emailField.setPromptText("Enter your email (@srmist.edu.in)");

        // Use standard password field (could also create a RoundedPasswordField if needed)
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");

        // Create primary button for login
        loginButton = new PrimaryButton("Login");
        loginButton.setOnAction(e -> handleLogin());

        // Create secondary button for registration
        registerButton = new SecondaryButton("Register");
        registerButton.setOnAction(e -> handleRegister());
    }

    /**
     * Add components to the layout containers
     */
    private void addComponentsToLayout() {
        // Clear existing children (if any)
        inputContainer.getChildren().clear();
        buttonContainer.getChildren().clear();

        // Add input fields to input container
        inputContainer.getChildren().addAll(
            new javafx.scene.control.Label("Email:"),
            emailField,
            new javafx.scene.control.Label("Password:"),
            passwordField
        );

        // Add buttons to button container
        buttonContainer.getChildren().addAll(
            loginButton,
            registerButton
        );
    }

    /**
     * Handle login action with enhanced components
     */
    private void handleLogin() {
        // Get input values
        String email = emailField.getText();
        String password = passwordField.getText();

        // Validate input
        if (!validateInput(email, password)) {
            return;
        }

        // Print email/password to console
        System.out.println("Login attempt - Email: " + email + ", Password: " + password);

        // Show success notification
        NotificationPopup.showSuccess("Login Successful", "Welcome to FoundIt!");

        // Switch to home screen (simulating successful login)
        Main.getSceneManager().switchToHome();
    }

    /**
     * Handle register action with enhanced components
     */
    private void handleRegister() {
        // Switch to register screen
        Main.getSceneManager().switchToRegister();
    }

    /**
     * Validates the login input
     * @param email The email entered by the user
     * @param password The password entered by the user
     * @return true if input is valid, false otherwise
     */
    private boolean validateInput(String email, String password) {
        // Check if email is empty
        if (email == null || email.trim().isEmpty()) {
            NotificationPopup.showWarning("Validation Error", "Email cannot be empty");
            return false;
        }

        // Check if email ends with @srmist.edu.in
        if (!email.endsWith("@srmist.edu.in")) {
            NotificationPopup.showWarning("Validation Error", "Email must end with @srmist.edu.in");
            return false;
        }

        // Check if password is empty
        if (password == null || password.isEmpty()) {
            NotificationPopup.showWarning("Validation Error", "Password cannot be empty");
            return false;
        }

        return true;
    }
}