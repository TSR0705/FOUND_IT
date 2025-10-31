package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.ui.ValidationService;
import com.foundit.models.User;
import com.foundit.utils.ApiClient;
import com.foundit.utils.WebSocketClient;
import com.foundit.utils.NotificationManager;
import com.foundit.models.Item;
import com.foundit.utils.SessionManager;
import javafx.scene.control.Tooltip;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    private ValidationService validationService;
    private WebSocketClient webSocketClient;

    @FXML
    private void initialize() {
        // Initialize services
        validationService = new ValidationService();
        
        // Add tooltip hints for keyboard shortcuts
        loginButton.setTooltip(new Tooltip("Press Ctrl+L to go to login screen"));
        registerButton.setTooltip(new Tooltip("Press Ctrl+N to report a new item"));
    }

    @FXML
    private void handleLogin() {
        // Clear previous validation errors
        validationService.clearAllErrors();
        
        // Get input values
        String email = emailField.getText();
        String password = passwordField.getText();
        
        // Validate input
        boolean isValid = true;
        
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
        
        if (!isValid) {
            return;
        }
        
        // Attempt real login with backend using static method
        User user = ApiClient.login(email, password);
        if (user != null) {
            // Login successful
            System.out.println("Login successful for user: " + email);
            
            // Show success notification
            NotificationPopup.showSuccess("Login Successful", "Welcome to FoundIt!");
            
            // Set user in session manager
            SessionManager.setUser(user);
            
            // Switch to home screen
            Main.getSceneManager().switchToHome();
        } else {
            // Login failed
            System.out.println("Login failed for email: " + email);
            NotificationPopup.showError("Login Failed", "Invalid email or password. Please try again.");
        }
    }

    /**
     * Initialize WebSocket client for real-time match notifications
     */
    private void initializeWebSocketClient() {
        try {
            webSocketClient = new WebSocketClient();
            
            // Set callback for when a match is received
            webSocketClient.setOnMatchReceived(this::handleMatchNotification);
            
            // Connect to WebSocket server
            webSocketClient.connect();
        } catch (Exception e) {
            System.err.println("Failed to initialize WebSocket client: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle incoming match notification
     */
    private void handleMatchNotification(Item match) {
        // Show popup notification
        NotificationPopup.showSuccess("Match Found!", 
            "A potential match has been found for your item: " + match.getName());
        
        // Also create local notification
        NotificationManager notificationManager = NotificationManager.getInstance();
        notificationManager.createMatchNotification(match);
    }

    @FXML
    private void handleRegister() {
        // Switch to register screen
        Main.getSceneManager().switchToRegister();
    }
}