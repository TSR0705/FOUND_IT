package com.foundit.viewmodels;

import com.foundit.utils.ApiClient;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public class RegisterViewModel extends BaseViewModel {
    private ApiClient apiClient;
    
    // Properties for UI binding
    private StringProperty name = new SimpleStringProperty();
    private StringProperty email = new SimpleStringProperty();
    private StringProperty password = new SimpleStringProperty();
    
    public RegisterViewModel() {
        this.apiClient = new ApiClient();
    }
    
    public RegisterViewModel(ApiClient apiClient) {
        this.apiClient = apiClient;
    }
    
    // Getters and setters for properties
    public StringProperty nameProperty() {
        return name;
    }
    
    public String getName() {
        return name.get();
    }
    
    public void setName(String name) {
        this.name.set(name);
    }
    
    public StringProperty emailProperty() {
        return email;
    }
    
    public String getEmail() {
        return email.get();
    }
    
    public void setEmail(String email) {
        this.email.set(email);
    }
    
    public StringProperty passwordProperty() {
        return password;
    }
    
    public String getPassword() {
        return password.get();
    }
    
    public void setPassword(String password) {
        this.password.set(password);
    }
    
    /**
     * Validates the registration form
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        clearMessages();
        
        // Check if name is empty
        if (getName() == null || getName().trim().isEmpty()) {
            setErrorMessage("Name cannot be empty");
            return false;
        }
        
        // Check if email is empty
        if (getEmail() == null || getEmail().trim().isEmpty()) {
            setErrorMessage("Email cannot be empty");
            return false;
        }
        
        // Check if email ends with @srmist.edu.in
        if (!isValidSRMISTEmail(getEmail())) {
            setErrorMessage("Email must end with @srmist.edu.in");
            return false;
        }
        
        // Check if password is empty
        if (getPassword() == null || getPassword().trim().isEmpty()) {
            setErrorMessage("Password cannot be empty");
            return false;
        }
        
        // Check if password is strong enough
        if (!isStrongPassword(getPassword())) {
            setErrorMessage("Password must be at least 6 characters");
            return false;
        }
        
        return true;
    }
    
    /**
     * Attempts to register the user
     * @return true if successful, false otherwise
     */
    public boolean register() {
        if (!validate()) {
            return false;
        }
        
        setLoading(true);
        try {
            boolean success = apiClient.register(getName(), getEmail(), getPassword());
            if (success) {
                setSuccessMessage("Registration successful! Please login with your credentials.");
                return true;
            } else {
                setErrorMessage("Registration failed. Please try again.");
                return false;
            }
        } catch (Exception e) {
            setErrorMessage("Registration failed: " + e.getMessage());
            return false;
        } finally {
            setLoading(false);
        }
    }
    
    /**
     * Validates SRMIST email format
     * @param email The email to validate
     * @return true if email is valid SRMIST email, false otherwise
     */
    public boolean isValidSRMISTEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.endsWith("@srmist.edu.in");
    }
    
    /**
     * Validates password strength (at least 6 characters)
     * @param password The password to validate
     * @return true if password is strong enough, false otherwise
     */
    public boolean isStrongPassword(String password) {
        return password != null && password.length() >= 6;
    }
}