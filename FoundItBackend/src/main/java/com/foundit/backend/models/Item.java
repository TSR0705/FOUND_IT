package com.foundit.backend.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Item {
    private int id;
    private String name;
    private String description;
    private String category;
    private String location;
    private LocalDate date;
    private String type; // LOST or FOUND
    private String status; // ACTIVE, MATCHED, RESOLVED
    private int ownerId;
    private String contactInfo;
    private LocalDateTime createdAt;

    // Constructors
    public Item() {
    }

    public Item(String name, String description, String category, String location, 
                LocalDate date, String type, int ownerId, String contactInfo) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.type = type;
        this.ownerId = ownerId;
        this.contactInfo = contactInfo;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    public Item(int id, String name, String description, String category, String location, 
                LocalDate date, String type, String status, int ownerId, String contactInfo, 
                LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.location = location;
        this.date = date;
        this.type = type;
        this.status = status;
        this.ownerId = ownerId;
        this.contactInfo = contactInfo;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", date=" + date +
                ", type='" + type + '\'' +
                ", status='" + status + '\'' +
                ", ownerId=" + ownerId +
                ", contactInfo='" + contactInfo + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}