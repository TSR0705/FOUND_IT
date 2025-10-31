package com.foundit.backend;

import com.foundit.backend.controllers.AuthController;
import com.foundit.backend.controllers.ItemController;
import com.foundit.backend.controllers.AdminController;
import com.foundit.backend.db.Database;
import com.foundit.backend.utils.DemoDataLoader;
import com.foundit.backend.utils.RateLimitFilter;
import io.javalin.Javalin;
import io.javalin.http.HttpStatus;
import io.javalin.json.JavalinJackson;
import java.sql.SQLException;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Main {
    private static final int PORT = 7070;
    
    public static void main(String[] args) {
        System.out.println("FoundIt Backend - Starting server...");
        
        try {
            // Initialize database
            System.out.println("Connecting to database...");
            Database.createTables();
            System.out.println("Database setup completed successfully!");
            
            // Check if demo mode is enabled
            if (isDemoModeEnabled()) {
                System.out.println("Demo mode enabled - loading demo data...");
                DemoDataLoader.loadDemoData();
            }
            
            // Create rate limiter
            RateLimitFilter rateLimiter = new RateLimitFilter();
            
            // Create Javalin app without static file serving to avoid issues
            Javalin app = Javalin.create(config -> {
                // Configure Jackson for JSON serialization
                ObjectMapper objectMapper = new ObjectMapper();
                config.jsonMapper(new JavalinJackson(objectMapper));
                // Enable CORS for frontend communication
                config.plugins.enableCors(cors -> cors.add(it -> it.anyHost()));
            }).start(PORT);
            
            System.out.println("Server started on port " + PORT);
            
            // Create controllers
            AuthController authController = new AuthController();
            ItemController itemController = new ItemController();
            AdminController adminController = new AdminController();
            
            // Register authentication routes with rate limiting
            app.post("/auth/register", rateLimiter.limit(authController::register));
            app.post("/auth/login", rateLimiter.limit(authController::login));
            app.put("/auth/change-password", rateLimiter.limit(authController::changePassword));
            
            // Register item routes with rate limiting
            app.post("/items", rateLimiter.limit(itemController::createItem));
            app.get("/items/search", itemController::searchItems);
            app.get("/items/matches/{userId}", itemController::getMatches);
            app.get("/items/user/{userId}", itemController::getItemsByUserId);
            app.get("/items/user/{userId}/stats", itemController::getUserStats);
            app.put("/items/{id}/status", itemController::updateItemStatus);
            
            // Register admin routes
            app.get("/admin/items", adminController::getAllItems);
            app.put("/admin/items/{id}/verify", adminController::verifyItem);
            app.delete("/admin/items/{id}", adminController::deleteItem);
            
            // Register WebSocket endpoint
            // Note: WebSocket connections are not rate limited in this implementation
            app.ws("/ws/notifications", ws -> {
                // WebSocket handling
                ws.onConnect(ctx -> {
                    System.out.println("WebSocket connection established");
                    ctx.send("Connected to FoundIt notification service");
                });
                
                ws.onMessage(ctx -> {
                    System.out.println("WebSocket message received: " + ctx.message());
                    // Echo messages back for demo
                    ctx.send("Echo: " + ctx.message());
                });
                
                ws.onClose(ctx -> {
                    System.out.println("WebSocket connection closed");
                });
                
                ws.onError(ctx -> {
                    System.err.println("WebSocket error: " + ctx.error());
                });
            });
            
            // Root endpoint
            app.get("/", ctx -> {
                ctx.status(HttpStatus.OK);
                ctx.result("FoundIt Backend Server is running. Available endpoints: /health, /auth/register, /auth/login, /items, etc.");
            });
            
            // Health check endpoint
            app.get("/health", ctx -> {
                try {
                    // Check database connectivity
                    Connection conn = Database.getConnection();
                    PreparedStatement stmt = conn.prepareStatement("SELECT 1");
                    ResultSet rs = stmt.executeQuery();
                    boolean dbOk = rs.next();
                    
                    Map<String, Object> health = new HashMap<>();
                    health.put("status", "OK");
                    health.put("database", dbOk ? "OK" : "ERROR");
                    health.put("timestamp", System.currentTimeMillis());
                    
                    ctx.status(HttpStatus.OK);
                    ctx.json(health);
                } catch (SQLException e) {
                    Map<String, Object> health = new HashMap<>();
                    health.put("status", "ERROR");
                    health.put("database", "ERROR");
                    health.put("error", e.getMessage());
                    health.put("timestamp", System.currentTimeMillis());
                    
                    ctx.status(HttpStatus.SERVICE_UNAVAILABLE);
                    ctx.json(health);
                }
            });
            
            // Metrics endpoint
            app.get("/metrics", ctx -> {
                try {
                    Connection conn = Database.getConnection();
                    
                    // Get items count
                    PreparedStatement itemsStmt = conn.prepareStatement("SELECT COUNT(*) FROM items");
                    ResultSet itemsRs = itemsStmt.executeQuery();
                    int itemsCount = itemsRs.next() ? itemsRs.getInt(1) : 0;
                    
                    // Get matches count
                    PreparedStatement matchesStmt = conn.prepareStatement("SELECT COUNT(*) FROM matches");
                    ResultSet matchesRs = matchesStmt.executeQuery();
                    int matchesCount = matchesRs.next() ? matchesRs.getInt(1) : 0;
                    
                    Map<String, Object> metrics = new HashMap<>();
                    metrics.put("items_count", itemsCount);
                    metrics.put("matches_count", matchesCount);
                    metrics.put("timestamp", System.currentTimeMillis());
                    
                    ctx.status(HttpStatus.OK);
                    ctx.json(metrics);
                } catch (SQLException e) {
                    ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
                    ctx.json("{\"error\": \"Failed to retrieve metrics: " + e.getMessage() + "\"}");
                }
            });
            
            System.out.println("Authentication endpoints registered:");
            System.out.println("POST /auth/register (rate limited)");
            System.out.println("POST /auth/login (rate limited)");
            System.out.println("");
            System.out.println("Item endpoints registered:");
            System.out.println("POST /items (rate limited)");
            System.out.println("GET /items/search");
            System.out.println("GET /items/matches/{userId}");
            System.out.println("GET /items/user/{userId}");
            System.out.println("PUT /items/{id}/status");
            System.out.println("");
            System.out.println("Admin endpoints registered:");
            System.out.println("GET /admin/items");
            System.out.println("PUT /admin/items/{id}/verify");
            System.out.println("DELETE /admin/items/{id}");
            System.out.println("");
            System.out.println("WebSocket endpoint:");
            System.out.println("WS /ws/notifications");
            System.out.println("");
            System.out.println("Health endpoints:");
            System.out.println("GET /health");
            System.out.println("GET /metrics");
            System.out.println("");
            System.out.println("✅ FoundIt Backend running at http://localhost:" + PORT);
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Check if demo mode is enabled by checking for demo_config.properties file
     * @return true if demo mode is enabled, false otherwise
     */
    private static boolean isDemoModeEnabled() {
        File demoConfig = new File("../demo_config.properties");
        return demoConfig.exists();
    }
}