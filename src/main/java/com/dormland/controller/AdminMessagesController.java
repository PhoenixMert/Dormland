package com.dormland.controller;

import java.util.List;
import java.util.stream.Collectors;

import com.dormland.model.Message;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class AdminMessagesController {

    @FXML
    private TextField searchField;
    @FXML
    private ListView<String> messageList;
    @FXML
    private Button homeBtn, maintenanceBtn, messagesBtn, residentsBtn, settingsBtn;

    private List<Message> allMessages;

    public void initialize() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        setupNavigation();
    }

    public void setMessages(List<Message> messages) {
        this.allMessages = messages;
        updateMessageList(messages);
    }

    private void applyFilters() {
        String search = searchField.getText().toLowerCase();
        List<Message> filtered = allMessages.stream()
                .filter(m -> m.getContent().toLowerCase().contains(search))
                .collect(Collectors.toList());
        updateMessageList(filtered);
    }

    private void updateMessageList(List<Message> messages) {
        messageList.getItems().clear();
        for (Message m : messages) {
            messageList.getItems().add(m.getSender().getEmail() + ": " + m.getContent());
        }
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
            // Already on messages page
            messagesBtn.setDisable(true);
        }

        if (residentsBtn != null) {
            residentsBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) residentsBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminResidents.fxml");
            });
        }

        if (settingsBtn != null) {
            settingsBtn.setOnAction(e -> {
                javafx.stage.Stage stage = (javafx.stage.Stage) settingsBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminSettings.fxml");
            });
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
}
