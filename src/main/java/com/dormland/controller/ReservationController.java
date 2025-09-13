package com.dormland.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;

import com.dormland.model.Facility;
import com.dormland.model.Reservation;
import com.dormland.model.Student;
import com.dormland.service.FacilityService;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class ReservationController {

    @FXML
    private VBox facilitiesContainer;    @FXML
    private DatePicker datePicker;
    @FXML
    private FlowPane timeSlotsContainer;
    @FXML
    private Button bookBtn;
    @FXML
    private Button cancelBtn;
    @FXML
    private VBox facilityDetailsContainer; // Changed from HBox to VBox to match FXML
    @FXML
    private Label facilityBookingLabel;
    @FXML
    private Label facilityNameLabel;
    @FXML
    private Label facilityDescLabel;
    @FXML
    private Label facilityLocationLabel;
    @FXML
    private Label facilityCapacityLabel;    @FXML
    private TableView<Reservation> reservationsTable;
    @FXML
    private TableColumn<Reservation, String> facilityColumn;
    @FXML
    private TableColumn<Reservation, LocalDate> dateColumn;
    @FXML
    private TableColumn<Reservation, String> timeColumn;
    @FXML
    private TableColumn<Reservation, String> durationColumn;    @FXML
    private TableColumn<Reservation, String> statusColumn;
    @FXML
    private TableColumn<Reservation, Void> actionsColumn;
    @FXML
    private Label facilityCountLabel;
    @FXML
    private Button reloadFacilitiesBtn;

    private Facility selectedFacility;
    private LocalDate selectedDate;
    private String selectedTimeSlot;
    private Button selectedTimeSlotButton;
    private Student currentStudent;

    private final ObservableList<Facility> facilities = FXCollections.observableArrayList();
    private final ObservableList<String> availableTimeSlots = FXCollections.observableArrayList();
    private final ObservableList<Reservation> userReservations = FXCollections.observableArrayList();

    private final FacilityService facilityService = FacilityService.getInstance();    @FXML
    public void initialize() {
        LOGGER.info("ReservationController initializing...");
        setupDatePicker();
        setupButtons();
        setupReservationsTable();

        // Make facility details container visible
        if (facilityDetailsContainer != null) {
            facilityDetailsContainer.setVisible(true);

            // Initially load all facilities
            loadFacilities();

            // Load user reservations
            loadUserReservations();
        }
    }    /**
     * Display all facilities without filtering by building, but still filter by
     * type
     */
    private void displayAllFacilities() {
        // Clear existing facilities
        facilitiesContainer.getChildren().clear();

        // Check if student has a room assigned
        if (currentStudent == null || currentStudent.getRoom() == null) {
            // Show message that student needs to select a room first
            VBox messageBox = new VBox(10);
            messageBox.setAlignment(javafx.geometry.Pos.CENTER);
            messageBox.setPadding(new Insets(20));
            messageBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5;");

            Label icon = new Label("❓");
            icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #6c757d;");

            Label title = new Label("No Room Assigned");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Label message = new Label("You need to select a room first before you can view and book facilities.");
            message.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");
            message.setWrapText(true);

            messageBox.getChildren().addAll(icon, title, message);
            facilitiesContainer.getChildren().add(messageBox);

            // Update the count label
            if (facilityCountLabel != null) {
                facilityCountLabel.setText("Please select a room first");
            }
            return;
        }

        // If student has room, display facilities from their building and of valid types only
        int count = 0;
        String studentBuilding = currentStudent.getRoom().getBuilding().getName();

        for (Facility facility : facilities) {
            boolean isCorrectBuilding = facility.getAssociatedDorm() != null
                    && facility.getAssociatedDorm().equals(studentBuilding);
            boolean isValidType = "Laundromat".equalsIgnoreCase(facility.getType())
                    || "Study Room".equalsIgnoreCase(facility.getType());

            if (isCorrectBuilding && isValidType) {
                addFacilityToDisplay(facility);
                count++;
            }
        }

        // Update the count label
        if (facilityCountLabel != null) {
            facilityCountLabel.setText(count + " facilities available in " + studentBuilding);
        }
    }    private void setupDatePicker() {
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate today = LocalDate.now();
                setDisable(empty || date.compareTo(today) < 0 || date.compareTo(today.plusDays(30)) > 0);
            }
        });

        datePicker.valueProperty().addListener((obs, oldDate, newDate) -> {
            selectedDate = newDate;
            updateTimeSlots();
        });
    }    private void setupButtons() {
        bookBtn.setDisable(true);
        bookBtn.setOnAction(e -> onBook());
        cancelBtn.setOnAction(e -> resetSelections());
        
        if (reloadFacilitiesBtn != null) {
            reloadFacilitiesBtn.setOnAction(e -> onReloadFacilities());
        }
    }

    private void setupReservationsTable() {
        facilityColumn.setCellValueFactory(cellData -> {
            Facility facility = cellData.getValue().getFacility();
            return javafx.beans.binding.Bindings.createStringBinding(()
                    -> facility != null ? facility.getType() : "N/A"
            );
        });

        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateColumn.setCellFactory(col -> new TableCell<Reservation, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
                }
            }
        });

        timeColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupActionsColumn();
    }

    private void setupActionsColumn() {
        actionsColumn.setCellFactory(col -> new TableCell<Reservation, Void>() {
            private final Button cancelButton = new Button("Cancel");

            {
                cancelButton.getStyleClass().add("cancel-button");
                cancelButton.setOnAction(event -> {
                    Reservation reservation = getTableView().getItems().get(getIndex());
                    cancelReservation(reservation);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Reservation reservation = getTableView().getItems().get(getIndex());
                    if ("Reserved".equals(reservation.getStatus())) {
                        setGraphic(cancelButton);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });
    }

    public void setFacilities(List<Facility> newFacilities, Student student) {
        this.facilities.setAll(newFacilities);
        this.currentStudent = student;
        initializeFacilities();
        loadUserReservations();
    }

    public void setStudent(Student student) {
        this.currentStudent = student;

        // Log at the start of the method
        LOGGER.info("ReservationController.setStudent called with student ID: "
                + (student != null ? student.getId() : "null"));

        // Check if the student has a room assigned
        boolean hasRoom = student != null && student.getRoom() != null;
        LOGGER.info("Student has room assigned: " + hasRoom);

        if (!hasRoom) {
            // Display message to select a room first
            Platform.runLater(() -> {
                facilitiesContainer.getChildren().clear();

                VBox messageBox = new VBox(10);
                messageBox.setAlignment(javafx.geometry.Pos.CENTER);
                messageBox.setPadding(new Insets(20));
                messageBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5;");

                Label icon = new Label("❓");
                icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #6c757d;");

                Label title = new Label("No Room Assigned");
                title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

                Label message = new Label("You need to select a room first before you can view and book facilities.");
                message.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");
                message.setWrapText(true);

                messageBox.getChildren().addAll(icon, title, message);
                facilitiesContainer.getChildren().add(messageBox);

                // Update the count label
                if (facilityCountLabel != null) {
                    facilityCountLabel.setText("Please select a room first");
                }
            });

            return; // Exit early
        }

        // Load facilities when student is set
        LOGGER.info("Loading facilities from database...");
        facilityService.getAllFacilities()
                .thenAccept(facilityList -> {
                    Platform.runLater(() -> {
                        LOGGER.info("Received " + facilityList.size() + " facilities from database");

                        // Debug: Log each facility
                        for (Facility facility : facilityList) {
                            LOGGER.info("Facility: " + facility.getName() + ", Type: " + facility.getType()
                                    + ", Location: " + facility.getLocation()
                                    + ", Dorm: " + (facility.getAssociatedDorm() != null ? facility.getAssociatedDorm() : "none")
                                    + ", ID: " + facility.getId());
                        }

                        if (facilityList.isEmpty()) {
                            LOGGER.warning("No facilities found in database!");
                        } else {
                            LOGGER.info("Adding facilities to UI container...");
                        }

                        // Filter facilities - only show facilities from student's dorm and only Laundromat and Study Room types
                        List<Facility> filteredFacilities = facilityList.stream()
                                .filter(facility -> {
                                    // Only show Laundromat and Study Room facility types
                                    boolean isValidType = "Laundromat".equalsIgnoreCase(facility.getType())
                                            || "Study Room".equalsIgnoreCase(facility.getType());

                                    // Only show facilities from student's building using associatedDorm
                                    String studentBuildingName = student.getRoom().getBuilding().getName();
                                    boolean isFromStudentBuilding = facility.getAssociatedDorm() != null
                                            && facility.getAssociatedDorm().equals(studentBuildingName);

                                    return isValidType && isFromStudentBuilding;
                                })
                                .collect(java.util.stream.Collectors.toList());                        facilities.setAll(filteredFacilities);
                        initializeFacilities();

                        // Log after initialization
                        LOGGER.info("Facilities UI container now has " + facilitiesContainer.getChildren().size() + " children");
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        LOGGER.severe("Failed to load facilities: " + ex.getMessage());
                        showError("Error", "Failed to load facilities", ex.getMessage());
                    });
                    return null;
                });

        loadUserReservations();
    }

    private void initializeFacilities() {
        facilitiesContainer.getChildren().clear();

        // Check if student has a room assigned
        if (currentStudent == null || currentStudent.getRoom() == null) {
            // Show message that student needs to select a room first
            VBox messageBox = new VBox(10);
            messageBox.setAlignment(javafx.geometry.Pos.CENTER);
            messageBox.setPadding(new Insets(20));
            messageBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5;");

            Label icon = new Label("❓");
            icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #6c757d;");

            Label title = new Label("No Room Assigned");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Label message = new Label("You need to select a room first before you can view and book facilities.");
            message.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");
            message.setWrapText(true);

            messageBox.getChildren().addAll(icon, title, message);
            facilitiesContainer.getChildren().add(messageBox);

            // Update the count label
            if (facilityCountLabel != null) {
                facilityCountLabel.setText("Please select a room first");
            }
            return;
        }

        if (facilities.isEmpty()) {
            facilityCountLabel.setText("No facilities available in your dormitory");
        } else {
            String studentBuilding = currentStudent.getRoom().getBuilding().getName();
            facilityCountLabel.setText(facilities.size() + " facilities available in " + studentBuilding);
            facilities.forEach(this::addFacilityToContainer);
        }
    }

    private void addFacilityToContainer(Facility facility) {
        // Create a visually appealing and clearly clickable facility card
        VBox facilityBox = new VBox(8); // Increased spacing between elements
        facilityBox.getStyleClass().add("facility-item");
        facilityBox.setPadding(new Insets(15));
        facilityBox.setMinHeight(120);
        facilityBox.setPrefWidth(270);
        facilityBox.setMaxWidth(270);
        facilityBox.setOnMouseClicked(e -> selectFacility(facility));

        // Add a hover effect indicator
        facilityBox.setOnMouseEntered(e -> facilityBox.setStyle("-fx-cursor: hand;"));

        // Create a label for the facility name with bold styling
        Label nameLabel = new Label(facility.getName());
        nameLabel.getStyleClass().add("facility-name");

        // Create a label for the type (Study Room, Laundromat, etc.)
        Label typeLabel = new Label(facility.getType());
        typeLabel.getStyleClass().add("facility-type");

        // Create a label for the location that includes building and floor
        StringBuilder locationText = new StringBuilder();
        locationText.append("Location: ");

        if (facility.getLocation() != null && !facility.getLocation().isEmpty()) {
            locationText.append(facility.getLocation());
        }

        // Add floor/dorm information if available
        if (facility.getAssociatedDorm() != null && !facility.getAssociatedDorm().isEmpty()) {
            locationText.append(", ").append(facility.getAssociatedDorm());
        }

        Label locationLabel = new Label(locationText.toString());
        locationLabel.getStyleClass().add("facility-location");

        // Add an explicit instruction to make it clearer that items are clickable
        Label clickLabel = new Label("Click to select");
        clickLabel.setStyle("-fx-text-fill: #999999; -fx-font-size: 12px; -fx-font-style: italic;");

        // Add labels to the facility box
        facilityBox.getChildren().addAll(nameLabel, typeLabel, locationLabel, clickLabel);

        // Add the facility box to the container with proper margins
        VBox.setMargin(facilityBox, new Insets(0, 0, 15, 0)); // Increased bottom margin
        facilitiesContainer.getChildren().add(facilityBox);
    }

    private void addFacilityToDisplay(Facility facility) {
        addFacilityToContainer(facility);
    }

    private void selectFacility(Facility facility) {
        // Reset previously selected facility's style
        for (var node : facilitiesContainer.getChildren()) {
            node.getStyleClass().remove("selected");
        }

        // Find the selected facility's VBox and add the selected style
        for (var node : facilitiesContainer.getChildren()) {
            VBox facilityBox = (VBox) node;
            Label nameLabel = (Label) facilityBox.getChildren().get(0);
            // Compare by facility name which is now the first label
            if (nameLabel.getText().equals(facility.getName())) {
                facilityBox.getStyleClass().add("selected");
                break;
            }
        }

        selectedFacility = facility;

        // Update the booking label to include facility name
        facilityBookingLabel.setText("Book " + facility.getName());

        // Store facility details in hidden labels for reference
        facilityNameLabel.setText(facility.getName());
        facilityDescLabel.setText(facility.getDescription());

        // Show associated dorm if available
        String locationText = "Location: " + facility.getLocation();
        if (facility.getAssociatedDorm() != null && !facility.getAssociatedDorm().isEmpty()) {
            locationText += " (" + facility.getAssociatedDorm() + ")";
        }
        facilityLocationLabel.setText(locationText);
        facilityCapacityLabel.setText("Capacity: " + facility.getCapacity() + " people");

        updateTimeSlots();
        validateBookingForm();
    }

    private void updateTimeSlots() {
        timeSlotsContainer.getChildren().clear();
        availableTimeSlots.clear();

        if (selectedDate != null && selectedFacility != null) {
            facilityService.getAvailableTimeSlots(selectedFacility.getId(), selectedDate)
                    .thenAccept(availableTimes -> {
                        Platform.runLater(() -> {
                            availableTimeSlots.addAll(availableTimes);
                            for (String timeSlot : availableTimes) {
                                Button timeSlotButton = createTimeSlotPill(timeSlot);
                                timeSlotsContainer.getChildren().add(timeSlotButton);
                            }
                            validateBookingForm();
                        });
                    })
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            showError("Error", "Failed to load time slots", ex.getMessage());
                        });
                        return null;
                    });
        } else {
            LocalTime startTime = LocalTime.of(9, 0);
            LocalTime endTime = LocalTime.of(21, 0);

            while (!startTime.isAfter(endTime)) {
                String timeSlot = startTime.format(DateTimeFormatter.ofPattern("HH:mm"));
                availableTimeSlots.add(timeSlot);

                Button timeSlotButton = createTimeSlotPill(timeSlot);
                timeSlotsContainer.getChildren().add(timeSlotButton);

                startTime = startTime.plusHours(1);
            }
        }

        selectedTimeSlot = null;
        selectedTimeSlotButton = null;
        validateBookingForm();
    }

    private Button createTimeSlotPill(String timeSlot) {
        Button pill = new Button(timeSlot);
        pill.getStyleClass().addAll("time-slot-pill");
        pill.setPadding(new Insets(8, 15, 8, 15));

        pill.setOnAction(e -> {
            if (selectedTimeSlotButton != null) {
                selectedTimeSlotButton.getStyleClass().remove("selected-time-slot");
            }

            selectedTimeSlot = timeSlot;
            selectedTimeSlotButton = pill;
            pill.getStyleClass().add("selected-time-slot");

            validateBookingForm();
        });

        return pill;
    }

    private void validateBookingForm() {
        // Disable booking if the student doesn't have a room assigned
        if (currentStudent == null || currentStudent.getRoom() == null) {
            bookBtn.setDisable(true);
            return;
        }

        // Otherwise, check that a facility, date, and time slot are selected
        bookBtn.setDisable(selectedFacility == null
                || selectedDate == null
                || selectedTimeSlot == null);
    }

    private void onBook() {
        // Check if student has a room assigned
        if (currentStudent == null || currentStudent.getRoom() == null) {
            showError("Booking Error", "No Room Assigned",
                    "You need to select a room before you can book facilities.");
            return;
        }

        if (selectedFacility == null || selectedDate == null || selectedTimeSlot == null) {
            showError("Booking Error", "Incomplete Selection", "Please select a facility, date, and time slot.");
            return;
        }

        if (showConfirmationDialog()) {
            try {
                // Make the reservation using the facility service (don't need to store the return value)
                facilityService.makeReservation(
                        currentStudent,
                        selectedFacility,
                        selectedTimeSlot,
                        selectedDate,
                        "1hour" // Changed "1 hour" to "1hour"
                );

                Platform.runLater(() -> {
                    loadUserReservations();
                    showSuccess("Reservation Confirmed",
                            "You have successfully booked " + selectedFacility.getType()
                            + " for " + selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                            + " at " + selectedTimeSlot);
                    resetSelections();
                    updateTimeSlots();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showError("Error", "Failed to create reservation",
                            "Could not save the reservation. Reason: " + ex.getMessage());
                    LOGGER.log(Level.SEVERE, "Reservation creation failed", ex);
                });
            }
        }
    }

    private void cancelReservation(Reservation reservation) {
        if (reservation == null || reservation.getReservationId() == null) {
            showError("Error", "Cannot Cancel", "Invalid reservation selected.");
            return;
        }

        if (showCancelConfirmationDialog()) {
            try {
                boolean cancelled = facilityService.cancelReservation(
                        reservation.getReservationId(),
                        currentStudent.getId()
                );

                if (cancelled) {
                    Platform.runLater(() -> {
                        loadUserReservations();
                        updateTimeSlots();
                    });
                } else {
                    Platform.runLater(() -> {
                        showError("Error", "Failed to cancel reservation",
                                "Could not cancel the reservation. Please try again.");
                    });
                }
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    showError("Error", "Failed to cancel reservation",
                            "Could not cancel the reservation. Reason: " + ex.getMessage());
                    LOGGER.log(Level.SEVERE, "Reservation cancellation failed for ID: "
                            + reservation.getReservationId(), ex);
                });
            }
        }
    }

    private void loadUserReservations() {
        if (currentStudent != null && currentStudent.getId() != null) {
            try {
                facilityService.getStudentReservations(currentStudent.getId())
                        .thenAccept(reservations -> {
                            Platform.runLater(() -> {
                                userReservations.setAll(reservations);
                                if (reservationsTable.getItems() != userReservations) {
                                    reservationsTable.setItems(userReservations);
                                }
                                reservationsTable.refresh();
                            });
                        })
                        .exceptionally(ex -> {
                            Platform.runLater(() -> {
                                LOGGER.log(Level.WARNING, "Failed to load reservations from database", ex);
                                // Just clear the reservations instead of using sample data
                                userReservations.clear();
                                if (reservationsTable.getItems() != userReservations) {
                                    reservationsTable.setItems(userReservations);
                                }
                                reservationsTable.refresh();
                            });
                            return null;
                        });
            } catch (Exception ex) {
                // Just clear the reservations instead of using sample data
                LOGGER.log(Level.WARNING, "Exception when attempting to load reservations", ex);
                userReservations.clear();
                reservationsTable.refresh();
            }
        } else {
            LOGGER.warning("Cannot load reservations: currentStudent or student ID is null.");
            userReservations.clear();
            reservationsTable.refresh();
        }
    }

    private void resetSelections() {
        for (var node : facilitiesContainer.getChildren()) {
            node.getStyleClass().remove("selected");
        }

        if (selectedTimeSlotButton != null) {
            selectedTimeSlotButton.getStyleClass().remove("selected-time-slot");
        }

        selectedFacility = null;
        selectedDate = null;
        selectedTimeSlot = null;
        selectedTimeSlotButton = null;
        datePicker.setValue(null);
        timeSlotsContainer.getChildren().clear();
        facilityBookingLabel.setText("Book Your Facility");

        validateBookingForm();
    }

    private boolean showConfirmationDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Reservation");
        alert.setHeaderText("Please confirm your reservation");
        alert.setContentText(
                "Facility: " + selectedFacility.getType() + "\n"
                + "Date: " + selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) + "\n"
                + "Time: " + selectedTimeSlot
        );
        return alert.showAndWait().filter(response -> response == ButtonType.OK).isPresent();
    }

    private boolean showCancelConfirmationDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel Reservation");
        alert.setHeaderText("Are you sure you want to cancel this reservation?");
        alert.setContentText("This action cannot be undone.");
        return alert.showAndWait().filter(response -> response == ButtonType.OK).isPresent();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Loads facilities from database or generates sample data if database load
     * fails
     */
    private void loadFacilities() {
        loadFacilitiesFromDatabase();
    }

    /**
     * Loads facilities directly from the database
     */
    private void loadFacilitiesFromDatabase() {
        facilities.clear();
        facilitiesContainer.getChildren().clear();

        // Show loading indicator
        if (facilityCountLabel != null) {
            facilityCountLabel.setText("Loading facilities...");
        }

        // Check if student has a room assigned
        if (currentStudent == null || currentStudent.getRoom() == null) {
            // Show message that student needs to select a room first
            VBox messageBox = new VBox(10);
            messageBox.setAlignment(javafx.geometry.Pos.CENTER);
            messageBox.setPadding(new Insets(20));
            messageBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-radius: 5;");

            Label icon = new Label("❓");
            icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #6c757d;");

            Label title = new Label("No Room Assigned");
            title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            Label message = new Label("You need to select a room first before you can view and book facilities.");
            message.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");
            message.setWrapText(true);

            messageBox.getChildren().addAll(icon, title, message);
            facilitiesContainer.getChildren().add(messageBox);

            // Update the count label
            if (facilityCountLabel != null) {
                facilityCountLabel.setText("Please select a room first");
            }
            return;
        }

        facilityService.getAllFacilities()
                .thenAccept(facilityList -> {
                    Platform.runLater(() -> {
                        try {
                            LOGGER.info("Received " + facilityList.size() + " facilities from database");

                            // Filter facilities - only show Laundromat and Study Room types from student's building
                            List<Facility> filteredList = facilityList.stream()
                                    .filter(facility -> {
                                        // Only include Laundromat and Study Room facility types
                                        boolean isValidType = "Laundromat".equalsIgnoreCase(facility.getType())
                                                || "Study Room".equalsIgnoreCase(facility.getType());

                                        // Only include facilities from student's building based on associated_dorm
                                        String studentBuildingName = currentStudent.getRoom().getBuilding().getName();
                                        boolean isFromStudentBuilding = facility.getAssociatedDorm() != null
                                                && facility.getAssociatedDorm().equals(studentBuildingName);

                                        LOGGER.info("Filtering facility: " + facility.getName()
                                                + ", Type: " + facility.getType()
                                                + ", Associated Dorm: " + (facility.getAssociatedDorm() != null ? facility.getAssociatedDorm() : "null")
                                                + ", Is valid type? " + isValidType
                                                + ", Is from student building? " + isFromStudentBuilding);

                                        return isValidType && isFromStudentBuilding;
                                    })
                                    .collect(java.util.stream.Collectors.toList());                            facilities.addAll(filteredList);
                            displayAllFacilities();

                            // Update the facility count
                            if (facilityCountLabel != null) {
                                String studentBuilding = currentStudent.getRoom().getBuilding().getName();
                                facilityCountLabel.setText(facilities.size() + " facilities available in " + studentBuilding);
                            }
                        } catch (Exception e) {
                            LOGGER.log(Level.SEVERE, "Error displaying facilities", e);
                        }
                    });
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        LOGGER.severe("Failed to load facilities: " + ex.getMessage());
                        // Show error in UI
                        facilityCountLabel.setText("Failed to load facilities");
                        showError("Error", "Failed to load facilities", ex.getMessage());
                    });
                    return null;
                });
    }

    /**
     * Handler for the reload facilities button This method directly loads
     * facilities from the database and displays them
     */
    @FXML
    public void onReloadFacilities() {
        LOGGER.info("Manual facility reload requested");
        loadFacilitiesFromDatabase();
        showSuccess("Refreshing Facilities", "Loading facilities from database...");
    }

    private static final java.util.logging.Logger LOGGER = java.util.logging.Logger.getLogger(ReservationController.class.getName());

}
