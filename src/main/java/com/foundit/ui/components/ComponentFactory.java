package com.foundit.ui.components;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Factory class for creating reusable UI components
 */
public class ComponentFactory {
    
    // Private constructor to prevent instantiation
    private ComponentFactory() {}
    
    /**
     * Create a primary button
     * @param text The button text
     * @return A styled primary button
     */
    public static PrimaryButton createPrimaryButton(String text) {
        return new PrimaryButton(text);
    }
    
    /**
     * Create a secondary button
     * @param text The button text
     * @return A styled secondary button
     */
    public static SecondaryButton createSecondaryButton(String text) {
        return new SecondaryButton(text);
    }
    
    /**
     * Create a rounded text field
     * @param promptText The prompt text
     * @return A styled rounded text field
     */
    public static RoundedTextField createRoundedTextField(String promptText) {
        RoundedTextField field = new RoundedTextField();
        field.setPromptText(promptText);
        return field;
    }
    
    /**
     * Create an icon button
     * @param text The button text
     * @param iconPath The path to the icon
     * @return A styled icon button
     */
    public static IconButton createIconButton(String text, String iconPath) {
        return new IconButton(text, iconPath);
    }
    
    /**
     * Create a card pane
     * @return A styled card pane
     */
    public static CardPane createCardPane() {
        return new CardPane();
    }
    
    /**
     * Create a card pane with spacing
     * @param spacing The spacing between elements
     * @return A styled card pane
     */
    public static CardPane createCardPane(double spacing) {
        return new CardPane(spacing);
    }
}