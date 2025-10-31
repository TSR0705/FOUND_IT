package com.foundit.utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final String LOG_FILE = "logs/app.log";
    private static Logger instance;
    private FileWriter writer;
    
    private Logger() {
        try {
            // Create logs directory if it doesn't exist
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            
            // Create FileWriter in append mode
            writer = new FileWriter(LOG_FILE, true);
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }
    
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    public void info(String message) {
        log("INFO", message);
    }
    
    public void warn(String message) {
        log("WARN", message);
    }
    
    public void error(String message) {
        log("ERROR", message);
    }
    
    public void error(String message, Exception e) {
        log("ERROR", message + " - " + e.getMessage());
        // Also log the stack trace
        logStackTrace(e);
    }
    
    private void log(String level, String message) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String logEntry = String.format("[%s] %s: %s%n", timestamp, level, message);
            
            if (writer != null) {
                writer.write(logEntry);
                writer.flush();
            }
            
            // Also print to console for development
            System.out.print(logEntry);
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        }
    }
    
    private void logStackTrace(Exception e) {
        try {
            if (writer != null) {
                writer.write("Stack trace:\n");
                e.printStackTrace(new java.io.PrintWriter(writer));
                writer.flush();
            }
        } catch (IOException ioException) {
            System.err.println("Failed to write stack trace to log file: " + ioException.getMessage());
        }
    }
    
    public void close() {
        try {
            if (writer != null) {
                writer.close();
            }
        } catch (IOException e) {
            System.err.println("Failed to close log file: " + e.getMessage());
        }
    }
}