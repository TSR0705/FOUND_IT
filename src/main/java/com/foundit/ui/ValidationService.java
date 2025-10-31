package com.foundit.ui;

import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Validation service for form validation with inline error messages
 */
public class ValidationService {
    
    // Map to store error indicators for each field
    private Map<Control, HBox> errorIndicators = new HashMap<>();
    
    /**
     * Show validation error for a control
     * @param control The control to show error for
     * @param errorMessage The error message to display
     */
    public void showError(Control control, String errorMessage) {
        // Remove any existing error for this control
        clearError(control);
        
        // Create error indicator
        HBox errorContainer = new HBox(5);
        errorContainer.getStyleClass().add("error-container");
        
        // Create error label
        Label errorLabel = new Label("!");
        errorLabel.getStyleClass().add("error-icon");
        errorLabel.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 2px 6px; -fx-background-radius: 10;");
        
        // Create error message label
        Label messageLabel = new Label(errorMessage);
        messageLabel.getStyleClass().add("error-message");
        messageLabel.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
        
        // Add components to container
        errorContainer.getChildren().addAll(errorLabel, messageLabel);
        errorContainer.setPadding(new Insets(5, 0, 0, 0));
        
        // Add red ring to the control
        control.setStyle("-fx-border-color: #f44336; -fx-border-width: 2px; -fx-border-radius: 4px;");
        
        // Find the parent container and add the error indicator below the control
        Node parent = control.getParent();
        if (parent instanceof VBox) {
            VBox vbox = (VBox) parent;
            int index = vbox.getChildren().indexOf(control);
            if (index >= 0 && index < vbox.getChildren().size() - 1) {
                vbox.getChildren().add(index + 1, errorContainer);
            } else {
                vbox.getChildren().add(errorContainer);
            }
        }
        
        // Store reference for later removal
        errorIndicators.put(control, errorContainer);
    }
    
    /**
     * Clear validation error for a control
     * @param control The control to clear error for
     */
    public void clearError(Control control) {
        // Remove red ring
        control.setStyle("");
        
        // Remove error indicator if it exists
        HBox errorIndicator = errorIndicators.get(control);
        if (errorIndicator != null) {
            Node parent = errorIndicator.getParent();
            if (parent instanceof VBox) {
                ((VBox) parent).getChildren().remove(errorIndicator);
            }
            errorIndicators.remove(control);
        }
    }
    
    /**
     * Clear all validation errors
     */
    public void clearAllErrors() {
        // Create a copy of the key set to avoid concurrent modification
        Control[] controls = errorIndicators.keySet().toArray(new Control[0]);
        for (Control control : controls) {
            clearError(control);
        }
    }
    
    /**
     * Validate email format
     * @param email The email to validate
     * @return true if email is valid, false otherwise
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    /**
     * Validate SRMIST email format
     * @param email The email to validate
     * @return true if email is valid SRMIST email, false otherwise
     */
    public boolean isValidSRMISTEmail(String email) {
        if (!isValidEmail(email)) {
            return false;
        }
        return email.endsWith("@srmist.edu.in");
    }
    
    /**
     * Validate that a string is not empty
     * @param value The string to validate
     * @return true if string is not empty, false otherwise
     */
    public boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Validate password strength (at least 6 characters)
     * @param password The password to validate
     * @return true if password is strong enough, false otherwise
     */
    public boolean isStrongPassword(String password) {
        return password != null && password.length() >= 6;
    }
}