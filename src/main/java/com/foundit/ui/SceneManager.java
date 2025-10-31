package com.foundit.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SceneManager {
    private Stage primaryStage;
    private Map<String, Scene> sceneCache;
    private ExecutorService backgroundExecutor;
    private Map<String, Boolean> preloadStatus;
    private Map<String, Parent> preloadedFXML;

    public SceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.sceneCache = new HashMap<>();
        this.preloadStatus = new HashMap<>();
        this.preloadedFXML = new HashMap<>();
        this.backgroundExecutor = Executors.newFixedThreadPool(3);
        
        // Initialize preload status for key screens
        preloadStatus.put("home.fxml", false);
        preloadStatus.put("search_item.fxml", false);
        preloadStatus.put("report_item.fxml", false);
        
        // Start preloading in background
        preloadKeyScreens();
    }

    /**
     * Preload key screens in background to reduce UI jank
     */
    private void preloadKeyScreens() {
        String[] keyScreens = {"home.fxml", "search_item.fxml", "report_item.fxml", "LostItems.fxml", "FoundItems.fxml"};
        
        for (String fxmlFile : keyScreens) {
            final String file = fxmlFile;
            CompletableFuture.supplyAsync(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + file));
                    Parent root = loader.load();
                    return root;
                } catch (IOException e) {
                    System.err.println("Error preloading FXML file: " + file);
                    e.printStackTrace();
                    return null;
                }
            }, backgroundExecutor).thenAccept(root -> {
                if (root != null) {
                    preloadedFXML.put(file, root);
                    preloadStatus.put(file, true);
                    System.out.println("Preloaded: " + file);
                }
            });
        }
    }

    /**
     * Create a loading shimmer effect for UI components
     */
    private Parent createLoadingShimmer() {
        VBox loadingContainer = new VBox(10);
        loadingContainer.getStyleClass().add("loading-container");
        
        // Create shimmer rectangles
        for (int i = 0; i < 5; i++) {
            Rectangle shimmerRect = new Rectangle(300, 20);
            shimmerRect.getStyleClass().add("loading-shimmer-animated");
            loadingContainer.getChildren().add(shimmerRect);
        }
        
        Label loadingLabel = new Label("Loading...");
        loadingLabel.getStyleClass().add("loading-text");
        loadingContainer.getChildren().add(loadingLabel);
        
        StackPane root = new StackPane(loadingContainer);
        return root;
    }

    /**
     * Load FXML with loading shimmer if not yet preloaded
     */
    public void loadFXML(String fxmlFile) {
        try {
            // Check if scene is already cached
            if (sceneCache.containsKey(fxmlFile)) {
                Scene cachedScene = sceneCache.get(fxmlFile);
                // Apply theme to cached scene
                ThemeService.getInstance().applyTheme(cachedScene);
                primaryStage.setScene(cachedScene);
                return;
            }
            
            // Check if preloaded
            if (preloadStatus.getOrDefault(fxmlFile, false) && preloadedFXML.containsKey(fxmlFile)) {
                Parent root = preloadedFXML.get(fxmlFile);
                Scene scene = new Scene(root);
                
                // Apply theme
                ThemeService.getInstance().applyTheme(scene);
                
                // Set proper tab order
                setTabOrder(root, fxmlFile);
                
                // Cache the scene for future use
                sceneCache.put(fxmlFile, scene);
                
                primaryStage.setScene(scene);
                return;
            }
            
            // Show loading shimmer while loading
            Parent loadingRoot = createLoadingShimmer();
            Scene loadingScene = new Scene(loadingRoot);
            ThemeService.getInstance().applyTheme(loadingScene);
            primaryStage.setScene(loadingScene);
            
            // Load FXML in background
            CompletableFuture.supplyAsync(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxmlFile));
                    return loader.load();
                } catch (IOException e) {
                    System.err.println("Error loading FXML file: " + fxmlFile);
                    e.printStackTrace();
                    return null;
                }
            }, backgroundExecutor).thenAccept(root -> {
                if (root != null) {
                    // Run on JavaFX Application Thread
                    javafx.application.Platform.runLater(() -> {
                        try {
                            Scene scene = new Scene((Parent) root);
                            
                            // Apply theme
                            ThemeService.getInstance().applyTheme(scene);
                            
                            // Set proper tab order
                            setTabOrder((Parent) root, fxmlFile);
                            
                            // Cache the scene for future use
                            sceneCache.put(fxmlFile, scene);
                            
                            primaryStage.setScene(scene);
                        } catch (Exception e) {
                            System.err.println("Error setting scene for: " + fxmlFile);
                            e.printStackTrace();
                        }
                    });
                }
            });
        } catch (Exception e) {
            System.err.println("Unexpected error loading FXML file: " + fxmlFile);
            e.printStackTrace();
        }
    }
    
    /**
     * Set proper tab order for different screens
     * @param root The root node of the scene
     * @param fxmlFile The FXML file name
     */
    private void setTabOrder(Parent root, String fxmlFile) {
        switch (fxmlFile) {
            case "login.fxml":
                setLoginTabOrder(root);
                break;
            case "home.fxml":
                setHomeTabOrder(root);
                break;
            case "report_item.fxml":
                setReportItemTabOrder(root);
                break;
            case "search_item.fxml":
                setSearchItemTabOrder(root);
                break;
            default:
                // For other screens, let JavaFX handle default tab order
                break;
        }
    }
    
    public void switchToLogin() {
        loadFXML("login.fxml");
    }

    public void switchToRegister() {
        loadFXML("register.fxml");
    }

    public void switchToHome() {
        loadFXML("home.fxml");
    }

    public void switchToReportItem() {
        loadFXML("report_item.fxml");
    }
    
    public void switchToReportItem(com.foundit.models.Item item) {
        // Set the item to prefill before loading the FXML
        com.foundit.controllers.ReportItemController.setItemToPrefill(item);
        loadFXML("report_item.fxml");
    }

    public void switchToSearchItem() {
        loadFXML("search_item.fxml");
    }
    
    public void switchToSettings() {
        loadFXML("settings.fxml");
    }
    
    public void switchToProfile() {
        loadFXML("profile.fxml");
    }
    
    public void switchToMyListings() {
        loadFXML("my_listings.fxml");
    }
    
    public void switchToItemDetail() {
        loadFXML("item_detail.fxml");
    }
    
    public void switchToMyReports() {
        loadFXML("my_reports.fxml");
    }
    
    public void switchToLostItems() {
        loadFXML("LostItems.fxml");
    }
    
    public void switchToFoundItems() {
        loadFXML("FoundItems.fxml");
    }
    
    /**
     * Method to clear scene cache if needed
     */
    public void clearCache() {
        sceneCache.clear();
    }
    
    /**
     * Method to remove specific scene from cache
     */
    public void removeFromCache(String fxmlFile) {
        sceneCache.remove(fxmlFile);
    }
    
    /**
     * Shutdown background executor
     */
    public void shutdown() {
        if (backgroundExecutor != null && !backgroundExecutor.isShutdown()) {
            backgroundExecutor.shutdown();
        }
    }
    
    /**
     * Check if a screen is preloaded
     */
    public boolean isPreloaded(String fxmlFile) {
        return preloadStatus.getOrDefault(fxmlFile, false);
    }
    
    /**
     * Toggle between themes
     */
    public void toggleTheme() {
        Scene currentScene = primaryStage.getScene();
        if (currentScene != null) {
            ThemeService.getInstance().toggleTheme(currentScene);
        }
    }
    
    /**
     * Set tab order for login screen: email -> password -> login -> register
     */
    private void setLoginTabOrder(Parent root) {
        TextField emailField = (TextField) root.lookup("#emailField");
        PasswordField passwordField = (PasswordField) root.lookup("#passwordField");
        Button loginButton = (Button) root.lookup("#loginButton");
        Button registerButton = (Button) root.lookup("#registerButton");
        
        if (emailField != null && passwordField != null && loginButton != null && registerButton != null) {
            // Create a list of focusable nodes in the desired order
            List<Node> focusOrder = new ArrayList<>();
            focusOrder.add(emailField);
            focusOrder.add(passwordField);
            focusOrder.add(loginButton);
            focusOrder.add(registerButton);
            
            // Set the focus traversal policy
            setFocusTraversalPolicy(focusOrder);
            
            // Set initial focus to email field
            emailField.requestFocus();
        }
    }
    
    /**
     * Set tab order for home screen: report lost -> report found -> search -> my reports -> theme -> logout
     */
    private void setHomeTabOrder(Parent root) {
        Button reportLostItemButton = (Button) root.lookup("#reportLostItemButton");
        Button reportFoundItemButton = (Button) root.lookup("#reportFoundItemButton");
        Button searchItemsButton = (Button) root.lookup("#searchItemsButton");
        Button myReportsButton = (Button) root.lookup("#myReportsButton");
        Button themeToggleButton = (Button) root.lookup("#themeToggleButton");
        Button logoutButton = (Button) root.lookup("#logoutButton");
        
        if (reportLostItemButton != null && reportFoundItemButton != null && 
            searchItemsButton != null && myReportsButton != null && 
            themeToggleButton != null && logoutButton != null) {
            
            // Create a list of focusable nodes in the desired order
            List<Node> focusOrder = new ArrayList<>();
            focusOrder.add(reportLostItemButton);
            focusOrder.add(reportFoundItemButton);
            focusOrder.add(searchItemsButton);
            focusOrder.add(myReportsButton);
            focusOrder.add(themeToggleButton);
            focusOrder.add(logoutButton);
            
            // Set the focus traversal policy
            setFocusTraversalPolicy(focusOrder);
            
            // Set initial focus to report lost button
            reportLostItemButton.requestFocus();
        }
    }
    
    /**
     * Set tab order for report item screen following logical form order
     */
    private void setReportItemTabOrder(Parent root) {
        RadioButton lostRadioButton = (RadioButton) root.lookup("#lostRadioButton");
        RadioButton foundRadioButton = (RadioButton) root.lookup("#foundRadioButton");
        TextField itemNameField = (TextField) root.lookup("#itemNameField");
        ComboBox<String> categoryComboBox = (ComboBox<String>) root.lookup("#categoryComboBox");
        TextArea descriptionArea = (TextArea) root.lookup("#descriptionArea");
        TextField locationField = (TextField) root.lookup("#locationField");
        DatePicker datePicker = (DatePicker) root.lookup("#datePicker");
        TextField photoPathField = (TextField) root.lookup("#photoPathField");
        Button browseButton = (Button) root.lookup("#browseButton");
        TextField contactInfoField = (TextField) root.lookup("#contactInfoField");
        Button submitButton = (Button) root.lookup("#submitButton");
        Button cancelButton = (Button) root.lookup("#cancelButton");
        
        // Create a list of focusable nodes in the desired order
        List<Node> focusOrder = new ArrayList<>();
        if (lostRadioButton != null) focusOrder.add(lostRadioButton);
        if (foundRadioButton != null) focusOrder.add(foundRadioButton);
        if (itemNameField != null) focusOrder.add(itemNameField);
        if (categoryComboBox != null) focusOrder.add(categoryComboBox);
        if (descriptionArea != null) focusOrder.add(descriptionArea);
        if (locationField != null) focusOrder.add(locationField);
        if (datePicker != null) focusOrder.add(datePicker);
        if (photoPathField != null) focusOrder.add(photoPathField);
        if (browseButton != null) focusOrder.add(browseButton);
        if (contactInfoField != null) focusOrder.add(contactInfoField);
        if (submitButton != null) focusOrder.add(submitButton);
        if (cancelButton != null) focusOrder.add(cancelButton);
        
        // Set the focus traversal policy
        setFocusTraversalPolicy(focusOrder);
        
        // Set initial focus to item name field
        if (itemNameField != null) {
            itemNameField.requestFocus();
        }
    }
    
    /**
     * Set tab order for search item screen (implementation would depend on the actual UI)
     */
    private void setSearchItemTabOrder(Parent root) {
        // For search screen, let JavaFX handle default tab order
        // This can be enhanced based on the actual search screen implementation
    }
    
    /**
     * Set focus traversal policy for a list of nodes
     * @param focusOrder List of nodes in the desired focus order
     */
    private void setFocusTraversalPolicy(List<Node> focusOrder) {
        if (focusOrder.size() < 2) {
            return;
        }
        
        // Set forward traversal
        for (int i = 0; i < focusOrder.size() - 1; i++) {
            Node current = focusOrder.get(i);
            Node next = focusOrder.get(i + 1);
            if (current instanceof Control) {
                ((Control) current).setFocusTraversable(true);
            }
        }
        
        // Set the last node to loop back to the first
        Node last = focusOrder.get(focusOrder.size() - 1);
        Node first = focusOrder.get(0);
        if (last instanceof Control) {
            ((Control) last).setFocusTraversable(true);
        }
    }
}