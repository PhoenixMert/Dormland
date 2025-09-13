package com.dormland.controller;

import java.io.IOException;

import com.dormland.MainApp;
import com.dormland.model.Building;
import com.dormland.model.Room;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.service.DatabaseService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class StudentLayoutController {

    @FXML
    private Button homeBtn;
    @FXML
    private Button facilitiesBtn;
    @FXML
    private Button maintenanceBtn;
    @FXML
    private Button profileBtn;
    @FXML
    private Button chooseRoomBtn; // Choose Room button
    @FXML
    private Button signOutBtn; // Sign out button
    @FXML
    private StackPane contentPane;

    private Student currentStudent;
    private Button currentActiveButton;
    private TitleBarController titleBarController;

    @FXML
    public void initialize() {
        // Get user data from session instead of creating mock data
        loadUserFromSession();
        setupNavigation();

        // Load dashboard by default
        loadScreen("/fxml/Dashboard.fxml");
    }

    /**
     * Handle sign out button click
     *
     * @param event The action event
     */
    @FXML
    public void handleSignOut(ActionEvent event) {
        // Clear the session
        Session.getInstance().logout();

        // Navigate back to login screen
        Stage stage = (Stage) signOutBtn.getScene().getWindow();
        NavigationHelper.switchScene(stage, "Login.fxml");
    }

    /**
     * Get the current student
     *
     * @return The current student object
     */
    public Student getCurrentStudent() {
        return currentStudent;
    }

    /**
     * Set the current student
     *
     * @param student The student to set as current
     */
    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
        // Also store in the session for persistence across navigation
        Session.getInstance().setCurrentStudent(student);
    }
    
    /**
     * Set the title bar controller reference
     * 
     * @param controller The title bar controller to set
     */
    public void setTitleBarController(TitleBarController controller) {
        this.titleBarController = controller;
    }

    /**
     * Load the current user from the session instead of using mock data
     */
    private void loadUserFromSession() {
        // Try to get the student from the session
        Session session = Session.getInstance();
        Student sessionStudent = session.getCurrentStudent();
        
        if (sessionStudent != null) {
            // Use the student from session
            this.currentStudent = sessionStudent;
            System.out.println("Loaded student from session: " + currentStudent.getId());
        } else if (session.getUserId() != null) {
            // Create a new student with session data if no student object exists
            this.currentStudent = new Student();
            this.currentStudent.setId(session.getUserId());
            
            // Try to get attributes from session
            if (session.hasAttribute("name")) {
                this.currentStudent.setFirstName((String)session.getAttribute("name"));
            }
            if (session.hasAttribute("lastName")) {
                this.currentStudent.setLastName((String)session.getAttribute("lastName"));
            }
            if (session.hasAttribute("email")) {
                this.currentStudent.setEmail((String)session.getAttribute("email"));
            }
            
            // Don't clear room assignment anymore - instead, we'll load it from the database
            // The room assignment should be retrieved from the database when the student logs in
            
            // Store back to session
            session.setCurrentStudent(this.currentStudent);
            System.out.println("Created new student from session attributes: " + currentStudent.getId());
            
            // Load room information from database if the student has an ID
            if (this.currentStudent.getId() != null && !this.currentStudent.getId().isEmpty()) {
                loadRoomInfoFromDatabase(this.currentStudent.getId());
            }
        } else {
            System.out.println("No user found in session");
        }
    }
      /**
     * Load room information from the database for a student
     * 
     * @param studentId The student ID to look up
     */
    private void loadRoomInfoFromDatabase(String studentId) {
        System.out.println("Attempting to load room information for student: " + studentId);
        
        // Create database service
        DatabaseService dbService = new DatabaseService();
        
        // Get student profile from database
        dbService.getStudentProfile(studentId)
            .thenAccept(studentFromDb -> {
                if (studentFromDb != null) {
                    // Check if database record has room information
                    if (studentFromDb.getRoom() != null) {
                        System.out.println("Found room assignment in database: " + 
                                   studentFromDb.getRoom().getRoomID() + 
                                   (studentFromDb.getRoom().getBuilding() != null ? 
                                    " in " + studentFromDb.getRoom().getBuilding().getName() : ""));
                        
                        // Update the current student with room information from the database
                        if (currentStudent != null) {
                            // Set the entire room object from the database student to our current student
                            Room room = studentFromDb.getRoom();
                            
                            // Ensure room has proper building and floor set
                            if (room.getBuilding() == null && !room.getRoomID().isEmpty()) {
                                // Try to create a building based on what we have
                                Building building = new Building(
                                    "Unknown Building", // Will be replaced if we have actual data
                                    "Campus", 
                                    room.getFloor()
                                );
                                
                                // If we have building name in the database room, use it
                                if (studentFromDb.getRoom().getBuilding() != null) {
                                    building.setName(studentFromDb.getRoom().getBuilding().getName());
                                }
                                
                                room.setBuilding(building);
                            }
                            
                            // Assign room to student
                            currentStudent.setRoom(room);
                            
                            // Update student in session
                            Session.getInstance().setCurrentStudent(currentStudent);
                            
                            System.out.println("Room assignment properly loaded from database and assigned to student");
                        }
                    } else {
                        System.out.println("No room assignment found in database for student: " + studentId);
                    }
                }
            })
            .exceptionally(ex -> {
                System.err.println("Error loading room information from database: " + ex.getMessage());
                return null;
            });
    }

    private void setupNavigation() {
        // Map buttons to their respective screens
        homeBtn.setOnAction(e -> navigateTo(homeBtn, "/fxml/Dashboard.fxml", "DormLand - Dashboard"));
        facilitiesBtn.setOnAction(e -> navigateTo(facilitiesBtn, "/fxml/Reservation.fxml", "DormLand - Facilities"));
        maintenanceBtn.setOnAction(e -> navigateTo(maintenanceBtn, "/fxml/Maintenance.fxml", "DormLand - Maintenance"));
        profileBtn.setOnAction(e -> navigateToProfile());  // Use dedicated profile navigation method

        // Add navigation for Choose Room button with special handling to fix hover issue
        if (chooseRoomBtn != null) {
            // First reset any existing styles that might be causing the hover issue
            chooseRoomBtn.setStyle("-fx-background-color: transparent;");
            
            // Add mouse event handlers to properly control hover and pressed states
            chooseRoomBtn.setOnMouseEntered(e -> {
                if (!chooseRoomBtn.getStyleClass().contains("nav-button-active")) {
                    chooseRoomBtn.setStyle("-fx-background-color: -fx-light-hover;");
                }
            });
            
            chooseRoomBtn.setOnMouseExited(e -> {
                if (!chooseRoomBtn.getStyleClass().contains("nav-button-active")) {
                    chooseRoomBtn.setStyle("-fx-background-color: transparent;");
                }
            });
            
            // Setup the action event
            chooseRoomBtn.setOnAction(e -> {
                navigateTo(chooseRoomBtn, "/fxml/RoomChoosing.fxml", "DormLand - Room Selection");
                // Ensure proper style after navigation
                javafx.application.Platform.runLater(() -> {
                    if (chooseRoomBtn.getStyleClass().contains("nav-button-active")) {
                        chooseRoomBtn.setStyle("-fx-background-color: -fx-light-active;");
                    }
                });
            });
        }

        // Set home as initially active
        setActiveButton(homeBtn);
    }

    private void navigateTo(Button button, String fxmlPath, String title) {
        setActiveButton(button);
        loadScreen(fxmlPath);
        updateTitle(title);
    }
    
    /**
     * Update the title in the title bar
     * 
     * @param title The new title to set
     */
    private void updateTitle(String title) {
        // Find the title bar controller if not already set
        if (titleBarController == null) {
            try {
                // Look up the title bar in the scene
                javafx.scene.Node titleBarNode = contentPane.getScene().getRoot().lookup("#titleBar");
                if (titleBarNode instanceof Parent) {
                    Parent titleBar = (Parent) titleBarNode;
                    Object controller = titleBar.getProperties().get("controller");
                    if (controller instanceof TitleBarController) {
                        titleBarController = (TitleBarController) controller;
                    }
                }
            } catch (Exception e) {
                System.err.println("Error finding title bar controller: " + e.getMessage());
            }
        }
        
        // Update the title if controller is available
        if (titleBarController != null) {
            titleBarController.setTitle(title);
        }
        
        // Also update the stage title
        if (contentPane.getScene() != null && contentPane.getScene().getWindow() instanceof Stage) {
            ((Stage) contentPane.getScene().getWindow()).setTitle(title);
        }
    }

    private void setActiveButton(Button button) {
        // Remove active class from current button
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("nav-button-active");
            
            // Reset background color for previously active button
            currentActiveButton.setStyle("-fx-background-color: transparent;");
        }

        // Add active class to new button
        button.getStyleClass().add("nav-button-active");
        
        // Set active style directly
        if (button == chooseRoomBtn) {
            // Special handling for Choose Room button to fix hover issues
            button.setStyle("-fx-background-color: -fx-light-active;");
        }
        
        currentActiveButton = button;
    }

    public void loadScreen(String fxmlPath) {
        try {
            System.out.println("Attempting to load screen: " + fxmlPath);
            
            // Standardize path format - ensure it starts with /fxml/ and has leading slash
            String standardPath = fxmlPath;
            if (!standardPath.startsWith("/")) {
                standardPath = "/" + standardPath;
            }
            if (!standardPath.startsWith("/fxml/") && !standardPath.contains("/fxml/")) {
                standardPath = "/fxml" + standardPath;
            }
            System.out.println("Standardized path: " + standardPath);
            
            // Use a more direct approach that's known to work reliably
            java.net.URL resourceUrl = getClass().getResource(standardPath);
            
            // If that fails, try with class loader directly without the leading slash
            if (resourceUrl == null) {
                String pathWithoutLeadingSlash = standardPath.substring(1);
                System.out.println("Trying without leading slash: " + pathWithoutLeadingSlash);
                resourceUrl = getClass().getClassLoader().getResource(pathWithoutLeadingSlash);
            }
            
            // Final fallback - try MainApp class loader
            if (resourceUrl == null) {
                System.out.println("Trying with MainApp class loader");
                resourceUrl = MainApp.class.getResource(standardPath);
            }
            
            // If still null, we couldn't find the resource
            if (resourceUrl == null) {
                throw new IOException("Resource not found: " + standardPath);
            }
            
            System.out.println("Resource URL: " + resourceUrl);
            
            // Create a new loader with the resource URL
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(resourceUrl);
            
            // Load the FXML
            Parent content = loader.load();
            System.out.println("FXML loaded successfully");

            // Store this controller in the scene properties so it can be accessed by child controllers
            content.getProperties().put("layoutController", this);

            // Pass student to controllers that need it
            Object controller = loader.getController();
            if (controller != null) {
                System.out.println("Loaded controller: " + controller.getClass().getName());
                if (controller instanceof DashboardController dashController) {
                    dashController.setStudent(currentStudent);
                } else if (controller instanceof ProfileController profileController) {
                    profileController.setStudent(currentStudent);
                    System.out.println("Set student data for ProfileController");
                } else if (controller instanceof MessagingController msgController) {
                    msgController.setStudent(currentStudent);
                } else if (controller instanceof MaintenanceController maintController) {
                    maintController.setStudent(currentStudent);
                } else if (controller instanceof ReservationController resController) {
                    resController.setStudent(currentStudent);
                } else if (controller instanceof RoomChoosingController roomChoosingController) {
                    roomChoosingController.setStudent(currentStudent);
                    System.out.println("Room choosing screen loaded");
                }
            }

            contentPane.getChildren().setAll(content);
            System.out.println("Content added to contentPane");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading screen " + fxmlPath + ": " + e.getMessage());
            showAlert("Error", "Could not load view: " + e.getMessage());
        }
    }
    
    /**
     * Load content into the content pane based on fxml path
     *
     * @param fxmlPath The path to the FXML file to load
     */
    public void loadContent(String fxmlPath) {
        try {
            // Add leading slash if it's missing
            String path = fxmlPath.startsWith("/") ? fxmlPath : "/" + fxmlPath;
            
            // Check if we should add 'fxml/' prefix
            if (!path.startsWith("/fxml/") && !path.contains("fxml/")) {
                path = "/fxml/" + path;
            }
            
            System.out.println("Loading content: " + path);
            loadScreen(path);
            
            // Try to determine the button to highlight based on the FXML path
            highlightButtonBasedOnPath(path);
            
        } catch (Exception e) {
            System.err.println("Error loading content: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Highlight a navigation button by its ID
     * 
     * @param buttonId The ID of the button to highlight
     */
    public void highlightNavButton(String buttonId) {
        Button button = null;
        
        switch (buttonId) {
            case "homeBtn":
                button = homeBtn;
                break;
            case "facilitiesBtn":
                button = facilitiesBtn;
                break;
            case "maintenanceBtn":
                button = maintenanceBtn;
                break;
            case "profileBtn":
                button = profileBtn;
                break;
            case "chooseRoomBtn":
                button = chooseRoomBtn;
                break;
            default:
                System.err.println("Unknown button ID: " + buttonId);
                return;
        }
        
        if (button != null) {
            setActiveButton(button);
        }
    }
    
    /**
     * Highlight the appropriate button based on the FXML path
     * 
     * @param path The FXML path
     */
    private void highlightButtonBasedOnPath(String path) {
        if (path.contains("Dashboard")) {
            setActiveButton(homeBtn);
            updateTitle("DormLand - Dashboard");
        } else if (path.contains("Reservation")) {
            setActiveButton(facilitiesBtn);
            updateTitle("DormLand - Facilities");
        } else if (path.contains("Maintenance")) {
            setActiveButton(maintenanceBtn);
            updateTitle("DormLand - Maintenance");
        } else if (path.contains("Profile")) {
            setActiveButton(profileBtn);
            updateTitle("DormLand - Profile");
        } else if (path.contains("RoomChoosing")) {
            setActiveButton(chooseRoomBtn);
            updateTitle("DormLand - Room Selection");
        }
    }

    @FXML
    private void navigateToProfile() {
        try {
            System.out.println("Attempting to load Profile.fxml...");
            
            // Use the standard resource loading approach which handles stylesheet references properly
            java.net.URL resourceUrl = getClass().getResource("/fxml/Profile.fxml");
            if (resourceUrl == null) {
                resourceUrl = getClass().getClassLoader().getResource("fxml/Profile.fxml");
            }
            
            if (resourceUrl == null) {
                throw new IOException("Could not find Profile.fxml resource");
            }
            
            // Create loader with the correct URL
            FXMLLoader loader = new FXMLLoader(resourceUrl);
            
            // Load the FXML
            Parent content = loader.load();
            System.out.println("Profile.fxml loaded successfully");
            
            // Store reference to this controller
            content.getProperties().put("layoutController", this);
            
            // Set the student data in the controller
            ProfileController controller = loader.getController();
            if (controller != null) {
                Student student = Session.getInstance().getCurrentStudent();
                if (student != null) {
                    controller.setStudent(student);
                    System.out.println("Student data set in ProfileController: " + student.getId());
                } else {
                    System.out.println("Warning: No student data found in session");
                }
            } else {
                System.err.println("Warning: Profile controller is null");
            }
            
            // Add to content pane
            contentPane.getChildren().setAll(content);
            
            // Update navigation UI
            setActiveButton(profileBtn);
            updateTitle("DormLand - Profile");
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading Profile view: " + e.getMessage());
            showAlert("Error", "Could not open the profile view: " + e.getMessage());
        }
    }

    /**
     * Helper method to find the ProfileController in the current view
     */
    private ProfileController findProfileController() {
        // Look for a controller reference in the contentPane
        if (contentPane != null && !contentPane.getChildren().isEmpty()) {
            for (javafx.scene.Node node : contentPane.getChildren()) {
                if (node instanceof Parent) {
                    Object controller = node.getProperties().get("controller");
                    if (controller instanceof ProfileController) {
                        return (ProfileController) controller;
                    }
                }
            }
        }
        
        // If not found through properties, look for a ScrollPane which is the root of Profile.fxml
        if (contentPane != null && !contentPane.getChildren().isEmpty()) {
            for (javafx.scene.Node node : contentPane.getChildren()) {
                if (node instanceof ScrollPane) {
                    // This is likely our profile view
                    return (ProfileController) ((ScrollPane)node).getUserData();
                }
            }
        }
        
        return null;
    }

    /**
     * Update the active navigation button styling
     * 
     * @param button The button to set as active
     */
    private void updateActiveNavButton(Button button) {
        // Set active button (reuse existing method)
        setActiveButton(button);
    }

    /**
     * Show an alert dialog with the specified title and message
     * 
     * @param title The alert title
     * @param message The alert message
     */
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
