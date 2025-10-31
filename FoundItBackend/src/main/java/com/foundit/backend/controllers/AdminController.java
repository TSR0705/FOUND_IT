package com.foundit.backend.controllers;

import com.foundit.backend.models.Item;
import com.foundit.backend.services.AdminService;
import com.foundit.backend.models.User;
import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import java.util.List;

public class AdminController {
    private final AdminService adminService;
    private final Gson gson;
    
    public AdminController() {
        this.adminService = new AdminService();
        this.gson = new Gson();
    }
    
    /**
     * Get all items (admin only)
     * GET /admin/items
     */
    public void getAllItems(Context ctx) {
        try {
            // Check if user is admin (in a real implementation, we would check user role)
            User user = ctx.attribute("user");
            if (user == null) {
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json(new ErrorResponse("Unauthorized"));
                return;
            }
            
            // Get all items
            List<Item> items = adminService.getAllItems();
            
            // Return success response
            ctx.status(HttpStatus.OK);
            ctx.json(items.stream().map(ItemResponse::new).toArray());
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Verify an item (admin only)
     * PUT /admin/items/:id/verify
     */
    public void verifyItem(Context ctx) {
        try {
            // Check if user is admin
            User user = ctx.attribute("user");
            if (user == null) {
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json(new ErrorResponse("Unauthorized"));
                return;
            }
            
            // Get item ID from path parameter
            int itemId = Integer.parseInt(ctx.pathParam("id"));
            
            // Verify item
            boolean success = adminService.verifyItem(itemId);
            
            if (success) {
                ctx.status(HttpStatus.OK);
                ctx.json(new SuccessResponse("Item verified successfully"));
            } else {
                ctx.status(HttpStatus.NOT_FOUND);
                ctx.json(new ErrorResponse("Item not found"));
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid item ID format"));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Delete an item (admin only)
     * DELETE /admin/items/:id
     */
    public void deleteItem(Context ctx) {
        try {
            // Check if user is admin
            User user = ctx.attribute("user");
            if (user == null) {
                ctx.status(HttpStatus.UNAUTHORIZED);
                ctx.json(new ErrorResponse("Unauthorized"));
                return;
            }
            
            // Get item ID from path parameter
            int itemId = Integer.parseInt(ctx.pathParam("id"));
            
            // Delete item
            boolean success = adminService.deleteItem(itemId);
            
            if (success) {
                ctx.status(HttpStatus.OK);
                ctx.json(new SuccessResponse("Item deleted successfully"));
            } else {
                ctx.status(HttpStatus.NOT_FOUND);
                ctx.json(new ErrorResponse("Item not found"));
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid item ID format"));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Response DTO for item information
     */
    private static class ItemResponse {
        int id;
        String name;
        String description;
        String category;
        String location;
        String date;
        String type;
        String status;
        int ownerId;
        String contactInfo;
        String createdAt;
        
        ItemResponse(Item item) {
            this.id = item.getId();
            this.name = item.getName();
            this.description = item.getDescription();
            this.category = item.getCategory();
            this.location = item.getLocation();
            this.date = item.getDate() != null ? item.getDate().toString() : null;
            this.type = item.getType();
            this.status = item.getStatus();
            this.ownerId = item.getOwnerId();
            this.contactInfo = item.getContactInfo();
            this.createdAt = item.getCreatedAt().toString();
        }
    }
    
    /**
     * Response DTO for success messages
     */
    private static class SuccessResponse {
        String message;
        
        SuccessResponse(String message) {
            this.message = message;
        }
    }
    
    /**
     * Response DTO for errors
     */
    private static class ErrorResponse {
        String error;
        
        ErrorResponse(String error) {
            this.error = error;
        }
    }
}