package com.foundit.utils;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.PrintWriter;
import java.io.StringWriter;
import com.foundit.ui.Main;

public class NotificationPopup {

    /**
     * Shows a success notification that automatically closes after 3 seconds
     * @param title The title of the notification
     * @param message The message to display
     */
    public static void showSuccess(String title, String message) {
        // For success messages, we'll use a less intrusive approach
        showNonIntrusiveNotification(Alert.AlertType.INFORMATION, title, message, 2000);
    }

    /**
     * Shows an error notification that automatically closes after 3 seconds
     * @param title The title of the notification
     * @param message The message to display
     */
    public static void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message, 4000);
    }

    /**
     * Shows a warning notification that automatically closes after 3 seconds
     * @param title The title of the notification
     * @param message The message to display
     */
    public static void showWarning(String title, String message) {
        showAlert(Alert.AlertType.WARNING, title, message, 3000);
    }

    /**
     * Shows a non-intrusive notification (appears briefly and disappears without blocking)
     * @param alertType The type of alert (INFO, ERROR, WARNING)
     * @param title The title of the notification
     * @param message The message to display
     * @param durationMillis The duration in milliseconds before auto-closing
     */
    private static void showNonIntrusiveNotification(Alert.AlertType alertType, String title, String message, int durationMillis) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            
            // Make the alert always on top but not modal
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            stage.setAlwaysOnTop(true);
            
            // Position the alert at the bottom right of the screen if Main stage is available
            try {
                if (Main.getPrimaryStage() != null) {
                    stage.setX(Main.getPrimaryStage().getX() + Main.getPrimaryStage().getWidth() - 350);
                    stage.setY(Main.getPrimaryStage().getY() + Main.getPrimaryStage().getHeight() - 150);
                }
            } catch (Exception e) {
                // If we can't position it, just let it use default positioning
            }
            
            // Add animation when showing
            stage.setOnShown(event -> {
                MotionUtil.fadeIn(stage.getScene().getRoot(), 200);
                MotionUtil.slideUp(stage.getScene().getRoot(), 200);
            });
            
            // Auto-close after specified duration
            PauseTransition delay = new PauseTransition(Duration.millis(durationMillis));
            delay.setOnFinished(event -> {
                if (alert.isShowing()) {
                    // Add fade out animation before closing
                    MotionUtil.fadeOut(stage.getScene().getRoot(), 150);
                    PauseTransition closeDelay = new PauseTransition(Duration.millis(150));
                    closeDelay.setOnFinished(closeEvent -> alert.close());
                    closeDelay.play();
                }
            });
            delay.play();
            
            // Show without blocking
            alert.show();
        });
    }

    /**
     * Shows a notification with custom duration
     * @param alertType The type of alert (INFO, ERROR, WARNING)
     * @param title The title of the notification
     * @param message The message to display
     * @param durationMillis The duration in milliseconds before auto-closing
     */
    private static void showAlert(Alert.AlertType alertType, String title, String message, int durationMillis) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            
            // Make the alert always on top
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            stage.setAlwaysOnTop(true);
            
            // Add animation when showing
            stage.setOnShown(event -> {
                MotionUtil.fadeIn(stage.getScene().getRoot(), 300);
                MotionUtil.slideDown(stage.getScene().getRoot(), 300);
            });
            
            // Auto-close after specified duration
            PauseTransition delay = new PauseTransition(Duration.millis(durationMillis));
            delay.setOnFinished(event -> {
                if (alert.isShowing()) {
                    // Add fade out animation before closing
                    MotionUtil.fadeOut(stage.getScene().getRoot(), 200);
                    PauseTransition closeDelay = new PauseTransition(Duration.millis(200));
                    closeDelay.setOnFinished(closeEvent -> alert.close());
                    closeDelay.play();
                }
            });
            delay.play();
            
            // Show and wait (but it will auto-close)
            alert.showAndWait();
        });
    }

    /**
     * Shows an exception with stack trace in a scrollable text area
     * @param title The title of the notification
     * @param message The message to display
     * @param exception The exception to display
     */
    public static void showException(String title, String message, Exception exception) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);

            // Create expandable Exception
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            exception.printStackTrace(pw);
            String exceptionText = sw.toString();

            Label label = new Label("The exception stacktrace was:");

            TextArea textArea = new TextArea(exceptionText);
            textArea.setEditable(false);
            textArea.setWrapText(true);

            textArea.setMaxWidth(Double.MAX_VALUE);
            textArea.setMaxHeight(Double.MAX_VALUE);
            GridPane.setVgrow(textArea, Priority.ALWAYS);
            GridPane.setHgrow(textArea, Priority.ALWAYS);

            GridPane expContent = new GridPane();
            expContent.setMaxWidth(Double.MAX_VALUE);
            expContent.add(label, 0, 0);
            expContent.add(textArea, 0, 1);

            // Set expandable Exception into the dialog pane
            alert.getDialogPane().setExpandableContent(expContent);
            
            // Make the alert always on top
            Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
            stage.setAlwaysOnTop(true);
            
            // Add animation when showing
            stage.setOnShown(event -> {
                MotionUtil.fadeIn(stage.getScene().getRoot(), 300);
                MotionUtil.slideDown(stage.getScene().getRoot(), 300);
            });
            
            // Auto-close after 5 seconds
            PauseTransition delay = new PauseTransition(Duration.millis(5000));
            delay.setOnFinished(event -> {
                if (alert.isShowing()) {
                    // Add fade out animation before closing
                    MotionUtil.fadeOut(stage.getScene().getRoot(), 200);
                    PauseTransition closeDelay = new PauseTransition(Duration.millis(200));
                    closeDelay.setOnFinished(closeEvent -> alert.close());
                    closeDelay.play();
                }
            });
            delay.play();
            
            alert.showAndWait();
        });
    }
}