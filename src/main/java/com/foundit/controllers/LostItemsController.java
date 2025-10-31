package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import com.foundit.ui.Main;
import com.foundit.ui.ValidationService;
import com.foundit.ui.ImageUploadService;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.ApiClient;
import com.foundit.models.Item;
import com.foundit.models.User;
import com.foundit.utils.SessionManager;

public class LostItemsController {

    @FXML
    private VBox lostItemsRoot;

    @FXML
    private TextField itemNameField;

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField locationField;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextField contactInfoField;

    @FXML
    private Button browseButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button submitButton;

    @FXML
    private FlowPane thumbnailContainer;

    // Services
    private ValidationService validationService;
    private ImageUploadService imageUploadService;
    private ApiClient apiClient;

    @FXML
    private void initialize() {
        // Initialize services
        validationService = new ValidationService();
        imageUploadService = new ImageUploadService();
        apiClient = new ApiClient();
        
        // Set up image upload service
        if (thumbnailContainer != null) {
            imageUploadService.setThumbnailContainer(thumbnailContainer);
        }
        
        // Initialize category combo box with sample categories
        categoryComboBox.getItems().addAll(
            "Electronics", 
            "Clothing", 
            "Books", 
            "Documents", 
            "Keys", 
            "Wallet/Purse", 
            "Jewelry", 
            "Other"
        );
        
        // Set default category
        categoryComboBox.getSelectionModel().selectFirst();
        
        // Add listeners for real-time validation
        itemNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(itemNameField);
            }
        });
        
        locationField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(locationField);
            }
        });
        
        contactInfoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (validationService.isNotEmpty(newValue)) {
                validationService.clearError(contactInfoField);
            }
        });
        
        // Set up drag and drop for the image upload area
        setupDragAndDrop();
        
        // Set initial focus to the first field
        if (itemNameField != null) {
            itemNameField.requestFocus();
        }
        
        // Pre-fill contact info with current user's email if available
        User currentUser = SessionManager.getUser();
        if (currentUser != null && contactInfoField != null) {
            contactInfoField.setText(currentUser.getEmail());
        }
    }

    @FXML
    private void handleSubmit() {
        // Clear previous errors
        validationService.clearAllErrors();
        
        // Get all input values
        String itemName = itemNameField.getText();
        String category = categoryComboBox.getValue();
        String description = descriptionArea.getText();
        String location = locationField.getText();
        LocalDate date = datePicker.getValue();
        String contactInfo = contactInfoField.getText();
        
        // Validate required fields
        boolean isValid = true;
        
        // Check if item name is empty
        if (!validationService.isNotEmpty(itemName)) {
            validationService.showError(itemNameField, "Item name is required. Please enter the name of the item.");
            isValid = false;
        }
        
        // Check if category is selected
        if (category == null || category.isEmpty()) {
            validationService.showError(categoryComboBox, "Category is required. Please select a category from the dropdown.");
            isValid = false;
        }
        
        // Check if date is selected
        if (date == null) {
            validationService.showError(datePicker, "Date is required. Please select the date when the item was lost.");
            isValid = false;
        }
        
        // Check if location is empty
        if (!validationService.isNotEmpty(location)) {
            validationService.showError(locationField, "Location is required. Please enter where the item was lost.");
            isValid = false;
        }
        
        // Check if contact info is empty
        if (!validationService.isNotEmpty(contactInfo)) {
            validationService.showError(contactInfoField, "Contact information is required. Please enter your contact details.");
            isValid = false;
        }
        
        // Validate email format for contact info
        if (isValid && !validationService.isValidSRMISTEmail(contactInfo)) {
            validationService.showError(contactInfoField, "Please enter a valid SRMIST email address (ending with @srmist.edu.in).");
            isValid = false;
        }
        
        if (!isValid) {
            // Show a subtle notification only when there are validation errors
            NotificationPopup.showWarning("Validation Error", "Please correct the highlighted fields before submitting.");
            return;
        }
        
        // Get current user from session
        User currentUser = SessionManager.getUser();
        if (currentUser == null) {
            NotificationPopup.showError("Not Logged In", "Please log in to report an item.");
            return;
        }
        
        // Create item object
        Item item = new Item();
        item.setName(itemName);
        item.setCategory(category);
        item.setDescription(description);
        item.setLocation(location);
        item.setDate(date);
        item.setFound(false); // Lost item
        item.setOwnerId(currentUser.getId());
        item.setContactInfo(contactInfo);
        
        // Handle image upload if images are selected
        List<File> selectedImages = imageUploadService.getSelectedImages();
        if (!selectedImages.isEmpty()) {
            // Show image upload notification
            javafx.application.Platform.runLater(() -> {
                NotificationPopup.showSuccess("Uploading Images", "Please wait while we upload your images...");
            });
            
            // Upload images in a separate thread
            new Thread(() -> {
                try {
                    List<String> imageUrls = new ArrayList<>();
                    for (File imageFile : selectedImages) {
                        // Compress and resize image
                        String compressedImagePath = imageUploadService.compressAndResizeImage(imageFile);
                        if (compressedImagePath != null) {
                            // Upload image to backend
                            String imageUrl = ApiClient.uploadImage(compressedImagePath);
                            if (imageUrl != null) {
                                imageUrls.add(imageUrl);
                            }
                        }
                    }
                    
                    // Set the first image as the main image for the item
                    if (!imageUrls.isEmpty()) {
                        item.setImageUrl(imageUrls.get(0));
                    }
                    
                    // Report item to backend
                    boolean success = ApiClient.reportItem(item);
                    javafx.application.Platform.runLater(() -> {
                        if (success) {
                            System.out.println("Lost item reported successfully: " + itemName);
                            
                            // Show success notification
                            NotificationPopup.showSuccess("Item Reported", "Your lost item has been successfully reported. We'll notify you if we find a match.");
                            
                            // Clear form and go back to home screen
                            clearForm();
                            Main.getSceneManager().switchToHome();
                        } else {
                            System.out.println("Failed to report lost item: " + itemName);
                            NotificationPopup.showError("Report Failed", "Failed to report item. Please check your internet connection and try again.");
                        }
                    });
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        System.err.println("Error uploading images or reporting lost item: " + e.getMessage());
                        NotificationPopup.showError("Report Failed", "An error occurred while reporting your item. Please try again.");
                    });
                }
            }).start();
        } else {
            // No images to upload, just report the item
            // Show loading notification
            NotificationPopup.showSuccess("Reporting Item", "Please wait while we report your lost item...");
            
            // Report item to backend in a separate thread to avoid blocking UI
            new Thread(() -> {
                try {
                    boolean success = ApiClient.reportItem(item);
                    javafx.application.Platform.runLater(() -> {
                        if (success) {
                            System.out.println("Lost item reported successfully: " + itemName);
                            
                            // Show success notification
                            NotificationPopup.showSuccess("Item Reported", "Your lost item has been successfully reported. We'll notify you if we find a match.");
                            
                            // Clear form and go back to home screen
                            clearForm();
                            Main.getSceneManager().switchToHome();
                        } else {
                            System.out.println("Failed to report lost item: " + itemName);
                            NotificationPopup.showError("Report Failed", "Failed to report item. Please check your internet connection and try again.");
                        }
                    });
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        System.err.println("Error reporting lost item: " + e.getMessage());
                        NotificationPopup.showError("Report Failed", "An error occurred while reporting your item. Please try again.");
                    });
                }
            }).start();
        }
    }

    @FXML
    private void handleCancel() {
        // Go back to home screen
        System.out.println("Cancel button clicked");
        clearForm();
        Main.getSceneManager().switchToHome();
    }
    
    @FXML
    private void handleBrowse() {
        // Open file chooser for photo selection
        try {
            imageUploadService.openFileChooser(Main.getPrimaryStage());
        } catch (Exception e) {
            System.err.println("Error opening file chooser: " + e.getMessage());
            NotificationPopup.showError("File Selection Error", "Unable to open file browser. Please try again.");
        }
    }
    
    /**
     * Set up drag and drop functionality for the image upload area
     */
    private void setupDragAndDrop() {
        if (thumbnailContainer != null) {
            thumbnailContainer.setOnDragOver(event -> {
                if (event.getDragboard().hasFiles()) {
                    event.acceptTransferModes(javafx.scene.input.TransferMode.COPY);
                }
                event.consume();
            });
            
            thumbnailContainer.setOnDragDropped(event -> {
                javafx.scene.input.Dragboard db = event.getDragboard();
                boolean success = false;
                if (db.hasFiles()) {
                    try {
                        imageUploadService.addImages(db.getFiles());
                        success = true;
                    } catch (Exception e) {
                        System.err.println("Error adding images: " + e.getMessage());
                        NotificationPopup.showError("Image Upload Error", "Failed to add selected images. Please try again.");
                    }
                }
                event.setDropCompleted(success);
                event.consume();
            });
            
            // Visual feedback for drag over
            thumbnailContainer.setOnDragEntered(event -> {
                if (event.getDragboard().hasFiles()) {
                    thumbnailContainer.setStyle("-fx-border-color: #2196F3; -fx-border-width: 2px; -fx-border-style: dashed;");
                }
            });
            
            thumbnailContainer.setOnDragExited(event -> {
                thumbnailContainer.setStyle("");
            });
        }
    }
    
    /**
     * Clear form fields
     */
    private void clearForm() {
        itemNameField.clear();
        categoryComboBox.getSelectionModel().selectFirst();
        descriptionArea.clear();
        locationField.clear();
        datePicker.setValue(null);
        contactInfoField.clear();
        imageUploadService.clearImages();
    }
}