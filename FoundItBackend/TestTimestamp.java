import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestTimestamp {
    public static void main(String[] args) {
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            
            // Connect to the database
            Connection conn = DriverManager.getConnection("jdbc:sqlite:foundit.db");
            
            // Query the items table
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM items LIMIT 5");
            
            System.out.println("Items in database:");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Created At: " + rs.getString("created_at"));
                
                // Try to parse the timestamp
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    System.out.println("Parsed timestamp: " + ts.toLocalDateTime());
                } else {
                    System.out.println("Timestamp is null");
                }
                System.out.println("---");
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}