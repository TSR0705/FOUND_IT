package com.foundit.ui;

import com.foundit.utils.ApiClient;
import com.foundit.models.User;
import com.foundit.models.Item;
import com.foundit.utils.NotificationPopup;

import java.time.LocalDate;

public class ApiTest {
    
    public static void main(String[] args) {
        try {
            ApiClient apiClient = new ApiClient();
            
            // Test registration
            System.out.println("Testing registration...");
            boolean registered = apiClient.register("testuser", "testuser@srmist.edu.in", "password123");
            System.out.println("Registration successful: " + registered);
            
            // Test login
            System.out.println("Testing login...");
            User user = apiClient.login("testuser@srmist.edu.in", "password123");
            if (user != null) {
                System.out.println("Login successful for user: " + user.getUsername());
                
                // Set current user
                apiClient.setCurrentUser(user);
                
                // Test item reporting
                System.out.println("Testing item reporting...");
                Item item = new Item();
                item.setName("Test Item");
                item.setDescription("This is a test item");
                item.setCategory("Electronics");
                item.setLocation("Library");
                item.setDate(LocalDate.now());
                item.setFound(false);
                item.setOwnerId(user.getId());
                item.setContactInfo("testuser@srmist.edu.in");
                
                boolean reported = apiClient.reportItem(item);
                System.out.println("Item reporting successful: " + reported);
                
                // Test item search
                System.out.println("Testing item search...");
                Item[] items = apiClient.searchItems("Electronics", "LOST", "Library", "Test");
                System.out.println("Found " + items.length + " items");
                
                // Test match notification service
                System.out.println("Starting match notification service...");
                apiClient.startMatchNotificationService(matches -> {
                    System.out.println("Found " + matches.length + " matches!");
                    NotificationPopup.showSuccess("Match Found!", "You have " + matches.length + " potential matches!");
                });
                
                System.out.println("API test completed. Match notification service running in background.");
                System.out.println("Press Enter to exit...");
                System.in.read();
            } else {
                System.out.println("Login failed");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}