package com.dormland.controller;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Session;
import com.dormland.service.AuthService;
import com.dormland.service.AuthService.AuthSession;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controller for the signup page. Note: Self-registration is for students only.
 * Staff users are created by default in the Session class and cannot register
 * through this interface.
 */
public class SignupController {

    private static final Logger LOGGER = Logger.getLogger(SignupController.class.getName());

    @FXML
    private TextField nameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField bilkentIdField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private CheckBox termsCheckbox;

    @FXML
    private Button signupButton;

    @FXML
    private Hyperlink loginLink;

    /**
     * Initializes the controller class.
     */
    @FXML
    private void initialize() {
        // Add a listener to ensure Bilkent ID only accepts digits
        bilkentIdField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                bilkentIdField.setText(newValue.replaceAll("[^\\d]", ""));
            }
            // Limit to 8 digits
            if (newValue.length() > 8) {
                bilkentIdField.setText(newValue.substring(0, 8));
            }
        });
    }

    /**
     * Handles the signup button action.
     */
    @FXML
    private void handleSignup(ActionEvent event) {
        LOGGER.info("Signup button clicked");

        if (!validateInput()) {
            LOGGER.info("Input validation failed");
            return;
        }

        // Get user input
        String bilkentId = bilkentIdField.getText();
        String name = nameField.getText();
        String lastName = lastNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        LOGGER.info("Creating new user with Bilkent ID: " + bilkentId);

        try {
            // Register the user with Supabase Auth
            // We'll use the real email for Supabase Auth
            String fullName = name + " " + lastName;
            AuthSession authSession = AuthService.signUp(email, password, fullName, bilkentId);

            // If we reach here, signup was successful
            LOGGER.info("Signup successful for user: " + authSession.email + " with ID: " + authSession.userId);

            // Store user details in local session (for application state)
            Session appSession = Session.getInstance();
            appSession.login(bilkentId, "student");

            // Store user details in session attributes
            appSession.setAttribute("name", name);
            appSession.setAttribute("lastName", lastName);
            appSession.setAttribute("email", email);

            // Create a student object and store it in the session
            com.dormland.model.Student student = new com.dormland.model.Student();
            student.setId(bilkentId);
            student.setFirstName(name);
            student.setLastName(lastName);
            student.setEmail(email);
            student.setRoom(null); // Explicitly set room to null
            appSession.setCurrentStudent(student);

            // Navigate to preferences selection
            Stage stage = (Stage) signupButton.getScene().getWindow();
            LOGGER.info("Navigating to preferences selection");
            NavigationHelper.switchScene(stage, "PreferencesSelection.fxml");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Signup failed", e);
            showAlert(Alert.AlertType.ERROR, "Signup Failed",
                    "Unable to create account: " + e.getMessage());
        }
    }

    /**
     * Navigates back to the login page.
     */
    @FXML
    private void goToLogin(ActionEvent event) {
        Stage stage = (Stage) loginLink.getScene().getWindow();
        NavigationHelper.switchScene(stage, "Login.fxml");
    }

    /**
     * Validates the user input fields.
     */
    private boolean validateInput() {
        // Check if any required field is empty
        if (nameField.getText().isEmpty()
                || lastNameField.getText().isEmpty()
                || emailField.getText().isEmpty()
                || bilkentIdField.getText().isEmpty()
                || passwordField.getText().isEmpty()
                || confirmPasswordField.getText().isEmpty()) {

            showAlert(Alert.AlertType.ERROR, "Missing Information",
                    "Please fill in all the required fields.");
            return false;
        }

        // Validate Bilkent ID (8 digits)
        String bilkentId = bilkentIdField.getText();
        if (!bilkentId.matches("\\d{8}")) {
            showAlert(Alert.AlertType.ERROR, "Invalid Bilkent ID",
                    "Bilkent ID must be exactly 8 digits.");
            return false;
        }

        // Check if passwords match
        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            showAlert(Alert.AlertType.ERROR, "Password Mismatch",
                    "The password and confirmation do not match.");
            return false;
        }

        // Check if terms are accepted
        if (!termsCheckbox.isSelected()) {
            showAlert(Alert.AlertType.ERROR, "Terms Not Accepted",
                    "You must accept the Terms and Conditions to create an account.");
            return false;
        }

        // Email validation (basic)
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        if (!emailField.getText().matches(emailRegex)) {
            showAlert(Alert.AlertType.ERROR, "Invalid Email",
                    "Please enter a valid email address.");
            return false;
        }

        // Password strength validation (basic)
        if (passwordField.getText().length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Weak Password",
                    "Password must be at least 6 characters long.");
            return false;
        }

        return true;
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
