package com.foundit.backend.services;

import com.foundit.backend.db.ItemDAO;
import com.foundit.backend.db.MatchDao;
import com.foundit.backend.models.Item;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.List;
import java.util.ArrayList;

public class MatchService {
    private ExecutorService executorService;
    private ItemDAO itemDAO;
    private MatchDao matchDao;
    
    public MatchService() {
        this.executorService = Executors.newFixedThreadPool(5);
        this.itemDAO = new ItemDAO();
        this.matchDao = new MatchDao();
    }
    
    /**
     * Submit an item for matching
     */
    public Future<?> submitForMatching(Item item) {
        return executorService.submit(() -> {
            try {
                findAndCreateMatches(item);
            } catch (SQLException e) {
                System.err.println("Error during matching: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }
    
    /**
     * Find and create matches for an item
     */
    private void findAndCreateMatches(Item newItem) throws SQLException {
        // Get all items of opposite type
        String oppositeType = newItem.getType().equals("LOST") ? "FOUND" : "LOST";
        
        // For demo purposes, we'll do a simple matching algorithm
        // In a real implementation, this would be more sophisticated
        List<Item> potentialMatches = itemDAO.searchItems(
            newItem.getCategory(), oppositeType, "", "", 100, 0);
        
        for (Item potentialMatch : potentialMatches) {
            // Skip if same owner
            if (potentialMatch.getOwnerId() == newItem.getOwnerId()) {
                continue;
            }
            
            // Check if already matched
            // Note: This would require a method in MatchDao to check existing matches
            // For now, we'll skip this check in the demo
            
            // Calculate match confidence (simple algorithm for demo)
            double confidence = calculateMatchConfidence(newItem, potentialMatch);
            
            // Create match if confidence is high enough
            if (confidence > 0.7) {
                // Note: This would require a method in MatchDao to create matches
                // For now, we'll just log the match
                System.out.println("Potential match found between items " + 
                    newItem.getId() + " and " + potentialMatch.getId() + 
                    " with confidence " + confidence);
            }
        }
    }
    
    /**
     * Calculate match confidence between two items
     */
    private double calculateMatchConfidence(Item item1, Item item2) {
        double confidence = 0.0;
        
        // Name similarity (exact match = 0.4)
        if (item1.getName().equalsIgnoreCase(item2.getName())) {
            confidence += 0.4;
        } else if (item1.getName().toLowerCase().contains(item2.getName().toLowerCase()) ||
                   item2.getName().toLowerCase().contains(item1.getName().toLowerCase())) {
            confidence += 0.2;
        }
        
        // Category match (0.2)
        if (item1.getCategory().equalsIgnoreCase(item2.getCategory())) {
            confidence += 0.2;
        }
        
        // Location similarity (0.2)
        if (item1.getLocation().equalsIgnoreCase(item2.getLocation())) {
            confidence += 0.2;
        } else if (item1.getLocation().toLowerCase().contains(item2.getLocation().toLowerCase()) ||
                   item2.getLocation().toLowerCase().contains(item1.getLocation().toLowerCase())) {
            confidence += 0.1;
        }
        
        // Description similarity (0.2)
        if (item1.getDescription() != null && item2.getDescription() != null) {
            String desc1 = item1.getDescription().toLowerCase();
            String desc2 = item2.getDescription().toLowerCase();
            
            if (desc1.contains(desc2) || desc2.contains(desc1)) {
                confidence += 0.2;
            }
        }
        
        return Math.min(confidence, 1.0);
    }
    
    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }
}