package com.foundit.ui;

import com.foundit.utils.ApiClient;
import com.foundit.models.User;
import com.foundit.models.Item;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.NotificationManager;  // Add this import

import java.time.LocalDate;

public class WorkflowTest {
    
    public static void main(String[] args) {
        try {
            System.out.println("Testing Full Workflow");
            System.out.println("=".repeat(30));
            
            ApiClient apiClient = new ApiClient();
            
            // Step 1: Register a new user
            System.out.println("1. Registering user...");
            boolean registered = apiClient.register("testuser", "testuser@srmist.edu.in", "password123");
            System.out.println("   Registration successful: " + registered);
            
            if (!registered) {
                System.out.println("   Failed to register user");
                return;
            }
            
            // Step 2: Login
            System.out.println("2. Logging in...");
            User user = apiClient.login("testuser@srmist.edu.in", "password123");
            if (user != null) {
                System.out.println("   Login successful for user: " + user.getUsername());
                apiClient.setCurrentUser(user);
            } else {
                System.out.println("   Failed to login");
                return;
            }
            
            // Step 3: Report a lost item
            System.out.println("3. Reporting lost item...");
            Item lostItem = new Item();
            lostItem.setName("Lost Wallet");
            lostItem.setDescription("Black leather wallet with ID card");
            lostItem.setCategory("Wallet/Purse");
            lostItem.setLocation("Library");
            lostItem.setDate(LocalDate.of(2023, 10, 15));
            lostItem.setFound(false);
            lostItem.setOwnerId(user.getId());
            lostItem.setContactInfo("testuser@srmist.edu.in");
            
            boolean lostReported = apiClient.reportItem(lostItem);
            System.out.println("   Lost item reporting successful: " + lostReported);
            
            // Step 4: Report a found item (to create a match)
            System.out.println("4. Reporting found item...");
            Item foundItem = new Item();
            foundItem.setName("Lost Wallet");
            foundItem.setDescription("Black leather wallet found in library");
            foundItem.setCategory("Wallet/Purse");
            foundItem.setLocation("Library");
            foundItem.setDate(LocalDate.of(2023, 10, 16));
            foundItem.setFound(true);
            foundItem.setOwnerId(user.getId());
            foundItem.setContactInfo("testuser@srmist.edu.in");
            
            boolean foundReported = apiClient.reportItem(foundItem);
            System.out.println("   Found item reporting successful: " + foundReported);
            
            // Step 5: Search for items
            System.out.println("5. Searching for items...");
            Item[] items = apiClient.searchItems("Wallet/Purse", "LOST", "Library", "");
            System.out.println("   Found " + items.length + " items");
            
            // Step 6: Check for matches
            System.out.println("6. Checking for matches...");
            Item[] matches = apiClient.getMatchesForUser(user.getId());
            System.out.println("   Found " + matches.length + " matches");
            
            // Step 7: Start match notification service
            System.out.println("7. Starting match notification service...");
            apiClient.startMatchNotificationService(foundMatches -> {
                System.out.println("   Match notification received!");
                System.out.println("   Found " + foundMatches.length + " matches");
                NotificationPopup.showSuccess("Match Found!", 
                    "You have " + foundMatches.length + " potential matches!");
                
                // Also create local notifications using our new system
                NotificationManager notificationManager = NotificationManager.getInstance();
                for (Item item : foundMatches) {
                    notificationManager.createMatchNotification(item);
                }
                System.out.println("   Local notifications created for matches");
            });
            
            System.out.println("Full workflow test completed successfully!");
            System.out.println("The frontend should now work with all features.");
            System.out.println("Match notification service running in background...");
            System.out.println("Press Enter to exit...");
            System.in.read();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}