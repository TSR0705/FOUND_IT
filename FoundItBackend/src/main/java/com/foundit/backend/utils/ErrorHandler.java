package com.foundit.backend.utils;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class ErrorHandler {
    
    /**
     * Return a standardized error response
     */
    public static void sendErrorResponse(Context ctx, HttpStatus status, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", status.getCode());
        errorResponse.put("message", message);
        errorResponse.put("details", new ArrayList<>());
        
        ctx.status(status);
        ctx.json(errorResponse);
    }
    
    /**
     * Return a validation error response
     */
    public static void sendValidationError(Context ctx, List<String> errors) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", HttpStatus.BAD_REQUEST.getCode());
        errorResponse.put("message", "Validation failed");
        errorResponse.put("details", errors);
        
        ctx.status(HttpStatus.BAD_REQUEST);
        ctx.json(errorResponse);
    }
    
    /**
     * Return an internal server error response
     */
    public static void sendInternalServerError(Context ctx, Exception e) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", HttpStatus.INTERNAL_SERVER_ERROR.getCode());
        errorResponse.put("message", "Internal server error");
        List<String> details = new ArrayList<>();
        details.add(e.getMessage());
        errorResponse.put("details", details);
        
        ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
        ctx.json(errorResponse);
    }
}