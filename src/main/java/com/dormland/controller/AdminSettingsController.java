package com.dormland.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class AdminSettingsController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox<String> dormCombo;
    @FXML
    private CheckBox darkModeCheck;
    @FXML
    private Button homeBtn, maintenanceBtn, messagesBtn, residentsBtn, settingsBtn;

    public void initialize() {
        // Example: populate dorms (should be set from backend)
        dormCombo.getItems().addAll("Dorm 1", "Dorm 2", "Dorm 3");
        // TODO: Load current admin settings

        // Set up navigation
        setupNavigation();
    }

    private void setupNavigation() {
        if (homeBtn != null) {
            homeBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) homeBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminDashboard.fxml");
            });
        }

        if (maintenanceBtn != null) {
            maintenanceBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) maintenanceBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminMaintenance.fxml");
            });
        }

        if (messagesBtn != null) {
            messagesBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) messagesBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminMessages.fxml");
            });
        }

        if (residentsBtn != null) {
            residentsBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) residentsBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminResidents.fxml");
            });
        }

        if (settingsBtn != null) {
            // Already on settings page
            settingsBtn.setDisable(true);
        }
    }

    /**
     * Handles the logout button click
     */
    @FXML
    public void handleLogout() {
        javafx.stage.Stage stage = (javafx.stage.Stage) homeBtn.getScene().getWindow();
        NavigationHelper.switchScene(stage, "Login.fxml");
    }

    @FXML
    private void onSave() {
        // TODO: Save changes to admin settings
    }
}
