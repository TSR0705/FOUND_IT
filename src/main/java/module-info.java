module com.foundit {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;
    requires java.sql;
    requires java.desktop;
    
    opens com.foundit.ui to javafx.fxml;
    opens com.foundit.ui.components to javafx.fxml;
    opens com.foundit.controllers to javafx.fxml;
    opens com.foundit.models to com.google.gson, javafx.base;
    opens com.foundit.db to java.sql;  // Add this line for database access
    
    exports com.foundit.ui;
    exports com.foundit.ui.components;
    exports com.foundit.controllers;
    exports com.foundit.models;
    exports com.foundit.utils;
    exports com.foundit.db;  // Add this line to export the db package
}