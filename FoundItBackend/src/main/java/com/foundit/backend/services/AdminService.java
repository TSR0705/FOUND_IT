package com.foundit.backend.services;

import com.foundit.backend.db.ItemDAO;
import com.foundit.backend.models.Item;
import java.sql.SQLException;
import java.util.List;

public class AdminService {
    private final ItemDAO itemDAO;
    
    public AdminService() {
        this.itemDAO = new ItemDAO();
    }
    
    /**
     * Get all items
     * @return List of all items
     * @throws AdminException if retrieval fails
     */
    public List<Item> getAllItems() throws AdminException {
        try {
            return itemDAO.findAllItems();
        } catch (SQLException e) {
            throw new AdminException("Failed to retrieve items: " + e.getMessage());
        }
    }
    
    /**
     * Verify an item
     * @param itemId The item ID to verify
     * @return true if verification was successful, false otherwise
     * @throws AdminException if verification fails
     */
    public boolean verifyItem(int itemId) throws AdminException {
        try {
            // In a real implementation, we would set a verified flag or similar
            // For now, we'll just update the status to VERIFIED
            return itemDAO.updateItemStatus(itemId, "VERIFIED");
        } catch (SQLException e) {
            throw new AdminException("Failed to verify item: " + e.getMessage());
        }
    }
    
    /**
     * Delete an item
     * @param itemId The item ID to delete
     * @return true if deletion was successful, false otherwise
     * @throws AdminException if deletion fails
     */
    public boolean deleteItem(int itemId) throws AdminException {
        try {
            return itemDAO.deleteItem(itemId);
        } catch (SQLException e) {
            throw new AdminException("Failed to delete item: " + e.getMessage());
        }
    }
    
    /**
     * Custom exception for admin service errors
     */
    public static class AdminException extends Exception {
        public AdminException(String message) {
            super(message);
        }
    }
}