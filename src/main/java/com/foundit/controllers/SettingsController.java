package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Button;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.ui.DemoModeManager;
import com.foundit.ui.ThemeService;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.io.FileOutputStream;
import java.io.FileInputStream;

public class SettingsController {

    @FXML
    private CheckBox demoModeCheckBox;

    @FXML
    private CheckBox darkThemeCheckBox;

    @FXML
    private CheckBox notificationsCheckBox;

    @FXML
    private Button exportButton;

    @FXML
    private Button saveButton;

    @FXML
    private Button backButton;

    private Properties settings;

    @FXML
    private void initialize() {
        // Initialize settings
        settings = new Properties();
        loadSettings();
        
        // Load current demo mode setting
        demoModeCheckBox.setSelected(DemoModeManager.isDemoModeEnabled());
        
        // Load current theme setting
        darkThemeCheckBox.setSelected(ThemeService.getInstance().getCurrentTheme() == ThemeService.Theme.DARK);
        
        // Load current notification setting
        notificationsCheckBox.setSelected(Boolean.parseBoolean(settings.getProperty("notifications_enabled", "true")));
    }

    @FXML
    private void handleSave() {
        // Save the demo mode setting
        boolean demoModeEnabled = demoModeCheckBox.isSelected();
        DemoModeManager.setDemoModeEnabled(demoModeEnabled);
        
        // Save the theme setting
        boolean darkThemeEnabled = darkThemeCheckBox.isSelected();
        settings.setProperty("dark_theme_enabled", String.valueOf(darkThemeEnabled));
        
        // Save the notification setting
        boolean notificationsEnabled = notificationsCheckBox.isSelected();
        settings.setProperty("notifications_enabled", String.valueOf(notificationsEnabled));
        
        // Save settings to file
        saveSettings();
        
        // Show success notification
        NotificationPopup.showSuccess("Settings Saved", 
            "Settings saved successfully. Some changes may require a restart.");
        
        System.out.println("Settings saved:");
        System.out.println("- Demo mode: " + demoModeEnabled);
        System.out.println("- Dark theme: " + darkThemeEnabled);
        System.out.println("- Notifications: " + notificationsEnabled);
    }

    @FXML
    private void handleExport() {
        // Export user listings to CSV
        exportListingsToCSV();
    }

    @FXML
    private void handleBack() {
        // Go back to home screen
        Main.getSceneManager().switchToHome();
    }

    private void loadSettings() {
        File settingsFile = new File("app_settings.properties");
        if (settingsFile.exists()) {
            try (FileInputStream in = new FileInputStream(settingsFile)) {
                settings.load(in);
            } catch (IOException e) {
                System.err.println("Failed to load settings: " + e.getMessage());
            }
        }
    }

    private void saveSettings() {
        try (FileOutputStream out = new FileOutputStream("app_settings.properties")) {
            settings.store(out, "FoundIt Application Settings");
        } catch (IOException e) {
            NotificationPopup.showError("Save Failed", 
                "Failed to save settings: " + e.getMessage());
            System.err.println("Failed to save settings: " + e.getMessage());
        }
    }

    private void exportListingsToCSV() {
        try {
            // Create exports directory if it doesn't exist
            File exportsDir = new File("exports");
            if (!exportsDir.exists()) {
                exportsDir.mkdirs();
            }
            
            // Create filename with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "exports/my_listings_" + timestamp + ".csv";
            
            // Create CSV file
            File csvFile = new File(filename);
            try (FileWriter writer = new FileWriter(csvFile)) {
                // Write CSV header
                writer.append("ID,Name,Category,Location,Type,Description,Date,Created At\n");
                
                // In a real implementation, we would fetch the user's actual listings
                // For prototype, we'll write some mock data
                for (int i = 1; i <= 5; i++) {
                    writer.append(String.join(",", 
                        String.valueOf(i),
                        "Sample Item " + i,
                        "Category " + i,
                        "Location " + i,
                        (i % 2 == 0) ? "Found" : "Lost",
                        "Description for item " + i,
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    ));
                    writer.append("\n");
                }
            }
            
            // Show success notification with file path
            NotificationPopup.showSuccess("Export Complete", 
                "Your listings have been exported to: " + filename);
            
            System.out.println("Listings exported to: " + filename);
        } catch (IOException e) {
            NotificationPopup.showError("Export Failed", 
                "Failed to export listings: " + e.getMessage());
            System.err.println("Failed to export listings: " + e.getMessage());
        }
    }
}