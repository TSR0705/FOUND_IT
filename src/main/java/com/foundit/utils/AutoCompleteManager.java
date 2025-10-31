package com.foundit.utils;

import java.util.*;
import java.util.stream.Collectors;
import com.foundit.models.Item;

/**
 * Manages auto-complete suggestions for search fields
 */
public class AutoCompleteManager {
    private Set<String> categories;
    private Set<String> locations;
    private Set<String> keywords;
    
    public AutoCompleteManager() {
        categories = new HashSet<>(Arrays.asList(
            "Electronics", "Clothing", "Books", "Documents", 
            "Keys", "Wallet/Purse", "Jewelry", "Other"
        ));
        
        locations = new HashSet<>(Arrays.asList(
            "Library", "Cafeteria", "Main Building", "Engineering Block",
            "Sports Complex", "Hostel", "Auditorium", "Parking Lot"
        ));
        
        keywords = new HashSet<>(Arrays.asList(
            "phone", "laptop", "tablet", "charger", "headphones",
            "wallet", "purse", "keys", "id card", "passport",
            "book", "notebook", "document", "jewelry", "watch"
        ));
    }
    
    /**
     * Get suggestions for a given input text
     * @param input The text to get suggestions for
     * @param fieldType The type of field (category, location, keyword)
     * @return List of suggestions
     */
    public List<String> getSuggestions(String input, String fieldType) {
        if (input == null || input.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String lowerInput = input.toLowerCase().trim();
        Set<String> sourceSet;
        
        switch (fieldType.toLowerCase()) {
            case "category":
                sourceSet = categories;
                break;
            case "location":
                sourceSet = locations;
                break;
            case "keyword":
                sourceSet = keywords;
                break;
            default:
                return new ArrayList<>();
        }
        
        return sourceSet.stream()
                .filter(item -> item.toLowerCase().contains(lowerInput))
                .sorted()
                .limit(10)
                .collect(Collectors.toList());
    }
    
    /**
     * Add a new item to the suggestion database
     * @param item The item to extract data from
     */
    public void addItemToSuggestions(Item item) {
        if (item == null) return;
        
        if (item.getCategory() != null && !item.getCategory().isEmpty()) {
            categories.add(item.getCategory());
        }
        
        if (item.getLocation() != null && !item.getLocation().isEmpty()) {
            locations.add(item.getLocation());
        }
        
        if (item.getName() != null && !item.getName().isEmpty()) {
            // Add individual words from the name
            String[] words = item.getName().toLowerCase().split("\\s+");
            for (String word : words) {
                if (word.length() > 2) { // Only add words longer than 2 characters
                    keywords.add(word);
                }
            }
        }
    }
}