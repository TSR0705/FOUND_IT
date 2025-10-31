package com.foundit.utils;

import com.foundit.controllers.SearchItemController;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages the local watchlist for items
 */
public class WatchlistManager {
    private static WatchlistManager instance;
    private Set<String> watchedItems;

    private WatchlistManager() {
        watchedItems = new HashSet<>();
    }

    public static WatchlistManager getInstance() {
        if (instance == null) {
            instance = new WatchlistManager();
        }
        return instance;
    }

    /**
     * Add an item to the watchlist
     * @param itemId The unique identifier for the item
     */
    public void watchItem(String itemId) {
        watchedItems.add(itemId);
    }

    /**
     * Remove an item from the watchlist
     * @param itemId The unique identifier for the item
     */
    public void unwatchItem(String itemId) {
        watchedItems.remove(itemId);
    }

    /**
     * Check if an item is in the watchlist
     * @param itemId The unique identifier for the item
     * @return true if the item is watched, false otherwise
     */
    public boolean isWatched(String itemId) {
        return watchedItems.contains(itemId);
    }

    /**
     * Get the number of watched items
     * @return The count of watched items
     */
    public int getWatchedItemCount() {
        return watchedItems.size();
    }
}