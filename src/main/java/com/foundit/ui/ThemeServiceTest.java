package com.foundit.ui;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Test class for ThemeService functionality
 */
public class ThemeServiceTest {
    
    public static void main(String[] args) {
        System.out.println("Testing ThemeService functionality...");
        
        // Test singleton instance
        ThemeService themeService1 = ThemeService.getInstance();
        ThemeService themeService2 = ThemeService.getInstance();
        
        if (themeService1 == themeService2) {
            System.out.println("✓ Singleton pattern working correctly");
        } else {
            System.out.println("✗ Singleton pattern failed");
        }
        
        // Test initial theme
        ThemeService.Theme currentTheme = themeService1.getCurrentTheme();
        System.out.println("Current theme: " + currentTheme);
        
        // Test config file creation
        File configFile = new File("config.json");
        if (configFile.exists()) {
            System.out.println("✓ Config file exists");
            try {
                String content = new String(Files.readAllBytes(Paths.get("config.json")));
                System.out.println("Config content: " + content);
            } catch (Exception e) {
                System.out.println("✗ Error reading config file: " + e.getMessage());
            }
        } else {
            System.out.println("✗ Config file does not exist");
        }
        
        // Test theme switching
        System.out.println("Testing theme switching...");
        System.out.println("Current theme: " + themeService1.getCurrentTheme());
        
        // Switch to dark theme
        themeService1.switchTheme(ThemeService.Theme.DARK, null);
        System.out.println("After switching to DARK: " + themeService1.getCurrentTheme());
        
        // Switch to high contrast theme
        themeService1.switchTheme(ThemeService.Theme.HIGH_CONTRAST, null);
        System.out.println("After switching to HIGH_CONTRAST: " + themeService1.getCurrentTheme());
        
        // Switch back to light theme
        themeService1.switchTheme(ThemeService.Theme.LIGHT, null);
        System.out.println("After switching to LIGHT: " + themeService1.getCurrentTheme());
        
        // Test toggle functionality
        System.out.println("Testing toggle functionality...");
        System.out.println("Before toggle: " + themeService1.getCurrentTheme());
        themeService1.toggleTheme(null);
        System.out.println("After first toggle: " + themeService1.getCurrentTheme());
        themeService1.toggleTheme(null);
        System.out.println("After second toggle: " + themeService1.getCurrentTheme());
        themeService1.toggleTheme(null);
        System.out.println("After third toggle: " + themeService1.getCurrentTheme());
        
        System.out.println("ThemeService test completed.");
    }
}