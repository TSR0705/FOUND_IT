package com.foundit.viewmodels;

public class ViewModelsTestRunner {
    public static void main(String[] args) {
        System.out.println("Running all ViewModel tests...");
        
        try {
            // Run LoginViewModel tests
            LoginViewModelTest.main(args);
            
            // Run RegisterViewModel tests
            RegisterViewModelTest.main(args);
            
            System.out.println("All ViewModel tests completed successfully!");
        } catch (Exception e) {
            System.err.println("Tests failed with exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}