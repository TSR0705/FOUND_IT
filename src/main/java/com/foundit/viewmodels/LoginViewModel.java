package com.foundit.viewmodels;

import com.foundit.utils.ApiClient;
import com.foundit.models.User;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public class LoginViewModel extends BaseViewModel {
    private ApiClient apiClient;
    
    // Properties for UI binding
    private StringProperty email = new SimpleStringProperty();
    private StringProperty password = new SimpleStringProperty();
    
    public LoginViewModel() {
        this.apiClient = new ApiClient();
    }
    
    public LoginViewModel(ApiClient apiClient) {
        this.apiClient = apiClient;
    }
    
    // Getters and setters for properties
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
     * Validates the login form
     * @return true if valid, false otherwise
     */
    public boolean validate() {
        clearMessages();
        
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
        
        return true;
    }
    
    /**
     * Attempts to login the user
     * @return User object if successful, null otherwise
     */
    public User login() {
        if (!validate()) {
            return null;
        }
        
        setLoading(true);
        try {
            User user = apiClient.login(getEmail(), getPassword());
            if (user != null) {
                setSuccessMessage("Login successful");
                return user;
            } else {
                setErrorMessage("Invalid email or password");
                return null;
            }
        } catch (Exception e) {
            setErrorMessage("Login failed: " + e.getMessage());
            return null;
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
}