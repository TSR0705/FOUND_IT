package com.foundit.ui;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

/**
 * Manager for demo mode settings
 */
public class DemoModeManager {
    private static final String CONFIG_FILE = "demo_config.properties";
    private static final String DEMO_MODE_KEY = "demo.mode.enabled";
    
    private static Boolean demoModeEnabled = null;
    
    /**
     * Check if demo mode is enabled
     * @return true if demo mode is enabled, false otherwise
     */
    public static boolean isDemoModeEnabled() {
        if (demoModeEnabled == null) {
            loadDemoModeSetting();
        }
        return demoModeEnabled != null ? demoModeEnabled : false;
    }
    
    /**
     * Set demo mode enabled status
     * @param enabled true to enable demo mode, false to disable
     */
    public static void setDemoModeEnabled(boolean enabled) {
        demoModeEnabled = enabled;
        saveDemoModeSetting();
    }
    
    /**
     * Load demo mode setting from config file
     */
    private static void loadDemoModeSetting() {
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                Properties props = new Properties();
                props.load(new FileReader(configFile));
                String demoModeStr = props.getProperty(DEMO_MODE_KEY, "false");
                demoModeEnabled = Boolean.parseBoolean(demoModeStr);
            } else {
                demoModeEnabled = false;
            }
        } catch (IOException e) {
            System.err.println("Error loading demo mode setting: " + e.getMessage());
            demoModeEnabled = false;
        }
    }
    
    /**
     * Save demo mode setting to config file
     */
    private static void saveDemoModeSetting() {
        try {
            Properties props = new Properties();
            props.setProperty(DEMO_MODE_KEY, demoModeEnabled.toString());
            
            File configFile = new File(CONFIG_FILE);
            props.store(new FileWriter(configFile), "Demo Mode Configuration");
        } catch (IOException e) {
            System.err.println("Error saving demo mode setting: " + e.getMessage());
        }
    }
}