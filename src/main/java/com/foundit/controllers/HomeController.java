package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.stage.Stage;
import javafx.stage.Window;
import com.foundit.ui.Main;
import com.foundit.ui.ThemeService;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.LocalDatabaseManager;
import com.foundit.models.Notification;
import com.foundit.utils.ResponsiveLayoutUtil;
import com.foundit.utils.ApiClient;
import com.foundit.models.User;
import com.foundit.models.Item;
import java.util.List;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.Tooltip;

public class HomeController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label notificationBell;

    @FXML
    private Label notificationCount;

    @FXML
    private Button profileButton;

    @FXML
    private Button reportLostItemButton;

    @FXML
    private Button reportFoundItemButton;

    @FXML
    private Button searchItemsButton;

    @FXML
    private Button myReportsButton;

    @FXML
    private Button themeToggleButton;

    @FXML
    private Button settingsButton;

    @FXML
    private Button logoutButton;

    // Mobile layout buttons
    @FXML
    private VBox mobileLayout;
    @FXML
    private GridPane desktopLayout;
    @FXML
    private Button profileButtonMobile;
    @FXML
    private Button reportLostItemButtonMobile;
    @FXML
    private Button reportFoundItemButtonMobile;
    @FXML
    private Button searchItemsButtonMobile;
    @FXML
    private Button myReportsButtonMobile;
    @FXML
    private Button themeToggleButtonMobile;
    @FXML
    private Button settingsButtonMobile;
    @FXML
    private Button logoutButtonMobile;

    private LocalDatabaseManager localDbManager;
    private ApiClient apiClient;

    @FXML
    private void initialize() {
        // Initialize the home screen
        System.out.println("Initializing Home Controller");
        
        // Check if we're returning from a successful item report
        checkForSuccessMessage();
        
        // Initialize ApiClient
        apiClient = new ApiClient();
        // Force real backend mode by disabling mock mode
        apiClient.setMockMode(false);
        
        // Initialize local database manager
        localDbManager = LocalDatabaseManager.getInstance();
        
        // Update welcome message with user's name
        updateWelcomeMessage();
        
        // Update notification count
        updateNotificationCount();
        
        // Add tooltip hints
        addTooltipHints();
        
        // Add window resize listener for responsive layout
        addWindowResizeListener();
        
        // Update theme toggle button text
        updateThemeToggleButtonText();
        
        // Start match notification service
        startMatchNotificationService();
        
        // Start real-time notification service
        startRealTimeNotificationService();
    }
    
    /**
     * Check if we're returning from a successful item report and show appropriate message
     */
    private void checkForSuccessMessage() {
        // This would be where we check for a success flag from the report item page
        // For now, we'll just leave it as a placeholder
        // In a more sophisticated implementation, we could use a messaging system
        // between controllers to pass success messages
    }

    private void updateWelcomeMessage() {
        User currentUser = apiClient.getCurrentUser();
        if (currentUser != null) {
            String username = currentUser.getUsername();
            if (username == null || username.isEmpty()) {
                username = currentUser.getEmail();
            }
            welcomeLabel.setText("Welcome, " + username + "!");
        } else {
            welcomeLabel.setText("FoundIt Home");
        }
    }

    private void startMatchNotificationService() {
        // Start the match notification service to check for matches periodically
        apiClient.startMatchNotificationService(matches -> {
            // This callback will be called when matches are found
            System.out.println("Received " + matches.length + " matches from backend");
            
            // Create notifications for each match
            for (Item match : matches) {
                // Create a local notification
                Notification notification = new Notification();
                notification.setTitle("Match Found!");
                notification.setMessage("A potential match has been found for your item: " + match.getName());
                notification.setRead(false);
                localDbManager.saveNotification(notification);
            }
            
            // Update notification count on UI thread
            javafx.application.Platform.runLater(() -> {
                updateNotificationCount();
            });
        });
    }

    private void addTooltipHints() {
        profileButton.setTooltip(new Tooltip("View and edit your profile"));
        reportLostItemButton.setTooltip(new Tooltip("Report a lost item"));
        reportFoundItemButton.setTooltip(new Tooltip("Report a found item"));
        searchItemsButton.setTooltip(new Tooltip("Search for lost or found items"));
        myReportsButton.setTooltip(new Tooltip("View your reported items"));
        settingsButton.setTooltip(new Tooltip("Application settings"));
        themeToggleButton.setTooltip(new Tooltip("Toggle between light, dark, and high contrast themes"));
        logoutButton.setTooltip(new Tooltip("Logout from your account"));
        
        // Mobile layout tooltips
        if (profileButtonMobile != null) profileButtonMobile.setTooltip(new Tooltip("View and edit your profile"));
        if (reportLostItemButtonMobile != null) reportLostItemButtonMobile.setTooltip(new Tooltip("Report a lost item"));
        if (reportFoundItemButtonMobile != null) reportFoundItemButtonMobile.setTooltip(new Tooltip("Report a found item"));
        if (searchItemsButtonMobile != null) searchItemsButtonMobile.setTooltip(new Tooltip("Search for lost or found items"));
        if (myReportsButtonMobile != null) myReportsButtonMobile.setTooltip(new Tooltip("View your reported items"));
        if (settingsButtonMobile != null) settingsButtonMobile.setTooltip(new Tooltip("Application settings"));
        if (themeToggleButtonMobile != null) themeToggleButtonMobile.setTooltip(new Tooltip("Toggle between light, dark, and high contrast themes"));
        if (logoutButtonMobile != null) logoutButtonMobile.setTooltip(new Tooltip("Logout from your account"));
    }

    @FXML
    private void handleProfile() {
        // Switch to profile screen
        System.out.println("Profile button clicked");
        Main.getSceneManager().switchToProfile();
    }

    @FXML
    private void handleReportLostItem() {
        // Switch to lost items screen
        System.out.println("Report Lost Item button clicked");
        Main.getSceneManager().switchToLostItems();
    }

    @FXML
    private void handleReportFoundItem() {
        // Switch to found items screen
        System.out.println("Report Found Item button clicked");
        Main.getSceneManager().switchToFoundItems();
    }

    @FXML
    private void handleSearchItems() {
        // Switch to search item screen
        System.out.println("Search Items button clicked");
        Main.getSceneManager().switchToSearchItem();
    }

    @FXML
    private void handleMyReports() {
        // Switch to my reports screen
        System.out.println("My Reports button clicked");
        Main.getSceneManager().switchToMyReports();
    }

    @FXML
    private void handleSettings() {
        // Switch to settings screen
        System.out.println("Settings button clicked");
        Main.getSceneManager().switchToSettings();
    }

    @FXML
    private void handleLogout() {
        // Go back to login screen
        System.out.println("Logout button clicked");
        
        // Clear current user
        apiClient.setCurrentUser(null);
        
        NotificationPopup.showSuccess("Logout Successful", "You have been successfully logged out");
        Main.getSceneManager().switchToLogin();
    }
    
    // Mobile button event handlers
    @FXML
    private void handleProfileMobile() {
        handleProfile();
    }
    
    @FXML
    private void handleReportLostItemMobile() {
        // Switch to lost items screen
        System.out.println("Report Lost Item (Mobile) button clicked");
        Main.getSceneManager().switchToLostItems();
    }
    
    @FXML
    private void handleReportFoundItemMobile() {
        // Switch to found items screen
        System.out.println("Report Found Item (Mobile) button clicked");
        Main.getSceneManager().switchToFoundItems();
    }
    
    @FXML
    private void handleSearchItemsMobile() {
        handleSearchItems();
    }
    
    @FXML
    private void handleMyReportsMobile() {
        handleMyReports();
    }
    
    @FXML
    private void handleSettingsMobile() {
        handleSettings();
    }
    
    @FXML
    private void handleToggleThemeMobile() {
        handleToggleTheme();
    }
    
    @FXML
    private void handleLogoutMobile() {
        handleLogout();
    }
    
    @FXML
    private void handleToggleTheme() {
        // Toggle between themes
        System.out.println("Theme toggle button clicked");
        Main.getSceneManager().toggleTheme();
        updateThemeToggleButtonText();
    }
    
    @FXML
    private void handleNotificationBellClick() {
        // Show notifications dropdown
        System.out.println("Notification bell clicked");
        showNotificationsDropdown();
    }
    
    private void showNotificationsDropdown() {
        // Get all notifications
        List<Notification> notifications = localDbManager.getAllNotifications();
        
        // Create a custom dialog for notifications
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Notifications");
        dialog.setHeaderText(null);
        
        // Create the content for the dialog
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        
        if (notifications.isEmpty()) {
            Label noNotificationsLabel = new Label("No notifications");
            content.getChildren().add(noNotificationsLabel);
        } else {
            // Create a scrollable pane for notifications
            VBox notificationsList = new VBox(5);
            notificationsList.setPadding(new Insets(5));
            
            for (Notification notification : notifications) {
                // Create a notification item
                VBox notificationItem = createNotificationItem(notification);
                notificationsList.getChildren().add(notificationItem);
            }
            
            ScrollPane scrollPane = new ScrollPane(notificationsList);
            scrollPane.setPrefHeight(300);
            scrollPane.setFitToWidth(true);
            content.getChildren().add(scrollPane);
            
            // Add a "Mark all as read" button
            Button markAllReadButton = new Button("Mark All as Read");
            markAllReadButton.getStyleClass().add("button-secondary");
            markAllReadButton.setOnAction(e -> {
                localDbManager.markAllNotificationsAsRead();
                updateNotificationCount();
                dialog.close();
                // Refresh the notifications dropdown
                showNotificationsDropdown();
            });
            
            content.getChildren().add(markAllReadButton);
        }
        
        dialog.getDialogPane().setContent(content);
        
        // Add a close button
        ButtonType closeButton = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);
        
        // Apply theme to dialog
        ThemeService themeService = ThemeService.getInstance();
        themeService.applyTheme(dialog.getDialogPane().getScene());
        
        // Show the dialog
        dialog.showAndWait();
    }
    
    private VBox createNotificationItem(Notification notification) {
        VBox item = new VBox(5);
        item.getStyleClass().add("notification-item");
        item.setPadding(new Insets(10));
        
        // Format timestamp
        String formattedTime = notification.getTimestamp().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
        
        // Create title and message labels
        Label titleLabel = new Label(notification.getTitle());
        titleLabel.getStyleClass().add("notification-title");
        
        Label messageLabel = new Label(notification.getMessage());
        messageLabel.getStyleClass().add("notification-message");
        
        Label timeLabel = new Label(formattedTime);
        timeLabel.getStyleClass().add("notification-time");
        
        item.getChildren().addAll(titleLabel, messageLabel, timeLabel);
        
        // Add click handler to navigate to the item
        item.setOnMouseClicked(e -> {
            // Mark notification as read
            localDbManager.markNotificationAsRead(notification.getId());
            updateNotificationCount();
            
            // Show a message that we would navigate to the item
            // In a full implementation, this would switch to the item detail view
            NotificationPopup.showSuccess("Notification", 
                "In a full implementation, this would navigate to the item: " + notification.getTitle());
        });
        
        // Add visual indication if unread
        if (!notification.isRead()) {
            item.getStyleClass().add("notification-unread");
        }
        
        return item;
    }
    
    private void updateNotificationCount() {
        List<Notification> unreadNotifications = localDbManager.getUnreadNotifications();
        int count = unreadNotifications.size();
        
        if (count > 0) {
            notificationCount.setText(String.valueOf(count));
            notificationCount.setVisible(true);
        } else {
            notificationCount.setVisible(false);
        }
    }
    
    /**
     * Add window resize listener for responsive layout
     */
    private void addWindowResizeListener() {
        // Add a listener to the primary stage's width property
        Main.getPrimaryStage().widthProperty().addListener((obs, oldVal, newVal) -> {
            applyResponsiveLayout();
        });
        
        // Also listen to height changes
        Main.getPrimaryStage().heightProperty().addListener((obs, oldVal, newVal) -> {
            applyResponsiveLayout();
        });
    }
    
    /**
     * Apply responsive layout based on window size
     */
    private void applyResponsiveLayout() {
        Window window = Main.getPrimaryStage().getScene().getWindow();
        if (window != null) {
            boolean isMobile = ResponsiveLayoutUtil.isMobileLayout(window);
            
            // Show/hide appropriate layout containers
            if (mobileLayout != null) {
                mobileLayout.setVisible(isMobile);
            }
            
            // Show/hide desktop layout
            if (desktopLayout != null) {
                desktopLayout.setVisible(!isMobile);
            }
            
            // In a real implementation, we would also adjust other layout elements
            System.out.println("Window size: " + window.getWidth() + "x" + window.getHeight() + 
                ", Mobile layout: " + isMobile);
        }
    }
    
    private void updateThemeToggleButtonText() {
        if (themeToggleButton != null) {
            ThemeService.Theme currentTheme = ThemeService.getInstance().getCurrentTheme();
            switch (currentTheme) {
                case DARK:
                    themeToggleButton.setText("Switch to High Contrast");
                    break;
                case HIGH_CONTRAST:
                    themeToggleButton.setText("Switch to Light Theme");
                    break;
                case LIGHT:
                default:
                    themeToggleButton.setText("Switch to Dark Theme");
                    break;
            }
        }
        
        // Update mobile theme toggle button text if it exists
        if (themeToggleButtonMobile != null) {
            ThemeService.Theme currentTheme = ThemeService.getInstance().getCurrentTheme();
            switch (currentTheme) {
                case DARK:
                    themeToggleButtonMobile.setText("Switch to High Contrast");
                    break;
                case HIGH_CONTRAST:
                    themeToggleButtonMobile.setText("Switch to Light Theme");
                    break;
                case LIGHT:
                default:
                    themeToggleButtonMobile.setText("Switch to Dark Theme");
                    break;
            }
        }
    }
    
    private void startRealTimeNotificationService() {
        // Start the real-time notification service to check for notifications periodically
        apiClient.startRealTimeNotificationService(notifications -> {
            // This callback will be called when notifications are received
            System.out.println("Received " + notifications.size() + " notifications from backend");
            
            // Show popup notifications for each notification
            for (com.foundit.models.Notification notification : notifications) {
                // Show popup notification
                NotificationPopup.showSuccess(notification.getTitle(), notification.getMessage());
                
                // Create a local notification
                localDbManager.saveNotification(notification);
            }
            
            // Update notification count on UI thread
            javafx.application.Platform.runLater(() -> {
                updateNotificationCount();
            });
        });
    }
}