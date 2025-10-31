package com.foundit.ui;

import javafx.scene.Scene;

/**
 * Theme manager for switching between different themes (deprecated - use ThemeService instead)
 * @deprecated Use ThemeService for theme management
 */
@Deprecated
public class ThemeManager {
    private static final String LIGHT_THEME = "/css/styles.css";
    private static final String DARK_THEME = "/css/dark-theme.css";
    
    private static ThemeService.Theme currentTheme = ThemeService.Theme.LIGHT;
    
    /**
     * Apply the current theme to the scene
     * @param scene The scene to apply the theme to
     * @deprecated Use ThemeService.getInstance().applyTheme(scene) instead
     */
    @Deprecated
    public static void applyTheme(Scene scene) {
        ThemeService.getInstance().applyTheme(scene);
    }
    
    /**
     * Switch to the specified theme
     * @param theme The theme to switch to
     * @param scene The scene to apply the theme to
     * @deprecated Use ThemeService.getInstance().switchTheme(theme, scene) instead
     */
    @Deprecated
    public static void switchTheme(ThemeService.Theme theme, Scene scene) {
        ThemeService.getInstance().switchTheme(theme, scene);
    }
    
    /**
     * Toggle between themes
     * @param scene The scene to apply the theme to
     * @deprecated Use ThemeService.getInstance().toggleTheme(scene) instead
     */
    @Deprecated
    public static void toggleTheme(Scene scene) {
        ThemeService.getInstance().toggleTheme(scene);
    }
    
    /**
     * Get the current theme
     * @return The current theme
     * @deprecated Use ThemeService.getInstance().getCurrentTheme() instead
     */
    @Deprecated
    public static ThemeService.Theme getCurrentTheme() {
        return ThemeService.getInstance().getCurrentTheme();
    }
    
    /**
     * Check if the current theme is dark
     * @return true if the current theme is dark, false otherwise
     * @deprecated Use ThemeService.getInstance().isDarkTheme() instead
     */
    @Deprecated
    public static boolean isDarkTheme() {
        return ThemeService.getInstance().isDarkTheme();
    }
}