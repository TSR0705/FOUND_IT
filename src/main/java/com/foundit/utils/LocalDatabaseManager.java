package com.foundit.utils;

import com.foundit.db.NotificationDAO;
import com.foundit.models.Notification;
import java.sql.*;
import java.util.List;

public class LocalDatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:foundit_local.db";
    private static LocalDatabaseManager instance;
    private Connection connection;
    private NotificationDAO notificationDAO;
    
    private LocalDatabaseManager() {
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            connect();
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error connecting to local database: " + e.getMessage());
        }
    }
    
    public static synchronized LocalDatabaseManager getInstance() {
        if (instance == null) {
            instance = new LocalDatabaseManager();
        }
        return instance;
    }
    
    private void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
        }
    }
    
    private void initializeDatabase() throws SQLException {
        if (notificationDAO == null) {
            notificationDAO = new NotificationDAO(connection);
            notificationDAO.createTable();
        }
    }
    
    public NotificationDAO getNotificationDAO() {
        return notificationDAO;
    }
    
    /**
     * Saves a notification to the local database
     * @param notification The notification to save
     * @return The saved notification
     */
    public Notification saveNotification(Notification notification) {
        try {
            connect();
            return notificationDAO.save(notification);
        } catch (SQLException e) {
            System.err.println("Error saving notification: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Gets all notifications
     * @return List of all notifications
     */
    public List<Notification> getAllNotifications() {
        try {
            connect();
            return notificationDAO.findAll();
        } catch (SQLException e) {
            System.err.println("Error getting notifications: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Gets unread notifications
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotifications() {
        try {
            connect();
            return notificationDAO.findUnread();
        } catch (SQLException e) {
            System.err.println("Error getting unread notifications: " + e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Marks a notification as read
     * @param id The ID of the notification to mark as read
     */
    public void markNotificationAsRead(int id) {
        try {
            connect();
            notificationDAO.markAsRead(id);
        } catch (SQLException e) {
            System.err.println("Error marking notification as read: " + e.getMessage());
        }
    }
    
    /**
     * Marks all notifications as read
     */
    public void markAllNotificationsAsRead() {
        try {
            connect();
            notificationDAO.markAllAsRead();
        } catch (SQLException e) {
            System.err.println("Error marking all notifications as read: " + e.getMessage());
        }
    }
    
    /**
     * Closes the database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing local database connection: " + e.getMessage());
        }
    }
}