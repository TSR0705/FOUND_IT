package com.foundit.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonDeserializationContext;
import com.foundit.models.User;
import com.foundit.models.Item;
import com.foundit.models.Notification;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ApiClient {
    private static final String BASE_URL = "http://localhost:7070";
    private final HttpClient httpClient;
    private final Gson gson;
    private User currentUser;
    private boolean mockMode = false;

    public ApiClient() {
        this.httpClient = HttpClient.newHttpClient();
        
        // Configure Gson with LocalDate adapter
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> {
            return json.isJsonNull() ? null : LocalDate.parse(json.getAsString());
        });
        gsonBuilder.registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> {
            return src == null ? null : new JsonPrimitive(src.toString());
        });
        
        this.gson = gsonBuilder.create();
        this.currentUser = null;
        // Check if demo mode is enabled
        this.mockMode = isDemoModeEnabled();
    }

    // User APIs (private instance methods)
    private User performLogin(String email, String password) throws IOException, InterruptedException {
        // If in mock mode, return mock user
        if (mockMode) {
            // Simple validation for demo
            if (email != null && email.contains("@srmist.edu.in") && password != null && password.length() >= 6) {
                User user = createMockUser(email, "Demo User");
                this.currentUser = user;
                return user;
            }
            return null;
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("email", email);
        requestBody.addProperty("password", password);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse the response to get token
            JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
            if (responseObject.has("token")) {
                String token = responseObject.get("token").getAsString();
                
                // Decode the JWT token to get user details
                User user = decodeJWTToken(token);
                if (user != null) {
                    user.setEmail(email);
                    user.setUsername(email.split("@")[0]);
                    this.currentUser = user;
                    return user;
                } else {
                    // Fallback: create a simple user object with the email
                    user = new User();
                    user.setEmail(email);
                    user.setUsername(email.split("@")[0]);
                    this.currentUser = user;
                    return user;
                }
            }
        }
        return null;
    }

    private boolean performRegister(String username, String email, String password) throws IOException, InterruptedException {
        // If in mock mode, simulate registration
        if (mockMode) {
            // Simple validation for demo
            if (username != null && !username.isEmpty() && 
                email != null && email.contains("@srmist.edu.in") && 
                password != null && password.length() >= 6) {
                return true; // Success
            }
            return false; // Failure
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("username", username);
        requestBody.addProperty("email", email);
        requestBody.addProperty("password", password);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        return response.statusCode() == 201;
    }

    // Item APIs (private instance methods)
    private Item[] performSearchItems(String category, String type, String location, String keyword, LocalDate startDate, LocalDate endDate, String sortBy, String sortOrder) throws IOException, InterruptedException {
        // If in mock mode, return mock items
        if (mockMode) {
            return createMockItems();
        }
        
        StringBuilder url = new StringBuilder(BASE_URL + "/items/search?");
        
        if (category != null && !category.isEmpty() && !"All Categories".equals(category)) {
            try {
                String encodedCategory = java.net.URLEncoder.encode(category, "UTF-8");
                url.append("category=").append(encodedCategory).append("&");
            } catch (java.io.UnsupportedEncodingException e) {
                // Fallback to original category if encoding fails
                url.append("category=").append(category).append("&");
            }
        }
        if (type != null && !type.isEmpty() && !"All Types".equals(type)) {
            try {
                String encodedType = java.net.URLEncoder.encode(type, "UTF-8");
                url.append("type=").append(encodedType).append("&");
            } catch (java.io.UnsupportedEncodingException e) {
                // Fallback to original type if encoding fails
                url.append("type=").append(type).append("&");
            }
        }
        if (location != null && !location.isEmpty()) {
            try {
                String encodedLocation = java.net.URLEncoder.encode(location, "UTF-8");
                url.append("location=").append(encodedLocation).append("&");
            } catch (java.io.UnsupportedEncodingException e) {
                // Fallback to original location if encoding fails
                url.append("location=").append(location).append("&");
            }
        }
        if (keyword != null && !keyword.isEmpty()) {
            try {
                String encodedKeyword = java.net.URLEncoder.encode(keyword, "UTF-8");
                url.append("keyword=").append(encodedKeyword).append("&");
            } catch (java.io.UnsupportedEncodingException e) {
                // Fallback to original keyword if encoding fails
                url.append("keyword=").append(keyword).append("&");
            }
        }
        if (startDate != null) {
            url.append("startDate=").append(startDate.toString()).append("&");
        }
        if (endDate != null) {
            url.append("endDate=").append(endDate.toString()).append("&");
        }
        if (sortBy != null && !sortBy.isEmpty()) {
            url.append("sortBy=").append(sortBy).append("&");
        }
        if (sortOrder != null && !sortOrder.isEmpty()) {
            url.append("sortOrder=").append(sortOrder).append("&");
        }
        
        // Remove trailing '&' or '?'
        String urlString = url.toString();
        if (urlString.endsWith("&") || urlString.endsWith("?")) {
            urlString = urlString.substring(0, urlString.length() - 1);
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(urlString))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse the paginated response
            JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
            if (responseObject.has("items")) {
                return gson.fromJson(responseObject.get("items"), Item[].class);
            } else {
                // If no items field, try to parse as direct array
                return gson.fromJson(response.body(), Item[].class);
            }
        }
        return new Item[0];
    }

    // Overloaded method for backward compatibility
    private Item[] performSearchItems(String category, String type, String location, String keyword) throws IOException, InterruptedException {
        return performSearchItems(category, type, location, keyword, null, null, null, null);
    }
    
    private boolean performReportItem(Item item) throws IOException, InterruptedException {
        // If in mock mode, simulate item reporting
        if (mockMode) {
            // Simple validation for demo
            if (item.getName() != null && !item.getName().isEmpty() &&
                item.getCategory() != null && !item.getCategory().isEmpty() &&
                item.getOwnerId() != null && !item.getOwnerId().isEmpty()) {
                return true; // Success
            }
            return false; // Failure
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("name", item.getName());
        requestBody.addProperty("description", item.getDescription());
        requestBody.addProperty("category", item.getCategory());
        requestBody.addProperty("location", item.getLocation());
        requestBody.addProperty("date", item.getDate() != null ? item.getDate().toString() : "");
        requestBody.addProperty("type", item.isFound() ? "FOUND" : "LOST");
        requestBody.addProperty("ownerId", item.getOwnerId());
        requestBody.addProperty("contactInfo", item.getContactInfo());
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        // Check if match was found in response
        if (response.statusCode() == 201) {
            // Parse response to check for match
            try {
                JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
                if (responseObject.has("matchFound") && responseObject.get("matchFound").getAsBoolean()) {
                    // Show match notification
                    NotificationPopup.showSuccess("🎯 Match found!", "Check your matches page.");
                }
            } catch (Exception e) {
                // Ignore parsing errors
            }
            return true;
        }
        return false;
    }

    // New method for updating an item
    private boolean performUpdateItem(Item item) throws IOException, InterruptedException {
        // If in mock mode, simulate item updating
        if (mockMode) {
            // Simple validation for demo
            if (item.getId() != null && !item.getId().isEmpty() &&
                item.getName() != null && !item.getName().isEmpty()) {
                return true; // Success
            }
            return false; // Failure
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("id", item.getId());
        requestBody.addProperty("name", item.getName());
        requestBody.addProperty("description", item.getDescription());
        requestBody.addProperty("category", item.getCategory());
        requestBody.addProperty("location", item.getLocation());
        requestBody.addProperty("date", item.getDate() != null ? item.getDate().toString() : "");
        requestBody.addProperty("type", item.isFound() ? "FOUND" : "LOST");
        requestBody.addProperty("ownerId", item.getOwnerId());
        requestBody.addProperty("contactInfo", item.getContactInfo());
        requestBody.addProperty("status", item.getStatus());
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/" + item.getId()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        return response.statusCode() == 200;
    }

    // New method for deleting an item
    private boolean performDeleteItem(String itemId) throws IOException, InterruptedException {
        // If in mock mode, simulate item deletion
        if (mockMode) {
            // Simple validation for demo
            if (itemId != null && !itemId.isEmpty()) {
                return true; // Success
            }
            return false; // Failure
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/" + itemId))
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        return response.statusCode() == 200;
    }

    // New method for getting a specific item by ID
    private Item performGetItemById(String itemId) throws IOException, InterruptedException {
        // If in mock mode, return a mock item
        if (mockMode) {
            Item[] mockItems = createMockItems();
            if (mockItems.length > 0) {
                // Return the first mock item but with the requested ID
                Item item = mockItems[0];
                item.setId(itemId);
                return item;
            }
            return null;
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/" + itemId))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Item.class);
        }
        return null;
    }

    // New method for uploading an image
    private String performUploadImage(String imagePath) throws IOException, InterruptedException {
        // If in mock mode, return a mock image URL
        if (mockMode) {
            return "http://localhost:7070/images/mock-image.jpg";
        }
        
        // Create multipart request for image upload
        Path imageFile = Paths.get(imagePath);
        String boundary = "----FoundItBoundary" + System.currentTimeMillis();
        
        // Read image file content
        byte[] fileContent = Files.readAllBytes(imageFile);
        String fileName = imageFile.getFileName().toString();
        
        // Create multipart body
        StringBuilder bodyBuilder = new StringBuilder();
        bodyBuilder.append("--").append(boundary).append("\r\n");
        bodyBuilder.append("Content-Disposition: form-data; name=\"image\"; filename=\"").append(fileName).append("\"\r\n");
        bodyBuilder.append("Content-Type: application/octet-stream\r\n\r\n");
        
        // Convert body to bytes
        byte[] bodyPrefix = bodyBuilder.toString().getBytes();
        byte[] bodySuffix = ("\r\n--" + boundary + "--\r\n").getBytes();
        
        // Combine all parts
        byte[] requestBody = new byte[bodyPrefix.length + fileContent.length + bodySuffix.length];
        System.arraycopy(bodyPrefix, 0, requestBody, 0, bodyPrefix.length);
        System.arraycopy(fileContent, 0, requestBody, bodyPrefix.length, fileContent.length);
        System.arraycopy(bodySuffix, 0, requestBody, bodyPrefix.length + fileContent.length, bodySuffix.length);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/upload/image"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse response to get image URL
            try {
                JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
                if (responseObject.has("imageUrl")) {
                    return responseObject.get("imageUrl").getAsString();
                }
            } catch (Exception e) {
                // If parsing fails, return the basic URL
                return BASE_URL + "/images/" + fileName;
            }
        }
        
        // If upload fails, return null
        return null;
    }

    // Match APIs (private instance methods)
    private Item[] performGetMatchesForUser(String userId) throws IOException, InterruptedException {
        // If in mock mode, return mock matches
        if (mockMode) {
            return createMockMatches();
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/matches/" + userId))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Item[].class);
        }
        return new Item[0];
    }

    // New method for getting suggested matches for an item
    private Item[] performGetSuggestedMatches(String itemId) throws IOException, InterruptedException {
        // If in mock mode, return mock matches
        if (mockMode) {
            return createMockMatches();
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/" + itemId + "/suggested"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Item[].class);
        }
        return new Item[0];
    }

    // Method to check for matches periodically and show notifications
    public void startMatchNotificationService(Consumer<Item[]> onMatchesFound) {
        if (currentUser == null) {
            return;
        }
        
        Thread notificationThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Check for matches every 10 seconds
                    Thread.sleep(10000);
                    
                    Item[] matches = performGetMatchesForUser(currentUser.getId());
                    if (matches.length > 0) {
                        // Show popup notification
                        NotificationPopup.showSuccess("Match Found!", 
                            "You have " + matches.length + " potential matches!");
                        
                        // Also create local notifications
                        NotificationManager notificationManager = NotificationManager.getInstance();
                        for (Item item : matches) {
                            notificationManager.createMatchNotification(item);
                        }
                        
                        // Notify the callback
                        onMatchesFound.accept(matches);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        notificationThread.setDaemon(true);
        notificationThread.start();
    }

    // New method for getting real-time notifications
    private Notification[] performGetRealTimeNotifications(String userId, LocalDateTime since) throws IOException, InterruptedException {
        // If in mock mode, return mock notifications
        if (mockMode) {
            return createMockNotifications();
        }
        
        StringBuilder url = new StringBuilder(BASE_URL + "/notifications/user/" + userId);
        if (since != null) {
            url.append("?since=").append(since.toString());
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url.toString()))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Notification[].class);
        }
        return new Notification[0];
    }

    // New static method for getting real-time notifications
    public static List<Notification> getRealTimeNotifications(String userId, LocalDateTime since) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Notification[] notifications = client.performGetRealTimeNotifications(userId, since);
            List<Notification> notificationList = new ArrayList<>();
            for (Notification notification : notifications) {
                notificationList.add(notification);
            }
            return notificationList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Method to start real-time notification service
    public void startRealTimeNotificationService(Consumer<List<com.foundit.models.Notification>> onNotifications) {
        if (currentUser == null) {
            return;
        }
        
        Thread notificationThread = new Thread(() -> {
            LocalDateTime lastCheck = LocalDateTime.now();
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    // Check for notifications every 5 seconds
                    Thread.sleep(5000);
                    
                    // Get unread notifications from local database
                    NotificationManager notificationManager = NotificationManager.getInstance();
                    List<com.foundit.models.Notification> unreadNotifications = notificationManager.getUnreadNotifications();
                    
                    if (!unreadNotifications.isEmpty()) {
                        // Notify the callback
                        onNotifications.accept(unreadNotifications);
                        
                        // Mark notifications as read
                        for (com.foundit.models.Notification notification : unreadNotifications) {
                            notificationManager.markNotificationAsRead(notification.getId());
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        notificationThread.setDaemon(true);
        notificationThread.start();
    }
    
    // Mock notifications for testing
    private Notification[] createMockNotifications() {
        Notification notification1 = new Notification();
        notification1.setId(1);
        notification1.setTitle("New Match Found!");
        notification1.setMessage("A potential match has been found for your lost item: iPhone 12");
        notification1.setTimestamp(LocalDateTime.now().minusMinutes(2));
        notification1.setItemId(1);
        notification1.setRead(false);
        
        Notification notification2 = new Notification();
        notification2.setId(2);
        notification2.setTitle("Item Claimed");
        notification2.setMessage("Someone has claimed your found item: Wallet");
        notification2.setTimestamp(LocalDateTime.now().minusMinutes(5));
        notification2.setItemId(2);
        notification2.setRead(false);
        
        return new Notification[]{notification1, notification2};
    }

    // Getters and setters
    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
    
    public boolean isMockMode() {
        return mockMode;
    }
    
    public void setMockMode(boolean mockMode) {
        this.mockMode = mockMode;
    }
    
    /**
     * Check if demo mode is enabled by checking for demo_config.properties file
     * @return true if demo mode is enabled, false otherwise
     */
    private boolean isDemoModeEnabled() {
        java.io.File demoConfig = new java.io.File("demo_config.properties");
        boolean exists = demoConfig.exists();
        if (exists) {
            try {
                java.util.Properties props = new java.util.Properties();
                props.load(new java.io.FileInputStream(demoConfig));
                String enabled = props.getProperty("demo.mode.enabled", "false");
                return "true".equalsIgnoreCase(enabled);
            } catch (Exception e) {
                System.err.println("Error reading demo config: " + e.getMessage());
                return false;
            }
        }
        return false;
    }
    
    // Mock data methods
    private User createMockUser(String email, String username) {
        User user = new User();
        user.setId("1");
        user.setEmail(email);
        user.setUsername(username);
        return user;
    }
    
    private Item[] createMockItems() {
        Item item1 = new Item();
        item1.setId("1");
        item1.setName("Lost iPhone 12");
        item1.setDescription("Black iPhone 12 lost in library");
        item1.setCategory("Electronics");
        item1.setLocation("Library");
        item1.setFound(false); // LOST
        item1.setOwnerId("1");
        item1.setContactInfo("user1@srmist.edu.in");
        
        Item item2 = new Item();
        item2.setId("2");
        item2.setName("Found Wallet");
        item2.setDescription("Brown leather wallet found near cafeteria");
        item2.setCategory("Accessories");
        item2.setLocation("Cafeteria");
        item2.setFound(true); // FOUND
        item2.setOwnerId("2");
        item2.setContactInfo("user2@srmist.edu.in");
        
        return new Item[]{item1, item2};
    }
    
    private Item[] createMockMatches() {
        Item match1 = new Item();
        match1.setId("3");
        match1.setName("Found iPhone 12");
        match1.setDescription("Black iPhone 12 found in engineering block");
        match1.setCategory("Electronics");
        match1.setLocation("Engineering Block");
        match1.setFound(true); // FOUND
        match1.setOwnerId("3");
        match1.setContactInfo("user3@srmist.edu.in");
        
        return new Item[]{match1};
    }
    
    // Static methods as per the prompt
    public static User login(String email, String password) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performLogin(email, password);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public static boolean register(String name, String email, String password) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performRegister(name, email, password);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean reportItem(Item item) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performReportItem(item);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static List<Item> searchItems(String keyword) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Item[] items = client.performSearchItems(null, null, null, keyword);
            List<Item> itemList = new ArrayList<>();
            for (Item item : items) {
                itemList.add(item);
            }
            return itemList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // New static method for updating an item
    public static boolean updateItem(Item item) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performUpdateItem(item);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // New static method for deleting an item
    public static boolean deleteItem(String itemId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performDeleteItem(itemId);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // New static method for getting a specific item by ID
    public static Item getItemById(String itemId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performGetItemById(itemId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // New static method for uploading an image
    public static String uploadImage(String imagePath) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performUploadImage(imagePath);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // New static method for getting suggested matches for an item
    public static List<Item> getSuggestedMatches(String itemId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Item[] items = client.performGetSuggestedMatches(itemId);
            List<Item> itemList = new ArrayList<>();
            for (Item item : items) {
                itemList.add(item);
            }
            return itemList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // New method for updating user profile
    private boolean performUpdateUserProfile(User user) throws IOException, InterruptedException {
        // If in mock mode, simulate profile update
        if (mockMode) {
            // Simple validation for demo
            if (user.getId() != null && !user.getId().isEmpty() &&
                user.getUsername() != null && !user.getUsername().isEmpty() &&
                user.getEmail() != null && !user.getEmail().isEmpty()) {
                // Update current user if this is the same user
                if (currentUser != null && currentUser.getId().equals(user.getId())) {
                    currentUser.setUsername(user.getUsername());
                    currentUser.setEmail(user.getEmail());
                }
                return true; // Success
            }
            return false; // Failure
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("id", user.getId());
        requestBody.addProperty("username", user.getUsername());
        requestBody.addProperty("email", user.getEmail());
        requestBody.addProperty("phoneNumber", user.getPhoneNumber());
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/users/" + user.getId()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Update current user if this is the same user
            if (currentUser != null && currentUser.getId().equals(user.getId())) {
                currentUser.setUsername(user.getUsername());
                currentUser.setEmail(user.getEmail());
            }
            return true;
        }
        return false;
    }

    // New static method for updating user profile
    public static boolean updateUserProfile(User user) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performUpdateUserProfile(user);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // New method for uploading profile picture
    private String performUploadProfilePicture(String imagePath, String userId) throws IOException, InterruptedException {
        // If in mock mode, return a mock image URL
        if (mockMode) {
            return "http://localhost:7070/images/profile-" + userId + ".jpg";
        }
        
        // Create multipart request for image upload
        Path imageFile = Paths.get(imagePath);
        String boundary = "----FoundItProfileBoundary" + System.currentTimeMillis();
        
        // Read image file content
        byte[] fileContent = Files.readAllBytes(imageFile);
        String fileName = imageFile.getFileName().toString();
        
        // Create multipart body
        StringBuilder bodyBuilder = new StringBuilder();
        bodyBuilder.append("--").append(boundary).append("\r\n");
        bodyBuilder.append("Content-Disposition: form-data; name=\"profilePicture\"; filename=\"").append(fileName).append("\"\r\n");
        bodyBuilder.append("Content-Type: application/octet-stream\r\n\r\n");
        
        // Convert body to bytes
        byte[] bodyPrefix = bodyBuilder.toString().getBytes();
        byte[] bodySuffix = ("\r\n--" + boundary + "--\r\n").getBytes();
        
        // Combine all parts
        byte[] requestBody = new byte[bodyPrefix.length + fileContent.length + bodySuffix.length];
        System.arraycopy(bodyPrefix, 0, requestBody, 0, bodyPrefix.length);
        System.arraycopy(fileContent, 0, requestBody, bodyPrefix.length, fileContent.length);
        System.arraycopy(bodySuffix, 0, requestBody, bodyPrefix.length + fileContent.length, bodySuffix.length);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/users/" + userId + "/profile-picture"))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse response to get image URL
            try {
                JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
                if (responseObject.has("profilePictureUrl")) {
                    return responseObject.get("profilePictureUrl").getAsString();
                }
            } catch (Exception e) {
                // If parsing fails, return the basic URL
                return BASE_URL + "/images/profile-" + userId + ".jpg";
            }
        }
        
        // If upload fails, return null
        return null;
    }

    // New static method for uploading profile picture
    public static String uploadProfilePicture(String imagePath, String userId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performUploadProfilePicture(imagePath, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    // Private instance method to get user reports
    private Item[] performGetUserReports(String userId) throws IOException, InterruptedException {
        // If in mock mode, return mock reports
        if (mockMode) {
            return createMockItems();
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/user/" + userId))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Item[].class);
        }
        return new Item[0];
    }
    
    // Static method to get user reports
    public static List<Item> getUserReports(String userId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Item[] items = client.performGetUserReports(userId);
            List<Item> itemList = new ArrayList<>();
            for (Item item : items) {
                itemList.add(item);
            }
            return itemList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // New private instance method to get user listings
    private Item[] performGetUserListings(String userId) throws IOException, InterruptedException {
        // If in mock mode, return mock items
        if (mockMode) {
            return createMockItems();
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/user/" + userId + "/listings"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            return gson.fromJson(response.body(), Item[].class);
        }
        return new Item[0];
    }
    
    // New static method to get user listings
    public static List<Item> getUserListings(String userId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Item[] items = client.performGetUserListings(userId);
            List<Item> itemList = new ArrayList<>();
            for (Item item : items) {
                itemList.add(item);
            }
            return itemList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Decode JWT token to extract user details
     * @param token JWT token
     * @return User object with ID, or null if decoding fails
     */
    private User decodeJWTToken(String token) {
        try {
            // Split the token into parts
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return null;
            }
            
            // Decode the payload (second part)
            String payload = parts[1];
            
            // Add padding if necessary
            switch (payload.length() % 4) {
                case 2:
                    payload += "==";
                    break;
                case 3:
                    payload += "=";
                    break;
                default:
                    break;
            }
            
            // Decode base64
            byte[] decodedBytes = java.util.Base64.getDecoder().decode(payload);
            String decodedPayload = new String(decodedBytes);
            
            // Parse JSON
            JsonObject payloadObject = JsonParser.parseString(decodedPayload).getAsJsonObject();
            
            // Extract user details
            User user = new User();
            if (payloadObject.has("sub")) {
                user.setId(payloadObject.get("sub").getAsString());
            }
            if (payloadObject.has("email")) {
                user.setEmail(payloadObject.get("email").getAsString());
            }
            if (payloadObject.has("username")) {
                user.setUsername(payloadObject.get("username").getAsString());
            }
            
            return user;
        } catch (Exception e) {
            System.err.println("Error decoding JWT token: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // New static method for advanced search
    public static List<Item> searchItemsAdvanced(String category, String type, String location, String keyword, LocalDate startDate, LocalDate endDate, String sortBy, String sortOrder) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            Item[] items = client.performSearchItems(category, type, location, keyword, startDate, endDate, sortBy, sortOrder);
            List<Item> itemList = new ArrayList<>();
            for (Item item : items) {
                itemList.add(item);
            }
            return itemList;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // New static method for getting user statistics
    private Map<String, Object> performGetUserStats(String userId) throws IOException, InterruptedException {
        // If in mock mode, return mock statistics
        if (mockMode) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalReported", 10);
            stats.put("foundItems", 4);
            stats.put("lostItems", 6);
            stats.put("matchesFound", 2);
            return stats;
        }
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/items/user/" + userId + "/stats"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            // Parse the JSON response
            JsonObject responseObject = JsonParser.parseString(response.body()).getAsJsonObject();
            Map<String, Object> stats = new HashMap<>();
            for (String key : responseObject.keySet()) {
                JsonElement value = responseObject.get(key);
                if (value.isJsonPrimitive()) {
                    JsonPrimitive primitive = value.getAsJsonPrimitive();
                    if (primitive.isNumber()) {
                        stats.put(key, primitive.getAsInt());
                    } else {
                        stats.put(key, primitive.getAsString());
                    }
                } else {
                    stats.put(key, value.toString());
                }
            }
            return stats;
        }
        return new HashMap<>();
    }
    
    // New static method for getting user statistics
    public static Map<String, Object> getUserStats(String userId) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performGetUserStats(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
    
    // New static method for changing password
    private boolean performChangePassword(String email, String currentPassword, String newPassword) throws IOException, InterruptedException {
        // If in mock mode, simulate password change
        if (mockMode) {
            // Simple validation for demo
            if (email != null && email.contains("@srmist.edu.in") && 
                currentPassword != null && !currentPassword.isEmpty() &&
                newPassword != null && newPassword.length() >= 6) {
                return true; // Success
            }
            return false; // Failure
        }
        
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("email", email);
        requestBody.addProperty("currentPassword", currentPassword);
        requestBody.addProperty("newPassword", newPassword);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/auth/change-password"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        return response.statusCode() == 200;
    }
    
    // New static method for changing password
    public static boolean changePassword(String email, String currentPassword, String newPassword) {
        try {
            ApiClient client = new ApiClient();
            // Disable mock mode for real API calls
            client.setMockMode(false);
            return client.performChangePassword(email, currentPassword, newPassword);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}