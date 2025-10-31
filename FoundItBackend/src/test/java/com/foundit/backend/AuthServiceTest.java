package com.foundit.backend;

import com.foundit.backend.services.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;

public class AuthServiceTest {
    private AuthService authService;
    
    @BeforeEach
    public void setUp() {
        authService = new AuthService();
    }
    
    @Test
    public void testPasswordHashing() {
        String password = "testPassword123";
        String hashedPassword = authService.hashPassword(password);
        
        // Hashed password should not be null or empty
        assertNotNull(hashedPassword);
        assertFalse(hashedPassword.isEmpty());
        
        // Hashed password should be different from original
        assertNotEquals(password, hashedPassword);
        
        // Password verification should work
        assertTrue(authService.checkPassword(password, hashedPassword));
        
        // Wrong password should not verify
        assertFalse(authService.checkPassword("wrongPassword", hashedPassword));
    }
    
    @Test
    public void testTokenGenerationAndVerification() {
        // Create a mock user
        com.foundit.backend.models.User user = new com.foundit.backend.models.User();
        user.setId(1);
        user.setEmail("test@srmist.edu.in");
        user.setUsername("testuser");
        
        // Generate token
        String token = authService.generateToken(user);
        
        // Token should not be null or empty
        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // Verify token
        Optional<com.foundit.backend.models.User> verifiedUser = authService.verifyToken(token);
        
        // Verification should be successful
        assertTrue(verifiedUser.isPresent());
        
        // User details should match
        com.foundit.backend.models.User returnedUser = verifiedUser.get();
        assertEquals(user.getId(), returnedUser.getId());
        assertEquals(user.getEmail(), returnedUser.getEmail());
        assertEquals(user.getUsername(), returnedUser.getUsername());
    }
    
    @Test
    public void testInvalidTokenVerification() {
        // Try to verify an invalid token
        Optional<com.foundit.backend.models.User> verifiedUser = authService.verifyToken("invalid.token.here");
        
        // Verification should fail
        assertFalse(verifiedUser.isPresent());
    }
}