package com.dormland.controller;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Administrator;
import com.dormland.model.Session;
import com.dormland.service.DatabaseService;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AdminDashboardController {

    private static final Logger LOGGER = Logger.getLogger(AdminDashboardController.class.getName());

    @FXML
    private Label totalStudentsLabel;
    @FXML
    private Label totalMaintenanceRequestsLabel;
    @FXML
    private Label pendingMaintenanceLabel;
    @FXML
    private Label closedMaintenanceLabel;

    @FXML
    private Button homeBtn;
    @FXML
    private Button maintenanceBtn;
    @FXML
    private Button residentsBtn;
    @FXML
    private Button logoutBtn;

    private Administrator currentAdmin;
    private DatabaseService databaseService;

    public void initialize() {
        databaseService = new DatabaseService();
        loadDashboardData();

        currentAdmin = new Administrator("admin1", "Admin", "User", "admin@dormland.com", "admin123", 1);

        setupNavigation();
    }

    private void loadDashboardData() {
        databaseService.getTotalStudents().thenAcceptAsync(count -> {
            Platform.runLater(() -> totalStudentsLabel.setText(String.valueOf(count)));
        }).exceptionally(ex -> {
            LOGGER.log(Level.SEVERE, "Error loading total students count", ex);
            Platform.runLater(() -> totalStudentsLabel.setText("N/A"));
            return null;
        });

        databaseService.getAllMaintenanceRequests().thenAcceptAsync(requests -> {
            Platform.runLater(() -> totalMaintenanceRequestsLabel.setText(String.valueOf(requests.size())));
        }).exceptionally(ex -> {
            LOGGER.log(Level.SEVERE, "Error loading total maintenance requests count", ex);
            Platform.runLater(() -> totalMaintenanceRequestsLabel.setText("N/A"));
            return null;
        });

        databaseService.getMaintenanceRequestCountByStatus("Pending").thenAcceptAsync(count -> {
            Platform.runLater(() -> pendingMaintenanceLabel.setText(String.valueOf(count)));
        }).exceptionally(ex -> {
            LOGGER.log(Level.SEVERE, "Error loading pending maintenance requests count", ex);
            Platform.runLater(() -> pendingMaintenanceLabel.setText("N/A"));
            return null;
        });

        databaseService.getMaintenanceRequestCountByStatus("Closed").thenAcceptAsync(count -> {
            Platform.runLater(() -> closedMaintenanceLabel.setText(String.valueOf(count)));
        }).exceptionally(ex -> {
            LOGGER.log(Level.SEVERE, "Error loading closed maintenance requests count", ex);
            Platform.runLater(() -> closedMaintenanceLabel.setText("N/A"));
            return null;
        });
    }

    private void setupNavigation() {
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #2c3e50;";
        String activeStyle = "-fx-background-color: #3498db; -fx-text-fill: white;";

        homeBtn.setStyle(activeStyle);

        homeBtn.setOnAction(e -> {
            resetButtonStyles(defaultStyle);
            homeBtn.setStyle(activeStyle);
            navigateTo("/fxml/AdminDashboard.fxml");
        });

        maintenanceBtn.setOnAction(e -> {
            resetButtonStyles(defaultStyle);
            maintenanceBtn.setStyle(activeStyle);
            navigateTo("/fxml/AdminMaintenance.fxml");
        });

        residentsBtn.setOnAction(e -> {
            resetButtonStyles(defaultStyle);
            residentsBtn.setStyle(activeStyle);
            navigateTo("/fxml/AdminResidents.fxml");
        });

        if (logoutBtn != null) {
            logoutBtn.setOnAction(this::handleLogout);
        }
    }

    private void resetButtonStyles(String defaultStyle) {
        homeBtn.setStyle(defaultStyle);
        maintenanceBtn.setStyle(defaultStyle);
        residentsBtn.setStyle(defaultStyle);
    }    private void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            // Let JavaFX handle initialization automatically
            // No need to call initialize() explicitly
            
            Scene scene = homeBtn.getScene();
            scene.setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        LOGGER.info("Admin logging out.");
        Session.getInstance().logout();

        try {
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            NavigationHelper.switchScene(stage, "Login.fxml");
        } catch (Exception e) {
            LOGGER.severe("Error navigating to login screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleResidentsAction(ActionEvent event) {
        LOGGER.info("handleResidentsAction called");
        navigateTo("/fxml/AdminResidents.fxml");
    }

    @FXML
    private void handleMaintenanceAction(ActionEvent event) {
        LOGGER.info("handleMaintenanceAction called");
        navigateTo("/fxml/AdminMaintenance.fxml");
    }

    @FXML
    private void handleAnnouncementAction(ActionEvent event) {
        LOGGER.info("handleAnnouncementAction called");
    }

    @FXML
    private void handleReportsAction(ActionEvent event) {
        LOGGER.info("handleReportsAction called");
    }
}
