package com.foundit.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.foundit.utils.GlobalExceptionHandler;

public class Main extends Application {

    private static Stage primaryStage;
    private static SceneManager sceneManager;

    @Override
    public void start(Stage primaryStage) {
        Main.primaryStage = primaryStage;
        Main.sceneManager = new SceneManager(primaryStage);
        
        // Register global exception handler
        GlobalExceptionHandler.getInstance().register();
        
        // Set the initial scene to login
        sceneManager.switchToLogin();
        
        primaryStage.setTitle("FoundIt - Lost and Found Application");
        
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        // Shutdown the scene manager when application closes
        if (sceneManager != null) {
            sceneManager.shutdown();
        }
        super.stop();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static SceneManager getSceneManager() {
        return sceneManager;
    }

    public static void main(String[] args) {
        // Register global exception handler
        GlobalExceptionHandler.getInstance().register();
        
        launch(args);
    }
}