package com.foundit.utils;

import java.io.*;
import java.util.*;
import java.nio.file.*;
import com.foundit.models.Item;

/**
 * Manages search history for the application
 */
public class SearchHistoryManager {
    private static final String HISTORY_FILE = "search_history.txt";
    private static final int MAX_HISTORY_ITEMS = 10;
    private List<String> searchHistory;
    
    public SearchHistoryManager() {
        searchHistory = new ArrayList<>();
        loadHistory();
    }
    
    /**
     * Add a search query to history
     * @param query The search query to add
     */
    public void addSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            return;
        }
        
        // Remove if already exists to avoid duplicates
        searchHistory.removeIf(q -> q.equalsIgnoreCase(query));
        
        // Add to the beginning of the list
        searchHistory.add(0, query);
        
        // Limit to MAX_HISTORY_ITEMS
        if (searchHistory.size() > MAX_HISTORY_ITEMS) {
            searchHistory = searchHistory.subList(0, MAX_HISTORY_ITEMS);
        }
        
        // Save to file
        saveHistory();
    }
    
    /**
     * Get all search history items
     * @return List of search history items
     */
    public List<String> getHistory() {
        return new ArrayList<>(searchHistory);
    }
    
    /**
     * Clear all search history
     */
    public void clearHistory() {
        searchHistory.clear();
        saveHistory();
    }
    
    /**
     * Load search history from file
     */
    private void loadHistory() {
        try {
            Path path = Paths.get(HISTORY_FILE);
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);
                searchHistory.addAll(lines);
                
                // Limit to MAX_HISTORY_ITEMS
                if (searchHistory.size() > MAX_HISTORY_ITEMS) {
                    searchHistory = searchHistory.subList(0, MAX_HISTORY_ITEMS);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading search history: " + e.getMessage());
        }
    }
    
    /**
     * Save search history to file
     */
    private void saveHistory() {
        try {
            Files.write(Paths.get(HISTORY_FILE), searchHistory);
        } catch (IOException e) {
            System.err.println("Error saving search history: " + e.getMessage());
        }
    }
}