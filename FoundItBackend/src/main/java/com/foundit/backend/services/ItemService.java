package com.foundit.backend.services;

import com.foundit.backend.db.ItemDAO;
import com.foundit.backend.db.UserDao;
import com.foundit.backend.models.Item;
import com.foundit.backend.models.User;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class ItemService {
    private final ItemDAO itemDAO;
    private final UserDao userDAO;
    private final String imageUploadDir = "images";
    
    public ItemService() {
        this.itemDAO = new ItemDAO();
        this.userDAO = new UserDao();
        
        // Create images directory if it doesn't exist
        try {
            Files.createDirectories(Paths.get(imageUploadDir));
        } catch (IOException e) {
            System.err.println("Failed to create images directory: " + e.getMessage());
        }
    }
    
    /**
     * Creates a new item and runs matching logic
     * @param name The item name
     * @param description The item description
     * @param category The item category
     * @param location The item location
     * @param date The item date
     * @param type The item type (LOST/FOUND)
     * @param ownerId The owner ID
     * @param contactInfo The contact information
     * @return The created item
     * @throws ItemException if item creation fails
     */
    public Item createItem(String name, String description, String category, String location, 
                          LocalDate date, String type, int ownerId, String contactInfo) throws ItemException {
        // Validate input
        if (name == null || name.trim().isEmpty()) {
            throw new ItemException("Item name is required");
        }
        
        if (type == null || (!type.equals("LOST") && !type.equals("FOUND"))) {
            throw new ItemException("Item type must be either LOST or FOUND");
        }
        
        if (ownerId <= 0) {
            throw new ItemException("Valid owner ID is required");
        }
        
        // Check if user exists
        try {
            Optional<User> user = userDAO.findById(ownerId);
            if (!user.isPresent()) {
                throw new ItemException("User with ID " + ownerId + " does not exist");
            }
        } catch (SQLException e) {
            throw new ItemException("Database error while validating user: " + e.getMessage());
        }
        
        // Create item
        Item item = new Item(name.trim(), description, category, location, date, type, ownerId, contactInfo);
        
        try {
            Item createdItem = itemDAO.createItem(item);
            
            // Run matching logic
            runMatchingLogic(createdItem);
            
            return createdItem;
        } catch (SQLException e) {
            throw new ItemException("Failed to create item: " + e.getMessage());
        }
    }
    
    /**
     * Searches items with filters and pagination
     * @param category The category to filter by (optional)
     * @param type The type to filter by (optional)
     * @param location The location to filter by (optional)
     * @param keyword The keyword to search in name/description (optional)
     * @param limit The maximum number of items to return
     * @param offset The offset for pagination
     * @return List of matching items
     * @throws ItemException if search fails
     */
    public List<Item> searchItemsWithPagination(String category, String type, String location, 
                                               String keyword, int limit, int offset) throws ItemException {
        try {
            return itemDAO.searchItems(category, type, location, keyword, null, null, limit, offset);
        } catch (SQLException e) {
            throw new ItemException("Failed to search items: " + e.getMessage());
        }
    }
    
    /**
     * Searches items with filters, date range, and pagination
     * @param category The category to filter by (optional)
     * @param type The type to filter by (optional)
     * @param location The location to filter by (optional)
     * @param keyword The keyword to search in name/description (optional)
     * @param startDate The start date to filter by (optional)
     * @param endDate The end date to filter by (optional)
     * @param limit The maximum number of items to return
     * @param offset The offset for pagination
     * @return List of matching items
     * @throws ItemException if search fails
     */
    public List<Item> searchItemsWithPagination(String category, String type, String location, 
                                               String keyword, LocalDate startDate, LocalDate endDate,
                                               int limit, int offset) throws ItemException {
        try {
            return itemDAO.searchItems(category, type, location, keyword, startDate, endDate, limit, offset);
        } catch (SQLException e) {
            throw new ItemException("Failed to search items: " + e.getMessage());
        }
    }
    
    /**
     * Gets the total count of items matching the filters
     * @param category The category to filter by (optional)
     * @param type The type to filter by (optional)
     * @param location The location to filter by (optional)
     * @param keyword The keyword to search in name/description (optional)
     * @return Total count of matching items
     * @throws ItemException if count fails
     */
    public int getItemCount(String category, String type, String location, String keyword) throws ItemException {
        try {
            return itemDAO.getItemCount(category, type, location, keyword);
        } catch (SQLException e) {
            throw new ItemException("Failed to count items: " + e.getMessage());
        }
    }
    
    /**
     * Finds matches for a user
     * @param userId The user ID to find matches for
     * @return List of matched items
     * @throws ItemException if finding matches fails
     */
    public List<Item> findMatchesForUser(int userId) throws ItemException {
        try {
            return itemDAO.findMatchesForUser(userId);
        } catch (SQLException e) {
            throw new ItemException("Failed to find matches: " + e.getMessage());
        }
    }
    
    /**
     * Gets items by owner ID
     * @param ownerId The owner ID
     * @return List of items owned by the user
     * @throws ItemException if retrieval fails
     */
    public List<Item> getItemsByOwnerId(int ownerId) throws ItemException {
        try {
            List<Item> items = itemDAO.findByOwnerId(ownerId);
            System.out.println("Retrieved " + items.size() + " items for owner ID " + ownerId);
            return items;
        } catch (SQLException e) {
            System.err.println("SQL Error in getItemsByOwnerId: " + e.getMessage());
            e.printStackTrace();
            throw new ItemException("Failed to retrieve items: " + e.getMessage());
        }
    }
    
    /**
     * Updates an item's status
     * @param itemId The item ID to update
     * @param status The new status
     * @return true if update was successful, false otherwise
     * @throws ItemException if updating status fails
     */
    public boolean updateItemStatus(int itemId, String status) throws ItemException {
        // Validate status
        if (status == null || (!status.equals("ACTIVE") && !status.equals("MATCHED") && !status.equals("RESOLVED"))) {
            throw new ItemException("Invalid status. Must be ACTIVE, MATCHED, or RESOLVED");
        }
        
        try {
            return itemDAO.updateItemStatus(itemId, status);
        } catch (SQLException e) {
            throw new ItemException("Failed to update item status: " + e.getMessage());
        }
    }
    
    /**
     * Saves an uploaded image file
     * @param imageData The image data as byte array
     * @param originalFilename The original filename
     * @return The path to the saved image
     * @throws ItemException if saving fails
     */
    public String saveItemImage(byte[] imageData, String originalFilename) throws ItemException {
        try {
            // Generate unique filename
            String fileExtension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            
            // Validate file type
            if (!isValidImageType(fileExtension)) {
                throw new ItemException("Invalid image type. Only JPG, PNG, and GIF are allowed.");
            }
            
            // Validate file size (max 5MB)
            if (imageData.length > 5 * 1024 * 1024) {
                throw new ItemException("Image file too large. Maximum size is 5MB.");
            }
            
            // Save file
            Path filePath = Paths.get(imageUploadDir, uniqueFilename);
            Files.write(filePath, imageData);
            
            return "/images/" + uniqueFilename;
        } catch (IOException e) {
            throw new ItemException("Failed to save image: " + e.getMessage());
        }
    }
    
    /**
     * Gets file extension from filename
     */
    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int lastDotIndex = filename.lastIndexOf('.');
        return (lastDotIndex > 0) ? filename.substring(lastDotIndex).toLowerCase() : "";
    }
    
    /**
     * Validates if file extension is a supported image type
     */
    private boolean isValidImageType(String fileExtension) {
        return fileExtension.equals(".jpg") || fileExtension.equals(".jpeg") || 
               fileExtension.equals(".png") || fileExtension.equals(".gif");
    }
    
    /**
     * Runs matching logic for a newly created item
     * @param newItem The newly created item
     */
    private void runMatchingLogic(Item newItem) {
        try {
            // Look for items with opposite type
            List<Item> potentialMatches = itemDAO.searchItems(
                null, // category - we'll filter manually for scoring
                newItem.getType().equals("LOST") ? "FOUND" : "LOST", 
                null, // location - we'll filter manually for scoring
                null, // keyword - we'll filter manually for scoring
                100, // limit
                0 // offset
            );
            
            // Score each potential match
            Item bestMatch = null;
            double bestScore = 0.0;
            
            for (Item potentialMatch : potentialMatches) {
                // Skip same owner
                if (potentialMatch.getOwnerId() == newItem.getOwnerId()) {
                    continue;
                }
                
                double score = calculateMatchScore(newItem, potentialMatch);
                if (score >= 0.8 && score > bestScore) {
                    bestScore = score;
                    bestMatch = potentialMatch;
                }
            }
            
            // If we found a match with score >= 0.8, mark both items as MATCHED
            if (bestMatch != null) {
                itemDAO.updateItemStatus(newItem.getId(), "MATCHED");
                itemDAO.updateItemStatus(bestMatch.getId(), "MATCHED");
                
                // In a real application, we would notify the frontend here
                // For now, we'll just log the match
                System.out.println("Match found! Item " + newItem.getId() + " matches with Item " + bestMatch.getId() + 
                    " (Score: " + String.format("%.2f", bestScore) + ")");
            }
        } catch (SQLException e) {
            // Log error but don't fail the item creation
            System.err.println("Warning: Failed to run matching logic for item " + newItem.getId() + ": " + e.getMessage());
        }
    }
    
    /**
     * Calculates the match score between two items
     * @param item1 First item
     * @param item2 Second item
     * @return Match score between 0.0 and 1.0
     */
    private double calculateMatchScore(Item item1, Item item2) {
        double score = 0.0;
        
        // Category match = 0.5
        if (item1.getCategory() != null && item2.getCategory() != null && 
            item1.getCategory().equalsIgnoreCase(item2.getCategory())) {
            score += 0.5;
        }
        
        // Location match = 0.3
        if (item1.getLocation() != null && item2.getLocation() != null && 
            item1.getLocation().equalsIgnoreCase(item2.getLocation())) {
            score += 0.3;
        }
        
        // Date ±3 days = 0.2
        if (item1.getDate() != null && item2.getDate() != null) {
            long daysBetween = Math.abs(ChronoUnit.DAYS.between(item1.getDate(), item2.getDate()));
            if (daysBetween <= 3) {
                score += 0.2;
            }
        }
        
        return score;
    }
    
    /**
     * Gets user statistics
     * @param userId The user ID to get statistics for
     * @return Map of statistics
     * @throws ItemException if getting statistics fails
     */
    public Map<String, Object> getUserStatistics(int userId) throws ItemException {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // Get total items reported by user
            int totalReported = itemDAO.getItemCountByOwnerId(userId);
            stats.put("totalReported", totalReported);
            
            // Get found items
            int foundItems = itemDAO.getFoundItemCountByOwnerId(userId);
            stats.put("foundItems", foundItems);
            
            // Get lost items
            int lostItems = itemDAO.getLostItemCountByOwnerId(userId);
            stats.put("lostItems", lostItems);
            
            // Get matches for user
            List<Item> matches = findMatchesForUser(userId);
            stats.put("matchesFound", matches.size());
            
            return stats;
        } catch (SQLException e) {
            throw new ItemException("Failed to get user statistics: " + e.getMessage());
        }
    }
    
    /**
     * Custom exception for item service errors
     */
    public static class ItemException extends Exception {
        public ItemException(String message) {
            super(message);
        }
    }
}