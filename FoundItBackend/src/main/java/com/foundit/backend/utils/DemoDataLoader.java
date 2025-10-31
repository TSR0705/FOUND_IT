package com.foundit.backend.utils;

import com.foundit.backend.db.Database;
import com.foundit.backend.models.User;
import com.foundit.backend.models.Item;
import com.foundit.backend.db.UserDao;
import com.foundit.backend.db.ItemDAO;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Utility class for loading demo data into the database
 */
public class DemoDataLoader {
    
    /**
     * Load demo data from the dev_seed.sql file
     */
    public static void loadDemoData() {
        Connection conn = null;
        try {
            // Get a new database connection specifically for demo data loading
            conn = Database.getConnection();
            
            // Read and execute the seed SQL file
            String seedSql = getSeedSql();
            String[] statements = seedSql.split(";");
            
            // Disable auto-commit to handle transactions properly
            conn.setAutoCommit(false);
            
            try (Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    sql = sql.trim();
                    if (!sql.isEmpty()) {
                        try {
                            stmt.execute(sql);
                            System.out.println("Executed: " + sql.substring(0, Math.min(sql.length(), 50)) + "...");
                        } catch (SQLException e) {
                            System.err.println("Error executing SQL: " + sql + " - " + e.getMessage());
                            // Continue with other statements even if one fails
                        }
                    }
                }
                // Commit the transaction
                conn.commit();
            }
            
            System.out.println("Demo data loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading demo data: " + e.getMessage());
            e.printStackTrace();
            // Rollback transaction if there was an error
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error rolling back transaction: " + rollbackEx.getMessage());
                }
            }
        } finally {
            // Restore auto-commit mode
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("Error restoring auto-commit: " + e.getMessage());
                }
            }
        }
    }
    
    /**
     * Get the seed SQL from the dev_seed.sql file
     * @return SQL content as string
     */
    private static String getSeedSql() {
        // For simplicity, we'll return the SQL content directly
        // In a real application, you might read this from a file
        return "-- Insert sample users\n" +
               "INSERT OR IGNORE INTO users (username, email, password, created_at) VALUES \n" +
               "('john_doe', 'john.doe@srmist.edu.in', 'hashed_password_1', '2023-01-15 10:30:00'),\n" +
               "('jane_smith', 'jane.smith@srmist.edu.in', 'hashed_password_2', '2023-02-20 14:45:00'),\n" +
               "('robert_johnson', 'robert.johnson@srmist.edu.in', 'hashed_password_3', '2023-03-10 09:15:00'),\n" +
               "('emily_williams', 'emily.williams@srmist.edu.in', 'hashed_password_4', '2023-04-05 16:20:00');\n\n" +
               "-- Insert sample lost items\n" +
               "INSERT OR IGNORE INTO items (name, description, category, location, date, type, status, owner_id, contact_info, created_at) VALUES \n" +
               "('Black Wallet', 'Leather wallet with ID card and some cash', 'Wallet/Purse', 'Library', '2023-10-15', 'LOST', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-15 11:30:00'),\n" +
               "('Samsung Galaxy Buds', 'Wireless earbuds with charging case', 'Electronics', 'Cafeteria', '2023-10-18', 'LOST', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-18 13:45:00'),\n" +
               "('Calculus Textbook', 'James Stewart Calculus 8th Edition', 'Books', 'Engineering Building', '2023-10-20', 'LOST', 'ACTIVE', 3, 'robert.johnson@srmist.edu.in', '2023-10-20 15:20:00'),\n" +
               "('Silver Watch', 'Casio digital watch with black strap', 'Jewelry', 'Sports Complex', '2023-10-22', 'LOST', 'ACTIVE', 4, 'emily.williams@srmist.edu.in', '2023-10-22 10:15:00'),\n" +
               "('House Keys', 'Keychain with 3 keys and a small teddy bear', 'Keys', 'Hostel Gate', '2023-10-25', 'LOST', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-25 14:30:00');\n\n" +
               "-- Insert sample found items\n" +
               "INSERT OR IGNORE INTO items (name, description, category, location, date, type, status, owner_id, contact_info, created_at) VALUES \n" +
               "('Blue Water Bottle', 'Hydro Flask 32oz with SRM logo', 'Other', 'Main Building', '2023-10-16', 'FOUND', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-16 12:15:00'),\n" +
               "('Laptop Charger', 'Dell 65W USB-C charger', 'Electronics', 'Computer Lab', '2023-10-19', 'FOUND', 'ACTIVE', 3, 'robert.johnson@srmist.edu.in', '2023-10-19 16:40:00'),\n" +
               "('Student ID Card', 'ID card for Sarah Miller - CSE Department', 'Documents', 'Admin Block', '2023-10-21', 'FOUND', 'ACTIVE', 4, 'emily.williams@srmist.edu.in', '2023-10-21 09:30:00'),\n" +
               "('Wireless Mouse', 'Logitech MX Master 3', 'Electronics', 'Library', '2023-10-23', 'FOUND', 'ACTIVE', 1, 'john.doe@srmist.edu.in', '2023-10-23 11:20:00'),\n" +
               "('Sunglasses', 'Ray-Ban Aviators with black frame', 'Other', 'Parking Lot', '2023-10-26', 'FOUND', 'ACTIVE', 2, 'jane.smith@srmist.edu.in', '2023-10-26 17:45:00');\n";
    }
    
    /**
     * Check if demo data exists in the database
     * @return true if demo data exists, false otherwise
     */
    public static boolean isDemoDataPresent() {
        try {
            ItemDAO itemDAO = new ItemDAO();
            List<Item> items = itemDAO.findAllItems();
            return items.size() >= 10; // We have 10 demo items
        } catch (Exception e) {
            System.err.println("Error checking for demo data: " + e.getMessage());
            return false;
        }
    }
}