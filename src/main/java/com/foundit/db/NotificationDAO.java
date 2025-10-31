package com.foundit.db;

import com.foundit.models.Notification;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    
    private final Connection connection;
    
    public NotificationDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Creates the notifications table if it doesn't exist
     * @throws SQLException if table creation fails
     */
    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS notifications (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "title TEXT NOT NULL, " +
            "message TEXT NOT NULL, " +
            "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "item_id INTEGER, " +
            "is_read BOOLEAN DEFAULT FALSE" +
            ");";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("Notifications table created successfully");
        }
    }
    
    /**
     * Saves a notification to the database
     * @param notification The notification to save
     * @return The saved notification with ID
     * @throws SQLException if database operation fails
     */
    public Notification save(Notification notification) throws SQLException {
        String sql = "INSERT INTO notifications (title, message, item_id, is_read) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, notification.getTitle());
            stmt.setString(2, notification.getMessage());
            stmt.setInt(3, notification.getItemId());
            stmt.setBoolean(4, notification.isRead());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating notification failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    notification.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating notification failed, no ID obtained.");
                }
            }
        }
        
        return notification;
    }
    
    /**
     * Finds all notifications ordered by timestamp (newest first)
     * @return List of notifications
     * @throws SQLException if database operation fails
     */
    public List<Notification> findAll() throws SQLException {
        String sql = "SELECT * FROM notifications ORDER BY timestamp DESC";
        List<Notification> notifications = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                notifications.add(extractNotificationFromResultSet(rs));
            }
        }
        
        return notifications;
    }
    
    /**
     * Finds unread notifications
     * @return List of unread notifications
     * @throws SQLException if database operation fails
     */
    public List<Notification> findUnread() throws SQLException {
        String sql = "SELECT * FROM notifications WHERE is_read = FALSE ORDER BY timestamp DESC";
        List<Notification> notifications = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                notifications.add(extractNotificationFromResultSet(rs));
            }
        }
        
        return notifications;
    }
    
    /**
     * Marks a notification as read
     * @param id The ID of the notification to mark as read
     * @throws SQLException if database operation fails
     */
    public void markAsRead(int id) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Marks all notifications as read
     * @throws SQLException if database operation fails
     */
    public void markAllAsRead() throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }
    
    /**
     * Deletes a notification by ID
     * @param id The ID of the notification to delete
     * @throws SQLException if database operation fails
     */
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM notifications WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Extracts a Notification object from a ResultSet
     * @param rs The ResultSet to extract from
     * @return Notification object
     * @throws SQLException if database operation fails
     */
    private Notification extractNotificationFromResultSet(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getInt("id"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        notification.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        notification.setItemId(rs.getInt("item_id"));
        notification.setRead(rs.getBoolean("is_read"));
        return notification;
    }
}