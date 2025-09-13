package com.dormland.controller;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.dormland.model.MaintenanceReport;
import com.dormland.model.Student;
import com.dormland.service.MaintenanceService;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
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
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MaintenanceController {
    @FXML
    private TextField searchField;
    @FXML
    private TableView<MaintenanceReport> requestTable;
    @FXML
    private TableColumn<MaintenanceReport, String> requestColumn;
    @FXML
    private TableColumn<MaintenanceReport, String> statusColumn;
    @FXML
    private TableColumn<MaintenanceReport, String> lastUpdatedColumn;
    @FXML
    private ToggleGroup statusFilterGroup;
    @FXML
    private ToggleButton allBtn, openBtn, pendingBtn, resolvedBtn, closedBtn;
    @FXML
    private Button newRequestBtn;

    private MaintenanceService maintenanceService;
    private String currentFilter = "All";
    private Student currentStudent;

    @FXML
    public void initialize() {
        maintenanceService = MaintenanceService.getInstance();

        setupTableColumns();
        setupFilterButtons();

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }

        if (newRequestBtn != null) {
            newRequestBtn.setOnAction(e -> onNewRequest());
        }

        if (statusFilterGroup == null) {
            statusFilterGroup = new ToggleGroup();
        }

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
        if (closedBtn != null) {
            closedBtn.setToggleGroup(statusFilterGroup);
        }

        if (allBtn != null) {
            allBtn.setSelected(true);
        }

        loadReports();
    }

    private void setupTableColumns() {
        if (requestTable != null) {
            requestColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getDescription()));
            statusColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getStatus()));
            lastUpdatedColumn.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                    data.getValue().getTimestamp() != null
                            ? data.getValue().getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"))
                            : "N/A"
            ));

            // Create custom status cells using Labels for better styling control
            statusColumn.setCellFactory(column -> new TableCell<MaintenanceReport, String>() {
                private final Label statusLabel = new Label();

                {
                    setGraphic(statusLabel);
                    setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
                    setPadding(new javafx.geometry.Insets(0));
                }

                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);

                    if (item == null || empty) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        // Configure the status label
                        statusLabel.setText(item);
                        statusLabel.setStyle(
                                "-fx-font-size: 11px;"
                                        + "-fx-font-weight: 600;"
                                        + "-fx-background-radius: 4px;"
                                        + "-fx-padding: 3px 8px;"
                                        + "-fx-alignment: center;"
                                        + "-fx-min-width: 70px;"
                                        + "-fx-max-width: 80px;"
                        );

                        // Apply status-specific styling
                        switch (item) {
                            case "OPEN":
                                statusLabel.setStyle(statusLabel.getStyle()
                                        + "-fx-background-color: #f1f3f5;"
                                        + "-fx-text-fill: #495057;"
                                );
                                break;
                            case "PENDING":
                                statusLabel.setStyle(statusLabel.getStyle()
                                        + "-fx-background-color: #fff3bf;"
                                        + "-fx-text-fill: #6b5900;"
                                );
                                break;
                            case "RESOLVED":
                                statusLabel.setStyle(statusLabel.getStyle()
                                        + "-fx-background-color: #d3f9d8;"
                                        + "-fx-text-fill: #2b8a3e;"
                                );
                                break;
                            case "CANCELLED":
                                statusLabel.setStyle(statusLabel.getStyle()
                                        + "-fx-background-color: #dee2e6;"
                                        + "-fx-text-fill: #495057;"
                                );
                                break;
                        }

                        setGraphic(statusLabel);
                    }
                }
            });

            // Add action buttons if they don't already exist
            if (requestTable.getColumns().size() <= 3) {
                TableColumn<MaintenanceReport, Void> actionCol = new TableColumn<>("Actions");
                actionCol.setPrefWidth(100); // Reduced width since we only have one button now
                actionCol.setCellFactory(col -> new TableCell<MaintenanceReport, Void>() {
                    private final Button viewBtn = new Button("View");
                    private final HBox buttons = new HBox(10, viewBtn); // Only view button

                    {
                        viewBtn.getStyleClass().addAll("action-button", "view-button");
                        viewBtn.setPrefWidth(75); // Set explicit width for the View button
                        buttons.setAlignment(Pos.CENTER_LEFT);
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            MaintenanceReport report = getTableView().getItems().get(getIndex());
                            viewBtn.setOnAction(e -> onViewReport(report));
                            setGraphic(buttons);
                        }
                    }
                });

                requestTable.getColumns().add(actionCol);
            }
        }
    }

    private void setupFilterButtons() {
        if (statusFilterGroup != null) {
            statusFilterGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null) {
                    if (oldVal != null) {
                        oldVal.setSelected(true);
                    } else if (allBtn != null) {
                        allBtn.setSelected(true);
                    }
                } else {
                    ToggleButton selected = (ToggleButton) newVal;
                    currentFilter = selected.getText();
                    applyFilters();
                }
            });
        }
    }    public void loadReports() {
        if (currentStudent != null) {
            applyFilters();
        } else {
            updateTable(FXCollections.observableArrayList());
        }
    }

    private void applyFilters() {
        if (currentStudent == null) {
            updateTable(FXCollections.observableArrayList());
            return;
        }
        String searchText = searchField != null ? searchField.getText().toLowerCase() : "";

        List<MaintenanceReport> studentReports = maintenanceService.getStudentReports(currentStudent);

        String buildingFilterToUse = null;

        if (currentStudent.getRoom() != null &&
                currentStudent.getRoom().getBuilding() != null) {
            buildingFilterToUse = currentStudent.getRoom().getBuilding().getName();
        }

        final String finalBuildingFilter = buildingFilterToUse;

        List<MaintenanceReport> filteredReports = studentReports.stream()
                .filter(report -> filterByStatus(report, currentFilter))
                .filter(report -> report.getDescription().toLowerCase().contains(searchText))
                .filter(report -> finalBuildingFilter == null || (report.getLocation() != null && report.getLocation().contains(finalBuildingFilter)))
                .collect(Collectors.toList());

        updateTable(filteredReports);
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

    @FXML
    private void onNewRequest() {
        Dialog<MaintenanceReport> dialog = new Dialog<>();
        dialog.setTitle("New Maintenance Request");
        dialog.setHeaderText("Enter details for your maintenance request");

        ButtonType submitButtonType = new ButtonType("Submit");
        dialog.getDialogPane().getButtonTypes().addAll(submitButtonType);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextArea description = new TextArea();
        description.setPromptText("Describe the maintenance issue...");
        description.setPrefRowCount(5);

        Button attachImageBtn = new Button("Attach Image");
        Label imagePathLabel = new Label("No image attached");

        HBox attachmentBox = new HBox(10, attachImageBtn, imagePathLabel);

        grid.add(new Label("Description:"), 0, 0);
        grid.add(description, 1, 0);
        grid.add(new Label("Attachment:"), 0, 1);
        grid.add(attachmentBox, 1, 1);

        GridPane.setHgrow(description, Priority.ALWAYS);
        GridPane.setVgrow(description, Priority.ALWAYS);

        final String[] imagePath = {null};
        attachImageBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Image");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            Stage stage = (Stage) dialog.getDialogPane().getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null) {
                imagePath[0] = selectedFile.getAbsolutePath();
                imagePathLabel.setText(selectedFile.getName());
            }
        });

        dialog.getDialogPane().setContent(grid);

        description.requestFocus();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == submitButtonType) {
                String descText = description.getText().trim();
                if (!descText.isEmpty()) {
                    return maintenanceService.submitRequest(currentStudent, descText, imagePath[0]);
                }
            }
            return null;
        });

        Optional<MaintenanceReport> result = dialog.showAndWait();

        result.ifPresent(report -> {
            applyFilters();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Request Submitted");
            alert.setHeaderText(null);
            alert.setContentText("Your maintenance request has been submitted successfully.");
            alert.showAndWait();
        });
    }    private void onViewReport(MaintenanceReport report) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Maintenance Request Details");
        alert.setHeaderText("Request #" + report.getId());

        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append("Description: ")
                .append(report.getDescription())
                .append("\n\n")
                .append("Status: ")
                .append(report.getStatus())
                .append("\n")
                .append("Submitted by: ")
                .append(report.getReporter().getFirstName())
                .append(" ")
                .append(report.getReporter().getLastName())
                .append(" (")
                .append(report.getReporter().getEmail())
                .append(")")
                .append("\n")
                .append("Last updated: ")
                .append(report.getTimestamp() != null
                        ? report.getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm"))
                        : "N/A");

        if (report.getImagePath() != null && !report.getImagePath().isEmpty()) {
            contentBuilder.append("\n\nImage Attachment: ")
                    .append(report.getImagePath());
        }

        alert.setContentText(contentBuilder.toString());
        alert.showAndWait();
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
        loadReports();
    }
}
