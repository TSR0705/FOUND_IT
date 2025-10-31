package com.foundit.utils;

import com.foundit.models.User;

public class SessionManager {
    private static User currentUser;
    
    public static void setUser(User u) { 
        currentUser = u; 
    }
    
    public static User getUser() { 
        return currentUser; 
    }
    
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public static void logout() {
        currentUser = null;
    }
}