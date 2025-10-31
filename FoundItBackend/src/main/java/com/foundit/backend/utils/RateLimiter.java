package com.foundit.backend.utils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.time.Instant;
import java.util.List;
import java.util.ArrayList;

public class RateLimiter {
    private static RateLimiter instance;
    private final Map<String, List<Instant>> requestCounts;
    private final int maxRequests;
    private final int timeWindowSeconds;
    
    private RateLimiter() {
        this.requestCounts = new ConcurrentHashMap<>();
        this.maxRequests = 5; // Max 5 requests
        this.timeWindowSeconds = 60; // Per minute
    }
    
    public static synchronized RateLimiter getInstance() {
        if (instance == null) {
            instance = new RateLimiter();
        }
        return instance;
    }
    
    /**
     * Check if a request is allowed for the given IP
     * @param ip The client IP address
     * @return true if request is allowed, false if rate limited
     */
    public boolean isAllowed(String ip) {
        Instant now = Instant.now();
        List<Instant> timestamps = requestCounts.computeIfAbsent(ip, k -> new ArrayList<>());
        
        // Remove timestamps outside the time window
        timestamps.removeIf(timestamp -> timestamp.isBefore(now.minusSeconds(timeWindowSeconds)));
        
        // Check if we're within the limit
        if (timestamps.size() < maxRequests) {
            timestamps.add(now);
            return true;
        }
        
        return false;
    }
    
    /**
     * Get remaining requests for an IP
     * @param ip The client IP address
     * @return Number of remaining requests
     */
    public int getRemainingRequests(String ip) {
        Instant now = Instant.now();
        List<Instant> timestamps = requestCounts.getOrDefault(ip, new ArrayList<>());
        
        // Remove timestamps outside the time window
        timestamps.removeIf(timestamp -> timestamp.isBefore(now.minusSeconds(timeWindowSeconds)));
        
        return Math.max(0, maxRequests - timestamps.size());
    }
    
    /**
     * Get reset time for an IP
     * @param ip The client IP address
     * @return Time in seconds until rate limit resets
     */
    public long getResetTime(String ip) {
        Instant now = Instant.now();
        List<Instant> timestamps = requestCounts.getOrDefault(ip, new ArrayList<>());
        
        if (timestamps.isEmpty()) {
            return 0;
        }
        
        // Get the oldest timestamp
        Instant oldest = timestamps.stream().min(Instant::compareTo).orElse(now);
        Instant resetTime = oldest.plusSeconds(timeWindowSeconds);
        
        return Math.max(0, resetTime.getEpochSecond() - now.getEpochSecond());
    }
}