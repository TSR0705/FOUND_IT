package com.foundit.backend.services;

import io.javalin.websocket.WsContext;
import io.javalin.websocket.WsMessageContext;
import com.google.gson.Gson;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

public class NotificationService {
    private Map<String, List<WsContext>> userChannels;
    private Gson gson;
    
    public NotificationService() {
        this.userChannels = new ConcurrentHashMap<>();
        this.gson = new Gson();
    }
    
    /**
     * Subscribe a user to notifications
     */
    public void subscribeUser(String userId, WsContext ctx) {
        userChannels.computeIfAbsent(userId, k -> new ArrayList<>()).add(ctx);
        System.out.println("User " + userId + " subscribed to notifications");
    }
    
    /**
     * Unsubscribe a user from notifications
     */
    public void unsubscribeUser(String userId, WsContext ctx) {
        List<WsContext> channels = userChannels.get(userId);
        if (channels != null) {
            channels.remove(ctx);
            if (channels.isEmpty()) {
                userChannels.remove(userId);
            }
        }
        System.out.println("User " + userId + " unsubscribed from notifications");
    }
    
    /**
     * Send notification to a specific user
     */
    public void sendNotificationToUser(String userId, Object notification) {
        List<WsContext> channels = userChannels.get(userId);
        if (channels != null) {
            String jsonMessage = gson.toJson(notification);
            channels.forEach(ctx -> {
                try {
                    ctx.send(jsonMessage);
                } catch (Exception e) {
                    System.err.println("Error sending notification to user " + userId + ": " + e.getMessage());
                }
            });
        }
    }
    
    /**
     * Broadcast notification to all connected users
     */
    public void broadcastNotification(Object notification) {
        String jsonMessage = gson.toJson(notification);
        userChannels.values().forEach(channels -> {
            channels.forEach(ctx -> {
                try {
                    ctx.send(jsonMessage);
                } catch (Exception e) {
                    System.err.println("Error broadcasting notification: " + e.getMessage());
                }
            });
        });
    }
}