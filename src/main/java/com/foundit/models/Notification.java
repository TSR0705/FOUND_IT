package com.foundit.models;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private String title;
    private String message;
    private LocalDateTime timestamp;
    private int itemId; // ID of the item this notification is related to
    private boolean isRead;
    
    public Notification() {
    }
    
    public Notification(String title, String message, int itemId) {
        this.title = title;
        this.message = message;
        this.itemId = itemId;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }
    
    // Getters and setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getItemId() {
        return itemId;
    }
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    public boolean isRead() {
        return isRead;
    }
    
    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }
    
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", itemId=" + itemId +
                ", isRead=" + isRead +
                '}';
    }
}