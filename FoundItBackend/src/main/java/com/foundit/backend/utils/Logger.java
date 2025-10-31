package com.foundit.backend.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.io.File;

public class Logger {
    private static Logger instance;
    private static final String LOG_FILE = "logs/app.log";
    private static final String SQL_LOG_FILE = "logs/sql.log";
    private LogLevel level;
    private boolean debugMode;
    
    private Logger() {
        // Load configuration
        loadConfiguration();
        
        // Create logs directory if it doesn't exist
        try {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
        } catch (Exception e) {
            System.err.println("Failed to create logs directory: " + e.getMessage());
        }
    }
    
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    private void loadConfiguration() {
        try {
            File configFile = new File("config.properties");
            if (configFile.exists()) {
                Properties props = new Properties();
                props.load(new java.io.FileReader(configFile));
                
                String levelStr = props.getProperty("log.level", "INFO");
                this.level = LogLevel.valueOf(levelStr.toUpperCase());
                
                this.debugMode = Boolean.parseBoolean(props.getProperty("debug.mode", "false"));
            } else {
                // Default configuration
                this.level = LogLevel.INFO;
                this.debugMode = false;
            }
        } catch (Exception e) {
            System.err.println("Error loading logging configuration: " + e.getMessage());
            // Default configuration
            this.level = LogLevel.INFO;
            this.debugMode = false;
        }
    }
    
    public void info(String message) {
        if (level.getLogLevel() <= LogLevel.INFO.getLogLevel()) {
            log("INFO", message);
        }
    }
    
    public void warn(String message) {
        if (level.getLogLevel() <= LogLevel.WARN.getLogLevel()) {
            log("WARN", message);
        }
    }
    
    public void error(String message) {
        if (level.getLogLevel() <= LogLevel.ERROR.getLogLevel()) {
            log("ERROR", message);
        }
    }
    
    public void debug(String message) {
        if (debugMode && level.getLogLevel() <= LogLevel.DEBUG.getLogLevel()) {
            log("DEBUG", message);
        }
    }
    
    public void sql(String message) {
        if (debugMode) {
            // Log SQL queries to separate file
            try (FileWriter writer = new FileWriter(SQL_LOG_FILE, true)) {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                writer.write("[" + timestamp + "] SQL: " + message + "\n");
            } catch (IOException e) {
                System.err.println("Failed to write SQL log: " + e.getMessage());
            }
        }
    }
    
    private void log(String level, String message) {
        try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            writer.write("[" + timestamp + "] " + level + ": " + message + "\n");
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }
    
    public boolean isDebugMode() {
        return debugMode;
    }
    
    public enum LogLevel {
        DEBUG(0),
        INFO(1),
        WARN(2),
        ERROR(3);
        
        private final int logLevel;
        
        LogLevel(int logLevel) {
            this.logLevel = logLevel;
        }
        
        public int getLogLevel() {
            return logLevel;
        }
    }
}