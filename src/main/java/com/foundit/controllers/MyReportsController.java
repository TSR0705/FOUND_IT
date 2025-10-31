package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.ScrollPane;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.models.Item;
import com.foundit.utils.ApiClient;
import com.foundit.utils.SessionManager;
import com.foundit.models.User;
import javafx.scene.Node;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class MyReportsController {

    @FXML
    private VBox reportsContainer;

    @FXML
    private Button backButton;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private void initialize() {
        System.out.println("Initializing My Reports Controller");
        loadUserReports();
    }

    private void loadUserReports() {
        try {
            // Clear existing reports
            reportsContainer.getChildren().clear();
            
            // Get current user
            User currentUser = SessionManager.getUser();
            if (currentUser == null) {
                NotificationPopup.showError("Not Logged In", "Please log in to view your reports.");
                return;
            }
            
            // Get user reports from API
            List<Item> userReports = ApiClient.getUserReports(currentUser.getId());
            
            // Display reports
            for (Item item : userReports) {
                reportsContainer.getChildren().add(createReportCard(item));
            }
            
            System.out.println("Loaded " + userReports.size() + " user reports");
        } catch (Exception e) {
            System.err.println("Error loading user reports: " + e.getMessage());
            e.printStackTrace();
            NotificationPopup.showError("Error", "Failed to load your reports. Please try again.");
        }
    }

    private List<Item> createMockUserReports() {
        List<Item> reports = new ArrayList<>();
        
        Item item1 = new Item();
        item1.setName("Lost iPhone 12");
        item1.setCategory("Electronics");
        item1.setFound(false);
        item1.setLocation("Library");
        item1.setDate(LocalDate.now().minusDays(5));
        item1.setContactInfo("user1@srmist.edu.in");
        item1.setStatus("ACTIVE");
        reports.add(item1);
        
        Item item2 = new Item();
        item2.setName("Found Wallet");
        item2.setCategory("Wallet/Purse");
        item2.setFound(true);
        item2.setLocation("Cafeteria");
        item2.setDate(LocalDate.now().minusDays(2));
        item2.setContactInfo("user1@srmist.edu.in");
        item2.setStatus("MATCHED");
        reports.add(item2);
        
        return reports;
    }

    private Node createReportCard(Item item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(15));
        card.setPrefWidth(300);
        
        // Item name
        Label nameLabel = new Label(item.getName());
        nameLabel.getStyleClass().add("subheader");
        
        // Status label with color coding
        Label statusLabel = new Label("Status: " + item.getStatus());
        statusLabel.getStyleClass().add("status-" + item.getStatus().toLowerCase());
        
        // Item details
        VBox detailsBox = new VBox(5);
        detailsBox.getChildren().addAll(
            new Label("Category: " + item.getCategory()),
            new Label("Location: " + item.getLocation()),
            new Label("Date: " + (item.getDate() != null ? item.getDate().toString() : "N/A")),
            new Label("Contact: " + item.getContactInfo())
        );
        
        // Type indicator
        Label typeLabel = new Label(item.isFound() ? "FOUND" : "LOST");
        typeLabel.getStyleClass().add("badge");
        typeLabel.setStyle(item.isFound() ? 
            "-fx-background-color: #4CAF50; -fx-text-fill: white;" : 
            "-fx-background-color: #F44336; -fx-text-fill: white;");
        
        // Layout
        HBox headerBox = new HBox(10);
        headerBox.getChildren().addAll(nameLabel, typeLabel);
        
        card.getChildren().addAll(headerBox, statusLabel, detailsBox);
        
        return card;
    }

    @FXML
    private void handleBack() {
        // Go back to home screen
        System.out.println("Back button clicked");
        Main.getSceneManager().switchToHome();
    }
}