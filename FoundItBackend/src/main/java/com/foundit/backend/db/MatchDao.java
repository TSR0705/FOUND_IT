package com.foundit.backend.db;

import com.foundit.backend.models.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MatchDao {
    
    /**
     * Create a new match
     */
    public int createMatch(int lostItemId, int foundItemId, double confidenceScore) throws SQLException {
        String sql = "INSERT INTO matches (lost_item_id, found_item_id, confidence_score) VALUES (?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, lostItemId);
            stmt.setInt(2, foundItemId);
            stmt.setDouble(3, confidenceScore);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating match failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating match failed, no ID obtained.");
                }
            }
        }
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
                    
                    Date date = rs.getDate("date");
                    if (date != null) {
                        item.setDate(date.toLocalDate());
                    }
                    
                    item.setType(rs.getString("type"));
                    item.setStatus(rs.getString("status"));
                    item.setOwnerId(rs.getInt("owner_id"));
                    item.setContactInfo(rs.getString("contact_info"));
                    matches.add(item);
                }
            }
        }
        
        return matches;
    }
    
    /**
     * Update match status
     */
    public boolean updateMatchStatus(int matchId, String status) throws SQLException {
        String sql = "UPDATE matches SET status = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, matchId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    /**
     * Check if two items are already matched
     */
    public boolean areItemsMatched(int itemId1, int itemId2) throws SQLException {
        String sql = "SELECT COUNT(*) FROM matches WHERE " +
                     "((lost_item_id = ? AND found_item_id = ?) OR " +
                     "(lost_item_id = ? AND found_item_id = ?)) AND status = 'PENDING'";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, itemId1);
            stmt.setInt(2, itemId2);
            stmt.setInt(3, itemId2);
            stmt.setInt(4, itemId1);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        
        return false;
    }
}