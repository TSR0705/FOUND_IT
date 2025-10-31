package com.foundit.utils;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public class MotionUtil {
    
    /**
     * Fade in a node with the specified duration
     * @param node The node to fade in
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void fadeIn(Node node, int durationMillis) {
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(durationMillis), node);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.play();
    }
    
    /**
     * Fade out a node with the specified duration
     * @param node The node to fade out
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void fadeOut(Node node, int durationMillis) {
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(durationMillis), node);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.0);
        fadeTransition.play();
    }
    
    /**
     * Slide up a node with the specified duration
     * @param node The node to slide up
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void slideUp(Node node, int durationMillis) {
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(durationMillis), node);
        translateTransition.setFromY(100);
        translateTransition.setToY(0);
        translateTransition.play();
    }
    
    /**
     * Slide down a node with the specified duration
     * @param node The node to slide down
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void slideDown(Node node, int durationMillis) {
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(durationMillis), node);
        translateTransition.setFromY(-100);
        translateTransition.setToY(0);
        translateTransition.play();
    }
    
    /**
     * Pulse a node (scale up and down) with the specified duration
     * @param node The node to pulse
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void pulse(Node node, int durationMillis) {
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(durationMillis), node);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.1);
        scaleTransition.setToY(1.1);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        scaleTransition.play();
    }
    
    /**
     * Bounce a node with the specified duration
     * @param node The node to bounce
     * @param durationMillis The duration of the animation in milliseconds
     */
    public static void bounce(Node node, int durationMillis) {
        TranslateTransition translateTransition = new TranslateTransition(Duration.millis(durationMillis / 2), node);
        translateTransition.setFromY(0);
        translateTransition.setToY(-20);
        translateTransition.setAutoReverse(true);
        translateTransition.setCycleCount(2);
        
        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(durationMillis / 2), node);
        scaleTransition.setFromX(1.0);
        scaleTransition.setFromY(1.0);
        scaleTransition.setToX(1.1);
        scaleTransition.setToY(1.1);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setCycleCount(2);
        
        SequentialTransition sequentialTransition = new SequentialTransition(translateTransition, scaleTransition);
        sequentialTransition.play();
    }
}