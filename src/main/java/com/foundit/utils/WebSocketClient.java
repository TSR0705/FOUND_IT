package com.foundit.utils;

import com.foundit.models.Item;
import com.google.gson.Gson;
import java.net.URI;
import java.net.http.WebSocket;
import java.net.http.HttpClient;
import java.net.http.WebSocket.Listener;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.Random;

public class WebSocketClient {
    private static final String WS_URL = "ws://localhost:7000/ws";
    private WebSocket webSocket;
    private HttpClient httpClient;
    private Gson gson;
    private Consumer<Item> onMatchReceived;
    private ScheduledExecutorService demoScheduler;
    private boolean isDemoMode;
    private Random random;

    public WebSocketClient() {
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
        this.demoScheduler = Executors.newSingleThreadScheduledExecutor();
        this.random = new Random();
        this.isDemoMode = checkDemoMode();
    }

    /**
     * Connect to the WebSocket server
     */
    public void connect() {
        if (isDemoMode) {
            startDemoMode();
            return;
        }

        try {
            webSocket = httpClient.newWebSocketBuilder()
                    .buildAsync(URI.create(WS_URL), new WebSocketListener())
                    .join();
            System.out.println("Connected to WebSocket server");
        } catch (Exception e) {
            System.err.println("Failed to connect to WebSocket server: " + e.getMessage());
            // Fall back to demo mode if connection fails
            startDemoMode();
        }
    }

    /**
     * Disconnect from the WebSocket server
     */
    public void disconnect() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Client closed");
        }
        if (demoScheduler != null) {
            demoScheduler.shutdown();
        }
    }

    /**
     * Set the callback for when a match is received
     */
    public void setOnMatchReceived(Consumer<Item> onMatchReceived) {
        this.onMatchReceived = onMatchReceived;
    }

    /**
     * Check if demo mode is enabled
     */
    private boolean checkDemoMode() {
        // Check if demo config file exists
        java.io.File demoConfig = new java.io.File("demo_config.properties");
        return demoConfig.exists();
    }

    /**
     * Start demo mode with simulated match events
     */
    private void startDemoMode() {
        System.out.println("Starting WebSocket client in demo mode");
        
        // Schedule periodic match notifications for demo
        demoScheduler.scheduleAtFixedRate(this::generateDemoMatch, 15, 30, TimeUnit.SECONDS);
    }

    /**
     * Generate a demo match notification
     */
    private void generateDemoMatch() {
        if (onMatchReceived != null) {
            Item match = createDemoMatch();
            onMatchReceived.accept(match);
        }
    }

    /**
     * Create a demo match item
     */
    private Item createDemoMatch() {
        Item item = new Item();
        item.setId(String.valueOf(random.nextInt(1000)));
        item.setName(getRandomItemName());
        item.setDescription(getRandomDescription());
        item.setCategory(getRandomCategory());
        item.setLocation(getRandomLocation());
        item.setFound(true);
        item.setOwnerId(String.valueOf(random.nextInt(100)));
        item.setContactInfo("demo.user@srmist.edu.in");
        item.setStatus("MATCHED");
        return item;
    }

    private String getRandomItemName() {
        String[] names = {"iPhone 13", "Samsung Galaxy S21", "MacBook Pro", "Dell Laptop", 
                         "Nike Air Max", "Adidas Backpack", "Rolex Watch", "Ray-Ban Sunglasses"};
        return names[random.nextInt(names.length)];
    }

    private String getRandomDescription() {
        String[] descriptions = {"Recently found item matching your report", 
                                "Potential match found for your lost item",
                                "Someone found an item similar to yours",
                                "New match notification for your reported item"};
        return descriptions[random.nextInt(descriptions.length)];
    }

    private String getRandomCategory() {
        String[] categories = {"Electronics", "Clothing", "Accessories", "Books", "Documents"};
        return categories[random.nextInt(categories.length)];
    }

    private String getRandomLocation() {
        String[] locations = {"Library", "Cafeteria", "Engineering Block", "Admin Building", 
                             "Hostel", "Sports Complex", "Main Gate"};
        return locations[random.nextInt(locations.length)];
    }

    /**
     * WebSocket listener implementation
     */
    private class WebSocketListener implements Listener {
        @Override
        public void onOpen(WebSocket webSocket) {
            Listener.super.onOpen(webSocket);
            System.out.println("WebSocket connection opened");
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            System.out.println("Received WebSocket message: " + data);
            
            try {
                // Parse the incoming message as an Item
                Item match = gson.fromJson(data.toString(), Item.class);
                
                // Notify the callback
                if (onMatchReceived != null) {
                    onMatchReceived.accept(match);
                }
            } catch (Exception e) {
                System.err.println("Error parsing WebSocket message: " + e.getMessage());
            }
            
            return Listener.super.onText(webSocket, data, last);
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            System.out.println("WebSocket connection closed: " + statusCode + " - " + reason);
            return Listener.super.onClose(webSocket, statusCode, reason);
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            System.err.println("WebSocket error: " + error.getMessage());
            Listener.super.onError(webSocket, error);
        }
    }
}