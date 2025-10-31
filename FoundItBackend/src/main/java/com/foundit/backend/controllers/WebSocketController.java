package com.foundit.backend.controllers;

import com.foundit.backend.services.NotificationService;
import io.javalin.websocket.WsConfig;
import io.javalin.websocket.WsContext;
import io.javalin.websocket.WsMessageContext;

public class WebSocketController {
    private NotificationService notificationService;
    
    public WebSocketController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    /**
     * Configure WebSocket endpoint
     */
    public void configureWebSocket(WsConfig ws) {
        ws.onConnect(ctx -> {
            System.out.println("WebSocket connection established");
            // In a real implementation, we would authenticate the user here
            // For demo, we'll just accept all connections
            ctx.send("Connected to FoundIt notification service");
        });
        
        ws.onMessage(ctx -> {
            System.out.println("WebSocket message received: " + ctx.message());
            // Handle incoming messages if needed
            handleMessage(ctx);
        });
        
        ws.onClose(ctx -> {
            System.out.println("WebSocket connection closed");
            // Clean up resources
        });
        
        ws.onError(ctx -> {
            System.err.println("WebSocket error: " + ctx.error());
        });
    }
    
    /**
     * Handle incoming WebSocket messages
     */
    private void handleMessage(WsMessageContext ctx) {
        // For demo purposes, echo messages back
        ctx.send("Echo: " + ctx.message());
    }
}