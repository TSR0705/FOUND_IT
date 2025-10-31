package com.foundit.backend.controllers;

import com.foundit.backend.models.Item;
import com.foundit.backend.services.ItemService;
import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class ItemController {
    private final ItemService itemService;
    private final Gson gson;
    
    // Default pagination values
    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 100;
    
    public ItemController() {
        this.itemService = new ItemService();
        this.gson = new Gson();
    }
    
    /**
     * Handles item creation
     * POST /items
     */
    public void createItem(Context ctx) {
        try {
            // Parse request body
            CreateItemRequest request = gson.fromJson(ctx.body(), CreateItemRequest.class);
            
            // Validate request
            if (request == null || request.name == null || request.type == null || request.ownerId <= 0) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("Missing required fields: name, type, ownerId"));
                return;
            }
            
            // Parse date if provided
            LocalDate date = null;
            if (request.date != null && !request.date.isEmpty()) {
                try {
                    date = LocalDate.parse(request.date);
                } catch (DateTimeParseException e) {
                    ctx.status(HttpStatus.BAD_REQUEST);
                    ctx.json(new ErrorResponse("Invalid date format. Use YYYY-MM-DD"));
                    return;
                }
            }
            
            // Create item
            Item item = itemService.createItem(
                request.name,
                request.description,
                request.category,
                request.location,
                date,
                request.type,
                request.ownerId,
                request.contactInfo
            );
            
            // Return success response
            ctx.status(HttpStatus.CREATED);
            ctx.json(new ItemResponse(item));
        } catch (ItemService.ItemException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles item search with pagination
     * GET /items/search
     */
    public void searchItems(Context ctx) {
        try {
            // Get query parameters
            String category = ctx.queryParam("category");
            String type = ctx.queryParam("type");
            String location = ctx.queryParam("location");
            String keyword = ctx.queryParam("keyword");
            
            // Get date parameters
            LocalDate startDate = null;
            LocalDate endDate = null;
            
            String startDateStr = ctx.queryParam("startDate");
            String endDateStr = ctx.queryParam("endDate");
            
            if (startDateStr != null && !startDateStr.isEmpty()) {
                try {
                    startDate = LocalDate.parse(startDateStr);
                } catch (Exception e) {
                    ctx.status(HttpStatus.BAD_REQUEST);
                    ctx.json(new ErrorResponse("Invalid startDate format. Use YYYY-MM-DD"));
                    return;
                }
            }
            
            if (endDateStr != null && !endDateStr.isEmpty()) {
                try {
                    endDate = LocalDate.parse(endDateStr);
                } catch (Exception e) {
                    ctx.status(HttpStatus.BAD_REQUEST);
                    ctx.json(new ErrorResponse("Invalid endDate format. Use YYYY-MM-DD"));
                    return;
                }
            }
            
            // Get pagination parameters
            int limit = parseIntWithDefault(ctx.queryParam("limit"), DEFAULT_LIMIT);
            int offset = parseIntWithDefault(ctx.queryParam("offset"), 0);
            
            // Validate limit
            if (limit > MAX_LIMIT) {
                limit = MAX_LIMIT;
            }
            
            // Search items with pagination
            List<Item> items = itemService.searchItemsWithPagination(
                category, type, location, keyword, startDate, endDate, limit, offset);
            
            // Get total count for pagination info
            int totalCount = itemService.getItemCount(category, type, location, keyword);
            
            // Create paginated response
            PaginatedResponse response = new PaginatedResponse();
            response.items = items.stream().map(ItemResponse::new).toArray();
            response.totalCount = totalCount;
            response.limit = limit;
            response.offset = offset;
            response.totalPages = (int) Math.ceil((double) totalCount / limit);
            
            // Return success response
            ctx.status(HttpStatus.OK);
            ctx.json(response);
        } catch (ItemService.ItemException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles finding matches for a user
     * GET /items/matches/:userId
     */
    public void getMatches(Context ctx) {
        try {
            // Get user ID from path parameter
            int userId = Integer.parseInt(ctx.pathParam("userId"));
            
            // Get matches
            List<Item> items = itemService.findMatchesForUser(userId);
            
            // Return success response
            ctx.status(HttpStatus.OK);
            ctx.json(items.stream().map(ItemResponse::new).toArray());
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid user ID format"));
        } catch (ItemService.ItemException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles getting user statistics
     * GET /items/user/:userId/stats
     */
    public void getUserStats(Context ctx) {
        try {
            // Get user ID from path parameter
            int userId = Integer.parseInt(ctx.pathParam("userId"));
            
            // Get user statistics
            Map<String, Object> stats = itemService.getUserStatistics(userId);
            
            // Return success response
            ctx.status(HttpStatus.OK);
            ctx.json(stats);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid user ID format"));
        } catch (ItemService.ItemException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles getting items by user ID
     * GET /items/user/:userId
     */
    public void getItemsByUserId(Context ctx) {
        try {
            // Get user ID from path parameter
            int userId = Integer.parseInt(ctx.pathParam("userId"));
            System.out.println("Getting items for user ID: " + userId);
            
            // Get items
            List<Item> items = itemService.getItemsByOwnerId(userId);
            System.out.println("Found " + items.size() + " items");
            
            // Return success response
            ctx.status(HttpStatus.OK);
            ctx.json(items.stream().map(ItemResponse::new).toArray());
        } catch (NumberFormatException e) {
            System.err.println("Number format error: " + e.getMessage());
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid user ID format"));
        } catch (ItemService.ItemException e) {
            System.err.println("Item service error: " + e.getMessage());
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            System.err.println("Internal server error: " + e.getMessage());
            e.printStackTrace();
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Handles updating item status
     * PUT /items/:id/status
     */
    public void updateItemStatus(Context ctx) {
        try {
            // Get item ID from path parameter
            int itemId = Integer.parseInt(ctx.pathParam("id"));
            
            // Parse request body
            UpdateStatusRequest request = gson.fromJson(ctx.body(), UpdateStatusRequest.class);
            
            // Validate request
            if (request == null || request.status == null) {
                ctx.status(HttpStatus.BAD_REQUEST);
                ctx.json(new ErrorResponse("Missing required field: status"));
                return;
            }
            
            // Update item status
            boolean success = itemService.updateItemStatus(itemId, request.status);
            
            if (success) {
                ctx.status(HttpStatus.OK);
                ctx.json(new SuccessResponse("Item status updated successfully"));
            } else {
                ctx.status(HttpStatus.NOT_FOUND);
                ctx.json(new ErrorResponse("Item not found"));
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse("Invalid item ID format"));
        } catch (ItemService.ItemException e) {
            ctx.status(HttpStatus.BAD_REQUEST);
            ctx.json(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            ctx.json(new ErrorResponse("Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Parse integer with default value
     */
    private int parseIntWithDefault(String value, int defaultValue) {
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Request DTO for item creation
     */
    private static class CreateItemRequest {
        String name;
        String description;
        String category;
        String location;
        String date;
        String type;
        int ownerId;
        String contactInfo;
        
        public String getName() {
            return name;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getCategory() {
            return category;
        }
        
        public String getLocation() {
            return location;
        }
        
        public String getDate() {
            return date;
        }
        
        public String getType() {
            return type;
        }
        
        public int getOwnerId() {
            return ownerId;
        }
        
        public String getContactInfo() {
            return contactInfo;
        }
    }
    
    /**
     * Request DTO for status update
     */
    private static class UpdateStatusRequest {
        String status;
        
        public String getStatus() {
            return status;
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
            this.createdAt = item.getCreatedAt() != null ? item.getCreatedAt().toString() : null;
        }
        
        public int getId() {
            return id;
        }
        
        public String getName() {
            return name;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getCategory() {
            return category;
        }
        
        public String getLocation() {
            return location;
        }
        
        public String getDate() {
            return date;
        }
        
        public String getType() {
            return type;
        }
        
        public String getStatus() {
            return status;
        }
        
        public int getOwnerId() {
            return ownerId;
        }
        
        public String getContactInfo() {
            return contactInfo;
        }
        
        public String getCreatedAt() {
            return createdAt;
        }
    }
    
    /**
     * Response DTO for paginated results
     */
    private static class PaginatedResponse {
        Object[] items;
        int totalCount;
        int limit;
        int offset;
        int totalPages;
        
        public Object[] getItems() {
            return items;
        }
        
        public int getTotalCount() {
            return totalCount;
        }
        
        public int getLimit() {
            return limit;
        }
        
        public int getOffset() {
            return offset;
        }
        
        public int getTotalPages() {
            return totalPages;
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
        
        public String getMessage() {
            return message;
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
        
        public String getError() {
            return error;
        }
    }
}