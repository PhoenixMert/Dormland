package com.dormland.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Preferences;
import com.dormland.model.PreferencesAdapter;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.model.StudentPreferences;
import com.dormland.service.DatabaseService;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PreferencesSelectionController {

    private static final Logger LOGGER = Logger.getLogger(PreferencesSelectionController.class.getName());

    // Main container for slide components
    @FXML
    private StackPane slideContainer;

    // Navigation buttons
    @FXML
    private Button prevButton;
    @FXML
    private Button nextButton;
    @FXML
    private Button finishButton;

    // Slide indicator
    @FXML
    private HBox indicatorContainer;

    // Individual preference slides
    @FXML
    private VBox studyHabitsSlide;
    @FXML
    private VBox sleepScheduleSlide;
    @FXML
    private VBox socialPreferenceSlide;
    @FXML
    private VBox cleanlinessSlide;
    @FXML
    private VBox hobbiesSlide;
    @FXML
    private VBox smokingSlide;
    @FXML
    private VBox alcoholSlide;
    @FXML
    private VBox musicSlide;
    @FXML
    private VBox guestSlide;
    @FXML
    private VBox tempSlide;
    @FXML
    private VBox roomTypeSlide;
    @FXML
    private VBox floorPreferenceSlide;

    // Study Habits options
    @FXML
    private ToggleGroup studyHabitsGroup;
    @FXML
    private RadioButton studyEarly;
    @FXML
    private RadioButton studyLate;
    @FXML
    private RadioButton studyFlexible;

    // Sleep Schedule options
    @FXML
    private ToggleGroup sleepScheduleGroup;
    @FXML
    private RadioButton sleepEarly;
    @FXML
    private RadioButton sleepLate;
    @FXML
    private RadioButton sleepMixed;

    // Social Preference options
    @FXML
    private ToggleGroup socialPrefGroup;
    @FXML
    private RadioButton socialOutgoing;
    @FXML
    private RadioButton socialModerate;
    @FXML
    private RadioButton socialQuiet;

    // Cleanliness options
    @FXML
    private ToggleGroup cleanlinessGroup;
    @FXML
    private RadioButton cleanVery;
    @FXML
    private RadioButton cleanModerate;
    @FXML
    private RadioButton cleanRelaxed;

    // Hobby options
    @FXML
    private CheckBox hobbySports;
    @FXML
    private CheckBox hobbyGaming;
    @FXML
    private CheckBox hobbyReading;
    @FXML
    private CheckBox hobbyMusic;
    @FXML
    private CheckBox hobbyArt;
    @FXML
    private CheckBox hobbyCooking;
    @FXML
    private CheckBox hobbyTravel;
    @FXML
    private CheckBox hobbyMovies;
    @FXML
    private TextField otherHobbyField;

    // Smoking options
    @FXML
    private ToggleGroup smokingGroup;
    @FXML
    private RadioButton smokingNever;
    @FXML
    private RadioButton smokingOccasionally;
    @FXML
    private RadioButton smokingRegularly;

    // Alcohol options
    @FXML
    private ToggleGroup alcoholGroup;
    @FXML
    private RadioButton alcoholNever;
    @FXML
    private RadioButton alcoholOccasionally;
    @FXML
    private RadioButton alcoholRegularly;

    // Music preferences
    @FXML
    private ToggleGroup musicGroup;
    @FXML
    private RadioButton musicLoud;
    @FXML
    private RadioButton musicModerate;
    @FXML
    private RadioButton musicEarphones;
    @FXML
    private RadioButton musicRarely;

    // Guest frequency
    @FXML
    private ToggleGroup guestGroup;
    @FXML
    private RadioButton guestFrequently;
    @FXML
    private RadioButton guestOccasionally;
    @FXML
    private RadioButton guestRarely;

    // Temperature preferences
    @FXML
    private ToggleGroup tempGroup;
    @FXML
    private RadioButton tempWarm;
    @FXML
    private RadioButton tempModerate;
    @FXML
    private RadioButton tempCool;

    // Room type preferences
    @FXML
    private ToggleGroup roomTypeGroup;
    @FXML
    private RadioButton roomSingle;
    @FXML
    private RadioButton roomDouble;
    @FXML
    private RadioButton roomTriple;
    @FXML
    private RadioButton roomQuad;
    @FXML
    private RadioButton roomSuite;

    // Floor preference
    @FXML
    private ToggleGroup floorGroup;
    @FXML
    private RadioButton floorLower;
    @FXML
    private RadioButton floorMiddle;
    @FXML
    private RadioButton floorUpper;
    @FXML
    private RadioButton floorAny;

    private List<VBox> slides;
    private List<RadioButton> indicators;
    private int currentSlideIndex = 0;
    private Student currentStudent;
    private Preferences studentPrefs;

    /**
     * Initialize the controller.
     */
    @FXML
    private void initialize() {
        System.out.println("Initializing PreferencesSelectionController");

        try {
            // Get current student
            currentStudent = Session.getInstance().getCurrentStudent();

            if (currentStudent == null) {
                System.err.println("No student found in session");
                currentStudent = new Student();
                Session.getInstance().setCurrentStudent(currentStudent);
            }

            // Get or create preferences
            studentPrefs = currentStudent.getPreferences();
            if (studentPrefs == null) {
                studentPrefs = new Preferences();
                currentStudent.updatePreferences(studentPrefs);
            }

            // Initialize slides list
            setupSlides();

            // Setup indicators
            setupIndicators();

            // Setup buttons
            setupButtons();

            // Load existing preferences if available
            loadExistingPreferences();

            // Show first slide immediately - critical fix
            if (slides != null && !slides.isEmpty()) {
                VBox firstSlide = slides.get(0);
                firstSlide.setVisible(true);
                firstSlide.setOpacity(1);
                firstSlide.setTranslateX(0);

                // Hide all other slides
                for (int i = 1; i < slides.size(); i++) {
                    slides.get(i).setVisible(false);
                    slides.get(i).setOpacity(0);
                }

                currentSlideIndex = 0;
                updateNavigationButtons();

                // Make sure the Next button is visible
                if (nextButton != null) {
                    nextButton.setVisible(true);
                }

                System.out.println("First slide made visible");
            } else {
                System.err.println("No slides available");
            }
        } catch (Exception e) {
            System.err.println("Error in initialize: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Setup the slides list
     */
    private void setupSlides() {
        slides = new ArrayList<>();
        slides.add(studyHabitsSlide);
        slides.add(sleepScheduleSlide);
        slides.add(socialPreferenceSlide);
        slides.add(cleanlinessSlide);
        slides.add(hobbiesSlide);
        slides.add(smokingSlide);
        slides.add(alcoholSlide);
        slides.add(musicSlide);
        slides.add(guestSlide);
        slides.add(tempSlide);
        slides.add(roomTypeSlide);
        slides.add(floorPreferenceSlide);

        // Hide all slides initially
        for (VBox slide : slides) {
            slide.setVisible(false);
            slide.setOpacity(0);
        }
    }

    /**
     * Setup slide indicators
     */
    private void setupIndicators() {
        indicators = new ArrayList<>();

        // Create indicator for each slide
        for (int i = 0; i < slides.size(); i++) {
            RadioButton indicator = new RadioButton();
            indicator.setUserData(i);
            indicator.setToggleGroup(new ToggleGroup());
            indicator.selectedProperty().set(i == 0);
            indicator.setDisable(true); // We don't want them clickable, just indicators

            indicator.getStyleClass().add("slide-indicator");
            indicatorContainer.getChildren().add(indicator);
            indicators.add(indicator);
        }
    }

    /**
     * Setup navigation buttons
     */
    private void setupButtons() {
        prevButton.setOnAction(e -> previousSlide());
        nextButton.setOnAction(e -> nextSlide());
        finishButton.setOnAction(e -> finishAndSave());

        // Initially hide previous button and finish button
        prevButton.setVisible(false);
        finishButton.setVisible(false);
    }

    /**
     * Show the specified slide without animation
     */
    private void showSlide(int index) {
        if (index < 0 || index >= slides.size()) {
            return;
        }

        // Get current and new slide
        VBox currentSlide = slides.get(currentSlideIndex);
        VBox newSlide = slides.get(index);

        // Hide current slide
        currentSlide.setVisible(false);
        currentSlide.setOpacity(0);

        // Show new slide
        newSlide.setVisible(true);
        newSlide.setOpacity(1);

        // Update current slide index
        currentSlideIndex = index;

        // Update indicator
        indicators.get(currentSlideIndex).setSelected(true);

        // Update buttons
        updateNavigationButtons();
    }

    /**
     * Update the navigation buttons visibility
     */
    private void updateNavigationButtons() {
        prevButton.setVisible(currentSlideIndex > 0);
        nextButton.setVisible(currentSlideIndex < slides.size() - 1);
        finishButton.setVisible(currentSlideIndex == slides.size() - 1);
    }

    /**
     * Navigate to previous slide
     */
    private void previousSlide() {
        if (currentSlideIndex > 0) {
            // Save the current slide's data
            saveCurrentSlideData();

            // Show previous slide
            showSlide(currentSlideIndex - 1);
        }
    }

    /**
     * Navigate to next slide
     */
    private void nextSlide() {
        if (currentSlideIndex < slides.size() - 1) {
            // Validate current slide
            if (!validateCurrentSlide()) {
                return;
            }

            // Save the current slide's data
            saveCurrentSlideData();

            // Show next slide
            showSlide(currentSlideIndex + 1);
        }
    }

    /**
     * Validate the current slide's data
     */
    private boolean validateCurrentSlide() {
        VBox currentSlide = slides.get(currentSlideIndex);

        if (currentSlide == studyHabitsSlide && studyHabitsGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your study habits preference.");
            return false;
        }

        if (currentSlide == sleepScheduleSlide && sleepScheduleGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your sleep schedule preference.");
            return false;
        }

        if (currentSlide == socialPreferenceSlide && socialPrefGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your social preference.");
            return false;
        }

        if (currentSlide == cleanlinessSlide && cleanlinessGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your cleanliness preference.");
            return false;
        }

        if (currentSlide == smokingSlide && smokingGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your smoking preference.");
            return false;
        }

        if (currentSlide == alcoholSlide && alcoholGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your alcohol preference.");
            return false;
        }

        if (currentSlide == musicSlide && musicGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your music playing preference.");
            return false;
        }

        if (currentSlide == guestSlide && guestGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your guest hosting preference.");
            return false;
        }

        if (currentSlide == tempSlide && tempGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your temperature preference.");
            return false;
        }

        if (currentSlide == roomTypeSlide && roomTypeGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your room type preference.");
            return false;
        }

        if (currentSlide == floorPreferenceSlide && floorGroup.getSelectedToggle() == null) {
            showAlert(Alert.AlertType.ERROR, "Missing Selection",
                    "Please select your floor preference.");
            return false;
        }

        return true;
    }

    /**
     * Save the current slide's data to the preferences object
     */
    private void saveCurrentSlideData() {
        VBox currentSlide = slides.get(currentSlideIndex);

        if (currentSlide == studyHabitsSlide && studyHabitsGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) studyHabitsGroup.getSelectedToggle();
            studentPrefs.setStudyHabit(selected.getText());
        }

        if (currentSlide == sleepScheduleSlide && sleepScheduleGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) sleepScheduleGroup.getSelectedToggle();
            studentPrefs.setSleepSchedule(selected.getText());
        }

        if (currentSlide == socialPreferenceSlide && socialPrefGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) socialPrefGroup.getSelectedToggle();
            studentPrefs.setSocialPreference(selected.getText());
        }

        if (currentSlide == cleanlinessSlide && cleanlinessGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) cleanlinessGroup.getSelectedToggle();
            studentPrefs.setCleanlinessLevel(selected.getText());
        }

        if (currentSlide == hobbiesSlide) {
            List<String> selectedHobbies = new ArrayList<>();

            if (hobbySports.isSelected()) {
                selectedHobbies.add("Sports");
            }
            if (hobbyGaming.isSelected()) {
                selectedHobbies.add("Gaming");
            }
            if (hobbyReading.isSelected()) {
                selectedHobbies.add("Reading");
            }
            if (hobbyMusic.isSelected()) {
                selectedHobbies.add("Music");
            }
            if (hobbyArt.isSelected()) {
                selectedHobbies.add("Art");
            }
            if (hobbyCooking.isSelected()) {
                selectedHobbies.add("Cooking");
            }
            if (hobbyTravel.isSelected()) {
                selectedHobbies.add("Travel");
            }
            if (hobbyMovies.isSelected()) {
                selectedHobbies.add("Movies");
            }

            String otherHobby = otherHobbyField.getText().trim();
            if (!otherHobby.isEmpty()) {
                selectedHobbies.add(otherHobby);
            }

            studentPrefs.setHobbies(selectedHobbies);
        }

        if (currentSlide == smokingSlide && smokingGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) smokingGroup.getSelectedToggle();
            studentPrefs.setSmokingHabit(selected.getText());
        }

        if (currentSlide == alcoholSlide && alcoholGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) alcoholGroup.getSelectedToggle();
            studentPrefs.setAlcoholConsumption(selected.getText());
        }

        if (currentSlide == musicSlide && musicGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) musicGroup.getSelectedToggle();
            studentPrefs.setMusicPreference(selected.getText());
        }

        if (currentSlide == guestSlide && guestGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) guestGroup.getSelectedToggle();
            studentPrefs.setGuestFrequency(selected.getText());
        }

        if (currentSlide == tempSlide && tempGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) tempGroup.getSelectedToggle();
            studentPrefs.setTemperaturePreference(selected.getText());
        }

        if (currentSlide == roomTypeSlide && roomTypeGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) roomTypeGroup.getSelectedToggle();
            studentPrefs.setRoomType(selected.getText());
        }

        if (currentSlide == floorPreferenceSlide && floorGroup.getSelectedToggle() != null) {
            RadioButton selected = (RadioButton) floorGroup.getSelectedToggle();
            studentPrefs.setFloorPreference(selected.getText());
        }

        // Update student's preferences
        currentStudent.updatePreferences(studentPrefs);

        // Update in session
        Session.getInstance().setCurrentStudent(currentStudent);
    }

    /**
     * Finish and save all preferences, then proceed to dashboard
     */
    private void finishAndSave() {
        // Validate current slide first
        if (!validateCurrentSlide()) {
            return;
        }

        // Save current slide data
        saveCurrentSlideData();

        // Store roommate preferences in the roommatePreferences map
        Map<String, String> roommatePrefs = new HashMap<>();
        roommatePrefs.put("studyHabit", studentPrefs.getStudyHabit());
        roommatePrefs.put("sleepSchedule", studentPrefs.getSleepSchedule());
        roommatePrefs.put("socialPreference", studentPrefs.getSocialPreference());
        roommatePrefs.put("cleanlinessLevel", studentPrefs.getCleanlinessLevel());
        roommatePrefs.put("smokingHabit", studentPrefs.getSmokingHabit());
        roommatePrefs.put("alcoholConsumption", studentPrefs.getAlcoholConsumption());
        roommatePrefs.put("musicPreference", studentPrefs.getMusicPreference());
        roommatePrefs.put("guestFrequency", studentPrefs.getGuestFrequency());
        roommatePrefs.put("temperaturePreference", studentPrefs.getTemperaturePreference());
        studentPrefs.setRoommatePreferences(roommatePrefs);

        // Save preferences to database
        DatabaseService databaseService = new DatabaseService();
        String studentId = currentStudent.getId();

        if (studentId != null && !studentId.isEmpty()) {
            // Convert Preferences to StudentPreferences using the adapter
            StudentPreferences dbPrefs = PreferencesAdapter.toStudentPreferences(studentPrefs);
            
            databaseService.saveStudentPreferences(studentId, dbPrefs)
                    .thenRun(() -> {
                        Platform.runLater(() -> {
                            LOGGER.info("Preferences saved to database for student: " + studentId);
                        });
                    })
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            LOGGER.log(Level.SEVERE, "Error saving preferences to database", ex);
                            showAlert(Alert.AlertType.WARNING, "Warning",
                                    "Your preferences were saved locally but could not be saved to the database. "
                                    + "You can try again later from your profile page.");
                        });
                        return null;
                    });
        } else {
            LOGGER.warning("Cannot save preferences to database: student ID is null or empty");
        }

        // Show success message
        showAlert(Alert.AlertType.INFORMATION, "Preferences Saved",
                "Your preferences have been saved successfully!");

        // Navigate to student layout first, then we'll load the RoomChoosing content
        Stage stage = (Stage) finishButton.getScene().getWindow();

        try {
            // Load the StudentLayout with the StudentLayoutController
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/StudentLayout.fxml"));
            Parent root = loader.load();

            // Get the controller directly from the loader
            StudentLayoutController controller = loader.getController();

            // Create scene and assign it to the stage
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/styles/global.css").toExternalForm());
            stage.setScene(scene);

            // Now use the controller to load RoomChoosing content inside the StudentLayout
            if (controller != null) {
                controller.loadScreen("/fxml/RoomChoosing.fxml");

                // Get the chooseRoomBtn and highlight it (or activate it)
                Button chooseRoomBtn = (Button) root.lookup("#chooseRoomBtn");
                if (chooseRoomBtn != null) {
                    chooseRoomBtn.getStyleClass().add("nav-button-active");
                }
            } else {
                System.err.println("Failed to get StudentLayoutController");
                // Fallback - just navigate to the StudentLayout
                NavigationHelper.switchScene(stage, "StudentLayout.fxml");
            }
        } catch (Exception e) {
            System.err.println("Error navigating to StudentLayout: " + e.getMessage());
            e.printStackTrace();

            // Fallback - use NavigationHelper to at least get to the layout
            NavigationHelper.switchScene(stage, "StudentLayout.fxml");
        }
    }

    /**
     * Load existing preferences if available
     */
    private void loadExistingPreferences() {
        if (studentPrefs == null) {
            return;
        }

        // Study habits
        if (studentPrefs.getStudyHabit() != null) {
            switch (studentPrefs.getStudyHabit()) {
                case "Early Bird":
                    studyEarly.setSelected(true);
                    break;
                case "Night Owl":
                    studyLate.setSelected(true);
                    break;
                case "Flexible":
                    studyFlexible.setSelected(true);
                    break;
            }
        }

        // Sleep schedule
        if (studentPrefs.getSleepSchedule() != null) {
            switch (studentPrefs.getSleepSchedule()) {
                case "Early to bed/early to rise":
                    sleepEarly.setSelected(true);
                    break;
                case "Late to bed/late to rise":
                    sleepLate.setSelected(true);
                    break;
                case "Mixed/irregular schedule":
                    sleepMixed.setSelected(true);
                    break;
            }
        }

        // Social preference
        if (studentPrefs.getSocialPreference() != null) {
            switch (studentPrefs.getSocialPreference()) {
                case "Outgoing/Social":
                    socialOutgoing.setSelected(true);
                    break;
                case "Moderately Social":
                    socialModerate.setSelected(true);
                    break;
                case "Quiet/Private":
                    socialQuiet.setSelected(true);
                    break;
            }
        }

        // Cleanliness
        if (studentPrefs.getCleanlinessLevel() != null) {
            switch (studentPrefs.getCleanlinessLevel()) {
                case "Very Clean":
                    cleanVery.setSelected(true);
                    break;
                case "Moderately Clean":
                    cleanModerate.setSelected(true);
                    break;
                case "Relaxed":
                    cleanRelaxed.setSelected(true);
                    break;
            }
        }

        // Hobbies
        List<String> hobbies = studentPrefs.getHobbies();
        if (hobbies != null && !hobbies.isEmpty()) {
            hobbySports.setSelected(hobbies.contains("Sports"));
            hobbyGaming.setSelected(hobbies.contains("Gaming"));
            hobbyReading.setSelected(hobbies.contains("Reading"));
            hobbyMusic.setSelected(hobbies.contains("Music"));
            hobbyArt.setSelected(hobbies.contains("Art"));
            hobbyCooking.setSelected(hobbies.contains("Cooking"));
            hobbyTravel.setSelected(hobbies.contains("Travel"));
            hobbyMovies.setSelected(hobbies.contains("Movies"));

            // Check for other hobbies not in our predefined list
            for (String hobby : hobbies) {
                if (!(hobby.equals("Sports") || hobby.equals("Gaming")
                        || hobby.equals("Reading") || hobby.equals("Music")
                        || hobby.equals("Art") || hobby.equals("Cooking")
                        || hobby.equals("Travel") || hobby.equals("Movies"))) {
                    otherHobbyField.setText(hobby);
                    break;  // Just use the first "other" hobby for simplicity
                }
            }
        }

        // Smoking
        if (studentPrefs.getSmokingHabit() != null) {
            switch (studentPrefs.getSmokingHabit()) {
                case "Non-smoker":
                    smokingNever.setSelected(true);
                    break;
                case "Occasional smoker":
                    smokingOccasionally.setSelected(true);
                    break;
                case "Regular smoker":
                    smokingRegularly.setSelected(true);
                    break;
            }
        }

        // Alcohol
        if (studentPrefs.getAlcoholConsumption() != null) {
            switch (studentPrefs.getAlcoholConsumption()) {
                case "Don't drink":
                    alcoholNever.setSelected(true);
                    break;
                case "Occasional drinker":
                    alcoholOccasionally.setSelected(true);
                    break;
                case "Regular drinker":
                    alcoholRegularly.setSelected(true);
                    break;
            }
        }

        // Music
        if (studentPrefs.getMusicPreference() != null) {
            switch (studentPrefs.getMusicPreference()) {
                case "Play music loudly":
                    musicLoud.setSelected(true);
                    break;
                case "Play music at moderate volume":
                    musicModerate.setSelected(true);
                    break;
                case "Use earphones":
                    musicEarphones.setSelected(true);
                    break;
                case "Rarely play music":
                    musicRarely.setSelected(true);
                    break;
            }
        }

        // Guest frequency
        if (studentPrefs.getGuestFrequency() != null) {
            switch (studentPrefs.getGuestFrequency()) {
                case "Host guests frequently":
                    guestFrequently.setSelected(true);
                    break;
                case "Host guests occasionally":
                    guestOccasionally.setSelected(true);
                    break;
                case "Rarely host guests":
                    guestRarely.setSelected(true);
                    break;
            }
        }

        // Temperature preference
        if (studentPrefs.getTemperaturePreference() != null) {
            switch (studentPrefs.getTemperaturePreference()) {
                case "Warm room":
                    tempWarm.setSelected(true);
                    break;
                case "Moderate temperature":
                    tempModerate.setSelected(true);
                    break;
                case "Cool room":
                    tempCool.setSelected(true);
                    break;
            }
        }

        // Room type
        if (studentPrefs.getRoomType() != null) {
            switch (studentPrefs.getRoomType()) {
                case "Single Room":
                    roomSingle.setSelected(true);
                    break;
                case "Double Room (shared)":
                    roomDouble.setSelected(true);
                    break;
                case "Triple Room":
                    roomTriple.setSelected(true);
                    break;
                case "Quad Room":
                    roomQuad.setSelected(true);
                    break;
                case "Suite Style":
                    roomSuite.setSelected(true);
                    break;
            }
        }

        // Floor preference
        if (studentPrefs.getFloorPreference() != null) {
            switch (studentPrefs.getFloorPreference()) {
                case "Lower floor":
                    floorLower.setSelected(true);
                    break;
                case "Middle floor":
                    floorMiddle.setSelected(true);
                    break;
                case "Upper floor":
                    floorUpper.setSelected(true);
                    break;
                case "No preference":
                    floorAny.setSelected(true);
                    break;
            }
        }
    }

    /**
     * Helper method to display an alert dialog.
     */
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
