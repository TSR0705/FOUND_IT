package com.foundit.utils;

import com.foundit.models.Notification;
import java.util.List;

public class HomeControllerTest {
    public static void main(String[] args) {
        // Test the notification system
        LocalDatabaseManager dbManager = LocalDatabaseManager.getInstance();
        NotificationManager notificationManager = NotificationManager.getInstance();
        
        // Clear existing notifications for a clean test
        System.out.println("Clearing existing notifications...");
        List<Notification> existingNotifications = notificationManager.getAllNotifications();
        for (Notification n : existingNotifications) {
            // In a real implementation, we might want to delete notifications
            // For now, we'll just show them
            System.out.println("Existing notification: " + n.getTitle());
        }
        
        // Create some test notifications
        System.out.println("\nCreating test notifications...");
        Notification notification1 = notificationManager.createNotification(
            "Test Notification 1", 
            "This is a test notification message", 
            1
        );
        
        Notification notification2 = notificationManager.createNotification(
            "Test Notification 2", 
            "This is another test notification message", 
            2
        );
        
        Notification notification3 = notificationManager.createNotification(
            "Match Found!", 
            "A potential match has been found for your item: Lost Wallet", 
            3
        );
        
        System.out.println("Created notifications:");
        System.out.println("1. " + notification1.getTitle() + " - " + notification1.getMessage());
        System.out.println("2. " + notification2.getTitle() + " - " + notification2.getMessage());
        System.out.println("3. " + notification3.getTitle() + " - " + notification3.getMessage());
        
        // Retrieve all notifications
        System.out.println("\nAll notifications:");
        List<Notification> notifications = notificationManager.getAllNotifications();
        for (int i = 0; i < notifications.size(); i++) {
            Notification n = notifications.get(i);
            System.out.println((i+1) + ". " + n.getTitle() + " - " + n.getMessage() + 
                             " (Read: " + n.isRead() + ")");
        }
        
        // Retrieve unread notifications
        System.out.println("\nUnread notifications:");
        List<Notification> unreadNotifications = notificationManager.getUnreadNotifications();
        for (int i = 0; i < unreadNotifications.size(); i++) {
            Notification n = unreadNotifications.get(i);
            System.out.println((i+1) + ". " + n.getTitle() + " - " + n.getMessage());
        }
        
        System.out.println("\nTotal unread notifications: " + unreadNotifications.size());
        
        // Close the database connection
        dbManager.closeConnection();
        
        System.out.println("\nTest completed successfully!");
    }
}