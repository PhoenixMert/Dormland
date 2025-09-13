package com.dormland.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Controller for the title bar component
 */
public class TitleBarController {
    
    @FXML
    private HBox titleBar;
    
    @FXML
    private HBox dragArea;
    
    @FXML
    private Label titleLabel;
    
    /**
     * Sets the title text in the title bar
     * 
     * @param title The title text to display
     */
    public void setTitle(String title) {
        if (titleLabel != null) {
            titleLabel.setText(title);
        }
    }
    
    /**
     * Gets the current title text
     * 
     * @return The current title text
     */
    public String getTitle() {
        return titleLabel != null ? titleLabel.getText() : "";
    }
    
    /**
     * Get access to the HBox container of the title bar
     * 
     * @return The HBox container
     */
    public HBox getTitleBar() {
        return titleBar;
    }
    
    /**
     * Get access to the drag area of the title bar
     * 
     * @return The drag area HBox
     */
    public HBox getDragArea() {
        return dragArea;
    }
}