package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import com.foundit.ui.Main;
import com.foundit.ui.ValidationService;
import com.foundit.ui.ImageUploadService;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.ApiClient;
import com.foundit.models.Item;
import com.foundit.models.User;
import com.foundit.utils.SessionManager;

public class ReportItemController {

    // Static field to hold item to prefill
    private static Item itemToPrefill = null;

    @FXML
    private ToggleGroup typeToggleGroup;

    @FXML
    private RadioButton lostRadioButton;

    @FXML
    private RadioButton foundRadioButton;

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
    private TextField photoPathField;

    @FXML
    private Button browseButton;

    @FXML
    private TextField contactInfoField;

    @FXML
    private Button submitButton;

    @FXML
    private Button cancelButton;

    // New UI elements for image upload
    @FXML
    private Label dropZoneLabel;

    @FXML
    private FlowPane thumbnailContainer;

    // Services
    private ValidationService validationService;
    private ImageUploadService imageUploadService;

    @FXML
    private void initialize() {
        // Initialize services
        validationService = new ValidationService();
        imageUploadService = new ImageUploadService();
        
        // Set up image upload service
        if (thumbnailContainer != null) {
            imageUploadService.setThumbnailContainer(thumbnailContainer);
        }
        if (dropZoneLabel != null) {
            imageUploadService.setDropZoneLabel(dropZoneLabel);
            // Add keyboard accessibility for drag and drop zone
            dropZoneLabel.setOnKeyPressed(event -> {
                switch (event.getCode()) {
                    case ENTER:
                    case SPACE:
                        handleBrowse();
                        break;
                    default:
                        break;
                }
            });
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
        
        // Set up drag and drop for the drop zone label if it exists
        if (dropZoneLabel != null) {
            setupDragAndDrop();
        }
        
        // Add keyboard navigation support
        setupKeyboardNavigation();
        
        // Add listener for item type selection to dynamically update form
        if (lostRadioButton != null && foundRadioButton != null) {
            lostRadioButton.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    updateFormForItemType("Lost");
                }
            });
            
            foundRadioButton.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    updateFormForItemType("Found");
                }
            });
        }
        
        // Prefill form if item is set
        if (itemToPrefill != null) {
            prefillForm(itemToPrefill);
            // Clear the static field after use
            itemToPrefill = null;
        }
    }
    
    /**
     * Set item to prefill the form
     * @param item The item to prefill
     */
    public static void setItemToPrefill(Item item) {
        itemToPrefill = item;
    }

    @FXML
    private void handleSubmit() {
        // Clear previous errors
        validationService.clearAllErrors();
        
        // Get all input values
        String type = lostRadioButton.isSelected() ? "Lost" : "Found";
        String itemName = itemNameField.getText();
        String category = categoryComboBox.getValue();
        String description = descriptionArea.getText();
        String location = locationField.getText();
        LocalDate date = datePicker.getValue(); // Get as LocalDate directly
        String contactInfo = contactInfoField.getText();
        
        // Validate required fields
        boolean isValid = true;
        
        // Check if item name is empty
        if (!validationService.isNotEmpty(itemName)) {
            validationService.showError(itemNameField, "Item name is required. Please enter the name of the item.");
            isValid = false;
        }
        
        // Check if category is selected
        if (category == null) {
            // Since category is a combobox, we'll show the error on the combobox parent
            validationService.showError(categoryComboBox, "Category is required. Please select a category from the dropdown.");
            isValid = false;
        }
        
        // Check if date is selected
        if (date == null) {
            validationService.showError(datePicker, "Date is required. Please select the date.");
            isValid = false;
        }
        
        // Check if location is empty
        if (!validationService.isNotEmpty(location)) {
            validationService.showError(locationField, "Location is required. Please enter where the item was " + type.toLowerCase() + ".");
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
        
        // Compress and save images
        List<String> compressedImagePaths = imageUploadService.compressAllImages();
        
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
        item.setDate(date); // Set as LocalDate
        item.setFound("Found".equals(type));
        item.setOwnerId(currentUser.getId()); // Use user ID instead of email
        item.setContactInfo(contactInfo);
        
        // Report item to backend using static method
        boolean success = ApiClient.reportItem(item);
        if (success) {
            System.out.println("Item reported successfully: " + itemName);
            
            // Show success notification
            NotificationPopup.showSuccess("Item Reported", "Your " + type.toLowerCase() + " item has been successfully reported.");
            
            // Go back to home screen with a smooth transition
            Main.getSceneManager().switchToHome();
        } else {
            System.out.println("Failed to report item: " + itemName);
            NotificationPopup.showError("Report Failed", "Failed to report item. Please try again.");
        }
    }

    @FXML
    private void handleCancel() {
        // Go back to home screen
        System.out.println("Cancel button clicked");
        Main.getSceneManager().switchToHome();
    }
    
    @FXML
    private void handleBrowse() {
        // Open file chooser for photo selection
        imageUploadService.openFileChooser(Main.getPrimaryStage());
    }
    
    /**
     * Set up drag and drop functionality for the drop zone
     */
    private void setupDragAndDrop() {
        dropZoneLabel.setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(javafx.scene.input.TransferMode.COPY);
            }
            event.consume();
        });
        
        dropZoneLabel.setOnDragDropped(event -> {
            javafx.scene.input.Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                imageUploadService.addImages(db.getFiles());
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
        
        // Visual feedback for drag over
        dropZoneLabel.setOnDragEntered(event -> {
            if (event.getDragboard().hasFiles()) {
                dropZoneLabel.setStyle("-fx-border-color: #2196F3; -fx-border-width: 2px; -fx-border-style: dashed;");
            }
        });
        
        dropZoneLabel.setOnDragExited(event -> {
            dropZoneLabel.setStyle("");
        });
    }
    
    /**
     * Set up keyboard navigation for accessibility
     */
    private void setupKeyboardNavigation() {
        // Add keyboard navigation for form fields
        if (itemNameField != null) {
            itemNameField.setAccessibleHelp("Enter the name of the item. This field is required.");
        }
        
        if (categoryComboBox != null) {
            categoryComboBox.setAccessibleHelp("Select the category of the item. This field is required.");
        }
        
        if (datePicker != null) {
            datePicker.setAccessibleHelp("Select the date when the item was lost or found. This field is required.");
        }
        
        if (locationField != null) {
            locationField.setAccessibleHelp("Enter the location where the item was lost or found. This field is required.");
        }
        
        if (contactInfoField != null) {
            contactInfoField.setAccessibleHelp("Enter your contact information. This field is required.");
        }
        
        if (descriptionArea != null) {
            descriptionArea.setAccessibleHelp("Enter a detailed description of the item. This field is optional.");
        }
        
        if (dropZoneLabel != null) {
            dropZoneLabel.setAccessibleHelp("Drag and drop images here or click Browse Photos to upload images. This field is optional.");
        }
        
        if (browseButton != null) {
            browseButton.setAccessibleHelp("Click to browse for photos to upload. This field is optional.");
        }
        
        if (submitButton != null) {
            submitButton.setAccessibleHelp("Click to submit the item report.");
        }
        
        if (cancelButton != null) {
            cancelButton.setAccessibleHelp("Click to cancel and return to the home screen.");
        }
    }
    
    /**
     * Update form fields based on item type (Lost or Found)
     * @param type The item type ("Lost" or "Found")
     */
    private void updateFormForItemType(String type) {
        // Update placeholder text for location field based on item type
        if (locationField != null) {
            if ("Lost".equals(type)) {
                locationField.setPromptText("e.g., Library, Cafeteria, Main Building where you lost the item...");
            } else {
                locationField.setPromptText("e.g., Library, Cafeteria, Main Building where you found the item...");
            }
        }
        
        // Update placeholder text for contact info field based on item type
        if (contactInfoField != null) {
            if ("Lost".equals(type)) {
                contactInfoField.setPromptText("e.g., your.email@srmist.edu.in (your contact information)");
            } else {
                contactInfoField.setPromptText("e.g., your.email@srmist.edu.in (your contact information)");
            }
        }
        
        // Update description placeholder text based on item type
        if (descriptionArea != null) {
            if ("Lost".equals(type)) {
                descriptionArea.setPromptText("Provide additional details about the item you lost...");
            } else {
                descriptionArea.setPromptText("Provide additional details about the item you found...");
            }
        }
    }
    
    /**
     * Prefill the form with item data for editing
     * @param item The item to edit
     */
    public void prefillForm(Item item) {
        if (item != null) {
            // Set item type
            if (item.isFound()) {
                if (foundRadioButton != null) foundRadioButton.setSelected(true);
            } else {
                if (lostRadioButton != null) lostRadioButton.setSelected(true);
            }
            
            // Set item name
            if (itemNameField != null && item.getName() != null) {
                itemNameField.setText(item.getName());
            }
            
            // Set category
            if (categoryComboBox != null && item.getCategory() != null) {
                categoryComboBox.setValue(item.getCategory());
            }
            
            // Set description
            if (descriptionArea != null && item.getDescription() != null) {
                descriptionArea.setText(item.getDescription());
            }
            
            // Set location
            if (locationField != null && item.getLocation() != null) {
                locationField.setText(item.getLocation());
            }
            
            // Set date
            if (datePicker != null && item.getDate() != null) {
                datePicker.setValue(item.getDate());
            }
            
            // Set contact info
            if (contactInfoField != null && item.getContactInfo() != null) {
                contactInfoField.setText(item.getContactInfo());
            }
            
            // Update form for item type
            updateFormForItemType(item.isFound() ? "Found" : "Lost");
        }
    }
}