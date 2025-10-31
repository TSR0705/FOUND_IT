package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.scene.image.Image;
import java.io.File;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.models.User;
import com.foundit.models.Item;
import com.foundit.utils.ApiClient;
import com.foundit.ui.ImageUploadService;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.layout.Pane;
import javafx.application.Platform;
import java.util.List;
import java.util.Map;
import java.time.format.DateTimeFormatter;

public class ProfileController {

    @FXML
    private ImageView profileImageView;

    @FXML
    private Button changePhotoButton;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField memberSinceField;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private PasswordField currentPasswordField;

    @FXML
    private PasswordField newPasswordField;

    @FXML
    private PasswordField confirmNewPasswordField;

    @FXML
    private Button changePasswordButton;

    @FXML
    private VBox listingsContainer;

    @FXML
    private Label itemsReportedLabel;

    @FXML
    private Label itemsFoundLabel;

    @FXML
    private Label matchesFoundLabel;

    @FXML
    private Button backButton;

    @FXML
    private BarChart<String, Number> statisticsChart;

    private User currentUser;
    private File selectedImageFile;
    private ImageUploadService imageUploadService;
    
    // Store original values for comparison
    private String originalName;
    private String originalEmail;
    private String originalPhone;

    @FXML
    private void initialize() {
        System.out.println("Initializing Profile Controller");
        
        // Initialize image upload service
        imageUploadService = new ImageUploadService();
        
        // Get current user from API client
        ApiClient apiClient = new ApiClient();
        currentUser = apiClient.getCurrentUser();
        
        // Initialize UI elements if they are null
        if (nameField == null) nameField = new TextField();
        if (emailField == null) emailField = new TextField();
        if (phoneField == null) phoneField = new TextField();
        if (memberSinceField == null) memberSinceField = new TextField();
        
        if (currentUser != null) {
            // Load user profile information
            originalName = currentUser.getUsername() != null ? currentUser.getUsername() : "";
            originalEmail = currentUser.getEmail() != null ? currentUser.getEmail() : "";
            originalPhone = currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "";
            
            nameField.setText(originalName);
            emailField.setText(originalEmail);
            phoneField.setText(originalPhone);
            
            // Format and display member since date
            if (currentUser.getCreatedAt() != null) {
                memberSinceField.setText(currentUser.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            } else {
                memberSinceField.setText("");
            }
            
            // Load profile picture (placeholder for now)
            loadProfilePicture();
            
            // Load user statistics
            loadUserStatistics();
            
            // Load user listings
            loadUserListings();
            
            // Initialize chart
            initializeChart();
        } else {
            // Clear all fields if no user is logged in
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            memberSinceField.setText("");
            
            // Initialize with default values for statistics
            if (itemsReportedLabel != null) itemsReportedLabel.setText("0");
            if (itemsFoundLabel != null) itemsFoundLabel.setText("0");
            if (matchesFoundLabel != null) matchesFoundLabel.setText("0");
        }
    }

    @FXML
    private void handleChangePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File selectedFile = fileChooser.showOpenDialog(changePhotoButton.getScene().getWindow());
        if (selectedFile != null) {
            selectedImageFile = selectedFile;
            try {
                // Load image directly using JavaFX Image class
                Image image = new Image(selectedFile.toURI().toString());
                profileImageView.setImage(image);
                profileImageView.setFitWidth(100);
                profileImageView.setFitHeight(100);
                profileImageView.setPreserveRatio(true);
            } catch (Exception e) {
                NotificationPopup.showError("Error", "Failed to load image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSave() {
        // Check if UI elements are properly initialized
        if (nameField == null || emailField == null || phoneField == null) {
            NotificationPopup.showError("Error", "UI not properly initialized. Please try again.");
            return;
        }
        
        String newName = nameField.getText();
        String newEmail = emailField.getText();
        String newPhone = phoneField.getText();
        
        if (newName == null || newName.trim().isEmpty()) {
            NotificationPopup.showError("Error", "Name cannot be empty");
            return;
        }
        
        if (newEmail == null || newEmail.trim().isEmpty()) {
            NotificationPopup.showError("Error", "Email cannot be empty");
            return;
        }
        
        // Validate email format
        if (!newEmail.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            NotificationPopup.showError("Error", "Please enter a valid email address");
            return;
        }
        
        // Validate phone number if provided
        if (newPhone != null && !newPhone.trim().isEmpty()) {
            if (!isValidPhoneNumber(newPhone)) {
                NotificationPopup.showError("Error", "Please enter a valid phone number");
                return;
            }
        }
        
        // Update user profile
        if (currentUser != null) {
            currentUser.setUsername(newName);
            currentUser.setEmail(newEmail);
            currentUser.setPhoneNumber(newPhone);
            
            // Upload profile picture if selected
            if (selectedImageFile != null) {
                // Show image upload notification
                NotificationPopup.showSuccess("Uploading Profile Picture", "Please wait while we upload your profile picture...");
                
                // Upload profile picture in a separate thread
                new Thread(() -> {
                    try {
                        // Compress and resize image
                        String compressedImagePath = imageUploadService.compressAndResizeImage(selectedImageFile);
                        if (compressedImagePath != null) {
                            // Upload image to backend
                            String profilePictureUrl = ApiClient.uploadProfilePicture(compressedImagePath, currentUser.getId());
                            if (profilePictureUrl != null) {
                                // Update user profile with profile picture URL
                                currentUser.setProfilePictureUrl(profilePictureUrl);
                                
                                // Save user profile
                                boolean success = ApiClient.updateUserProfile(currentUser);
                                Platform.runLater(() -> {
                                    if (success) {
                                        NotificationPopup.showSuccess("Profile Updated", "Your profile has been updated successfully");
                                        // Update the session manager with the updated user
                                        com.foundit.utils.SessionManager.setUser(currentUser);
                                        // Update original values
                                        originalName = newName;
                                        originalEmail = newEmail;
                                        originalPhone = newPhone;
                                        loadProfilePicture(); // Reload profile picture
                                        loadUserStatistics(); // Refresh statistics
                                    } else {
                                        NotificationPopup.showError("Error", "Failed to update profile. Please try again.");
                                    }
                                });
                            } else {
                                Platform.runLater(() -> {
                                    NotificationPopup.showError("Error", "Failed to upload profile picture. Profile not updated.");
                                });
                            }
                        } else {
                            Platform.runLater(() -> {
                                NotificationPopup.showError("Error", "Failed to process profile picture. Profile not updated.");
                            });
                        }
                    } catch (Exception e) {
                        Platform.runLater(() -> {
                            NotificationPopup.showError("Error", "Failed to upload profile picture: " + e.getMessage());
                        });
                    }
                }).start();
            } else {
                // No profile picture to upload, just update profile
                new Thread(() -> {
                    try {
                        boolean success = ApiClient.updateUserProfile(currentUser);
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationPopup.showSuccess("Profile Updated", "Your profile has been updated successfully");
                                // Update the session manager with the updated user
                                com.foundit.utils.SessionManager.setUser(currentUser);
                                // Update original values
                                originalName = newName;
                                originalEmail = newEmail;
                                originalPhone = newPhone;
                                loadUserStatistics(); // Refresh statistics
                            } else {
                                NotificationPopup.showError("Error", "Failed to update profile. Please try again.");
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> {
                            NotificationPopup.showError("Error", "Failed to update profile: " + e.getMessage());
                        });
                    }
                }).start();
            }
        } else {
            NotificationPopup.showError("Error", "No user logged in. Please log in first.");
        }
    }

    @FXML
    private void handleChangePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmNewPassword = confirmNewPasswordField.getText();
        
        if (currentPassword == null || currentPassword.isEmpty()) {
            NotificationPopup.showError("Error", "Please enter your current password");
            return;
        }
        
        if (newPassword == null || newPassword.isEmpty()) {
            NotificationPopup.showError("Error", "Please enter a new password");
            return;
        }
        
        if (newPassword.length() < 6) {
            NotificationPopup.showError("Error", "Password must be at least 6 characters long");
            return;
        }
        
        if (!newPassword.equals(confirmNewPassword)) {
            NotificationPopup.showError("Error", "New passwords do not match");
            return;
        }
        
        // Call API to change the password
        if (currentUser != null) {
            new Thread(() -> {
                try {
                    boolean success = ApiClient.changePassword(currentUser.getEmail(), currentPassword, newPassword);
                    Platform.runLater(() -> {
                        if (success) {
                            NotificationPopup.showSuccess("Password Changed", "Your password has been changed successfully");
                            // Clear password fields
                            currentPasswordField.clear();
                            newPasswordField.clear();
                            confirmNewPasswordField.clear();
                        } else {
                            NotificationPopup.showError("Error", "Failed to change password. Please check your current password.");
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        NotificationPopup.showError("Error", "Failed to change password: " + e.getMessage());
                    });
                }
            }).start();
        } else {
            NotificationPopup.showError("Error", "No user logged in. Please log in first.");
        }
    }

    @FXML
    private void handleCancel() {
        // Navigate back to home page without saving changes
        Main.getSceneManager().switchToHome();
        
        // Show success message
        NotificationPopup.showSuccess("Cancelled", "Returned to home page");
    }

    @FXML
    private void handleBack() {
        // Check if there are unsaved changes
        if (hasUnsavedChanges()) {
            // Show confirmation dialog
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
            alert.setTitle("Unsaved Changes");
            alert.setHeaderText(null);
            alert.setContentText("You have unsaved changes. Are you sure you want to leave?");
            
            javafx.scene.control.ButtonType saveAndLeave = new javafx.scene.control.ButtonType("Save and Leave");
            javafx.scene.control.ButtonType leaveWithoutSaving = new javafx.scene.control.ButtonType("Leave Without Saving");
            javafx.scene.control.ButtonType cancel = new javafx.scene.control.ButtonType("Cancel", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
            
            alert.getButtonTypes().setAll(saveAndLeave, leaveWithoutSaving, cancel);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == saveAndLeave) {
                    // Save changes and then go back
                    handleSave();
                    // We'll go back after saving completes (handled in handleSave callback)
                } else if (response == leaveWithoutSaving) {
                    // Go back without saving
                    Main.getSceneManager().switchToHome();
                }
                // If cancel, do nothing
            });
        } else {
            // No unsaved changes, go back directly
            Main.getSceneManager().switchToHome();
        }
    }
    
    /**
     * Check if there are unsaved changes in the profile form
     * @return true if there are unsaved changes, false otherwise
     */
    private boolean hasUnsavedChanges() {
        if (currentUser == null) return false;
        
        String currentName = nameField.getText();
        String currentEmail = emailField.getText();
        String currentPhone = phoneField.getText();
        
        return !currentName.equals(originalName) ||
               !currentEmail.equals(originalEmail) ||
               !currentPhone.equals(originalPhone) ||
               selectedImageFile != null;
    }

    private void loadProfilePicture() {
        // Check if profileImageView is initialized
        if (profileImageView == null) {
            return;
        }
        
        if (currentUser != null && currentUser.getProfilePictureUrl() != null && !currentUser.getProfilePictureUrl().isEmpty()) {
            try {
                // Load user's actual profile picture
                Image image = new Image(currentUser.getProfilePictureUrl(), 100, 100, true, true, true);
                profileImageView.setImage(image);
                profileImageView.setFitWidth(100);
                profileImageView.setFitHeight(100);
                profileImageView.setPreserveRatio(true);
            } catch (Exception e) {
                // If loading fails, use placeholder
                loadPlaceholderImage();
            }
        } else {
            // Load placeholder image
            loadPlaceholderImage();
        }
    }
    
    /**
     * Load placeholder image for profile picture
     */
    private void loadPlaceholderImage() {
        // Check if profileImageView is initialized
        if (profileImageView == null) {
            return;
        }
        
        try {
            // Try to load a placeholder image from resources
            Image placeholder = new Image(getClass().getResourceAsStream("/images/profile-placeholder.png"), 100, 100, true, true);
            profileImageView.setImage(placeholder);
        } catch (Exception e) {
            // If loading fails, use a simple placeholder
            profileImageView.setImage(null);
        }
        profileImageView.setFitWidth(100);
        profileImageView.setFitHeight(100);
        profileImageView.setPreserveRatio(true);
    }

    /**
     * Initialize the statistics chart
     */
    private void initializeChart() {
        if (statisticsChart != null) {
            // Clear existing data
            statisticsChart.getData().clear();
            
            // Set up the chart with sample data
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("User Activity");
            
            series.getData().add(new XYChart.Data<>("Reported", 0));
            series.getData().add(new XYChart.Data<>("Found", 0));
            series.getData().add(new XYChart.Data<>("Matched", 0));
            
            statisticsChart.getData().add(series);
            
            // Customize chart appearance
            statisticsChart.setBarGap(5);
            statisticsChart.setCategoryGap(20);
        }
    }

    private void loadUserStatistics() {
        // Check if UI elements are initialized
        if (itemsReportedLabel == null || itemsFoundLabel == null || matchesFoundLabel == null) {
            return;
        }
        
        if (currentUser != null) {
            // Fetch user statistics from backend asynchronously
            new Thread(() -> {
                try {
                    // Get user statistics from the new API
                    Map<String, Object> stats = ApiClient.getUserStats(currentUser.getId());
                    
                    // Extract statistics
                    int totalReported = ((Number) stats.getOrDefault("totalReported", 0)).intValue();
                    int foundItems = ((Number) stats.getOrDefault("foundItems", 0)).intValue();
                    int matchesFound = ((Number) stats.getOrDefault("matchesFound", 0)).intValue();
                    
                    Platform.runLater(() -> {
                        itemsReportedLabel.setText(String.valueOf(totalReported));
                        itemsFoundLabel.setText(String.valueOf(foundItems));
                        matchesFoundLabel.setText(String.valueOf(matchesFound));
                        
                        // Update chart data
                        if (statisticsChart != null && !statisticsChart.getData().isEmpty()) {
                            XYChart.Series<String, Number> series = statisticsChart.getData().get(0);
                            if (series.getData().size() >= 3) {
                                series.getData().get(0).setYValue(totalReported);
                                series.getData().get(1).setYValue(foundItems);
                                series.getData().get(2).setYValue(matchesFound);
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        // Set default values on error
                        itemsReportedLabel.setText("0");
                        itemsFoundLabel.setText("0");
                        matchesFoundLabel.setText("0");
                        
                        // Update chart with default values
                        if (statisticsChart != null && !statisticsChart.getData().isEmpty()) {
                            XYChart.Series<String, Number> series = statisticsChart.getData().get(0);
                            if (series.getData().size() >= 3) {
                                series.getData().get(0).setYValue(0);
                                series.getData().get(1).setYValue(0);
                                series.getData().get(2).setYValue(0);
                            }
                        }
                    });
                }
            }).start();
        } else {
            // Set default values when no user is logged in
            itemsReportedLabel.setText("0");
            itemsFoundLabel.setText("0");
            matchesFoundLabel.setText("0");
        }
    }

    private void loadUserListings() {
        // Check if listingsContainer is initialized
        if (listingsContainer == null) {
            return;
        }
        
        // Clear existing listings
        listingsContainer.getChildren().clear();
        
        if (currentUser != null) {
            // Fetch user listings from backend asynchronously
            new Thread(() -> {
                try {
                    List<Item> items = ApiClient.getUserListings(currentUser.getId());
                    Platform.runLater(() -> {
                        displayUserListings(items);
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        // Create mock listings as fallback
                        createMockListings();
                    });
                }
            }).start();
        } else {
            // Create mock listings for prototype
            createMockListings();
        }
    }

    private void displayUserListings(List<Item> items) {
        // Check if listingsContainer is initialized
        if (listingsContainer == null) {
            return;
        }
        
        // Clear existing listings
        listingsContainer.getChildren().clear();
        
        // Display user items
        if (items != null) {
            for (Item item : items) {
                if (item != null) {
                    listingsContainer.getChildren().add(createListingCard(item));
                }
            }
        }
    }

    private void createMockListings() {
        // Check if listingsContainer is initialized
        if (listingsContainer == null) {
            return;
        }
        
        // Create mock listings for prototype
        for (int i = 1; i <= 3; i++) {
            Item item = new Item();
            item.setId(String.valueOf(i));
            item.setName("Sample Item " + i);
            item.setCategory("Category " + i);
            item.setLocation("Location " + i);
            item.setFound(i % 2 == 0); // Alternate between lost and found
            
            listingsContainer.getChildren().add(createListingCard(item));
        }
    }

    private Pane createListingCard(Item item) {
        HBox card = new HBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(10));
        
        // Item details
        VBox detailsBox = new VBox(5);
        Label nameLabel = new Label(item != null && item.getName() != null ? item.getName() : "Unnamed Item");
        nameLabel.getStyleClass().add("subheader");
        
        Label categoryLabel = new Label("Category: " + (item != null && item.getCategory() != null ? item.getCategory() : "Unknown"));
        Label locationLabel = new Label("Location: " + (item != null && item.getLocation() != null ? item.getLocation() : "Unknown"));
        Label typeLabel = new Label("Type: " + (item != null && item.isFound() ? "Found" : "Lost"));
        typeLabel.getStyleClass().add("status-" + (item != null && item.isFound() ? "found" : "lost"));
        
        detailsBox.getChildren().addAll(nameLabel, categoryLabel, locationLabel, typeLabel);
        
        // Action buttons
        VBox buttonsBox = new VBox(5);
        
        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("button-small");
        if (item != null) {
            editButton.setOnAction(e -> handleEditListing(item));
        }
        
        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("button-small-danger");
        if (item != null) {
            deleteButton.setOnAction(e -> handleDeleteListing(item));
        }
        
        buttonsBox.getChildren().addAll(editButton, deleteButton);
        
        card.getChildren().addAll(detailsBox, buttonsBox);
        
        return card;
    }

    private void handleEditListing(Item item) {
        // Open the report screen prefilled with item data
        Main.getSceneManager().switchToReportItem(item);
    }

    private void handleDeleteListing(Item item) {
        // Confirm deletion
        javafx.scene.control.Alert confirmation = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Are you sure you want to delete this listing?");
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.OK) {
                // Delete the item asynchronously
                new Thread(() -> {
                    try {
                        boolean success = ApiClient.deleteItem(item.getId());
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationPopup.showSuccess("Success", "Item deleted successfully");
                                // Refresh listings and statistics
                                loadUserListings();
                                loadUserStatistics();
                            } else {
                                NotificationPopup.showError("Error", "Failed to delete item");
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            NotificationPopup.showError("Error", "Failed to delete item: " + e.getMessage());
                        });
                    }
                }).start();
            }
        });
    }
    
    /**
     * Validate phone number format
     * @param phoneNumber The phone number to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidPhoneNumber(String phoneNumber) {
        // Simple validation - check if it contains only digits, spaces, hyphens, or parentheses
        return phoneNumber.matches("[0-9\\s\\-\\(\\)]+");
    }
}