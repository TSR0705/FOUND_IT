package com.foundit.backend.services;

import com.foundit.backend.db.UserDao;
import com.foundit.backend.models.User;
import org.mindrot.jbcrypt.BCrypt;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.exceptions.JWTVerificationException;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Date;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

public class AuthService {
    private static final long TOKEN_EXPIRATION = 24 * 60 * 60 * 1000; // 24 hours
    private UserDao userDao;
    private String secretKey;
    
    public AuthService() {
        this.userDao = new UserDao();
        this.secretKey = loadSecretKey();
    }
    
    /**
     * Register a new user
     */
    public User registerUser(String username, String email, String password) throws SQLException, AuthException {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("Username is required");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new AuthException("Email is required");
        }
        
        if (password == null || password.length() < 6) {
            throw new AuthException("Password must be at least 6 characters");
        }
        
        // Hash the password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        // Create user
        return userDao.createUser(username, email, hashedPassword);
    }
    
    /**
     * Authenticate user
     */
    public Optional<String> authenticateUser(String email, String password) throws SQLException {
        // Find user by email
        Optional<User> userOpt = userDao.findByEmail(email);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Verify password
            if (BCrypt.checkpw(password, user.getPassword())) {
                // Generate JWT token
                return Optional.of(generateToken(user));
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Generate JWT token
     */
    private String generateToken(User user) {
        Algorithm algorithm = Algorithm.HMAC256(secretKey);
        return JWT.create()
                .withSubject(String.valueOf(user.getId()))
                .withClaim("email", user.getEmail())
                .withClaim("username", user.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION))
                .sign(algorithm);
    }
    
    /**
     * Verify JWT token
     */
    public Optional<User> verifyToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secretKey);
            DecodedJWT decodedJWT = JWT.require(algorithm).build().verify(token);
            
            int userId = Integer.parseInt(decodedJWT.getSubject());
            String email = decodedJWT.getClaim("email").asString();
            String username = decodedJWT.getClaim("username").asString();
            
            User user = new User();
            user.setId(userId);
            user.setEmail(email);
            user.setUsername(username);
            
            return Optional.of(user);
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }
    
    /**
     * Load secret key from config file
     */
    private String loadSecretKey() {
        try {
            File configFile = new File("config.properties");
            if (configFile.exists()) {
                Properties props = new Properties();
                props.load(new FileReader(configFile));
                return props.getProperty("jwt.secret", "foundit_secret_key_2023");
            }
        } catch (IOException e) {
            System.err.println("Error loading config: " + e.getMessage());
        }
        return "foundit_secret_key_2023";
    }
    
    /**
     * Change user password
     */
    public boolean changeUserPassword(String email, String currentPassword, String newPassword) throws SQLException, AuthException {
        // Validate input
        if (email == null || email.trim().isEmpty()) {
            throw new AuthException("Email is required");
        }
        
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new AuthException("Current password is required");
        }
        
        if (newPassword == null || newPassword.length() < 6) {
            throw new AuthException("New password must be at least 6 characters");
        }
        
        // Find user by email
        Optional<User> userOpt = userDao.findByEmail(email);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Verify current password
            if (BCrypt.checkpw(currentPassword, user.getPassword())) {
                // Hash the new password
                String hashedNewPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                
                // Update password
                userDao.updatePassword(user.getId(), hashedNewPassword);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Custom exception for authentication errors
     */
    public static class AuthException extends Exception {
        public AuthException(String message) {
            super(message);
        }
    }
}