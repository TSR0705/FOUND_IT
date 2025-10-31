package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class FoundItemsController {

    @FXML
    private VBox foundItemsRoot;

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

    // Search elements
    @FXML
    private TextField keywordField;

    @FXML
    private ComboBox<String> searchCategoryComboBox;

    @FXML
    private TextField searchLocationField;

    @FXML
    private Button searchButton;

    @FXML
    private VBox searchResultsContainer;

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
        
        // Initialize category combo boxes with sample categories
        ObservableList<String> categories = FXCollections.observableArrayList(
            "Electronics", 
            "Clothing", 
            "Books", 
            "Documents", 
            "Keys", 
            "Wallet/Purse", 
            "Jewelry", 
            "Other"
        );
        
        categoryComboBox.setItems(categories);
        searchCategoryComboBox.setItems(categories);
        
        // Set default categories
        categoryComboBox.getSelectionModel().selectFirst();
        searchCategoryComboBox.getSelectionModel().selectFirst();
        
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
        
        // Add event handlers for search fields to enable real-time search
        keywordField.textProperty().addListener((observable, oldValue, newValue) -> {
            performSearch();
        });
        
        searchLocationField.textProperty().addListener((observable, oldValue, newValue) -> {
            performSearch();
        });
        
        searchCategoryComboBox.setOnAction(event -> {
            performSearch();
        });
        
        // Perform initial search
        performSearch();
        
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
            validationService.showError(datePicker, "Date is required. Please select the date when the item was found.");
            isValid = false;
        }
        
        // Check if location is empty
        if (!validationService.isNotEmpty(location)) {
            validationService.showError(locationField, "Location is required. Please enter where the item was found.");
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
        item.setFound(true); // Found item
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
                            System.out.println("Found item reported successfully: " + itemName);
                            
                            // Show success notification
                            NotificationPopup.showSuccess("Item Reported", "Your found item has been successfully reported. We'll notify you if we find a match.");
                            
                            // Clear form fields
                            clearForm();
                            
                            // Go back to home screen
                            Main.getSceneManager().switchToHome();
                            
                            // Refresh search results
                            performSearch();
                        } else {
                            System.out.println("Failed to report found item: " + itemName);
                            NotificationPopup.showError("Report Failed", "Failed to report item. Please check your internet connection and try again.");
                        }
                    });
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        System.err.println("Error uploading images or reporting found item: " + e.getMessage());
                        NotificationPopup.showError("Report Failed", "An error occurred while reporting your item. Please try again.");
                    });
                }
            }).start();
        } else {
            // No images to upload, just report the item
            // Show loading notification
            NotificationPopup.showSuccess("Reporting Item", "Please wait while we report your found item...");
            
            // Report item to backend in a separate thread to avoid blocking UI
            new Thread(() -> {
                try {
                    boolean success = ApiClient.reportItem(item);
                    javafx.application.Platform.runLater(() -> {
                        if (success) {
                            System.out.println("Found item reported successfully: " + itemName);
                            
                            // Show success notification
                            NotificationPopup.showSuccess("Item Reported", "Your found item has been successfully reported. We'll notify you if we find a match.");
                            
                            // Clear form fields
                            clearForm();
                            
                            // Go back to home screen
                            Main.getSceneManager().switchToHome();
                            
                            // Refresh search results
                            performSearch();
                        } else {
                            System.out.println("Failed to report found item: " + itemName);
                            NotificationPopup.showError("Report Failed", "Failed to report item. Please check your internet connection and try again.");
                        }
                    });
                } catch (Exception e) {
                    javafx.application.Platform.runLater(() -> {
                        System.err.println("Error reporting found item: " + e.getMessage());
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
    
    @FXML
    private void handleSearch() {
        // This method is triggered by the search button
        performSearch();
    }
    
    /**
     * Perform search for lost items
     */
    private void performSearch() {
        // Show loading indicator
        searchResultsContainer.getChildren().clear();
        javafx.scene.control.Label loadingLabel = new javafx.scene.control.Label("Searching for lost items...");
        loadingLabel.getStyleClass().add("label-body");
        searchResultsContainer.getChildren().add(loadingLabel);
        
        // Perform search in a separate thread to avoid blocking UI
        new Thread(() -> {
            try {
                // Get search criteria
                String keyword = keywordField.getText();
                String category = searchCategoryComboBox.getValue();
                String location = searchLocationField.getText();
                
                // Search for items
                List<Item> items;
                if ((keyword == null || keyword.isEmpty()) && 
                    (category == null || category.isEmpty() || "All".equals(category)) && 
                    (location == null || location.isEmpty())) {
                    // If all fields are empty, get all lost items
                    items = ApiClient.searchItems("");
                } else {
                    // Search with provided criteria
                    items = ApiClient.searchItems(keyword);
                }
                
                // Filter items to show only lost items (not found)
                items.removeIf(Item::isFound);
                
                // Further filter by category and location if specified
                if (category != null && !category.isEmpty() && !"All".equals(category)) {
                    items.removeIf(item -> !category.equals(item.getCategory()));
                }
                
                if (location != null && !location.isEmpty()) {
                    items.removeIf(item -> item.getLocation() == null || !item.getLocation().toLowerCase().contains(location.toLowerCase()));
                }
                
                // Update UI on JavaFX Application Thread
                javafx.application.Platform.runLater(() -> {
                    displaySearchResults(items);
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    System.err.println("Error performing search: " + e.getMessage());
                    searchResultsContainer.getChildren().clear();
                    javafx.scene.control.Label errorLabel = new javafx.scene.control.Label("Error occurred while searching. Please try again.");
                    errorLabel.getStyleClass().add("label-body");
                    searchResultsContainer.getChildren().add(errorLabel);
                });
            }
        }).start();
    }
    
    /**
     * Display search results
     */
    private void displaySearchResults(List<Item> items) {
        // Clear previous search results
        searchResultsContainer.getChildren().clear();
        
        // Display results
        if (items.isEmpty()) {
            // Show no results message
            javafx.scene.control.Label noResultsLabel = new javafx.scene.control.Label("No lost items found matching your criteria.");
            noResultsLabel.getStyleClass().add("label-body");
            searchResultsContainer.getChildren().add(noResultsLabel);
        } else {
            // Display items in a list
            javafx.scene.layout.VBox resultsList = new javafx.scene.layout.VBox(10);
            resultsList.getStyleClass().add("results-list");
            
            for (Item item : items) {
                resultsList.getChildren().add(createItemCard(item));
            }
            
            searchResultsContainer.getChildren().add(resultsList);
        }
    }
    
    /**
     * Create a card for displaying an item
     */
    private javafx.scene.layout.VBox createItemCard(Item item) {
        javafx.scene.layout.VBox card = new javafx.scene.layout.VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new javafx.geometry.Insets(15));
        
        // Item name
        javafx.scene.control.Label nameLabel = new javafx.scene.control.Label(item.getName());
        nameLabel.getStyleClass().add("label-title");
        
        // Category
        javafx.scene.control.Label categoryLabel = new javafx.scene.control.Label("Category: " + item.getCategory());
        categoryLabel.getStyleClass().add("label-body");
        
        // Location
        javafx.scene.control.Label locationLabel = new javafx.scene.control.Label("Location: " + item.getLocation());
        locationLabel.getStyleClass().add("label-body");
        
        // Date
        javafx.scene.control.Label dateLabel = new javafx.scene.control.Label("Date Lost: " + (item.getDate() != null ? item.getDate().toString() : "N/A"));
        dateLabel.getStyleClass().add("label-body");
        
        // Description
        javafx.scene.control.Label descriptionLabel = new javafx.scene.control.Label("Description: " + (item.getDescription() != null ? item.getDescription() : "N/A"));
        descriptionLabel.getStyleClass().add("label-body");
        descriptionLabel.setWrapText(true);
        
        // Contact info
        javafx.scene.control.Label contactLabel = new javafx.scene.control.Label("Owner Contact: " + item.getContactInfo());
        contactLabel.getStyleClass().add("label-body");
        
        // Add a button to contact the owner
        Button contactButton = new Button("Contact Owner");
        contactButton.getStyleClass().add("primary-button");
        contactButton.setOnAction(e -> {
            // In a real implementation, this would open an email client or messaging system
            NotificationPopup.showSuccess("Contact Owner", "In a full implementation, this would open your email client to contact: " + item.getContactInfo());
        });
        
        card.getChildren().addAll(nameLabel, categoryLabel, locationLabel, dateLabel, descriptionLabel, contactLabel, contactButton);
        
        return card;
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
}