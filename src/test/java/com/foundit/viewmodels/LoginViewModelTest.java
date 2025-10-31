package com.foundit.viewmodels;

import com.foundit.utils.ApiClient;
import com.foundit.models.User;

public class LoginViewModelTest {
    
    public static void main(String[] args) {
        System.out.println("Running LoginViewModel tests...");
        
        // Test validation
        testValidate();
        
        // Test email validation
        testEmailValidation();
        
        System.out.println("All tests completed!");
    }
    
    private static void testValidate() {
        System.out.println("Testing validation...");
        
        LoginViewModel viewModel = new LoginViewModel();
        
        // Test empty email
        viewModel.setEmail("");
        viewModel.setPassword("password123");
        boolean result = viewModel.validate();
        assert !result : "Validation should fail with empty email";
        assert "Email cannot be empty".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Email cannot be empty'";
        
        // Test invalid email
        viewModel.setEmail("invalid@email.com");
        viewModel.setPassword("password123");
        result = viewModel.validate();
        assert !result : "Validation should fail with invalid email";
        assert "Email must end with @srmist.edu.in".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Email must end with @srmist.edu.in'";
        
        // Test empty password
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("");
        result = viewModel.validate();
        assert !result : "Validation should fail with empty password";
        assert "Password cannot be empty".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Password cannot be empty'";
        
        // Test valid credentials
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("password123");
        result = viewModel.validate();
        assert result : "Validation should pass with valid credentials";
        assert viewModel.getErrorMessage() == null : "Error message should be null";
        
        System.out.println("Validation tests passed!");
    }
    
    private static void testEmailValidation() {
        System.out.println("Testing email validation...");
        
        LoginViewModel viewModel = new LoginViewModel();
        
        // Test valid SRMIST email
        boolean result = viewModel.isValidSRMISTEmail("user@srmist.edu.in");
        assert result : "Valid SRMIST email should return true";
        
        // Test invalid email
        result = viewModel.isValidSRMISTEmail("user@gmail.com");
        assert !result : "Invalid email should return false";
        
        // Test null email
        result = viewModel.isValidSRMISTEmail(null);
        assert !result : "Null email should return false";
        
        // Test empty email
        result = viewModel.isValidSRMISTEmail("");
        assert !result : "Empty email should return false";
        
        System.out.println("Email validation tests passed!");
    }
}