package com.foundit.backend.db;

import com.foundit.backend.models.Item;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemDAO {
    
    /**
     * Create a new item
     */
    public Item createItem(Item item) throws SQLException {
        String sql = "INSERT INTO items (name, description, category, location, date, type, owner_id, contact_info) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, item.getName());
            stmt.setString(2, item.getDescription());
            stmt.setString(3, item.getCategory());
            stmt.setString(4, item.getLocation());
            stmt.setDate(5, item.getDate() != null ? Date.valueOf(item.getDate()) : null);
            stmt.setString(6, item.getType());
            stmt.setInt(7, item.getOwnerId());
            stmt.setString(8, item.getContactInfo());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating item failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                    return item;
                } else {
                    throw new SQLException("Creating item failed, no ID obtained.");
                }
            }
        }
    }
    
    /**
     * Find item by ID
     */
    public Optional<Item> findById(int id) throws SQLException {
        String sql = "SELECT * FROM items WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item();
                    item.setId(rs.getInt("id"));
                    item.setName(rs.getString("name"));
                    item.setDescription(rs.getString("description"));
                    item.setCategory(rs.getString("category"));
                    item.setLocation(rs.getString("location"));
                    
                    // Handle date field
                    try {
                        Date date = rs.getDate("date");
                        if (date != null) {
                            item.setDate(date.toLocalDate());
                        }
                    } catch (Exception e) {
                        // Silently ignore date parsing errors to avoid log spam
                        // Continue without setting date
                    }
                    
                    item.setType(rs.getString("type"));
                    item.setStatus(rs.getString("status"));
                    item.setOwnerId(rs.getInt("owner_id"));
                    item.setContactInfo(rs.getString("contact_info"));
                    
                    // Handle created_at timestamp
                    try {
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        if (createdAt != null) {
                            item.setCreatedAt(createdAt.toLocalDateTime());
                        }
                    } catch (Exception e) {
                        // Silently ignore timestamp parsing errors to avoid log spam
                        // Continue without setting createdAt
                    }
                    return Optional.of(item);
                }
            }
        }
        
        return Optional.empty();
    }
    
    /**
     * Find all items (for admin)
     */
    public List<Item> findAllItems() throws SQLException {
        String sql = "SELECT * FROM items ORDER BY created_at DESC";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setDescription(rs.getString("description"));
                item.setCategory(rs.getString("category"));
                item.setLocation(rs.getString("location"));
                
                // Handle date field
                try {
                    Date date = rs.getDate("date");
                    if (date != null) {
                        item.setDate(date.toLocalDate());
                    }
                } catch (Exception e) {
                    // Silently ignore date parsing errors to avoid log spam
                    // Continue without setting date
                }
                
                item.setType(rs.getString("type"));
                item.setStatus(rs.getString("status"));
                item.setOwnerId(rs.getInt("owner_id"));
                item.setContactInfo(rs.getString("contact_info"));
                
                // Handle created_at timestamp
                try {
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        item.setCreatedAt(createdAt.toLocalDateTime());
                    }
                } catch (Exception e) {
                    // Silently ignore timestamp parsing errors to avoid log spam
                    // Continue without setting createdAt
                }
                
                items.add(item);
            }
        }
        
        return items;
    }
    
    /**
     * Find items by owner ID
     */
    public List<Item> findByOwnerId(int ownerId) throws SQLException {
        String sql = "SELECT * FROM items WHERE owner_id = ?";
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ownerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    item.setId(rs.getInt("id"));
                    item.setName(rs.getString("name"));
                    item.setDescription(rs.getString("description"));
                    item.setCategory(rs.getString("category"));
                    item.setLocation(rs.getString("location"));
                    
                    // Handle date field
                    try {
                        Date date = rs.getDate("date");
                        if (date != null) {
                            item.setDate(date.toLocalDate());
                        }
                    } catch (Exception e) {
                        // Silently ignore date parsing errors to avoid log spam
                        // Continue without setting date
                    }
                    
                    item.setType(rs.getString("type"));
                    item.setStatus(rs.getString("status"));
                    item.setOwnerId(rs.getInt("owner_id"));
                    item.setContactInfo(rs.getString("contact_info"));
                    
                    // Handle created_at timestamp
                    try {
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        if (createdAt != null) {
                            item.setCreatedAt(createdAt.toLocalDateTime());
                        }
                    } catch (Exception e) {
                        // Silently ignore timestamp parsing errors to avoid log spam
                        // Continue without setting createdAt
                    }
                    items.add(item);
                }
            }
        }
        
        return items;
    }
    
    /**
     * Search items with filters and pagination
     */
    public List<Item> searchItems(String category, String type, String location, String keyword, int limit, int offset) throws SQLException {
        return searchItems(category, type, location, keyword, null, null, limit, offset);
    }
    
    /**
     * Search items with filters, date range, and pagination
     */
    public List<Item> searchItems(String category, String type, String location, String keyword, LocalDate startDate, LocalDate endDate, int limit, int offset) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM items WHERE status = 'ACTIVE'");
        List<Object> params = new ArrayList<>();
        
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        
        if (type != null && !type.isEmpty()) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        
        if (location != null && !location.isEmpty()) {
            sql.append(" AND location LIKE ?");
            params.add("%" + location + "%");
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        // Handle date range filtering
        if (startDate != null) {
            sql.append(" AND date >= ?");
            params.add(startDate);
        }
        
        if (endDate != null) {
            sql.append(" AND date <= ?");
            params.add(endDate);
        }
        
        sql.append(" ORDER BY created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);
        
        List<Item> items = new ArrayList<>();
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    item.setId(rs.getInt("id"));
                    item.setName(rs.getString("name"));
                    item.setDescription(rs.getString("description"));
                    item.setCategory(rs.getString("category"));
                    item.setLocation(rs.getString("location"));
                    
                    // Handle date field
                    try {
                        Date date = rs.getDate("date");
                        if (date != null) {
                            item.setDate(date.toLocalDate());
                        }
                    } catch (Exception e) {
                        // Silently ignore date parsing errors to avoid log spam
                        // Continue without setting date
                    }
                    
                    item.setType(rs.getString("type"));
                    item.setStatus(rs.getString("status"));
                    item.setOwnerId(rs.getInt("owner_id"));
                    item.setContactInfo(rs.getString("contact_info"));
                    
                    // Handle created_at timestamp
                    try {
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        if (createdAt != null) {
                            item.setCreatedAt(createdAt.toLocalDateTime());
                        }
                    } catch (Exception e) {
                        // Silently ignore timestamp parsing errors to avoid log spam
                        // Continue without setting createdAt
                    }
                    
                    items.add(item);
                }
            }
        }
        
        return items;
    }
    
    /**
     * Update item status
     */
    public boolean updateItemStatus(int id, String status) throws SQLException {
        String sql = "UPDATE items SET status = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Delete an item
     */
    public boolean deleteItem(int id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Get total count of items matching filters
     */
    public int getItemCount(String category, String type, String location, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM items WHERE status = 'ACTIVE'");
        List<Object> params = new ArrayList<>();
        
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        
        if (type != null && !type.isEmpty()) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        
        if (location != null && !location.isEmpty()) {
            sql.append(" AND location LIKE ?");
            params.add("%" + location + "%");
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Find matches for a user
     */
    public List<Item> findMatchesForUser(int userId) throws SQLException {
        String sql = "SELECT i.* FROM items i " +
                     "JOIN matches m ON (m.lost_item_id = i.id OR m.found_item_id = i.id) " +
                     "JOIN items user_items ON (user_items.id = m.lost_item_id OR user_items.id = m.found_item_id) " +
                     "WHERE user_items.owner_id = ? AND i.owner_id != ? AND m.status = 'PENDING'";
        
        List<Item> matches = new ArrayList<>();
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Item item = new Item();
                    item.setId(rs.getInt("id"));
                    item.setName(rs.getString("name"));
                    item.setDescription(rs.getString("description"));
                    item.setCategory(rs.getString("category"));
                    item.setLocation(rs.getString("location"));
                    
                    // Handle date field
                    try {
                        Date date = rs.getDate("date");
                        if (date != null) {
                            item.setDate(date.toLocalDate());
                        }
                    } catch (Exception e) {
                        // Silently ignore date parsing errors to avoid log spam
                        // Continue without setting date
                    }
                    
                    item.setType(rs.getString("type"));
                    item.setStatus(rs.getString("status"));
                    item.setOwnerId(rs.getInt("owner_id"));
                    item.setContactInfo(rs.getString("contact_info"));
                    
                    // Handle created_at timestamp
                    try {
                        Timestamp createdAt = rs.getTimestamp("created_at");
                        if (createdAt != null) {
                            item.setCreatedAt(createdAt.toLocalDateTime());
                        }
                    } catch (Exception e) {
                        // Silently ignore timestamp parsing errors to avoid log spam
                        // Continue without setting createdAt
                    }
                    matches.add(item);
                }
            }
        }
        
        return matches;
    }
    
    /**
     * Get total count of items by owner ID
     */
    public int getItemCountByOwnerId(int ownerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE owner_id = ? AND status = 'ACTIVE'";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ownerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Get count of found items by owner ID
     */
    public int getFoundItemCountByOwnerId(int ownerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE owner_id = ? AND type = 'FOUND' AND status = 'ACTIVE'";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ownerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
    
    /**
     * Get count of lost items by owner ID
     */
    public int getLostItemCountByOwnerId(int ownerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE owner_id = ? AND type = 'LOST' AND status = 'ACTIVE'";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ownerId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        
        return 0;
    }
}