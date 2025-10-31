package com.foundit.backend.utils;

import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class ValidationUtils {
    private static final Pattern SRMIST_EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@srmist\\.edu\\.in$");
    
    /**
     * Validate email domain
     */
    public static boolean isValidSRMISTEmail(String email) {
        return email != null && SRMIST_EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * Validate required fields
     */
    public static List<String> validateRequiredFields(String... fields) {
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] == null || fields[i].trim().isEmpty()) {
                errors.add("Field " + (i + 1) + " is required");
            }
        }
        
        return errors;
    }
    
    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }
    
    /**
     * Validate password strength
     */
    public static boolean isStrongPassword(String password) {
        return password != null && password.length() >= 6;
    }
}