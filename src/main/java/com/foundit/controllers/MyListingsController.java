package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.models.Item;
import com.foundit.utils.ApiClient;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.layout.Pane;
import java.util.ArrayList;
import java.util.List;
import com.foundit.models.User;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class MyListingsController {

    @FXML
    private Button refreshButton;

    @FXML
    private VBox listingsContainer;

    @FXML
    private Button backButton;

    private List<Item> userItems;
    private ApiClient apiClient;

    @FXML
    private void initialize() {
        System.out.println("Initializing My Listings Controller");
        userItems = new ArrayList<>();
        apiClient = new ApiClient();
        
        // Load user listings
        loadUserListings();
    }

    @FXML
    private void handleRefresh() {
        // Refresh the listings
        loadUserListings();
        NotificationPopup.showSuccess("Refreshed", "Listings have been refreshed");
    }

    @FXML
    private void handleBack() {
        // Go back to home screen
        Main.getSceneManager().switchToHome();
    }

    private void loadUserListings() {
        // Clear existing listings
        listingsContainer.getChildren().clear();
        
        // Get current user
        User currentUser = apiClient.getCurrentUser();
        if (currentUser == null) {
            NotificationPopup.showError("Error", "User not logged in");
            return;
        }
        
        // Fetch user listings from backend asynchronously
        new Thread(() -> {
            try {
                List<Item> items = ApiClient.getUserListings(currentUser.getId());
                Platform.runLater(() -> {
                    userItems.clear();
                    userItems.addAll(items);
                    displayListings();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    NotificationPopup.showError("Error", "Failed to load listings: " + e.getMessage());
                });
            }
        }).start();
    }

    private void displayListings() {
        // Clear the existing items list
        listingsContainer.getChildren().clear();
        
        // Display all user items
        for (Item item : userItems) {
            listingsContainer.getChildren().add(createListingCard(item));
        }
    }

    private Pane createListingCard(Item item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(15));
        
        // Item details
        Label nameLabel = new Label(item.getName());
        nameLabel.getStyleClass().add("subheader");
        
        Label categoryLabel = new Label("Category: " + item.getCategory());
        Label locationLabel = new Label("Location: " + item.getLocation());
        Label descriptionLabel = new Label("Description: " + item.getDescription());
        Label typeLabel = new Label("Type: " + (item.isFound() ? "Found" : "Lost"));
        typeLabel.getStyleClass().add("status-" + (item.isFound() ? "found" : "lost"));
        
        // Action buttons
        HBox buttonsBox = new HBox(10);
        
        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("button-small");
        editButton.setOnAction(e -> handleEditListing(item));
        
        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("button-small-danger");
        deleteButton.setOnAction(e -> handleDeleteListing(item));
        
        buttonsBox.getChildren().addAll(editButton, deleteButton);
        
        card.getChildren().addAll(nameLabel, categoryLabel, locationLabel, descriptionLabel, typeLabel, buttonsBox);
        
        return card;
    }

    private void handleEditListing(Item item) {
        // Open the report screen prefilled with item data
        Main.getSceneManager().switchToReportItem(item);
    }

    private void handleDeleteListing(Item item) {
        // Confirm deletion
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Are you sure you want to delete this listing?");
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Delete the item asynchronously
                new Thread(() -> {
                    try {
                        boolean success = ApiClient.deleteItem(item.getId());
                        Platform.runLater(() -> {
                            if (success) {
                                NotificationPopup.showSuccess("Success", "Item deleted successfully");
                                userItems.remove(item);
                                displayListings(); // Refresh the display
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
}