package com.foundit.viewmodels;

public class RegisterViewModelTest {
    
    public static void main(String[] args) {
        System.out.println("Running RegisterViewModel tests...");
        
        // Test validation
        testValidate();
        
        // Test email validation
        testEmailValidation();
        
        // Test password validation
        testPasswordValidation();
        
        System.out.println("All tests completed!");
    }
    
    private static void testValidate() {
        System.out.println("Testing validation...");
        
        RegisterViewModel viewModel = new RegisterViewModel();
        
        // Test empty name
        viewModel.setName("");
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("password123");
        boolean result = viewModel.validate();
        assert !result : "Validation should fail with empty name";
        assert "Name cannot be empty".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Name cannot be empty'";
        
        // Test empty email
        viewModel.setName("Test User");
        viewModel.setEmail("");
        viewModel.setPassword("password123");
        result = viewModel.validate();
        assert !result : "Validation should fail with empty email";
        assert "Email cannot be empty".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Email cannot be empty'";
        
        // Test invalid email
        viewModel.setName("Test User");
        viewModel.setEmail("invalid@email.com");
        viewModel.setPassword("password123");
        result = viewModel.validate();
        assert !result : "Validation should fail with invalid email";
        assert "Email must end with @srmist.edu.in".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Email must end with @srmist.edu.in'";
        
        // Test empty password
        viewModel.setName("Test User");
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("");
        result = viewModel.validate();
        assert !result : "Validation should fail with empty password";
        assert "Password cannot be empty".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Password cannot be empty'";
        
        // Test weak password
        viewModel.setName("Test User");
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("123");
        result = viewModel.validate();
        assert !result : "Validation should fail with weak password";
        assert "Password must be at least 6 characters".equals(viewModel.getErrorMessage()) : 
            "Error message should be 'Password must be at least 6 characters'";
        
        // Test valid credentials
        viewModel.setName("Test User");
        viewModel.setEmail("user@srmist.edu.in");
        viewModel.setPassword("password123");
        result = viewModel.validate();
        assert result : "Validation should pass with valid credentials";
        assert viewModel.getErrorMessage() == null : "Error message should be null";
        
        System.out.println("Validation tests passed!");
    }
    
    private static void testEmailValidation() {
        System.out.println("Testing email validation...");
        
        RegisterViewModel viewModel = new RegisterViewModel();
        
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
    
    private static void testPasswordValidation() {
        System.out.println("Testing password validation...");
        
        RegisterViewModel viewModel = new RegisterViewModel();
        
        // Test strong password
        boolean result = viewModel.isStrongPassword("password123");
        assert result : "Strong password should return true";
        
        // Test weak password
        result = viewModel.isStrongPassword("123");
        assert !result : "Weak password should return false";
        
        // Test null password
        result = viewModel.isStrongPassword(null);
        assert !result : "Null password should return false";
        
        // Test empty password
        result = viewModel.isStrongPassword("");
        assert !result : "Empty password should return false";
        
        System.out.println("Password validation tests passed!");
    }
}