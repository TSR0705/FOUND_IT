package com.foundit.backend.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:foundit.db";
    private static Connection connection;

    static {
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
        }
    }

    /**
     * Gets the database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }

    /**
     * Creates the required tables if they don't exist
     * @throws SQLException if table creation fails
     */
    public static void createTables() throws SQLException {
        Connection conn = getConnection();
        
        // Create users table
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "username TEXT NOT NULL UNIQUE, " +
            "email TEXT NOT NULL UNIQUE, " +
            "password TEXT NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ");";
        
        // Create items table
        String createItemsTable = "CREATE TABLE IF NOT EXISTS items (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "description TEXT, " +
            "category TEXT, " +
            "location TEXT, " +
            "date DATE, " +
            "type TEXT NOT NULL CHECK(type IN ('LOST', 'FOUND')), " +
            "status TEXT DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE', 'MATCHED', 'RESOLVED')), " +
            "owner_id INTEGER, " +
            "contact_info TEXT, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (owner_id) REFERENCES users(id)" +
            ");";
        
        // Create matches table
        String createMatchesTable = "CREATE TABLE IF NOT EXISTS matches (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "lost_item_id INTEGER NOT NULL, " +
            "found_item_id INTEGER NOT NULL, " +
            "confidence_score REAL, " +
            "status TEXT DEFAULT 'PENDING' CHECK(status IN ('PENDING', 'ACCEPTED', 'REJECTED')), " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "FOREIGN KEY (lost_item_id) REFERENCES items(id), " +
            "FOREIGN KEY (found_item_id) REFERENCES items(id)" +
            ");";
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createItemsTable);
            stmt.execute(createMatchesTable);
            System.out.println("Tables created successfully");
        }
    }

    /**
     * Closes the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}