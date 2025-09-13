package com.dormland.controller;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dormland.model.Student;
import com.dormland.service.DatabaseService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminResidentsController {

    private static final Logger LOGGER = Logger.getLogger(AdminResidentsController.class.getName());

    @FXML
    private TextField searchField;
    @FXML
    private ListView<Student> residentList;
    @FXML
    private Button homeBtn, maintenanceBtn, messagesBtn, residentsBtn, settingsBtn;

    private List<Student> allResidents;
    private DatabaseService databaseService;

    public void initialize() {
        // Initialize the database service
        databaseService = new DatabaseService();

        // Configure the search field to filter the list as you type
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // Set up custom cell factory for the resident list
        configureResidentListView();

        // Load the residents data
        loadResidents();

        // Set up navigation buttons
        setupNavigation();
    }

    private void configureResidentListView() {
        residentList.setCellFactory(lv -> new ListCell<Student>() {
            @Override
            protected void updateItem(Student student, boolean empty) {
                super.updateItem(student, empty);

                if (empty || student == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // Create a layout for each resident item
                    VBox container = new VBox(5);
                    container.setPadding(new Insets(10));

                    // Display name with bold styling
                    Label nameLabel = new Label(student.getFirstName() + " " + student.getLastName());
                    nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                    // Display room information
                    String roomInfo = student.getRoom() != null
                            ? "Room: " + student.getRoom().getRoomNumber()
                            : "Room: Not assigned";
                    Label roomLabel = new Label(roomInfo);

                    // Display additional student info
                    String emailInfo = student.getEmail() != null ? student.getEmail() : "No email";
                    Label emailLabel = new Label(emailInfo);

                    String idInfo = student.getBilkentId() != null
                            ? "ID: " + student.getBilkentId()
                            : "ID: Not available";
                    Label idLabel = new Label(idInfo);

                    // Create view details button
                    Button viewBtn = new Button("View Details");
                    viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                    viewBtn.setOnAction(e -> viewStudentDetails(student));

                    // Add all controls to container
                    HBox buttons = new HBox(10, viewBtn);
                    buttons.setAlignment(Pos.CENTER_RIGHT);

                    container.getChildren().addAll(nameLabel, roomLabel, emailLabel, idLabel, buttons);
                    VBox.setVgrow(buttons, Priority.ALWAYS);

                    setGraphic(container);
                }
            }
        });
    }

    /**
     * Loads resident data from the database Can be called from UI (via FXML) or
     * programmatically
     */
    @FXML
    public void loadResidents() {
        // Show loading indicator
        residentList.setPlaceholder(new Label("Loading residents..."));

        // Fetch all students from the database
        databaseService.getAllStudents().thenAcceptAsync(students -> {
            // Update the UI on the JavaFX application thread
            Platform.runLater(() -> {
                allResidents = students;
                updateResidentList(students);
                LOGGER.info("Loaded " + students.size() + " residents");

                // Update placeholder if list is empty
                if (students.isEmpty()) {
                    residentList.setPlaceholder(new Label("No residents found"));
                }
            });
        }).exceptionally(ex -> {
            Platform.runLater(() -> {
                LOGGER.log(Level.SEVERE, "Error loading residents", ex);
                residentList.setPlaceholder(new Label("Error loading residents"));

                // Show error alert
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Failed to Load Residents");
                alert.setContentText("An error occurred while trying to load the resident data: " + ex.getMessage());
                alert.showAndWait();
            });
            return null;
        });
    }

    private void applyFilters() {
        if (allResidents == null) {
            return;
        }

        String search = searchField.getText().toLowerCase();
        List<Student> filtered = allResidents.stream()
                .filter(s -> (s.getFirstName() + " " + s.getLastName()).toLowerCase().contains(search)
                || (s.getEmail() != null && s.getEmail().toLowerCase().contains(search))
                || (s.getBilkentId() != null && s.getBilkentId().toLowerCase().contains(search)))
                .collect(Collectors.toList());

        updateResidentList(filtered);
    }

    private void updateResidentList(List<Student> residents) {
        residentList.setItems(FXCollections.observableArrayList(residents));
    }

    private void viewStudentDetails(Student student) {
        // Create and show student details dialog
        Alert details = new Alert(Alert.AlertType.INFORMATION);
        details.setTitle("Student Details");
        details.setHeaderText(student.getFirstName() + " " + student.getLastName());

        StringBuilder content = new StringBuilder();
        content.append("Email: ").append(student.getEmail() != null ? student.getEmail() : "Not available").append("\n");
        content.append("ID: ").append(student.getBilkentId() != null ? student.getBilkentId() : "Not available").append("\n");

        // Display room and dormitory information
        if (student.getRoom() != null) {
            String roomInfo = student.getRoom().getRoomNumber();
            if (student.getRoom().getBuilding() != null) {
                content.append("Dormitory: ").append(student.getRoom().getBuilding().getName()).append("\n");
            } else {
                content.append("Dormitory: Not available\n");
            }
            content.append("Room: ").append(roomInfo).append("\n");
        } else {
            content.append("Dormitory: Not assigned\n");
            content.append("Room: Not assigned\n");
        }

        details.setContentText(content.toString());
        details.showAndWait();
    }

    private void setupNavigation() {
        if (homeBtn != null) {
            homeBtn.setOnAction(e -> {
                Stage stage = (Stage) homeBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminDashboard.fxml");
            });
        }

        if (maintenanceBtn != null) {
            maintenanceBtn.setOnAction(e -> {
                Stage stage = (Stage) maintenanceBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminMaintenance.fxml");
            });
        }

        if (messagesBtn != null) {
            messagesBtn.setOnAction(e -> {
                Stage stage = (Stage) messagesBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminMessages.fxml");
            });
        }

        if (residentsBtn != null) {
            // Already on residents page
            residentsBtn.setDisable(true);
        }

        if (settingsBtn != null) {
            settingsBtn.setOnAction(e -> {
                Stage stage = (Stage) settingsBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminSettings.fxml");
            });
        }
    }

    /**
     * Handles the logout button click
     */
    @FXML
    public void handleLogout() {
        Stage stage = (Stage) homeBtn.getScene().getWindow();
        NavigationHelper.switchScene(stage, "Login.fxml");
    }
}
