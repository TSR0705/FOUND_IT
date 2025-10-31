package com.foundit.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.scene.Scene;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Theme service for managing themes with persistence
 */
public class ThemeService {
    private static final String CONFIG_FILE = "config.json";
    private static ThemeService instance;
    private Theme currentTheme;
    private Gson gson;

    public enum Theme {
        LIGHT,
        DARK,
        HIGH_CONTRAST
    }

    private ThemeService() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        loadThemeFromConfig();
    }

    /**
     * Get the singleton instance of ThemeService
     * @return The ThemeService instance
     */
    public static synchronized ThemeService getInstance() {
        if (instance == null) {
            instance = new ThemeService();
        }
        return instance;
    }

    /**
     * Apply the current theme to the scene
     * @param scene The scene to apply the theme to (can be null)
     */
    public void applyTheme(Scene scene) {
        // If scene is null, we're just testing or saving config, so skip applying stylesheets
        if (scene == null) {
            return;
        }
        
        // Clear existing stylesheets
        scene.getStylesheets().clear();
        
        // Add the appropriate theme
        String themePath = getThemePath(currentTheme);
        if (themePath != null) {
            scene.getStylesheets().add(getClass().getResource(themePath).toExternalForm());
        }
        
        // Add validation CSS
        String validationCssPath = "/css/validation.css";
        try {
            scene.getStylesheets().add(getClass().getResource(validationCssPath).toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load validation CSS: " + e.getMessage());
        }
        
        // Add image upload CSS
        String imageUploadCssPath = "/css/image-upload.css";
        try {
            scene.getStylesheets().add(getClass().getResource(imageUploadCssPath).toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load image upload CSS: " + e.getMessage());
        }
    }

    /**
     * Switch to the specified theme
     * @param theme The theme to switch to
     * @param scene The scene to apply the theme to (can be null for testing)
     */
    public void switchTheme(Theme theme, Scene scene) {
        this.currentTheme = theme;
        applyTheme(scene);
        saveThemeToConfig();
    }

    /**
     * Toggle between available themes
     * @param scene The scene to apply the theme to (can be null for testing)
     */
    public void toggleTheme(Scene scene) {
        switch (currentTheme) {
            case LIGHT:
                currentTheme = Theme.DARK;
                break;
            case DARK:
                currentTheme = Theme.HIGH_CONTRAST;
                break;
            case HIGH_CONTRAST:
                currentTheme = Theme.LIGHT;
                break;
        }
        applyTheme(scene);
        saveThemeToConfig();
    }

    /**
     * Get the current theme
     * @return The current theme
     */
    public Theme getCurrentTheme() {
        return currentTheme;
    }

    /**
     * Check if the current theme is dark
     * @return true if the current theme is dark or high contrast, false otherwise
     */
    public boolean isDarkTheme() {
        return currentTheme == Theme.DARK || currentTheme == Theme.HIGH_CONTRAST;
    }

    /**
     * Check if the current theme is high contrast
     * @return true if the current theme is high contrast, false otherwise
     */
    public boolean isHighContrastTheme() {
        return currentTheme == Theme.HIGH_CONTRAST;
    }

    /**
     * Get the path to the theme CSS file
     * @param theme The theme
     * @return The path to the CSS file
     */
    private String getThemePath(Theme theme) {
        switch (theme) {
            case DARK:
                return "/css/dark-theme.css";
            case HIGH_CONTRAST:
                return "/css/high-contrast-theme.css";
            case LIGHT:
            default:
                return "/css/styles.css";
        }
    }

    /**
     * Save the current theme to config file
     */
    private void saveThemeToConfig() {
        try {
            Config config = new Config();
            config.theme = currentTheme.name();
            
            // Create directory if it doesn't exist
            File configFile = new File(CONFIG_FILE);
            File parentDir = configFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            // Write config to file
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                gson.toJson(config, writer);
            }
        } catch (IOException e) {
            System.err.println("Error saving theme to config: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Load theme from config file
     */
    private void loadThemeFromConfig() {
        try {
            if (Files.exists(Paths.get(CONFIG_FILE))) {
                String content = new String(Files.readAllBytes(Paths.get(CONFIG_FILE)));
                Config config = gson.fromJson(content, Config.class);
                
                if (config != null && config.theme != null) {
                    try {
                        currentTheme = Theme.valueOf(config.theme);
                    } catch (IllegalArgumentException e) {
                        // If theme is invalid, default to light
                        currentTheme = Theme.LIGHT;
                    }
                } else {
                    currentTheme = Theme.LIGHT;
                }
            } else {
                // Default to light theme if no config file exists
                currentTheme = Theme.LIGHT;
            }
        } catch (IOException e) {
            System.err.println("Error loading theme from config: " + e.getMessage());
            // Default to light theme if there's an error
            currentTheme = Theme.LIGHT;
        }
    }

    /**
     * Configuration class for JSON serialization
     */
    private static class Config {
        private String theme;
        
        public Config() {
            this.theme = Theme.LIGHT.name();
        }
        
        public String getTheme() {
            return theme;
        }
        
        public void setTheme(String theme) {
            this.theme = theme;
        }
    }
}