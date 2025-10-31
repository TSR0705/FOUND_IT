package com.foundit.viewmodels;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.SimpleStringProperty;

public abstract class BaseViewModel {
    // Properties that can be bound to UI elements
    protected BooleanProperty loading = new SimpleBooleanProperty(false);
    protected StringProperty errorMessage = new SimpleStringProperty();
    protected StringProperty successMessage = new SimpleStringProperty();
    
    // Getters for properties
    public BooleanProperty loadingProperty() {
        return loading;
    }
    
    public boolean isLoading() {
        return loading.get();
    }
    
    public void setLoading(boolean loading) {
        this.loading.set(loading);
    }
    
    public StringProperty errorMessageProperty() {
        return errorMessage;
    }
    
    public String getErrorMessage() {
        return errorMessage.get();
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage.set(errorMessage);
    }
    
    public StringProperty successMessageProperty() {
        return successMessage;
    }
    
    public String getSuccessMessage() {
        return successMessage.get();
    }
    
    public void setSuccessMessage(String successMessage) {
        this.successMessage.set(successMessage);
    }
    
    // Method to clear messages
    public void clearMessages() {
        setErrorMessage(null);
        setSuccessMessage(null);
    }
}