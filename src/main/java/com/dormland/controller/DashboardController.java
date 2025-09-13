package com.dormland.controller;

import com.dormland.model.Room;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.model.UserPreferences;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DashboardController {    @FXML
    private Label userNameLabel;
    @FXML
    private Label roomLabel;
    @FXML
    private Label buildingLabel;
    @FXML
    private Button maintenanceBtn;
    @FXML
    private Button facilityBtn;
    @FXML
    private Button editPreferencesBtn;

    // Preference labels
    @FXML
    private Label studyHabitsLabel;
    @FXML
    private Label sleepScheduleLabel;
    @FXML
    private Label socialPrefLabel;
    @FXML
    private Label cleanlinessLabel;
    @FXML
    private Label roomTypeLabel;
    @FXML
    private Label floorPrefLabel;
    @FXML
    private Label prioritiesLabel;

    private Student currentStudent;
    private StudentLayoutController layoutController;    @FXML
    public void initialize() {
        setupQuickActions();
        displayPreferences();
        
        // Load user information from session
        loadUserInfo();
    }
    
    /**
     * Load user information from the session
     */
    private void loadUserInfo() {
        Session session = Session.getInstance();
        String userId = session.getUserId();
        
        if (userId != null && !userId.isEmpty()) {
            // Try to get the student from the session first
            currentStudent = session.getCurrentStudent();
            
            // If no student in session, create one from session attributes
            if (currentStudent == null) {
                currentStudent = new Student();
                currentStudent.setId(userId);
                
                // Try to get name from session attributes
                String firstName = (String) session.getAttribute("name");
                String lastName = (String) session.getAttribute("lastName");
                
                if (firstName != null) {
                    currentStudent.setFirstName(firstName);
                }
                
                if (lastName != null) {
                    currentStudent.setLastName(lastName);
                }
                
                if (session.hasAttribute("email")) {
                    currentStudent.setEmail((String) session.getAttribute("email"));
                }
                
                // Store in session for future use
                session.setCurrentStudent(currentStudent);
            }
            
            // Update UI with actual user data
            updateUI();
        } else {
            userNameLabel.setText("Welcome to DormLand");
            roomLabel.setText("Not assigned");            buildingLabel.setText("Not assigned");
        }
    }

    private void setupQuickActions() {
        maintenanceBtn.setOnAction(e -> getLayoutController().loadScreen("/fxml/Maintenance.fxml"));
        facilityBtn.setOnAction(e -> getLayoutController().loadScreen("/fxml/Reservation.fxml"));
    }

    private StudentLayoutController getLayoutController() {
        if (layoutController == null) {
            try {
                // First attempt using scene's root property
                if (userNameLabel != null && userNameLabel.getScene() != null) {
                    layoutController = (StudentLayoutController) userNameLabel.getScene()
                            .getRoot().getProperties().get("layoutController");
                }

                // If still null, we need a direct approach: navigate directly
                if (layoutController == null && userNameLabel != null && userNameLabel.getScene() != null) {                    // Create a direct navigation using NavigationHelper
                    Stage stage = (Stage) userNameLabel.getScene().getWindow();
                    if (stage != null) {
                        String targetScreen = userNameLabel.getId().contains("maintenance")
                                ? "Maintenance.fxml" : "Reservation.fxml";

                        NavigationHelper.switchScene(stage, targetScreen);
                        return null; // Navigation handled directly
                    }
                }
            } catch (Exception e) {
                System.err.println("Error getting layout controller in DashboardController: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return layoutController;
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
        updateUI();
    }

    private void updateUI() {
        if (currentStudent != null) {
            // Display user name if available
            String fullName = "";
            if (currentStudent.getFirstName() != null && !currentStudent.getFirstName().isEmpty()) {
                fullName += currentStudent.getFirstName();
            }
            if (currentStudent.getLastName() != null && !currentStudent.getLastName().isEmpty()) {
                if (!fullName.isEmpty()) fullName += " ";
                fullName += currentStudent.getLastName();
            }
            
            if (!fullName.isEmpty()) {
                userNameLabel.setText(fullName);
            } else {
                // Use user ID if name is not available
                String userId = currentStudent.getId();
                if (userId != null && !userId.isEmpty()) {
                    userNameLabel.setText("User #" + userId);
                } else {
                    userNameLabel.setText("Welcome to DormLand");
                }
            }
            
            // Only show room information if we're certain the student has a room
            // and it's not a default assignment
            Room studentRoom = currentStudent.getRoom();
            if (studentRoom != null && 
                studentRoom.getRoomNumber() != null && 
                studentRoom.getBuilding() != null && 
                studentRoom.getBuilding().getName() != null) {
                
                roomLabel.setText("Room " + studentRoom.getRoomNumber());
                buildingLabel.setText(studentRoom.getBuilding().getName());
            } else {
                // No room assigned - show appropriate message
                roomLabel.setText("Not assigned");
                buildingLabel.setText("Not assigned");
                
                // Force room to be null to prevent any default assignment
                currentStudent.setRoom(null);
            }

            displayPreferences();
        } else {
            // Default values for when no student is loaded
            userNameLabel.setText("Welcome to DormLand");
            roomLabel.setText("Not assigned");
            buildingLabel.setText("Not assigned");
        }
    }

    /**
     * Display user preferences in the UI
     */
    private void displayPreferences() {
        UserPreferences prefs = UserPreferences.getInstance();
        if (prefs != null) {
            // Set roommate preferences labels
            if (studyHabitsLabel != null) {
                studyHabitsLabel.setText(prefs.getStudyHabit() != null ? prefs.getStudyHabit() : "Not set");
            }
            if (sleepScheduleLabel != null) {
                sleepScheduleLabel.setText(prefs.getSleepSchedule() != null ? prefs.getSleepSchedule() : "Not set");
            }
            if (socialPrefLabel != null) {
                socialPrefLabel.setText(prefs.getSocialPreference() != null ? prefs.getSocialPreference() : "Not set");
            }
            if (cleanlinessLabel != null) {
                cleanlinessLabel.setText(prefs.getCleanlinessLevel() != null ? prefs.getCleanlinessLevel() : "Not set");
            }

            // Set room preferences labels
            if (roomTypeLabel != null) {
                roomTypeLabel.setText(prefs.getRoomType() != null ? prefs.getRoomType() : "Not set");
            }
            if (floorPrefLabel != null) {
                floorPrefLabel.setText(prefs.getFloorPreference() != null ? prefs.getFloorPreference() : "Not set");
            }

            // Set priorities label
            if (prioritiesLabel != null) {
                String priorities = "None selected";
                if (prefs.getPriorities() != null && prefs.getPriorities().length > 0) {
                    priorities = prefs.getPrioritiesAsString();
                }
                prioritiesLabel.setText(priorities);
            }
        }
    }

    /**
     * Handle the edit preferences button click
     */
    @FXML
    public void handleEditPreferences(ActionEvent event) {
        // Navigate to the preferences selection screen
        Stage stage = (Stage) editPreferencesBtn.getScene().getWindow();
        NavigationHelper.switchScene(stage, "PreferencesSelection.fxml");
    }
}
