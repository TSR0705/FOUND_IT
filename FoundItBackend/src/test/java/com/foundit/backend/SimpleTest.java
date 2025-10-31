package com.foundit.backend;

import com.foundit.backend.db.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SimpleTest {
    public static void main(String[] args) {
        try {
            System.out.println("Testing basic database connectivity...");
            
            // Test database connection
            Connection conn = Database.getConnection();
            System.out.println("Database connection successful!");
            
            // Test a simple query
            PreparedStatement stmt = conn.prepareStatement("SELECT 1");
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("Simple query executed successfully!");
                System.out.println("Result: " + rs.getInt(1));
            }
            
            System.out.println("Basic test completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}