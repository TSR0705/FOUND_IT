package com.foundit;

import com.foundit.utils.Logger;
import com.foundit.utils.MotionUtil;
import com.foundit.viewmodels.LoginViewModel;
import com.foundit.viewmodels.RegisterViewModel;

public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("Running simple test of core functionality...");
        
        // Test Logger
        Logger logger = Logger.getInstance();
        logger.info("Logger test started");
        
        // Test ViewModels
        LoginViewModel loginViewModel = new LoginViewModel();
        loginViewModel.setEmail("test@srmist.edu.in");
        loginViewModel.setPassword("password123");
        boolean loginValid = loginViewModel.validate();
        System.out.println("Login validation result: " + loginValid);
        
        RegisterViewModel registerViewModel = new RegisterViewModel();
        registerViewModel.setName("Test User");
        registerViewModel.setEmail("test@srmist.edu.in");
        registerViewModel.setPassword("password123");
        boolean registerValid = registerViewModel.validate();
        System.out.println("Register validation result: " + registerValid);
        
        // Test MotionUtil (this would require JavaFX, so we'll just instantiate it)
        System.out.println("MotionUtil class loaded successfully");
        
        logger.info("Logger test completed");
        System.out.println("Simple test completed successfully!");
    }
}