package com.foundit.backend.utils;

import com.foundit.backend.services.AuthService;
import com.foundit.backend.models.User;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import java.util.Optional;
import java.util.function.Function;

public class AuthFilter {
    private AuthService authService;
    
    public AuthFilter() {
        this.authService = new AuthService();
    }
    
    /**
     * Apply authentication filter to a route
     */
    public Handler protect(Function<User, Handler> handlerFunction) {
        return ctx -> {
            // Get token from Authorization header
            String authHeader = ctx.header("Authorization");
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json("{\"error\": \"Missing or invalid authorization token\"}");
                return;
            }
            
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            
            // Verify token
            Optional<User> userOpt = authService.verifyToken(token);
            
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                // Add user to context for use in handlers
                ctx.attribute("user", user);
                // Call the actual handler
                handlerFunction.apply(user).handle(ctx);
            } else {
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json("{\"error\": \"Invalid or expired token\"}");
            }
        };
    }
}