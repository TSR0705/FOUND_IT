package com.foundit.utils;

import com.foundit.models.Notification;

public class NotificationTest {
    public static void main(String[] args) {
        // Test the notification system
        LocalDatabaseManager dbManager = LocalDatabaseManager.getInstance();
        NotificationManager notificationManager = NotificationManager.getInstance();
        
        // Create some test notifications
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
        
        System.out.println("Created notifications:");
        System.out.println(notification1);
        System.out.println(notification2);
        
        // Retrieve all notifications
        var notifications = notificationManager.getAllNotifications();
        System.out.println("\nAll notifications:");
        for (Notification n : notifications) {
            System.out.println(n);
        }
        
        // Retrieve unread notifications
        var unreadNotifications = notificationManager.getUnreadNotifications();
        System.out.println("\nUnread notifications:");
        for (Notification n : unreadNotifications) {
            System.out.println(n);
        }
        
        // Mark first notification as read
        if (!notifications.isEmpty()) {
            notificationManager.markNotificationAsRead(notifications.get(0).getId());
            System.out.println("\nMarked first notification as read");
        }
        
        // Retrieve unread notifications again
        unreadNotifications = notificationManager.getUnreadNotifications();
        System.out.println("\nUnread notifications after marking one as read:");
        for (Notification n : unreadNotifications) {
            System.out.println(n);
        }
        
        // Mark all as read
        notificationManager.markAllNotificationsAsRead();
        System.out.println("\nMarked all notifications as read");
        
        // Retrieve unread notifications again
        unreadNotifications = notificationManager.getUnreadNotifications();
        System.out.println("\nUnread notifications after marking all as read:");
        for (Notification n : unreadNotifications) {
            System.out.println(n);
        }
        
        // Close the database connection
        dbManager.closeConnection();
    }
}