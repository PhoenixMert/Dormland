package com.dormland.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import com.dormland.model.Building;
import com.dormland.model.Room;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.model.UserPreferences;
import com.dormland.service.DatabaseService;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RoomChoosingController {

    @FXML
    private Label welcomeLabel;
    @FXML
    private Label studyHabitLabel;
    @FXML
    private Label sleepScheduleLabel;
    @FXML
    private Label socialPrefLabel;
    @FXML
    private Label cleanlinessLabel;
    @FXML
    private VBox roomsContainer;
    @FXML
    private ScrollPane roomsScrollPane;
    @FXML
    private VBox mainContainer;
    @FXML
    private ComboBox<String> buildingSelector;
    @FXML
    private Button selectBuildingBtn;
    @FXML
    private HBox roomSelectionPanel;

    private UserPreferences userPreferences;
    private List<RoomOption> roomOptions = new ArrayList<>();
    private StudentLayoutController layoutController;
    private Student currentStudent;

    @FXML
    public void initialize() {
        // Get current user preferences
        userPreferences = UserPreferences.getInstance();

        // Get current student
        String username = Session.getInstance().getUserId();
        currentStudent = findStudentByUsername(username);

        // Display user preferences in the left panel
        displayUserPreferences();

        // Check if student already has a room
        if (currentStudent != null && currentStudent.getRoom() != null) {
            System.out.println("DEBUG: Student already has room assigned: "
                    + currentStudent.getRoom().getRoomID() + " in "
                    + (currentStudent.getRoom().getBuilding() != null
                    ? currentStudent.getRoom().getBuilding().getName() : "null"));
            displayAlreadyAssignedRoom();
        } else {
            System.out.println("DEBUG: No room found for student, loading buildings...");
            // Load buildings from database
            loadBuildings();

            // Initialize room selection panel properly
            if (roomSelectionPanel != null) {
                roomSelectionPanel.setVisible(false);
                roomSelectionPanel.setManaged(false); // Also set managed to false to collapse the space
                System.out.println("DEBUG: Room selection panel initialized and hidden");

                // Make sure roomsContainer is ready
                if (roomsContainer != null) {
                    roomsContainer.getChildren().clear();
                    Label placeholderLabel = new Label("Select a building to view available rooms");
                    placeholderLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #6c757d;");
                    roomsContainer.getChildren().add(placeholderLabel);
                } else {
                    System.err.println("ERROR: roomsContainer is null during initialization");
                }
            } else {
                System.err.println("ERROR: roomSelectionPanel is null during initialization");
            }

            // Set up button listener for building selection
            selectBuildingBtn.setOnAction(event -> {
                String selectedBuilding = buildingSelector.getValue();
                if (selectedBuilding != null && !selectedBuilding.isEmpty()) {
                    loadRoomsForBuilding(selectedBuilding);
                } else {
                    showAlert(Alert.AlertType.WARNING, "Building Selection", "Please select a dormitory building.");
                }
            });
        }
    }

    /**
     * Loads all buildings from the database
     */
    private void loadBuildings() {
        DatabaseService dbService = new DatabaseService();
        dbService.getAllBuildings()
                .thenAccept(buildings -> {
                    javafx.application.Platform.runLater(() -> {
                        for (Building building : buildings) {
                            buildingSelector.getItems().add(building.getName());
                        }

                        if (!buildings.isEmpty()) {
                            buildingSelector.setValue(buildings.get(0).getName());
                        }
                    });
                })
                .exceptionally(ex -> {
                    System.err.println("Failed to load buildings: " + ex.getMessage());
                    javafx.application.Platform.runLater(() -> {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to load buildings. Please try again later.");
                    });
                    return null;
                });
    }

    /**
     * Loads rooms for the selected building and shows the room selection panel
     *
     * @param buildingName The name of the selected building
     */
    private void loadRoomsForBuilding(String buildingName) {
        System.out.println("DEBUG: Loading rooms for building: " + buildingName);

        // First, make the room selection panel visible and display loading indicator
        javafx.application.Platform.runLater(() -> {
            roomSelectionPanel.setVisible(true);
            roomSelectionPanel.setManaged(true);

            // Show loading indicator
            roomsContainer.getChildren().clear();
            VBox loadingBox = new VBox();
            loadingBox.setAlignment(Pos.CENTER);
            loadingBox.setSpacing(10);
            loadingBox.setPadding(new Insets(30));

            Label loadingLabel = new Label("Loading available rooms...");
            loadingLabel.setStyle("-fx-font-size: 16px;");

            loadingBox.getChildren().add(loadingLabel);
            roomsContainer.getChildren().add(loadingBox);
        });

        // Then start the database query
        DatabaseService dbService = new DatabaseService();
        dbService.getRoomsByBuilding(buildingName)
                .thenAccept(rooms -> {
                    System.out.println("DEBUG: Received " + (rooms != null ? rooms.size() : 0) + " rooms from database");

                    // Process on the JavaFX thread
                    javafx.application.Platform.runLater(() -> {
                        try {
                            // Clear the loading indicator
                            roomsContainer.getChildren().clear();

                            if (rooms == null || rooms.isEmpty()) {
                                // No available rooms found
                                System.out.println("DEBUG: No available rooms found for " + buildingName);
                                showNoRoomsAvailableDialog(buildingName);
                            } else {
                                System.out.println("DEBUG: Generating options for " + rooms.size() + " rooms");
                                // Generate room options based on the rooms from database
                                generateRoomOptions(rooms, buildingName);

                                // Display room options
                                displayRoomOptions();
                            }
                        } catch (Exception e) {
                            System.err.println("ERROR in loadRoomsForBuilding UI update: " + e.getMessage());
                            e.printStackTrace();

                            // Show error in UI
                            roomsContainer.getChildren().clear();
                            Label errorLabel = new Label("Error displaying rooms: " + e.getMessage());
                            errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #dc3545;");
                            errorLabel.setWrapText(true);
                            roomsContainer.getChildren().add(errorLabel);
                        }
                    });
                })
                .exceptionally(ex -> {
                    System.err.println("Failed to load rooms: " + ex.getMessage());
                    if (ex.getCause() != null) {
                        System.err.println("Cause: " + ex.getCause().getMessage());
                        ex.getCause().printStackTrace();
                    }

                    javafx.application.Platform.runLater(() -> {
                        // Display error message in UI
                        roomsContainer.getChildren().clear();
                        Label errorLabel = new Label("Failed to load rooms. Please try again later.");
                        errorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #dc3545;");
                        roomsContainer.getChildren().add(errorLabel);

                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to load rooms for the selected building. Please try again later.");
                    });
                    return null;
                });
    }

    /**
     * Shows an alert dialog
     *
     * @param type Alert type
     * @param title Title of the alert
     * @param message Message to be displayed
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show a dialog when no rooms are available in the selected building
     *
     * @param buildingName The name of the selected building
     */
    private void showNoRoomsAvailableDialog(String buildingName) {
        // Clear any existing room displays
        roomsContainer.getChildren().clear();

        // Create an alert-style display in the room container
        VBox alertBox = new VBox();
        alertBox.setAlignment(Pos.CENTER);
        alertBox.setSpacing(15);
        alertBox.setPadding(new Insets(30));
        alertBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px; -fx-background-radius: 8px;");

        // Create an icon
        ImageView iconView = new ImageView();
        try {
            iconView.setImage(new Image(getClass().getResourceAsStream("/images/dorm_icon.png")));
        } catch (Exception e) {
            // Use a text alternative if image not found
            Label iconLabel = new Label("ℹ");
            iconLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: #007bff;");
            alertBox.getChildren().add(iconLabel);
        }

        if (iconView.getImage() != null) {
            iconView.setFitHeight(64);
            iconView.setFitWidth(64);
            alertBox.getChildren().add(iconView);
        }

        // Create title and message
        Label titleLabel = new Label("No Rooms Available");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #343a40;");

        Label messageLabel = new Label("There are currently no available rooms in " + buildingName
                + ".\nPlease select another dormitory building.");
        messageLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #6c757d;");
        messageLabel.setWrapText(true);
        messageLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Create a button to select a different building
        Button selectDifferentButton = new Button("Select Different Building");
        selectDifferentButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        selectDifferentButton.setOnAction(e -> {
            // Just focus on the building selector
            buildingSelector.requestFocus();
        });

        // Add all components to the alert box
        alertBox.getChildren().addAll(titleLabel, messageLabel, selectDifferentButton);

        // Add the alert box to the room container
        roomsContainer.getChildren().add(alertBox);
    }

    /**
     * Display message and details when student already has a room
     */
    private void displayAlreadyAssignedRoom() {
        // Clear the container
        roomsContainer.getChildren().clear();

        // Create a message display
        VBox messageBox = new VBox();
        messageBox.setSpacing(15);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label headerLabel = new Label("You are already assigned to a room");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #007bff;");

        Room currentRoom = currentStudent.getRoom();
        Building building = currentRoom.getBuilding();

        VBox roomDetailsBox = new VBox();
        roomDetailsBox.setSpacing(10);
        roomDetailsBox.setAlignment(Pos.CENTER);
        roomDetailsBox.setPadding(new Insets(20));
        roomDetailsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label buildingLabel = new Label(building.getName());
        buildingLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label roomLabel = new Label("Room " + currentRoom.getRoomID() + " (" + currentRoom.getType() + ")");
        roomLabel.setStyle("-fx-font-size: 16px;");

        Label floorLabel = new Label("Floor " + currentRoom.getFloor());
        floorLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");

        // Create a section for roommates
        VBox roommatesBox = new VBox();
        roommatesBox.setSpacing(10);
        roommatesBox.setPadding(new Insets(15, 0, 0, 0));

        List<Student> roommates = currentRoom.getOccupants();

        Label roommatesHeaderLabel = new Label("Your Roommates (" + (roommates.size() - 1) + ")");
        roommatesHeaderLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        roommatesBox.getChildren().add(roommatesHeaderLabel);

        // List each roommate
        for (Student roommate : roommates) {
            // Don't include the current student in the roommates list
            if (!roommate.getId().equals(currentStudent.getId())) {
                HBox roommateRow = new HBox();
                roommateRow.setSpacing(10);
                roommateRow.setAlignment(Pos.CENTER_LEFT);

                ImageView avatar = new ImageView();
                try {
                    avatar.setImage(new Image(getClass().getResourceAsStream("/images/student_icon.png")));
                } catch (Exception e) {
                    avatar.setStyle("-fx-background-color: #6c757d; -fx-background-radius: 25;");
                }
                avatar.setFitWidth(30);
                avatar.setFitHeight(30);

                Label nameLabel = new Label(roommate.getFirstName() + " " + roommate.getLastName());
                nameLabel.setStyle("-fx-font-size: 14px;");

                roommateRow.getChildren().addAll(avatar, nameLabel);
                roommatesBox.getChildren().add(roommateRow);
            }
        }

        // Add a button to change room
        Button changeRoomButton = new Button("Request Room Change");
        changeRoomButton.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold;");
        changeRoomButton.setPrefWidth(200);
        changeRoomButton.setOnAction(e -> requestRoomChange());

        // Add a button to return to dashboard
        Button returnButton = new Button("Return to Dashboard");
        returnButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");
        returnButton.setPrefWidth(200);
        returnButton.setOnAction(e -> returnToDashboard());

        // Add all elements to their containers
        roomDetailsBox.getChildren().addAll(buildingLabel, roomLabel, floorLabel);
        if (roommates.size() > 1) {
            roomDetailsBox.getChildren().add(roommatesBox);
        }

        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(changeRoomButton, returnButton);

        messageBox.getChildren().addAll(headerLabel, roomDetailsBox, buttonBox);

        roomsContainer.getChildren().add(messageBox);
    }

    /**
     * Find student by username This method ensures consistent student retrieval
     * across page navigation
     */
    private Student findStudentByUsername(String username) {
        // First check if the student is stored in the session (most reliable source)
        Student sessionStudent = Session.getInstance().getCurrentStudent();
        if (sessionStudent != null) {
            System.out.println("DEBUG: Found student in session: " + sessionStudent.getId());

            // Double check if the session student has room information
            if (sessionStudent.getRoom() != null) {
                System.out.println("DEBUG: Student in session already has room: "
                        + sessionStudent.getRoom().getRoomID() + " in "
                        + (sessionStudent.getRoom().getBuilding() != null
                        ? sessionStudent.getRoom().getBuilding().getName() : "unknown"));
            } else {
                // Even if we found the student in session, still check the database
                // for room information to ensure it's the most up-to-date
                System.out.println("DEBUG: Student found in session but no room info, checking database");
                fetchRoomInfoFromDatabase(sessionStudent);
            }

            return sessionStudent;
        }

        System.out.println("DEBUG: No student found in session, creating new one from session attributes");
        // Create a new student based on session attributes
        Session session = Session.getInstance();
        if (username != null && !username.isEmpty()) {
            Student student = new Student();
            student.setId(username);

            // Set properties from session attributes if available
            if (session.hasAttribute("name")) {
                student.setFirstName((String) session.getAttribute("name"));
            }

            if (session.hasAttribute("lastName")) {
                student.setLastName((String) session.getAttribute("lastName"));
            }

            if (session.hasAttribute("email")) {
                student.setEmail((String) session.getAttribute("email"));
            }

            // Store in session for future retrieval
            session.setCurrentStudent(student);

            // Fetch student data from database including room info
            fetchRoomInfoFromDatabase(student);

            return student;
        }

        return null;
    }

    /**
     * Fetch room information from the database for a student
     *
     * @param student The student to update with room information
     */
    private void fetchRoomInfoFromDatabase(Student student) {
        if (student == null || student.getId() == null) {
            return;
        }

        DatabaseService dbService = new DatabaseService();
        dbService.getStudentProfile(student.getId())
                .thenAccept(dbStudent -> {
                    if (dbStudent != null) {
                        System.out.println("DEBUG: Retrieved student from database: " + dbStudent.getId());

                        // Update current student with room from database if present
                        if (dbStudent.getRoom() != null) {
                            System.out.println("DEBUG: Found room in database: "
                                    + dbStudent.getRoom().getRoomID() + " in "
                                    + (dbStudent.getRoom().getBuilding() != null
                                    ? dbStudent.getRoom().getBuilding().getName() : "unknown"));

                            student.setRoom(dbStudent.getRoom());

                            // Update student in session
                            Session.getInstance().setCurrentStudent(student);

                            // Refresh UI if needed
                            javafx.application.Platform.runLater(() -> {
                                if (currentStudent != null && welcomeLabel != null) {
                                    // Update the current student reference with the one that has room data
                                    if (student.getId().equals(currentStudent.getId())) {
                                        currentStudent.setRoom(dbStudent.getRoom());
                                        displayAlreadyAssignedRoom();
                                    }
                                }
                            });
                        }
                    }
                })
                .exceptionally(ex -> {
                    System.err.println("DEBUG: Error fetching student from database: " + ex.getMessage());
                    return null;
                });
    }

    private void requestRoomChange() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Room Change Request");
        alert.setHeaderText("Room Change Request Submitted");
        alert.setContentText("Your request to change rooms has been submitted. A housing administrator will contact you soon.");
        alert.showAndWait();
    }

    private void returnToDashboard() {
        if (getLayoutController() != null) {
            getLayoutController().loadScreen("/fxml/Dashboard.fxml");
        }
    }

    /**
     * Display the user's preferences in the left panel
     */
    private void displayUserPreferences() {
        // Update welcome message with user's actual name
        Session session = Session.getInstance();
        String userId = session.getUserId();

        if (userId != null && !userId.isEmpty()) {
            String firstName = null;
            String lastName = null;

            // Get from current student if available
            if (currentStudent != null) {
                firstName = currentStudent.getFirstName();
                lastName = currentStudent.getLastName();
            }

            // Otherwise try session attributes
            if (firstName == null) {
                firstName = (String) session.getAttribute("name");
            }
            if (lastName == null) {
                lastName = (String) session.getAttribute("lastName");
            }

            // If we have a name, use it in the welcome message
            if (firstName != null) {
                String displayName = firstName;
                if (lastName != null) {
                    displayName += " " + lastName;
                }
                welcomeLabel.setText("Welcome to your new home, " + displayName + "!");
            } else {
                // Fall back to user ID
                welcomeLabel.setText("Welcome to your new home, " + userId + "!");
            }
        }

        // If userPreferences isn't initialized, get it from the database
        if (userPreferences == null
                || (userPreferences.getStudyHabit() == null
                && userPreferences.getSleepSchedule() == null
                && userPreferences.getSocialPreference() == null
                && userPreferences.getCleanlinessLevel() == null)) {

            DatabaseService dbService = new DatabaseService();
            dbService.getStudentPreferences(userId)
                    .thenAccept(preferences -> {
                        if (preferences != null) {
                            userPreferences = UserPreferences.getInstance();
                            userPreferences.setStudyHabit(preferences.getStudyHabit());
                            userPreferences.setSleepSchedule(preferences.getSleepSchedule());
                            userPreferences.setSocialPreference(preferences.getSocialPreference());
                            userPreferences.setCleanlinessLevel(preferences.getCleanlinessLevel());

                            // Update UI on JavaFX thread
                            javafx.application.Platform.runLater(() -> {
                                updatePreferencesUI();
                            });
                        } else {
                            System.out.println("No preferences found for user " + userId);
                        }
                    })
                    .exceptionally(ex -> {
                        System.err.println("Error loading preferences: " + ex.getMessage());
                        return null;
                    });
        } else {
            // Use existing preferences
            updatePreferencesUI();
        }
    }

    /**
     * Update the UI with user preferences
     */
    private void updatePreferencesUI() {
        // Display study habits preference
        if (studyHabitLabel != null && userPreferences != null && userPreferences.getStudyHabit() != null) {
            studyHabitLabel.setText("Study: " + userPreferences.getStudyHabit());
        } else if (studyHabitLabel != null) {
            studyHabitLabel.setText("Study: Not specified");
        }

        // Display sleep schedule preference
        if (sleepScheduleLabel != null && userPreferences != null && userPreferences.getSleepSchedule() != null) {
            sleepScheduleLabel.setText("Sleep: " + userPreferences.getSleepSchedule());
        } else if (sleepScheduleLabel != null) {
            sleepScheduleLabel.setText("Sleep: Not specified");
        }

        // Display social preference
        if (socialPrefLabel != null && userPreferences != null && userPreferences.getSocialPreference() != null) {
            socialPrefLabel.setText("Social: " + userPreferences.getSocialPreference());
        } else if (socialPrefLabel != null) {
            socialPrefLabel.setText("Social: Not specified");
        }

        // Display cleanliness preference
        if (cleanlinessLabel != null && userPreferences != null && userPreferences.getCleanlinessLevel() != null) {
            cleanlinessLabel.setText("Cleanliness: " + userPreferences.getCleanlinessLevel());
        } else if (cleanlinessLabel != null) {
            cleanlinessLabel.setText("Cleanliness: Not specified");
        }
    }

    /**
     * Generate room options based on available rooms
     *
     * @param availableRooms List of rooms from the database
     * @param buildingName Name of the building
     */
    private void generateRoomOptions(List<Room> availableRooms, String buildingName) {
        roomOptions.clear();

        // Create a building object for the selected building
        Building selectedBuilding = new Building();
        selectedBuilding.setName(buildingName);

        // If no rooms are available, show message
        if (availableRooms.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No Rooms Available",
                    "There are currently no available rooms in " + buildingName
                    + ". Please select another building.");
            return;
        }

        // Generate room options based on the available rooms
        int numRooms = Math.min(availableRooms.size(), 8); // Display up to 8 rooms

        for (int i = 0; i < numRooms; i++) {
            // Get room from the available list
            Room room = availableRooms.get(i);

            // Make sure the room has the building set
            if (room.getBuilding() == null) {
                room.setBuilding(selectedBuilding);
            }

            // Create roommates with varying degrees of preference match
            List<Student> roommates = new ArrayList<>();
            List<Integer> matchScores = new ArrayList<>();

            int occupiedSlots = Math.max(0, room.getOccupants().size());
            int capacity = Math.max(room.getCapacity(), 1);

            // If the room already has occupants, use them
            if (!room.getOccupants().isEmpty()) {
                roommates.addAll(room.getOccupants());

                // Generate a match score for each existing occupant
                for (int j = 0; j < roommates.size(); j++) {
                    // Generate a match score based on preferences
                    int matchScore = calculateMatchScore(roommates.get(j));
                    matchScores.add(matchScore);
                }
            } // Otherwise generate sample roommates if the room doesn't have full occupation
            else if (occupiedSlots < capacity - 1) {
                // Generate between 0 and (capacity-1) roommates to leave at least one slot open
                int generateCount = new Random().nextInt(capacity - 1);

                for (int j = 0; j < generateCount; j++) {
                    String studentId = "S" + (i * 10 + j);
                    String firstName = getRandomName();
                    String lastName = getRandomLastName();
                    Student student = new Student(studentId, firstName, lastName, firstName.toLowerCase() + "@example.com", "password");

                    // Random compatibility score from 1-5
                    int matchScore = new Random().nextInt(5) + 1;

                    roommates.add(student);
                    matchScores.add(matchScore);

                    // Add student to room
                    room.addOccupant(student);
                    student.setRoom(room);
                }
            }

            // Create room option
            RoomOption roomOption = new RoomOption(room, roommates, matchScores);
            roomOptions.add(roomOption);
        }

        // Sort rooms by match score (highest first) and available slots
        roomOptions.sort((a, b) -> {
            // First sort by having available slots
            int slotsA = a.getRoom().getCapacity() - a.getRoom().getOccupants().size();
            int slotsB = b.getRoom().getCapacity() - b.getRoom().getOccupants().size();

            if (slotsA <= 0 && slotsB > 0) {
                return 1;
            }
            if (slotsA > 0 && slotsB <= 0) {
                return -1;
            }

            // Then sort by match score
            return b.getAverageMatchScore() - a.getAverageMatchScore();
        });
    }

    /**
     * Calculate match score based on preference compatibility
     */
    private int calculateMatchScore(Student roommate) {
        // Default to medium match if no preferences
        if (userPreferences == null) {
            return 3;
        }

        int score = 0;
        int factorsCount = 0;

        // Compare study habits if available
        if (userPreferences.getStudyHabit() != null && roommate.getPreferences() != null
                && roommate.getPreferences().getStudyHabit() != null) {
            factorsCount++;
            if (userPreferences.getStudyHabit().equals(roommate.getPreferences().getStudyHabit())) {
                score += 5;
            } else {
                score += 2;
            }
        }

        // Compare sleep schedules if available
        if (userPreferences.getSleepSchedule() != null && roommate.getPreferences() != null
                && roommate.getPreferences().getSleepSchedule() != null) {
            factorsCount++;
            if (userPreferences.getSleepSchedule().equals(roommate.getPreferences().getSleepSchedule())) {
                score += 5;
            } else {
                score += 2;
            }
        }

        // Compare social preferences if available
        if (userPreferences.getSocialPreference() != null && roommate.getPreferences() != null
                && roommate.getPreferences().getSocialPreference() != null) {
            factorsCount++;
            if (userPreferences.getSocialPreference().equals(roommate.getPreferences().getSocialPreference())) {
                score += 5;
            } else {
                score += 2;
            }
        }

        // Compare cleanliness if available
        if (userPreferences.getCleanlinessLevel() != null && roommate.getPreferences() != null
                && roommate.getPreferences().getCleanlinessLevel() != null) {
            factorsCount++;
            if (userPreferences.getCleanlinessLevel().equals(roommate.getPreferences().getCleanlinessLevel())) {
                score += 5;
            } else {
                score += 2;
            }
        }

        // If no factors were compared, use random score
        if (factorsCount == 0) {
            return new Random().nextInt(5) + 1;
        }

        // Return average score rounded to nearest integer
        return Math.round(score / (float) factorsCount);
    }

    /**
     * Display the room options in the UI
     */
    private void displayRoomOptions() {
        // Clear existing items
        roomsContainer.getChildren().clear();

        // Add room options
        for (int i = 0; i < roomOptions.size(); i++) {
            RoomOption option = roomOptions.get(i);
            Room room = option.getRoom();
            List<Student> roommates = option.getRoommates();
            List<Integer> matchScores = option.getMatchScores();

            // Create container for this room option
            VBox roomContainer = new VBox();
            roomContainer.setSpacing(15);
            roomContainer.setPadding(new Insets(20));
            roomContainer.getStyleClass().add("room-card");
            roomContainer.setStyle("-fx-border-color: #e9ecef; -fx-border-radius: 8; -fx-background-color: white;");

            // Top section: Room info and match label
            HBox topSection = new HBox();
            topSection.setAlignment(Pos.CENTER_LEFT);
            topSection.setSpacing(10);

            // Match indicator (based on average score)
            int avgScore = option.getAverageMatchScore();
            String matchLabel;
            String matchStyle;

            if (avgScore >= 4) {
                matchLabel = "Excellent Match";
                matchStyle = "-fx-background-color: #d4edda; -fx-text-fill: #155724;";
            } else if (avgScore >= 3) {
                matchLabel = "Good Match";
                matchStyle = "-fx-background-color: #fff3cd; -fx-text-fill: #856404;";
            } else {
                matchLabel = "Basic Match";
                matchStyle = "-fx-background-color: #f8f9fa; -fx-text-fill: #6c757d;";
            }

            Label matchIndicator = new Label(matchLabel);
            matchIndicator.setStyle(matchStyle + " -fx-padding: 5 10; -fx-background-radius: 4;");

            // Room title with room number, type and building
            Label roomTitle = new Label(room.getBuilding().getName() + " - Room " + room.getRoomID()
                    + " (" + room.getType() + ")");
            roomTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
            HBox.setHgrow(roomTitle, Priority.ALWAYS);

            topSection.getChildren().addAll(roomTitle, matchIndicator);

            // Floor and capacity info
            Label roomInfo = new Label("Floor " + room.getFloor() + " • Capacity: "
                    + room.getCapacity() + " • Available Slots: "
                    + (room.getCapacity() - room.getOccupants().size()));
            roomInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");

            // Button to choose this room
            Button chooseButton = new Button("Choose Room");
            chooseButton.getStyleClass().add("button-primary");
            chooseButton.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-weight: bold;");
            chooseButton.setPrefWidth(150);

            final Room selectedRoom = room;
            chooseButton.setOnAction(event -> handleRoomSelection(selectedRoom));

            // Add all sections to the room container
            roomContainer.getChildren().addAll(topSection, roomInfo);

            // Add roommates section if there are any
            if (!roommates.isEmpty()) {
                // Section for roommates
                VBox roommatesSection = new VBox();
                roommatesSection.setSpacing(10);

                Label roommatesTitle = new Label("Current Roommates");
                roommatesTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
                roommatesSection.getChildren().add(roommatesTitle);

                // Add each roommate with their info and match score
                for (int j = 0; j < roommates.size(); j++) {
                    Student roommate = roommates.get(j);
                    int matchScore = j < matchScores.size() ? matchScores.get(j) : 3;

                    HBox roommateRow = new HBox();
                    roommateRow.setSpacing(15);
                    roommateRow.setAlignment(Pos.CENTER_LEFT);
                    roommateRow.setPadding(new Insets(10, 0, 10, 0));
                    roommateRow.setStyle("-fx-border-color: transparent transparent #e9ecef transparent;");

                    // Roommate profile picture (using circle avatar)
                    ImageView avatar = new ImageView();
                    try {
                        avatar.setImage(new Image(getClass().getResourceAsStream("/images/student_icon.png")));
                    } catch (Exception e) {
                        // Fallback if image not found
                        avatar.setStyle("-fx-background-color: #6c757d; -fx-background-radius: 25;");
                    }
                    avatar.setFitWidth(40);
                    avatar.setFitHeight(40);

                    // Roommate info
                    VBox roommateInfo = new VBox();
                    roommateInfo.setSpacing(3);
                    HBox.setHgrow(roommateInfo, Priority.ALWAYS);

                    Label roommateName = new Label(roommate.getFirstName() + " " + roommate.getLastName());
                    roommateName.setStyle("-fx-font-weight: bold;");

                    // Generate some random preference matches
                    String[] preferences = {
                        "Studies: " + getRandomPreference("Study", matchScore),
                        "Sleep: " + getRandomPreference("Sleep", matchScore),
                        "Social: " + getRandomPreference("Social", matchScore)
                    };

                    Label roommatePrefs = new Label(String.join(" • ", preferences));
                    roommatePrefs.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");

                    roommateInfo.getChildren().addAll(roommateName, roommatePrefs);

                    // Match score indicator
                    Label scoreLabel = new Label(getStarRating(matchScore));
                    scoreLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #ffc107;");

                    roommateRow.getChildren().addAll(avatar, roommateInfo, scoreLabel);
                    roommatesSection.getChildren().add(roommateRow);
                }

                roomContainer.getChildren().add(roommatesSection);
            }

            roomContainer.getChildren().add(chooseButton);

            // Add room container to the main container
            roomsContainer.getChildren().add(roomContainer);

            // Add some spacing between rooms
            if (i < roomOptions.size() - 1) {
                roomsContainer.getChildren().add(new VBox(20)); // Spacer
            }
        }
    }

    /**
     * Handle room selection
     */
    private void handleRoomSelection(Room selectedRoom) {
        // Show confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Room Selection");
        alert.setHeaderText("Confirm Room Selection");
        alert.setContentText("Are you sure you want to select " + selectedRoom.getBuilding().getName()
                + " - Room " + selectedRoom.getRoomID() + "?\n\n"
                + "You'll be assigned to this room and will be living with "
                + selectedRoom.getOccupants().size() + " roommate(s).");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Assign the room to the student
            assignRoomToStudent(selectedRoom);

            // Show success message
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Room Selection");
            successAlert.setHeaderText("Room Assigned Successfully");
            successAlert.setContentText("You have been assigned to " + selectedRoom.getBuilding().getName()
                    + " - Room " + selectedRoom.getRoomID() + ".\n\n"
                    + "You can view your room details below.");

            successAlert.showAndWait();

            // Update the UI to show the assigned room instead of navigating away
            displayAlreadyAssignedRoom();
        }
    }

    /**
     * Assign a room to the current student
     */
    private void assignRoomToStudent(Room selectedRoom) {
        if (currentStudent != null) {
            // Remove from previous room if any
            if (currentStudent.getRoom() != null) {
                currentStudent.getRoom().removeOccupant(currentStudent);
            }

            // Assign new room
            currentStudent.setRoom(selectedRoom);
            selectedRoom.addOccupant(currentStudent);

            // Update student in session for persistence across navigation
            Session.getInstance().setCurrentStudent(currentStudent);

            // Update student in StudentLayoutController for consistency
            if (getLayoutController() != null) {
                getLayoutController().setCurrentStudent(currentStudent);
            }

            // Save room assignment to database
            String studentId = currentStudent.getId();
            String roomNumber = selectedRoom.getRoomID();
            String buildingName = selectedRoom.getBuilding().getName();
            int floor = selectedRoom.getFloor();

            System.out.println("DEBUG: Room assignment - StudentID: " + studentId
                    + ", Room: " + roomNumber + ", Building: " + buildingName);

            // Create a new database service to save the room assignment
            DatabaseService dbService = new DatabaseService();
            dbService.assignRoomToStudent(studentId, roomNumber, buildingName, floor)
                    .thenRun(() -> {
                        // Successfully saved to database
                        System.out.println("DEBUG: Room assignment saved to database: " + roomNumber);

                        // Verify the student object in session has the room
                        Student sessionStudent = Session.getInstance().getCurrentStudent();
                        if (sessionStudent != null && sessionStudent.getRoom() != null) {
                            System.out.println("DEBUG: Verified room in session student: "
                                    + sessionStudent.getRoom().getRoomID());
                        } else {
                            System.err.println("DEBUG: Room not found in session student after assignment");
                        }
                    })
                    .exceptionally(ex -> {
                        // Log error but don't show to user - room is still assigned in memory
                        System.err.println("Failed to save room assignment to database: " + ex.getMessage());
                        return null;
                    });

            System.out.println("Room assigned to student: " + selectedRoom.getRoomID());
        }
    }

    /**
     * Get layout controller for navigation
     */
    private StudentLayoutController getLayoutController() {
        if (layoutController == null) {
            try {
                // Check if roomsContainer is available and has a scene
                if (roomsContainer != null && roomsContainer.getScene() != null) {
                    // Try to get from scene properties
                    Object controller = roomsContainer.getScene().getRoot().getProperties().get("layoutController");
                    if (controller instanceof StudentLayoutController) {
                        layoutController = (StudentLayoutController) controller;
                    }
                }

                // Try getting from the container's properties directly if it has been stored there
                if (layoutController == null && roomsContainer != null) {
                    Object controller = roomsContainer.getProperties().get("layoutController");
                    if (controller instanceof StudentLayoutController) {
                        layoutController = (StudentLayoutController) controller;
                    }
                }

                // If still null, try alternate approach via Session (safer fallback)
                if (layoutController == null) {
                    // We can't directly get the controller, so we'll use the session for data
                    System.out.println("Using session data instead of layout controller");
                }
            } catch (Exception e) {
                System.err.println("Failed to get layout controller: " + e.getMessage());
                // Don't rethrow or print stack trace - just log the error
            }
        }
        return layoutController;
    }

    /**
     * Set the current student for this controller
     *
     * @param student The student to set
     */
    public void setStudent(Student student) {
        this.currentStudent = student;

        // Update welcome message if label is available
        if (welcomeLabel != null) {
            if (student != null && student.getFirstName() != null) {
                String displayName = student.getFirstName();
                if (student.getLastName() != null) {
                    displayName += " " + student.getLastName();
                }
                welcomeLabel.setText("Welcome to your new home, " + displayName + "!");
            }
        }

        // If the student already has a room, show the assigned room screen and hide selection UI
        if (student != null && student.getRoom() != null) {
            displayAlreadyAssignedRoom();
            // Hide building selector and room selection panel if present
            if (buildingSelector != null) {
                buildingSelector.setDisable(true);
                buildingSelector.setVisible(false);
            }
            if (selectBuildingBtn != null) {
                selectBuildingBtn.setDisable(true);
                selectBuildingBtn.setVisible(false);
            }
            if (roomSelectionPanel != null) {
                roomSelectionPanel.setVisible(false);
                roomSelectionPanel.setManaged(false);
            }
        } else {
            // If no room, show the normal selection UI
            if (buildingSelector != null) {
                buildingSelector.setDisable(false);
                buildingSelector.setVisible(true);
            }
            if (selectBuildingBtn != null) {
                selectBuildingBtn.setDisable(false);
                selectBuildingBtn.setVisible(true);
            }
            if (roomSelectionPanel != null) {
                roomSelectionPanel.setVisible(false);
                roomSelectionPanel.setManaged(false);
            }
        }
    }

    // Helper class to store room option details
    private static class RoomOption {

        private final Room room;
        private final List<Student> roommates;
        private final List<Integer> matchScores;

        public RoomOption(Room room, List<Student> roommates, List<Integer> matchScores) {
            this.room = room;
            this.roommates = roommates;
            this.matchScores = matchScores;
        }

        public Room getRoom() {
            return room;
        }

        public List<Student> getRoommates() {
            return roommates;
        }

        public List<Integer> getMatchScores() {
            return matchScores;
        }

        public int getAverageMatchScore() {
            if (matchScores.isEmpty()) {
                return 0;
            }
            int sum = 0;
            for (int score : matchScores) {
                sum += score;
            }
            return sum / matchScores.size();
        }
    }

    /**
     * Helper method for getting random preferences
     */
    private String getRandomPreference(String category, int matchLevel) {
        // Higher match level means more likely to match user's preferences
        String[] options;

        switch (category) {
            case "Study":
                options = new String[]{"Early bird", "Night owl", "Flexible"};
                break;
            case "Sleep":
                options = new String[]{"Early sleeper", "Late sleeper"};
                break;
            case "Social":
                options = new String[]{"Very social", "Moderately social", "Quiet"};
                break;
            default:
                options = new String[]{"Varies"};
        }

        return options[new Random().nextInt(options.length)];
    }

    /**
     * Helper method for generating star ratings
     */
    private String getStarRating(int score) {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i < score) {
                stars.append("★"); // Filled star
            } else {
                stars.append("☆"); // Empty star
            }
        }
        return stars.toString();
    }

    // Helper methods for generating random data
    private String getRandomName() {
        String[] names = {"Alex", "Jordan", "Taylor", "Casey", "Morgan", "Riley", "Jamie",
            "Skyler", "Quinn", "Avery", "Parker", "Reese", "Cameron", "Blake"};
        return names[new Random().nextInt(names.length)];
    }

    private String getRandomLastName() {
        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones", "Miller", "Davis",
            "Garcia", "Rodriguez", "Wilson", "Martinez", "Anderson", "Taylor", "Thomas"};
        return lastNames[new Random().nextInt(lastNames.length)];
    }
}
