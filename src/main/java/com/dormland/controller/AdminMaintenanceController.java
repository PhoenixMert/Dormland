package com.dormland.controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dormland.model.MaintenanceReport;
import com.dormland.model.MaintenanceRequest;
import com.dormland.model.Student;
import com.dormland.service.DatabaseService;
import com.dormland.service.MaintenanceService;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminMaintenanceController {

    private static final Logger LOGGER = Logger.getLogger(AdminMaintenanceController.class.getName());

    @FXML
    private TextField searchField;
    @FXML
    private TableView<MaintenanceReport> requestTable;
    @FXML
    private Button homeBtn, maintenanceBtn, messagesBtn, residentsBtn, settingsBtn;
    @FXML
    private ToggleGroup statusFilterGroup;
    @FXML
    private ToggleButton allBtn, openBtn, pendingBtn, resolvedBtn, cancelledBtn;

    private MaintenanceService maintenanceService;
    private DatabaseService databaseService;
    private String currentFilter = "All";

    public void initialize() {
        maintenanceService = MaintenanceService.getInstance();
        databaseService = new DatabaseService();

        // Initialize toggle group if not set in FXML
        if (statusFilterGroup == null) {
            statusFilterGroup = new ToggleGroup();

            if (allBtn != null) {
                allBtn.setToggleGroup(statusFilterGroup);
            }
            if (openBtn != null) {
                openBtn.setToggleGroup(statusFilterGroup);
            }
            if (pendingBtn != null) {
                pendingBtn.setToggleGroup(statusFilterGroup);
            }
            if (resolvedBtn != null) {
                resolvedBtn.setToggleGroup(statusFilterGroup);
            }
            if (cancelledBtn != null) {
                cancelledBtn.setToggleGroup(statusFilterGroup);
            }

            if (allBtn != null) {
                allBtn.setSelected(true);
            }
        }

        // Add listeners for search/filter
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }

        if (statusFilterGroup != null) {
            statusFilterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null) {
                    // If nothing is selected, reselect the previous or default to "All"
                    if (oldVal != null) {
                        oldVal.setSelected(true);
                    } else if (allBtn != null) {
                        allBtn.setSelected(true);
                    }
                } else {
                    // Update filter and refresh list
                    ToggleButton selected = (ToggleButton) newVal;
                    currentFilter = selected.getText();
                    applyFilters();
                }
            });
        }

        setupTable();
        loadAllReports();

        // Set up navigation
        setupNavigation();
    }

    private void setupTable() {
        // Convert ListView to TableView for better data display
        if (requestTable == null) {
            // Create table if not defined in FXML
            requestTable = new TableView<>();
            VBox parent = (VBox) searchField.getParent();
            int index = parent.getChildren().indexOf(searchField) + 1;
            parent.getChildren().add(index, requestTable);
            VBox.setVgrow(requestTable, Priority.ALWAYS);
        }

        // Clear existing columns
        requestTable.getColumns().clear();

        // Create columns
        TableColumn<MaintenanceReport, String> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getId()));
        idColumn.setPrefWidth(100);

        TableColumn<MaintenanceReport, String> descColumn = new TableColumn<>("Description");
        descColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getDescription()));
        descColumn.setPrefWidth(300);
        TableColumn<MaintenanceReport, String> reporterColumn = new TableColumn<>("Reporter");
        reporterColumn.setCellValueFactory(data -> {
            Student reporter = data.getValue().getReporter();
            if (reporter != null) {
                return new ReadOnlyStringWrapper(reporter.getFirstName() + " " + reporter.getLastName());
            } else {
                return new ReadOnlyStringWrapper("Unknown");
            }
        });
        reporterColumn.setPrefWidth(150);

        TableColumn<MaintenanceReport, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getStatus()));
        statusColumn.setPrefWidth(100);

        // Add status styling
        statusColumn.setCellFactory(column -> new TableCell<MaintenanceReport, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    // Apply status-specific styling
                    switch (item) {
                        case "OPEN":
                            setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                            break;
                        case "PENDING":
                            setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
                            break;
                        case "RESOLVED":
                            setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                            break;
                        case "CANCELLED":
                            setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white;");
                            break;
                        default:
                            setStyle("");
                            break;
                    }
                }
            }
        });

        TableColumn<MaintenanceReport, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().getTimestamp() != null
                ? data.getValue().getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"))
                : "N/A"
        ));
        dateColumn.setPrefWidth(150);

        // Actions column
        TableColumn<MaintenanceReport, Void> actionsColumn = new TableColumn<>("Actions");
        actionsColumn.setPrefWidth(200);
        actionsColumn.setCellFactory(col -> new TableCell<MaintenanceReport, Void>() {
            private final Button viewBtn = new Button("View");
            private final Button updateBtn = new Button("Update");
            private final HBox btns = new HBox(5, viewBtn, updateBtn);

            {
                btns.setAlignment(Pos.CENTER);
                viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                updateBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    MaintenanceReport report = getTableView().getItems().get(getIndex());

                    // Set button actions
                    viewBtn.setOnAction(e -> viewReportDetails(report));
                    updateBtn.setOnAction(e -> updateReportStatus(report));

                    // Disable update button for cancelled requests
                    updateBtn.setDisable(report.getStatus().equals("CANCELLED"));

                    setGraphic(btns);
                }
            }
        });        // Add columns to table
        // Note: The type safety warning about generic array creation for varargs parameter can be safely ignored
        requestTable.getColumns().addAll(
                idColumn, descColumn, reporterColumn, statusColumn, dateColumn, actionsColumn
        );
    }

    private void viewReportDetails(MaintenanceReport report) {
        // Create and show report details dialog
        Alert details = new Alert(Alert.AlertType.INFORMATION);
        details.setTitle("Maintenance Request Details");
        details.setHeaderText("Request #" + report.getId());

        StringBuilder content = new StringBuilder();
        content.append("Description: ").append(report.getDescription()).append("\n\n");
        content.append("Status: ").append(report.getStatus()).append("\n");

        // Display location information
        content.append("Location: ").append(report.getLocation() != null ? report.getLocation() : "Unknown").append("\n");

        Student reporter = report.getReporter();
        if (reporter != null) {
            content.append("Reported by: ").append(reporter.getFirstName())
                    .append(" ").append(reporter.getLastName());

            if (reporter.getEmail() != null && !reporter.getEmail().isEmpty()) {
                content.append(" (").append(reporter.getEmail()).append(")");
            }
            content.append("\n");

            content.append("Room: ").append(reporter.getRoom() != null ? reporter.getRoom().getRoomNumber() : "Not assigned").append("\n");
        } else {
            content.append("Reporter information not available\n");
        }

        content.append("Date submitted: ").append(
                report.getTimestamp() != null
                ? report.getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"))
                : "Unknown"
        ).append("\n");

        if (report.getImagePath() != null && !report.getImagePath().isEmpty()) {
            content.append("\nImage attachment: ").append(report.getImagePath());
        }

        details.setContentText(content.toString());
        details.showAndWait();
    }

    private void updateReportStatus(MaintenanceReport report) {
        // Create status update dialog
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Update Request Status");
        dialog.setHeaderText("Update status for request #" + report.getId());

        // Set button types
        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        // Create and add radio buttons for status options
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ToggleGroup statusGroup = new ToggleGroup();

        RadioButton openRadio = new RadioButton("OPEN");
        RadioButton pendingRadio = new RadioButton("PENDING");
        RadioButton resolvedRadio = new RadioButton("RESOLVED");

        openRadio.setToggleGroup(statusGroup);
        pendingRadio.setToggleGroup(statusGroup);
        resolvedRadio.setToggleGroup(statusGroup);

        // Select current status
        switch (report.getStatus()) {
            case "OPEN":
                openRadio.setSelected(true);
                break;
            case "PENDING":
                pendingRadio.setSelected(true);
                break;
            case "RESOLVED":
                resolvedRadio.setSelected(true);
                break;
        }

        // Add notes field
        Label notesLabel = new Label("Notes (optional):");
        TextArea notesArea = new TextArea();
        notesArea.setPrefRowCount(3);

        grid.add(new Label("Status:"), 0, 0);
        grid.add(openRadio, 1, 0);
        grid.add(pendingRadio, 1, 1);
        grid.add(resolvedRadio, 1, 2);
        grid.add(notesLabel, 0, 3);
        grid.add(notesArea, 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Convert the result to string when the update button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                RadioButton selected = (RadioButton) statusGroup.getSelectedToggle();
                return selected != null ? selected.getText() : null;
            }
            return null;
        });        // Process the result
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newStatus -> {
            if (!newStatus.equals(report.getStatus())) {
                // Update report status in memory
                maintenanceService.updateRequestStatus(report.getId(), newStatus);

                // Also update in database
                databaseService.updateMaintenanceRequestStatus(report.getId(), newStatus, notesArea.getText())
                        .thenAccept(success -> {
                            if (success) {
                                // Refresh the table on JavaFX thread
                                javafx.application.Platform.runLater(() -> {
                                    applyFilters();

                                    // Show confirmation
                                    Alert confirmation = new Alert(Alert.AlertType.INFORMATION);
                                    confirmation.setTitle("Status Updated");
                                    confirmation.setHeaderText(null);
                                    confirmation.setContentText("The request status has been updated to " + newStatus);
                                    confirmation.showAndWait();
                                });
                            } else {
                                // Show error message if update failed
                                javafx.application.Platform.runLater(() -> {
                                    Alert error = new Alert(Alert.AlertType.ERROR);
                                    error.setTitle("Update Failed");
                                    error.setHeaderText(null);
                                    error.setContentText("Failed to update request status in the database.");
                                    error.showAndWait();
                                });
                            }
                        });
            }
        });
    }

    private void loadAllReports() {
        // Get all reports from the database service using CompletableFuture
        databaseService.getAllMaintenanceRequests().thenAcceptAsync(requests -> {
            // Convert maintenance requests to maintenance reports
            List<MaintenanceReport> reports = new ArrayList<>();
            for (MaintenanceRequest request : requests) {
                Student student = new Student();
                student.setId(request.getStudentId());

                // Use the student from the request if available
                if (request.getStudent() != null) {
                    student = request.getStudent();
                }

                MaintenanceReport report = new MaintenanceReport(
                        request.getId(),
                        student,
                        request.getDescription(),
                        request.getImageUrls() != null && request.getImageUrls().length > 0 ? request.getImageUrls()[0] : null,
                        request.getLocation()
                );

                // Set status
                report.setStatus(request.getStatus());

                reports.add(report);
            }

            // Update the table on the JavaFX thread
            Platform.runLater(() -> {
                updateTable(reports);
                System.out.println("Loaded " + reports.size() + " maintenance requests");
            });
        }).exceptionally(ex -> {
            Logger.getLogger(AdminMaintenanceController.class.getName())
                    .log(Level.SEVERE, "Error loading maintenance requests", ex);
            return null;
        });
    }

    private void applyFilters() {
        String search = searchField != null ? searchField.getText().toLowerCase() : "";
        String buildingFilter = getCurrentBuilding();

        List<MaintenanceReport> reports = maintenanceService.getAllDatabaseReports();
        List<MaintenanceReport> filtered = reports.stream()
                .filter(r -> r.getDescription().toLowerCase().contains(search))
                .filter(r -> filterByStatus(r, currentFilter))
                .filter(r -> buildingFilter == null
                || (r.getLocation() != null && r.getLocation().contains(buildingFilter)))
                .collect(Collectors.toList());

        updateTable(filtered);
    }

    private String getCurrentBuilding() {
        // This would be replaced with actual logic to get the current building selection
        // For now returning null to show all buildings
        return null;
    }

    private boolean filterByStatus(MaintenanceReport report, String filter) {
        if (filter == null || filter.equals("All")) {
            return true;
        }
        return report.getStatus().equalsIgnoreCase(filter);
    }

    private void updateTable(List<MaintenanceReport> reports) {
        if (requestTable != null) {
            requestTable.setItems(FXCollections.observableArrayList(reports));
        }
    }

    /**
     * Sets up navigation for the admin interface
     */
    private void setupNavigation() {
        // Set up navigation buttons using the setupNavigationButtons method
        setupNavigationButtons();
    }

    /**
     * Sets up navigation buttons for the admin interface
     */
    private void setupNavigationButtons() {
        if (homeBtn != null) {
            homeBtn.setOnAction(e -> {
                Stage stage = (Stage) homeBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminDashboard.fxml");
            });
        }

        if (maintenanceBtn != null) {
            maintenanceBtn.setOnAction(e -> {
                // Already on maintenance page
                maintenanceBtn.setDisable(true);
            });
        }

        if (messagesBtn != null) {
            messagesBtn.setOnAction(e -> {
                Stage stage = (Stage) messagesBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminMessages.fxml");
            });
        }

        if (residentsBtn != null) {
            residentsBtn.setOnAction(e -> {
                Stage stage = (Stage) residentsBtn.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminResidents.fxml");
            });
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
