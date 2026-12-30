package com.dormland.controller;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.config.AppConfig;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.service.AuthService;
import com.dormland.service.AuthService.AuthSession;
import com.dormland.service.DatabaseService;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {

    private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());
    private final DatabaseService databaseService = new DatabaseService();
    private boolean isAdminLogin = false;

    @FXML
    private TextField bilkentIdField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMe;

    @FXML
    private Button loginButton;

    @FXML
    private Hyperlink signupLink;

    @FXML
    private Hyperlink forgotPasswordLink;

    @FXML
    private Hyperlink adminLoginLink;

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label signInLabel;

    @FXML
    private VBox loginForm;

    /**
     * Initializes the controller class.
     */
    @FXML
    private void initialize() {
        // We no longer need to restrict input to digits since we're accepting email addresses
    }

    /**
     * Handles the login button action.
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String email = bilkentIdField.getText().trim();
        String password = passwordField.getText().trim();

        LOGGER.info("Login attempt - Email: " + email + ", Password length: " + password.length());

        // Basic validation
        if (email.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Login Error", "Please enter both email and password");
            return;
        }

        // Email validation (basic)
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (!email.matches(emailRegex)) {
            showAlert(Alert.AlertType.ERROR, "Invalid Email",
                    "Please enter a valid email address.");
            return;
        }

        // Disable login button to prevent multiple clicks
        loginButton.setDisable(true);

        if (isAdminLogin) {
            // Admin Login Logic
            if (email.endsWith("@staff.bilkent.edu.tr") && AppConfig.isStaffPassword(password)) {
                LOGGER.info("Admin login successful for: " + email);
                Session.getInstance().login(email, "admin");
                loginButton.setDisable(false); // Re-enable button before navigation
                Platform.runLater(() -> {
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    NavigationHelper.switchScene(stage, "AdminDashboard.fxml");
                });
            } else {
                LOGGER.warning("Admin login failed for: " + email);
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    showAlert(Alert.AlertType.ERROR, "Admin Login Failed", "Invalid staff email or password.");
                });
            }
        } else {
            // Student Login Logic
            try {
                AuthSession authSession = AuthService.signIn(email, password);
                handleSuccessfulLogin(authSession.email, authSession, "student");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Student login failed", e);
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    showAlert(Alert.AlertType.ERROR, "Login Failed",
                            "Invalid email or password. Please check your credentials and try again.");
                });
            }
        }
    }

    /**
     * Handle successful login
     */
    private void handleSuccessfulLogin(String email, AuthSession authSession, String userRole) {
        LOGGER.info("Login successful for user: " + authSession.email + ", Role: " + userRole);

        Session appSession = Session.getInstance();

        if ("admin".equals(userRole)) {
            appSession.login(email, "admin");
            Platform.runLater(() -> {
                Stage stage = (Stage) loginButton.getScene().getWindow();
                NavigationHelper.switchScene(stage, "AdminDashboard.fxml");
            });
            return;
        }

        // Student-specific login flow
        String studentUuid = databaseService.fetchStudentUuidByEmail(email);
        if (studentUuid == null) {
            LOGGER.severe("Could not find student UUID for email: " + email);
            Platform.runLater(() -> {
                loginButton.setDisable(false);
                showAlert(Alert.AlertType.ERROR, "Login Error", "Could not find your student record. Please contact support.");
            });
            return;
        }

        LOGGER.info("Using UUID: " + studentUuid + " for session");
        appSession.login(studentUuid, "student");

        // Create initial student object with basic info
        Student student = new Student();
        student.setId(studentUuid);
        student.setEmail(email);
        appSession.setCurrentStudent(student);

        // Get complete student profile including room assignment from database
        databaseService.getStudentProfile(studentUuid)
            .thenAccept(dbStudent -> {
                if (dbStudent != null) {
                    LOGGER.info("Retrieved student profile from database for: " + studentUuid);

                    // Preserve email if not in database record
                    if (dbStudent.getEmail() == null || dbStudent.getEmail().isEmpty()) {
                        dbStudent.setEmail(email);
                    }

                    // Check if student has a room assignment
                    if (dbStudent.getRoom() != null) {
                        LOGGER.info("Student has room assignment: " +
                            dbStudent.getRoom().getRoomID() + " in " +
                            (dbStudent.getRoom().getBuilding() != null ?
                                dbStudent.getRoom().getBuilding().getName() : "unknown building"));
                    } else {
                        LOGGER.info("No room assignment found for student " + studentUuid);
                    }

                    // Update session with complete student data
                    appSession.setCurrentStudent(dbStudent);
                }

                // Navigate to dashboard on UI thread when profile is loaded
                Platform.runLater(() -> {
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    NavigationHelper.navigateToStudentDashboard(stage);
                });
            })
            .exceptionally(ex -> {
                LOGGER.log(Level.SEVERE, "Error loading student profile", ex);
                // Still navigate to dashboard even if profile loading fails
                Platform.runLater(() -> {
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    NavigationHelper.navigateToStudentDashboard(stage);
                });
                return null;
            });
    }

    /**
     * Opens the signup page.
     */
    @FXML
    private void goToSignup(ActionEvent event) {
        // Navigate to signup page
        Stage stage = (Stage) signupLink.getScene().getWindow();
        NavigationHelper.switchScene(stage, "Signup.fxml");
    }

    /**
     * Handles the forgot password action.
     */
    @FXML
    private void handleForgotPassword(ActionEvent event) {
        showAlert(Alert.AlertType.INFORMATION, "Password Reset",
                "A password reset link has been sent to your email if it exists in our system.");
    }

    /**
     * Switch to admin login mode.
     */
    @FXML
    private void switchToAdminLogin(ActionEvent event) {
        isAdminLogin = true;
        welcomeLabel.setText("Admin Portal");
        signInLabel.setText("Admin Sign In");
        bilkentIdField.setPromptText("Enter your Staff mail");
        signupLink.setVisible(false);
        forgotPasswordLink.setVisible(false);
        adminLoginLink.setText("Student Login");
        adminLoginLink.setOnAction(this::switchToStudentLogin);
    }

    /**
     * Switch to student login mode.
     */
    @FXML
    private void switchToStudentLogin(ActionEvent event) {
        isAdminLogin = false;
        welcomeLabel.setText("Welcome to your dorm management system");
        signInLabel.setText("Sign In");
        bilkentIdField.setPromptText("Enter your Bilkent mail");
        signupLink.setVisible(true);
        forgotPasswordLink.setVisible(true);
        adminLoginLink.setText("Admin Login");
        adminLoginLink.setOnAction(this::switchToAdminLogin);
    }

    /**
     * Helper method to show an alert dialog.
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
