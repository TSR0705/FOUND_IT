package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import com.foundit.ui.Main;
import com.foundit.ui.ValidationService;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.ApiClient;

public class RegisterController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button registerButton;

    @FXML
    private Button backButton;

    // Validation service instance
    private ValidationService validationService;

    @FXML
    private void initialize() {
        // Initialize validation service
        validationService = new ValidationService();
        
        // Add listeners for real-time validation
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(nameField);
            }
        });
        
        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(emailField);
            }
        });
        
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(passwordField);
            }
        });
    }

    @FXML
    private void handleRegister() {
        // Clear previous errors
        validationService.clearAllErrors();
        
        // Get input values
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        
        // Validate input
        boolean isValid = true;
        
        // Check if name is empty
        if (!validationService.isNotEmpty(name)) {
            validationService.showError(nameField, "Name cannot be empty");
            isValid = false;
        }
        
        // Check if email is empty
        if (!validationService.isNotEmpty(email)) {
            validationService.showError(emailField, "Email cannot be empty");
            isValid = false;
        } 
        // Check if email ends with @srmist.edu.in
        else if (!validationService.isValidSRMISTEmail(email)) {
            validationService.showError(emailField, "Email must end with @srmist.edu.in");
            isValid = false;
        }
        
        // Check if password is empty
        if (!validationService.isNotEmpty(password)) {
            validationService.showError(passwordField, "Password cannot be empty");
            isValid = false;
        } 
        // Check if password is strong enough
        else if (!validationService.isStrongPassword(password)) {
            validationService.showError(passwordField, "Password must be at least 6 characters");
            isValid = false;
        }
        
        if (!isValid) {
            return;
        }
        
        // Attempt real registration with backend using static method
        boolean success = ApiClient.register(name, email, password);
        if (success) {
            // Registration successful
            System.out.println("Registration successful for user: " + email);
            
            // Show success notification
            NotificationPopup.showSuccess("Registration Successful", "Welcome to FoundIt! Please login with your credentials.");
            
            // Switch to login screen
            Main.getSceneManager().switchToLogin();
        } else {
            // Registration failed
            System.out.println("Registration failed for email: " + email);
            NotificationPopup.showError("Registration Failed", "Registration failed. Please try again.");
        }
    }

    @FXML
    private void handleBack() {
        // Go back to login screen
        Main.getSceneManager().switchToLogin();
    }
}