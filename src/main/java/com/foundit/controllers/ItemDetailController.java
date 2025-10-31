package com.foundit.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.stage.Window;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.ResponsiveLayoutUtil;
import com.foundit.models.Item;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.foundit.utils.ApiClient;
import javafx.application.Platform;

public class ItemDetailController {

    @FXML
    private ImageView itemImageView;

    @FXML
    private Label itemNameLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label typeLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Label contactInfoLabel;

    @FXML
    private VBox suggestedMatchesContainer;

    @FXML
    private Button backButton;

    // Store the current item being displayed
    private static Item currentItem;
    
    // Store reference to controller instance
    private static ItemDetailController instance;
    
    // Responsive layout fields
    private boolean isMobileLayout = false;

    @FXML
    private void initialize() {
        System.out.println("Initializing Item Detail Controller");
        instance = this;
        
        // If there's a current item, display it
        if (currentItem != null) {
            displayItem(currentItem);
        }
        
        // Add window resize listener for responsive layout
        addWindowResizeListener();
    }
    
    /**
     * Get the instance of this controller
     */
    public static ItemDetailController getInstance() {
        return instance;
    }

    /**
     * Set the item to display in the detail view
     * @param item The item to display
     */
    public static void setItem(Item item) {
        currentItem = item;
        
        // If controller instance exists, update the UI
        if (instance != null) {
            instance.displayItem(item);
        }
    }
    
    /**
     * Display the item in the UI
     */
    private void displayItem(Item item) {
        // Update UI with item details
        itemNameLabel.setText(item.getName());
        categoryLabel.setText(item.getCategory());
        typeLabel.setText(item.isFound() ? "Found" : "Lost");
        locationLabel.setText(item.getLocation());
        dateLabel.setText(item.getDate() != null ? item.getDate().toString() : "N/A");
        contactInfoLabel.setText(item.getContactInfo());
        
        // Set image based on category
        try {
            String imageUrl = item.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                itemImageView.setImage(new Image(imageUrl, 300, 200, true, true));
            } else {
                // For prototype, we'll use a local placeholder
                itemImageView.setImage(new Image(getClass().getResourceAsStream("/images/placeholder.png"), 300, 200, true, true));
            }
        } catch (Exception e) {
            // If image loading fails, show placeholder text
            itemImageView.setFitWidth(300);
            itemImageView.setFitHeight(200);
        }
        
        // Load suggested matches
        loadSuggestedMatches();
    }

    /**
     * Load suggested matches for the current item
     */
    private void loadSuggestedMatches() {
        // Clear existing matches
        suggestedMatchesContainer.getChildren().clear();
        
        if (currentItem != null) {
            // Fetch suggested matches from backend asynchronously
            new Thread(() -> {
                try {
                    List<Item> matches = ApiClient.getSuggestedMatches(currentItem.getId());
                    Platform.runLater(() -> {
                        displaySuggestedMatches(matches);
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> {
                        // Create mock suggested matches as fallback
                        List<SuggestedMatch> mockMatches = createMockSuggestedMatches();
                        for (SuggestedMatch match : mockMatches) {
                            suggestedMatchesContainer.getChildren().add(createMatchCard(match));
                        }
                    });
                }
            }).start();
        } else {
            // Create mock suggested matches for prototype
            List<SuggestedMatch> matches = createMockSuggestedMatches();
            for (SuggestedMatch match : matches) {
                suggestedMatchesContainer.getChildren().add(createMatchCard(match));
            }
        }
    }

    /**
     * Display suggested matches in the UI
     */
    private void displaySuggestedMatches(List<Item> matches) {
        // Clear existing matches
        suggestedMatchesContainer.getChildren().clear();
        
        // Convert Item objects to SuggestedMatch objects for display
        List<SuggestedMatch> suggestedMatches = new ArrayList<>();
        for (Item item : matches) {
            SuggestedMatch match = new SuggestedMatch(
                item.getName(),
                80, // Mock confidence level
                item.getLocation(),
                item.getDate() != null ? item.getDate() : LocalDate.now()
            );
            suggestedMatches.add(match);
        }
        
        // Display suggested matches as cards
        for (SuggestedMatch match : suggestedMatches) {
            suggestedMatchesContainer.getChildren().add(createMatchCard(match));
        }
    }

    /**
     * Create mock suggested matches for prototype
     */
    private List<SuggestedMatch> createMockSuggestedMatches() {
        List<SuggestedMatch> matches = new ArrayList<>();
        
        matches.add(new SuggestedMatch("Found iPhone 12 Pro", 82, "Engineering Block", LocalDate.now().minusDays(1)));
        matches.add(new SuggestedMatch("Lost iPhone 11", 75, "Library", LocalDate.now().minusDays(3)));
        matches.add(new SuggestedMatch("Found Smartphone", 68, "Cafeteria", LocalDate.now().minusDays(2)));
        matches.add(new SuggestedMatch("Lost Mobile Phone", 65, "Main Building", LocalDate.now().minusDays(4)));
            
        return matches;
    }

    /**
     * Create a card UI element for a suggested match
     */
    private VBox createMatchCard(SuggestedMatch match) {
        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(15));
        card.setSpacing(10);
        
        // Match details
        VBox detailsBox = new VBox(8);
        
        Label nameLabel = new Label(match.getName());
        nameLabel.getStyleClass().add("subheader");
        nameLabel.setStyle("-fx-font-size: 16px;");
        
        // Use responsive layout for match info
        VBox infoBox = new VBox(8);
        
        // Confidence badge with color coding based on confidence level
        String confidenceStyle = getConfidenceStyle(match.getConfidence());
        Label confidenceLabel = new Label("Confidence: " + match.getConfidence() + "%");
        confidenceLabel.getStyleClass().add("confidence-badge");
        confidenceLabel.setStyle(confidenceStyle);
        
        HBox locationDateBox = new HBox(20);
        VBox locationBox = new VBox(3);
        locationBox.getChildren().addAll(
            new Label("Location:"),
            new Label(match.getLocation())
        );
        locationBox.getChildren().get(0).getStyleClass().add("field-label");
        locationBox.getChildren().get(1).getStyleClass().add("field-value");
        
        VBox dateBox = new VBox(3);
        dateBox.getChildren().addAll(
            new Label("Date:"),
            new Label(match.getDate().toString())
        );
        dateBox.getChildren().get(0).getStyleClass().add("field-label");
        dateBox.getChildren().get(1).getStyleClass().add("field-value");
        
        locationDateBox.getChildren().addAll(locationBox, dateBox);
        
        infoBox.getChildren().addAll(confidenceLabel, locationDateBox);
        
        detailsBox.getChildren().addAll(nameLabel, infoBox);
        
        // Action buttons (responsive layout)
        HBox buttonsBox = new HBox(15);
        buttonsBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        
        Button notifyButton = new Button("Notify me");
        notifyButton.getStyleClass().add("button-small");
        notifyButton.setOnAction(e -> {
            NotificationPopup.showSuccess("Notification Set", 
                "You will be notified if this match is confirmed");
        });
        
        Button markButton = new Button("Mark as match");
        markButton.getStyleClass().add("button-small-primary");
        markButton.setOnAction(e -> {
            NotificationPopup.showSuccess("Match Confirmed", 
                "This item has been marked as a match");
        });
        
        buttonsBox.getChildren().addAll(notifyButton, markButton);
        
        card.getChildren().addAll(detailsBox, buttonsBox);
        
        return card;
    }
    
    /**
     * Get confidence style based on confidence level
     */
    private String getConfidenceStyle(int confidence) {
        if (confidence >= 80) {
            return "-fx-background-color: #c8e6c9; -fx-text-fill: #2e7d32; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-border-color: #a5d6a7; -fx-border-width: 1px;";
        } else if (confidence >= 60) {
            return "-fx-background-color: #fff9c4; -fx-text-fill: #f57f17; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-border-color: #fff176; -fx-border-width: 1px;";
        } else {
            return "-fx-background-color: #ffcdd2; -fx-text-fill: #c62828; -fx-font-weight: bold; -fx-padding: 4px 10px; -fx-background-radius: 12px; -fx-border-radius: 12px; -fx-border-color: #ef9a9a; -fx-border-width: 1px;";
        }
    }

    @FXML
    private void handleBack() {
        // Go back to search screen
        System.out.println("Back button clicked");
        Main.getSceneManager().switchToSearchItem();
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
            
            // Adjust layout elements based on screen size
            System.out.println("Item Detail Window size: " + window.getWidth() + "x" + window.getHeight() + 
                ", Mobile layout: " + isMobile);
        }
    }
    
    /**
     * Suggested match class for prototype
     */
    private static class SuggestedMatch {
        private String name;
        private int confidence;
        private String location;
        private LocalDate date;
        
        public SuggestedMatch(String name, int confidence, String location, LocalDate date) {
            this.name = name;
            this.confidence = confidence;
            this.location = location;
            this.date = date;
        }
        
        // Getters
        public String getName() { return name; }
        public int getConfidence() { return confidence; }
        public String getLocation() { return location; }
        public LocalDate getDate() { return date; }
    }
}