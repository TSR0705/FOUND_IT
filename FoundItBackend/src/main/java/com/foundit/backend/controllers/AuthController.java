package com.foundit.backend.controllers;

import com.foundit.backend.models.User;
import com.foundit.backend.services.AuthService;
import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import java.util.Optional;

public class AuthController {
    private final AuthService authService;
    private final Gson gson;
    
    public AuthController() {
        this.authService = new AuthService();
        this.gson = new Gson();
    }
    
    /**
     * Handles user registration
     * POST /auth/register
     */
    public void register(Context ctx) {
        try {
            // Parse request body
            RegisterRequest request = gson.fromJson(ctx.body(), RegisterRequest.class);
            
            // Validate request
            if (request == null || request.username == null || request.email == null || request.password == null) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("Missing required fields: username, email, password"));
                return;
            }
            
            // Register user
            User user = authService.registerUser(request.username, request.email, request.password);
            
            // Return success response
            ctx.status(HttpStatus.CREATED);
            ctx.json(new UserResponse(user.getId(), user.getUsername(), user.getEmail()));
        } catch (AuthService.AuthException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles user login
     * POST /auth/login
     */
    public void login(Context ctx) {
        try {
            // Parse request body
            LoginRequest request = gson.fromJson(ctx.body(), LoginRequest.class);
            
            // Validate request
            if (request == null || request.email == null || request.password == null) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("Missing required fields: email, password"));
                return;
            }
            
            // Authenticate user
            Optional<String> tokenOpt = authService.authenticateUser(request.email, request.password);
            
            if (tokenOpt.isPresent()) {
                // Return success response with token
                ctx.status(HttpStatus.OK);
                ctx.json(new LoginResponse(tokenOpt.get()));
            } else {
                // Invalid credentials
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json(new ErrorResponse("Invalid email or password"));
            }
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles password change
     * PUT /auth/change-password
     */
    public void changePassword(Context ctx) {
        try {
            // Parse request body
            ChangePasswordRequest request = gson.fromJson(ctx.body(), ChangePasswordRequest.class);
            
            // Validate request
            if (request == null || request.email == null || request.currentPassword == null || request.newPassword == null) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("Missing required fields: email, currentPassword, newPassword"));
                return;
            }
            
            // Validate new password strength
            if (request.newPassword.length() < 6) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("New password must be at least 6 characters long"));
                return;
            }
            
            // Change password
            boolean success = authService.changeUserPassword(request.email, request.currentPassword, request.newPassword);
            
            if (success) {
                // Return success response
                ctx.status(HttpStatus.OK);
                ctx.json(new SuccessResponse("Password changed successfully"));
            } else {
                // Invalid credentials
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json(new ErrorResponse("Invalid current password"));
            }
        } catch (AuthService.AuthException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Request DTO for registration
     */
    private static class RegisterRequest {
        String username;
        String email;
        String password;
        
        // Getters
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }
    
    /**
     * Request DTO for login
     */
    private static class LoginRequest {
        String email;
        String password;
        
        // Getters
        public String getEmail() { return email; }
        public String getPassword() { return password; }
    }
    
    /**
     * Response DTO for login
     */
    private static class LoginResponse {
        String token;
        
        LoginResponse(String token) {
            this.token = token;
        }
        
        // Getter
        public String getToken() { return token; }
    }
    
    /**
     * Response DTO for user information
     */
    private static class UserResponse {
        int id;
        String username;
        String email;
        
        UserResponse(int id, String username, String email) {
            this.id = id;
            this.username = username;
            this.email = email;
        }
        
        // Getters
        public int getId() { return id; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
    }
    
    /**
     * Response DTO for errors
     */
    private static class ErrorResponse {
        String error;
        
        ErrorResponse(String error) {
            this.error = error;
        }
        
        // Getter
        public String getError() { return error; }
    }
    
    /**
     * Request DTO for password change
     */
    private static class ChangePasswordRequest {
        String email;
        String currentPassword;
        String newPassword;
        
        // Getters
        public String getEmail() { return email; }
        public String getCurrentPassword() { return currentPassword; }
        public String getNewPassword() { return newPassword; }
    }
    
    /**
     * Response DTO for success messages
     */
    private static class SuccessResponse {
        String message;
        
        SuccessResponse(String message) {
            this.message = message;
        }
        
        // Getter
        public String getMessage() { return message; }
    }
}