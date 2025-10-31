package com.foundit.controllers;

import javafx.animation.FadeTransition;
import javafx.animation.SequentialTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.util.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import com.foundit.ui.Main;
import com.foundit.utils.NotificationPopup;
import com.foundit.utils.WatchlistManager;
import com.foundit.models.Item;
import com.foundit.utils.ResponsiveLayoutUtil;
import com.foundit.utils.ApiClient;
import com.foundit.models.User;
import com.foundit.utils.SearchHistoryManager;
import com.foundit.utils.AutoCompleteManager; // Added import
import javafx.stage.Window;
import javafx.scene.control.Pagination;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.control.ListView; // Added import
import javafx.scene.control.ListCell; // Added import
import javafx.beans.value.ChangeListener; // Added import
import javafx.scene.input.KeyCode; // Added import
import javafx.scene.input.KeyEvent; // Added import

public class SearchItemController {

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private ComboBox<String> typeComboBox;

    @FXML
    private TextField locationField;

    @FXML
    private TextField keywordField;

    @FXML
    private DatePicker startDatePicker;

    @FXML
    private DatePicker endDatePicker;

    @FXML
    private Button searchButton;

    @FXML
    private Button clearButton;

    @FXML
    private VBox resultsContainer;

    @FXML
    private Button backButton;
    
    @FXML
    private ComboBox<String> sortComboBox;
    
    @FXML
    private ComboBox<String> filterComboBox; // New filter for user's items
    
    @FXML
    private Pagination pagination; // New pagination control
    
    @FXML
    private HBox paginationContainer; // Container for pagination control
    
    @FXML
    private Label loadingLabel; // Loading indicator
    
    // New UI elements for search history
    @FXML
    private VBox searchHistoryContainer;
    
    @FXML
    private Button clearHistoryButton;
    
    // Auto-complete elements
    private ListView<String> locationSuggestionsList;
    private ListView<String> keywordSuggestionsList;
    private AutoCompleteManager autoCompleteManager;
    
    // Timer for debounced search
    private Timer searchTimer;
    private static final int DEBOUNCE_DELAY = 300; // 300ms delay
    
    // Pagination constants
    private static final int ITEMS_PER_PAGE = 10;
    private List<Item> allItems = new ArrayList<>();
    private int currentPage = 0;
    
    // Search history manager
    private SearchHistoryManager searchHistoryManager;

    @FXML
    private void initialize() {
        System.out.println("Initializing Search Item Controller");
        
        // Initialize search history manager
        searchHistoryManager = new SearchHistoryManager();
        
        // Initialize auto-complete manager
        autoCompleteManager = new AutoCompleteManager();
        
        // Initialize category combo box
        categoryComboBox.getItems().addAll(
            "All Categories",
            "Electronics", 
            "Clothing", 
            "Books", 
            "Documents", 
            "Keys", 
            "Wallet/Purse", 
            "Jewelry", 
            "Other"
        );
        categoryComboBox.getSelectionModel().select(0);
        
        // Initialize type combo box
        typeComboBox.getItems().addAll("All Types", "Lost", "Found");
        typeComboBox.getSelectionModel().select(0);
        
        // Initialize sort combo box with advanced options
        sortComboBox.getItems().addAll("Newest", "Oldest", "Closest", "Most Similar");
        sortComboBox.getSelectionModel().select(0);
        
        // Initialize filter combo box
        filterComboBox.getItems().addAll("All Items", "My Items");
        filterComboBox.getSelectionModel().select(0);
        
        // Initialize auto-complete suggestions
        initializeAutoComplete();
        
        // Initialize pagination
        paginationContainer.setVisible(false);
        paginationContainer.setManaged(false);
        loadingLabel.setVisible(false);
        loadingLabel.setManaged(false);
        
        // Add listeners for debounced search
        addDebouncedSearchListeners();
        
        // Load initial data
        performSearch();
        
        // Load search history
        loadSearchHistory();
        
        // Add window resize listener for responsive layout
        addWindowResizeListener();
    }
    
    /**
     * Initialize auto-complete functionality for text fields
     */
    private void initializeAutoComplete() {
        // Create suggestion lists
        locationSuggestionsList = new ListView<>();
        keywordSuggestionsList = new ListView<>();
        
        // Style the suggestion lists
        locationSuggestionsList.getStyleClass().add("suggestion-list");
        keywordSuggestionsList.getStyleClass().add("suggestion-list");
        
        // Hide suggestion lists initially
        locationSuggestionsList.setVisible(false);
        locationSuggestionsList.setManaged(false);
        keywordSuggestionsList.setVisible(false);
        keywordSuggestionsList.setManaged(false);
        
        // Add suggestion lists to the UI (they'll be positioned near their respective fields)
        // We'll add them to the parent container in the performSearch method
        
        // Add listeners to text fields for auto-complete
        locationField.textProperty().addListener((observable, oldValue, newValue) -> {
            showSuggestions(newValue, "location", locationSuggestionsList, locationField);
        });
        
        keywordField.textProperty().addListener((observable, oldValue, newValue) -> {
            showSuggestions(newValue, "keyword", keywordSuggestionsList, keywordField);
        });
        
        // Handle selection from suggestion lists
        locationSuggestionsList.setOnMouseClicked(e -> {
            String selected = locationSuggestionsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                locationField.setText(selected);
                hideSuggestions(locationSuggestionsList);
            }
        });
        
        keywordSuggestionsList.setOnMouseClicked(e -> {
            String selected = keywordSuggestionsList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                keywordField.setText(selected);
                hideSuggestions(keywordSuggestionsList);
            }
        });
        
        // Handle keyboard navigation in suggestion lists
        locationField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            handleKeyPress(e, locationSuggestionsList, locationField);
        });
        
        keywordField.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            handleKeyPress(e, keywordSuggestionsList, keywordField);
        });
        
        // Hide suggestions when focus is lost
        locationField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                // Delay hiding to allow for clicks on suggestions
                Timer timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        javafx.application.Platform.runLater(() -> {
                            hideSuggestions(locationSuggestionsList);
                        });
                    }
                }, 150);
            }
        });
        
        keywordField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                // Delay hiding to allow for clicks on suggestions
                Timer timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        javafx.application.Platform.runLater(() -> {
                            hideSuggestions(keywordSuggestionsList);
                        });
                    }
                }, 150);
            }
        });
    }
    
    /**
     * Show suggestions for a given input
     */
    private void showSuggestions(String input, String fieldType, ListView<String> suggestionList, TextField textField) {
        if (input == null || input.trim().isEmpty()) {
            hideSuggestions(suggestionList);
            return;
        }
        
        List<String> suggestions = autoCompleteManager.getSuggestions(input, fieldType);
        
        if (suggestions.isEmpty()) {
            hideSuggestions(suggestionList);
            return;
        }
        
        suggestionList.getItems().setAll(suggestions);
        suggestionList.setVisible(true);
        suggestionList.setManaged(true);
        
        // Position the suggestion list below the text field
        // This is a simplified approach - in a real implementation, you might want to use a more sophisticated positioning
        suggestionList.setPrefHeight(Math.min(suggestions.size() * 25, 150));
        
        // Add to the UI if not already added
        // Note: In a real implementation, you would position this properly in the UI hierarchy
    }
    
    /**
     * Hide the suggestion list
     */
    private void hideSuggestions(ListView<String> suggestionList) {
        suggestionList.setVisible(false);
        suggestionList.setManaged(false);
    }
    
    /**
     * Handle key press events for suggestion navigation
     */
    private void handleKeyPress(KeyEvent e, ListView<String> suggestionList, TextField textField) {
        if (!suggestionList.isVisible()) return;
        
        switch (e.getCode()) {
            case UP:
                int currentIndex = suggestionList.getSelectionModel().getSelectedIndex();
                if (currentIndex > 0) {
                    suggestionList.getSelectionModel().select(currentIndex - 1);
                } else {
                    suggestionList.getSelectionModel().select(suggestionList.getItems().size() - 1);
                }
                e.consume();
                break;
                
            case DOWN:
                int currentIndex2 = suggestionList.getSelectionModel().getSelectedIndex();
                if (currentIndex2 < suggestionList.getItems().size() - 1) {
                    suggestionList.getSelectionModel().select(currentIndex2 + 1);
                } else {
                    suggestionList.getSelectionModel().select(0);
                }
                e.consume();
                break;
                
            case ENTER:
                String selected = suggestionList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    textField.setText(selected);
                    hideSuggestions(suggestionList);
                    e.consume();
                }
                break;
                
            case ESCAPE:
                hideSuggestions(suggestionList);
                e.consume();
                break;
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
        
        // Apply initial layout
        applyResponsiveLayout();
    }
    
    /**
     * Apply responsive layout based on window size
     */
    private void applyResponsiveLayout() {
        Window window = Main.getPrimaryStage().getScene().getWindow();
        if (window != null) {
            // Example: Change layout of filter section based on window width
            // In a real implementation, we would modify the actual layout containers
            System.out.println("Window width: " + window.getWidth() + 
                ", Mobile layout: " + ResponsiveLayoutUtil.isMobileLayout(window));
        }
    }

    @FXML
    private void handleSearch() {
        // Hide any visible suggestions
        hideSuggestions(locationSuggestionsList);
        hideSuggestions(keywordSuggestionsList);
        
        // Save search to history
        saveSearchToHistory();
        
        // Reset to first page when performing a new search
        currentPage = 0;
        // Perform immediate search
        performSearch();
    }
    
    /**
     * Save current search parameters to history
     */
    private void saveSearchToHistory() {
        StringBuilder searchQuery = new StringBuilder();
        
        String category = categoryComboBox.getValue();
        String type = typeComboBox.getValue();
        String location = locationField.getText();
        String keyword = keywordField.getText();
        
        if (category != null && !category.equals("All Categories")) {
            searchQuery.append("Category: ").append(category).append(" ");
        }
        
        if (type != null && !type.equals("All Types")) {
            searchQuery.append("Type: ").append(type).append(" ");
        }
        
        if (location != null && !location.isEmpty()) {
            searchQuery.append("Location: ").append(location).append(" ");
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            searchQuery.append("Keyword: ").append(keyword).append(" ");
        }
        
        String query = searchQuery.toString().trim();
        if (!query.isEmpty()) {
            searchHistoryManager.addSearch(query);
            loadSearchHistory(); // Refresh the history display
        }
    }
    
    /**
     * Load and display search history
     */
    private void loadSearchHistory() {
        if (searchHistoryContainer == null) return;
        
        searchHistoryContainer.getChildren().clear();
        
        List<String> history = searchHistoryManager.getHistory();
        if (history.isEmpty()) {
            Label noHistoryLabel = new Label("No search history");
            noHistoryLabel.getStyleClass().add("text-secondary");
            searchHistoryContainer.getChildren().add(noHistoryLabel);
            return;
        }
        
        // Create a flow pane to hold the history items
        FlowPane historyFlowPane = new FlowPane();
        historyFlowPane.setHgap(5);
        historyFlowPane.setVgap(5);
        
        for (String query : history) {
            Button historyButton = new Button(query);
            historyButton.getStyleClass().add("button-secondary");
            historyButton.setOnAction(e -> {
                // Parse the query and apply to search fields
                applySearchFromHistory(query);
                // Perform the search
                handleSearch();
            });
            
            historyFlowPane.getChildren().add(historyButton);
        }
        
        searchHistoryContainer.getChildren().add(historyFlowPane);
    }
    
    /**
     * Apply search parameters from history
     */
    private void applySearchFromHistory(String query) {
        // Reset all fields first
        categoryComboBox.getSelectionModel().select(0);
        typeComboBox.getSelectionModel().select(0);
        locationField.clear();
        keywordField.clear();
        
        // Parse the query and apply to fields
        String[] parts = query.split(" ");
        for (int i = 0; i < parts.length; i += 2) {
            if (i + 1 < parts.length) {
                String key = parts[i].replace(":", "");
                String value = parts[i + 1];
                
                switch (key.toLowerCase()) {
                    case "category":
                        categoryComboBox.getSelectionModel().select(value);
                        break;
                    case "type":
                        typeComboBox.getSelectionModel().select(value);
                        break;
                    case "location":
                        locationField.setText(value);
                        break;
                    case "keyword":
                        keywordField.setText(value);
                        break;
                }
            }
        }
    }
    
    /**
     * Perform the actual search with current filter values
     */
    private void performSearch() {
        // Show loading indicator
        showLoadingIndicator(true);
        
        // Get filter values
        String category = categoryComboBox.getValue();
        String type = typeComboBox.getValue();
        String location = locationField.getText();
        String keyword = keywordField.getText();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String sortOption = sortComboBox.getValue();
        String filterOption = filterComboBox.getValue();
        
        System.out.println("Search initiated with filters:");
        System.out.println("Category: " + category);
        System.out.println("Type: " + type);
        System.out.println("Location: " + location);
        System.out.println("Keyword: " + keyword);
        System.out.println("Start Date: " + startDate);
        System.out.println("End Date: " + endDate);
        System.out.println("Sort by: " + sortOption);
        System.out.println("Filter by: " + filterOption);
        
        // Perform real search with backend using static method
        try {
            // Determine sort parameters
            String sortBy = null;
            String sortOrder = "desc"; // Default to descending
            
            if (sortOption != null) {
                switch (sortOption) {
                    case "Newest":
                        sortBy = "date";
                        sortOrder = "desc";
                        break;
                    case "Oldest":
                        sortBy = "date";
                        sortOrder = "asc";
                        break;
                    case "Closest":
                        sortBy = "location";
                        sortOrder = "asc";
                        break;
                    case "Most Similar":
                        sortBy = "category";
                        sortOrder = "asc";
                        break;
                    default:
                        // Default sorting
                        break;
                }
            }
            
            // Check if we should filter by user's items
            if ("My Items".equals(filterOption)) {
                ApiClient apiClient = new ApiClient();
                User currentUser = apiClient.getCurrentUser();
                if (currentUser != null) {
                    List<Item> userItems = ApiClient.getUserListings(currentUser.getId());
                    allItems = new ArrayList<>(userItems);
                    System.out.println("Retrieved " + allItems.size() + " items for current user");
                } else {
                    allItems = new ArrayList<>();
                }
            } else {
                // Perform advanced search
                List<Item> items = ApiClient.searchItemsAdvanced(
                    category, 
                    type, 
                    location, 
                    keyword, 
                    startDate, 
                    endDate, 
                    sortBy, 
                    sortOrder
                );
                allItems = new ArrayList<>(items);
                System.out.println("Search returned " + allItems.size() + " items");
            }
            
            // Apply sorting to all items
            applySorting();
            
            // Show notification
            NotificationPopup.showSuccess("Search Complete", "Found " + allItems.size() + " items matching your criteria");
            
            // Update pagination
            updatePagination();
            
            // Show first page of results
            showPage(0);
            
        } catch (Exception e) {
            System.err.println("Search error: " + e.getMessage());
            e.printStackTrace();
            NotificationPopup.showError("Search Error", "An error occurred during search. Please try again.");
            
            // Load mock data as fallback
            loadMockDataWithAnimation();
        } finally {
            // Hide loading indicator
            showLoadingIndicator(false);
        }
    }
    
    /**
     * Apply sorting to the current list of items
     */
    private void applySorting() {
        String sortOption = sortComboBox.getValue();
        if (sortOption != null) {
            switch (sortOption) {
                case "Newest":
                    // Sort by date (newest first), handling null dates
                    allItems.sort(Comparator.comparing(Item::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
                    break;
                case "Oldest":
                    // Sort by date (oldest first), handling null dates
                    allItems.sort(Comparator.comparing(Item::getDate, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                case "Closest":
                    // For prototype, sort by location alphabetically, handling null locations
                    allItems.sort(Comparator.comparing(Item::getLocation, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                case "Most Similar":
                    // For prototype, sort by category, handling null categories
                    allItems.sort(Comparator.comparing(Item::getCategory, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                default:
                    // Default order (newest first)
                    allItems.sort(Comparator.comparing(Item::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
                    break;
            }
        }
    }
    
    /**
     * Update pagination controls based on the number of items
     */
    private void updatePagination() {
        int pageCount = (int) Math.ceil((double) allItems.size() / ITEMS_PER_PAGE);
        if (pageCount <= 1) {
            paginationContainer.setVisible(false);
            paginationContainer.setManaged(false);
        } else {
            pagination.setPageCount(pageCount);
            pagination.setCurrentPageIndex(0);
            paginationContainer.setVisible(true);
            paginationContainer.setManaged(true);
            
            // Add page change listener
            pagination.currentPageIndexProperty().addListener((obs, oldIndex, newIndex) -> {
                showPage(newIndex.intValue());
            });
        }
    }
    
    /**
     * Show a specific page of results
     * @param pageIndex The index of the page to show
     */
    private void showPage(int pageIndex) {
        currentPage = pageIndex;
        int startIndex = pageIndex * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, allItems.size());
        
        List<Item> pageItems = allItems.subList(startIndex, endIndex);
        loadRealDataWithAnimation(pageItems);
    }
    
    /**
     * Show or hide the loading indicator
     * @param show Whether to show or hide the loading indicator
     */
    private void showLoadingIndicator(boolean show) {
        loadingLabel.setVisible(show);
        loadingLabel.setManaged(show);
        if (show) {
            resultsContainer.getChildren().clear();
        }
    }

    @FXML
    private void handleClear() {
        // Clear all filters
        categoryComboBox.getSelectionModel().select(0);
        typeComboBox.getSelectionModel().select(0);
        locationField.clear();
        keywordField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        sortComboBox.getSelectionModel().select(0);
        filterComboBox.getSelectionModel().select(0);
        
        System.out.println("Filters cleared");
        
        // Show notification
        NotificationPopup.showSuccess("Filters Cleared", "All search filters have been reset");
        
        // Reload data with animation
        performSearch();
    }
    
    @FXML
    private void handleClearHistory() {
        searchHistoryManager.clearHistory();
        loadSearchHistory();
        NotificationPopup.showSuccess("History Cleared", "Search history has been cleared");
    }

    @FXML
    private void handleBack() {
        // Go back to home screen
        System.out.println("Back button clicked");
        Main.getSceneManager().switchToHome();
    }
    
    /**
     * Add listeners for debounced search functionality
     */
    private void addDebouncedSearchListeners() {
        // Add listeners to all input fields for debounced search
        categoryComboBox.setOnAction(e -> debounceSearch());
        typeComboBox.setOnAction(e -> debounceSearch());
        locationField.textProperty().addListener((observable, oldValue, newValue) -> debounceSearch());
        keywordField.textProperty().addListener((observable, oldValue, newValue) -> debounceSearch());
        startDatePicker.setOnAction(e -> debounceSearch());
        endDatePicker.setOnAction(e -> debounceSearch());
        sortComboBox.setOnAction(e -> debounceSearch());
        filterComboBox.setOnAction(e -> {
            // Reset to first page when changing filter
            currentPage = 0;
            debounceSearch();
        });
    }
    
    /**
     * Debounce search requests
     */
    private void debounceSearch() {
        // Cancel previous timer if exists
        if (searchTimer != null) {
            searchTimer.cancel();
        }
        
        // Create new timer with delay
        searchTimer = new Timer();
        searchTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                // Run on JavaFX Application Thread
                javafx.application.Platform.runLater(() -> {
                    performSearch();
                });
            }
        }, DEBOUNCE_DELAY);
    }
    
    /**
     * Load real data with animation
     */
    private void loadRealDataWithAnimation(List<Item> items) {
        // Animate list updates
        animateResultsUpdate(items);
    }
    
    /**
     * Load mock data with animation (fallback)
     */
    private void loadMockDataWithAnimation() {
        loadMockDataWithAnimation(true); // With animation
    }
    
    /**
     * Load mock data with optional animation
     * @param withAnimation Whether to animate the loading
     */
    private void loadMockDataWithAnimation(boolean withAnimation) {
        // Create mock items
        List<Item> mockItems = createMockItems();
        
        // Apply sorting
        String sortOption = sortComboBox.getValue();
        if (sortOption != null) {
            switch (sortOption) {
                case "Newest":
                    // Sort by date (newest first), handling null dates
                    mockItems.sort(Comparator.comparing(Item::getDate, Comparator.nullsLast(Comparator.reverseOrder())));
                    break;
                case "Closest":
                    // For prototype, sort by location alphabetically, handling null locations
                    mockItems.sort(Comparator.comparing(Item::getLocation, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                case "Most Similar":
                    // For prototype, sort by category, handling null categories
                    mockItems.sort(Comparator.comparing(Item::getCategory, Comparator.nullsLast(Comparator.naturalOrder())));
                    break;
                default:
                    // Default order
                    break;
            }
        }
        
        if (withAnimation) {
            // Animate list updates
            animateResultsUpdate(mockItems);
        } else {
            // Clear existing results
            resultsContainer.getChildren().clear();
            
            // Display mock items as cards
            for (Item item : mockItems) {
                resultsContainer.getChildren().add(createItemCard(item));
            }
        }
    }
    
    /**
     * Create mock items for prototype (fallback)
     */
    private List<Item> createMockItems() {
        List<Item> items = new ArrayList<>();
        
        Item item1 = new Item();
        item1.setName("Lost iPhone 12");
        item1.setCategory("Electronics");
        item1.setFound(false);
        item1.setLocation("Library");
        item1.setDate(LocalDate.now().minusDays(2));
        item1.setContactInfo("contact1@srmist.edu.in");
        items.add(item1);
        
        Item item2 = new Item();
        item2.setName("Found Wallet");
        item2.setCategory("Wallet/Purse");
        item2.setFound(true);
        item2.setLocation("Cafeteria");
        item2.setDate(LocalDate.now().minusDays(1));
        item2.setContactInfo("contact2@srmist.edu.in");
        items.add(item2);
        
        Item item3 = new Item();
        item3.setName("Lost Keys");
        item3.setCategory("Keys");
        item3.setFound(false);
        item3.setLocation("Main Building");
        item3.setDate(LocalDate.now().minusDays(3));
        item3.setContactInfo("contact3@srmist.edu.in");
        items.add(item3);
        
        Item item4 = new Item();
        item4.setName("Found Textbook");
        item4.setCategory("Books");
        item4.setFound(true);
        item4.setLocation("Engineering Block");
        item4.setDate(LocalDate.now().minusDays(5));
        item4.setContactInfo("contact4@srmist.edu.in");
        items.add(item4);
        
        Item item5 = new Item();
        item5.setName("Lost Sunglasses");
        item5.setCategory("Other");
        item5.setFound(false);
        item5.setLocation("Sports Complex");
        item5.setDate(LocalDate.now().minusDays(4));
        item5.setContactInfo("contact5@srmist.edu.in");
        items.add(item5);
            
        return items;
    }
    
    /**
     * Open item detail view for the selected item
     */
    private void openItemDetail(Item item) {
        System.out.println("Opening item detail for: " + item.getName());
        ItemDetailController.setItem(item);
        Main.getSceneManager().switchToItemDetail();
    }
    
    /**
     * Create a card UI element for an item
     */
    private Pane createItemCard(Item item) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(15));
        
        // Make the card clickable to open item detail
        card.setOnMouseClicked(e -> {
            openItemDetail(item);
        });
        card.setStyle(card.getStyle() + "-fx-cursor: hand;");
        
        // Create a unique ID for the item (using name and date for prototype)
        String itemId = item.getName() + "_" + (item.getDate() != null ? item.getDate().toString() : "N/A");
        
        // Image preview
        ImageView imageView = new ImageView();
        imageView.setFitWidth(200);
        imageView.setFitHeight(150);
        imageView.setPreserveRatio(true);
        
        // Set image based on category
        try {
            String imageUrl = item.getImageUrl();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                imageView.setImage(new Image(imageUrl, 200, 150, true, true));
            } else {
                // For prototype, we'll use a local placeholder
                imageView.setImage(new Image(getClass().getResourceAsStream("/images/placeholder.png"), 200, 150, true, true));
            }
        } catch (Exception e) {
            // If image loading fails, show placeholder
            Label placeholder = new Label("[Image: " + item.getCategory() + "]");
            placeholder.getStyleClass().add("image-placeholder");
            placeholder.setPrefSize(200, 150);
            card.getChildren().add(placeholder);
        }
        
        // Item name
        Label nameLabel = new Label(item.getName());
        nameLabel.getStyleClass().add("subheader");
        
        // Status label with color coding
        Label statusLabel = new Label(item.isFound() ? "Found" : "Lost");
        statusLabel.getStyleClass().add("status-" + (item.isFound() ? "found" : "lost"));
        
        // Item details
        HBox detailsBox = new HBox(20);
        detailsBox.setSpacing(20);
        
        VBox leftDetails = new VBox(5);
        leftDetails.getChildren().addAll(
            new Label("Category: " + item.getCategory()),
            new Label("Location: " + item.getLocation()),
            new Label("Date: " + (item.getDate() != null ? item.getDate().toString() : "N/A"))
        );
        
        VBox rightDetails = new VBox(5);
        rightDetails.getChildren().addAll(
            new Label("Contact: " + item.getContactInfo()),
            new Label("Status: " + (item.getStatus() != null ? item.getStatus() : "Active"))
        );
        
        detailsBox.getChildren().addAll(leftDetails, rightDetails);
        
        // Micro-interactions: Heart icon and ellipsis menu
        HBox actionsBar = new HBox(10);
        actionsBar.setStyle("-fx-alignment: center-right;");
        
        // Heart icon for watchlist
        Label heartIcon = new Label("♡");
        heartIcon.setStyle("-fx-font-size: 20px; -fx-cursor: hand;");
        
        // Check if item is already watched
        WatchlistManager watchlistManager = WatchlistManager.getInstance();
        if (watchlistManager.isWatched(itemId)) {
            heartIcon.setText("♥");
            heartIcon.setStyle("-fx-font-size: 20px; -fx-cursor: hand; -fx-text-fill: red;");
        }
        
        // Heart icon click handler
        heartIcon.setOnMouseClicked(e -> {
            if (watchlistManager.isWatched(itemId)) {
                // Unwatch item
                watchlistManager.unwatchItem(itemId);
                heartIcon.setText("♡");
                heartIcon.setStyle("-fx-font-size: 20px; -fx-cursor: hand;");
                NotificationPopup.showSuccess("Unwatched", "Removed item from watchlist");
            } else {
                // Watch item
                watchlistManager.watchItem(itemId);
                heartIcon.setText("♥");
                heartIcon.setStyle("-fx-font-size: 20px; -fx-cursor: hand; -fx-text-fill: red;");
                NotificationPopup.showSuccess("Watched", "Added item to watchlist");
            }
            // Consume the event to prevent card click
            e.consume();
        });
        
        // Ellipsis menu for share/report
        Label ellipsisMenu = new Label("⋮");
        ellipsisMenu.setStyle("-fx-font-size: 20px; -fx-cursor: hand;");
        
        // Ellipsis menu click handler
        ellipsisMenu.setOnMouseClicked(e -> {
            // Create simple context menu for share/report
            javafx.scene.control.ContextMenu contextMenu = new javafx.scene.control.ContextMenu();
            
            javafx.scene.control.MenuItem shareItem = new javafx.scene.control.MenuItem("Share");
            shareItem.setOnAction(event -> {
                // Create JSON representation of the item
                String itemJson = "{\n" +
                    "  \"name\": \"" + item.getName() + "\",\n" +
                    "  \"category\": \"" + item.getCategory() + "\",\n" +
                    "  \"type\": \"" + (item.isFound() ? "Found" : "Lost") + "\",\n" +
                    "  \"location\": \"" + item.getLocation() + "\",\n" +
                    "  \"date\": \"" + (item.getDate() != null ? item.getDate().toString() : "N/A") + "\",\n" +
                    "  \"contact\": \"" + item.getContactInfo() + "\"\n" +
                    "}";
                
                // Copy to clipboard
                Clipboard clipboard = Clipboard.getSystemClipboard();
                ClipboardContent content = new ClipboardContent();
                content.putString(itemJson);
                clipboard.setContent(content);
                
                NotificationPopup.showSuccess("Shared", "Item details copied to clipboard");
            });
            
            javafx.scene.control.MenuItem reportItem = new javafx.scene.control.MenuItem("Report");
            reportItem.setOnAction(event -> {
                NotificationPopup.showSuccess("Reported", "Item has been reported");
            });
            
            contextMenu.getItems().addAll(shareItem, reportItem);
            
            // Show context menu at the ellipsis icon position
            contextMenu.show(ellipsisMenu, javafx.geometry.Side.BOTTOM, 0, 0);
            // Consume the event to prevent card click
            e.consume();
        });
        
        actionsBar.getChildren().addAll(heartIcon, ellipsisMenu);
        
        card.getChildren().addAll(imageView, nameLabel, statusLabel, detailsBox, actionsBar);
        
        return card;
    }
    
    /**
     * Animate results update with smooth transitions
     * @param newItems The new items to display
     */
    private void animateResultsUpdate(List<Item> newItems) {
        // Create new cards
        List<Node> newCards = new ArrayList<>();
        for (Item item : newItems) {
            newCards.add(createItemCard(item));
        }
        
        // Create fade out transition for existing items
        List<FadeTransition> fadeOutTransitions = new ArrayList<>();
        for (Node node : resultsContainer.getChildren()) {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(150), node);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOutTransitions.add(fadeOut);
        }
        
        // Play fade out transitions
        if (!fadeOutTransitions.isEmpty()) {
            SequentialTransition fadeOutSequence = new SequentialTransition(
                fadeOutTransitions.toArray(new FadeTransition[0]));
            fadeOutSequence.setOnFinished(e -> {
                // Clear container
                resultsContainer.getChildren().clear();
                
                // Add new cards with fade in
                resultsContainer.getChildren().addAll(newCards);
                
                // Create fade in transitions
                List<FadeTransition> fadeInTransitions = new ArrayList<>();
                for (Node node : newCards) {
                    node.setOpacity(0.0);
                    FadeTransition fadeIn = new FadeTransition(Duration.millis(150), node);
                    fadeIn.setFromValue(0.0);
                    fadeIn.setToValue(1.0);
                    fadeInTransitions.add(fadeIn);
                }
                
                // Play fade in transitions
                if (!fadeInTransitions.isEmpty()) {
                    SequentialTransition fadeInSequence = new SequentialTransition(
                        fadeInTransitions.toArray(new FadeTransition[0]));
                    fadeInSequence.play();
                }
            });
            fadeOutSequence.play();
        } else {
            // If no existing items, just add new cards with fade in
            resultsContainer.getChildren().addAll(newCards);
            
            // Create fade in transitions
            List<FadeTransition> fadeInTransitions = new ArrayList<>();
            for (Node node : newCards) {
                node.setOpacity(0.0);
                FadeTransition fadeIn = new FadeTransition(Duration.millis(150), node);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeInTransitions.add(fadeIn);
            }
            
            // Play fade in transitions
            if (!fadeInTransitions.isEmpty()) {
                SequentialTransition fadeInSequence = new SequentialTransition(
                    fadeInTransitions.toArray(new FadeTransition[0]));
                fadeInSequence.play();
            }
        }
    }
}