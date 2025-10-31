package com.foundit.backend.utils;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import java.util.Map;
import java.util.HashMap;

public class RateLimitFilter {
    private RateLimiter rateLimiter;
    
    public RateLimitFilter() {
        this.rateLimiter = RateLimiter.getInstance();
    }
    
    /**
     * Apply rate limiting to a route
     */
    public Handler limit(Handler handler) {
        return ctx -> {
            // Get client IP
            String ip = getClientIp(ctx);
            
            // Check if request is allowed
            if (rateLimiter.isAllowed(ip)) {
                // Add rate limit headers
                addRateLimitHeaders(ctx, ip);
                // Call the actual handler
                handler.handle(ctx);
            } else {
                // Rate limit exceeded
                ctx.status(HttpStatus.TOO_MANY_REQUESTS);
                ctx.header("Retry-After", String.valueOf(rateLimiter.getResetTime(ip)));
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Rate limit exceeded");
                errorResponse.put("message", "Too many requests. Please try again later.");
                errorResponse.put("retry_after", rateLimiter.getResetTime(ip));
                
                ctx.json(errorResponse);
            }
        };
    }
    
    /**
     * Get client IP address
     */
    private String getClientIp(Context ctx) {
        // Try to get IP from headers (in case of proxy)
        String ip = ctx.header("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = ctx.header("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = ctx.ip();
        }
        return ip;
    }
    
    /**
     * Add rate limit headers to response
     */
    private void addRateLimitHeaders(Context ctx, String ip) {
        ctx.header("X-RateLimit-Limit", "5");
        ctx.header("X-RateLimit-Remaining", String.valueOf(rateLimiter.getRemainingRequests(ip)));
        ctx.header("X-RateLimit-Reset", String.valueOf(rateLimiter.getResetTime(ip)));
    }
}