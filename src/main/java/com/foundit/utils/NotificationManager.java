package com.foundit.utils;

import com.foundit.models.Notification;
import com.foundit.models.Item;
import java.util.List;

public class NotificationManager {
    private static NotificationManager instance;
    private LocalDatabaseManager localDbManager;
    
    private NotificationManager() {
        localDbManager = LocalDatabaseManager.getInstance();
    }
    
    public static synchronized NotificationManager getInstance() {
        if (instance == null) {
            instance = new NotificationManager();
        }
        return instance;
    }
    
    /**
     * Creates a match found notification
     * @param item The item that has a match
     * @return The created notification
     */
    public Notification createMatchNotification(Item item) {
        String title = "Match Found!";
        String message = "A potential match has been found for your item: " + item.getName();
        Notification notification = new Notification(title, message, Integer.parseInt(item.getId()));
        return localDbManager.saveNotification(notification);
    }
    
    /**
     * Creates a general notification
     * @param title The title of the notification
     * @param message The message of the notification
     * @param itemId The ID of the related item (if any)
     * @return The created notification
     */
    public Notification createNotification(String title, String message, int itemId) {
        Notification notification = new Notification(title, message, itemId);
        return localDbManager.saveNotification(notification);
    }
    
    /**
     * Gets all notifications
     * @return List of all notifications
     */
    public List<Notification> getAllNotifications() {
        return localDbManager.getAllNotifications();
    }
    
    /**
     * Gets unread notifications
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotifications() {
        return localDbManager.getUnreadNotifications();
    }
    
    /**
     * Marks a notification as read
     * @param id The ID of the notification to mark as read
     */
    public void markNotificationAsRead(int id) {
        localDbManager.markNotificationAsRead(id);
    }
    
    /**
     * Marks all notifications as read
     */
    public void markAllNotificationsAsRead() {
        localDbManager.markAllNotificationsAsRead();
    }
}