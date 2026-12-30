package com.dormland.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Facility;
import com.dormland.model.MaintenanceReport;
import com.dormland.model.Preferences;
import com.dormland.model.Reservation;
import com.dormland.model.Room;
import com.dormland.model.Session;
import com.dormland.model.Student;
import com.dormland.service.DatabaseService;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ProfileController {

    // Add the LOGGER declaration to the class
    private static final Logger LOGGER = Logger.getLogger(ProfileController.class.getName());

    // Personal Information Fields
    @FXML
    private TextField nameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField studentIdField;
    @FXML
    private DatePicker dobPicker;
    @FXML
    private TextField departmentField;
    @FXML
    private TextField phoneNumberField;
    @FXML
    private Label roomLabel;
    @FXML
    private Label buildingLabel;

    // Profile Header
    @FXML
    private Label nameLabel;
    @FXML
    private TextArea bioTextArea;
    @FXML
    private Button editBioBtn;
    @FXML
    private ImageView profileImageView;
    @FXML
    private Button editProfilePhotoBtn;
    @FXML
    private Circle avatarCircle;
    @FXML
    private ToggleButton darkModeToggle;

    // Edit Buttons
    @FXML
    private Button editNameBtn;
    @FXML
    private Button editEmailBtn;
    @FXML
    private Button editStudentIdBtn;
    @FXML
    private Button editDobBtn;
    @FXML
    private Button editDepartmentBtn;
    @FXML
    private Button editPhoneBtn;

    // Preference Labels
    @FXML
    private Label studyHabitsLabel;
    @FXML
    private Label sleepScheduleLabel;
    @FXML
    private Label socialPrefLabel;
    @FXML
    private Label cleanlinessLabel;

    // Preference Edit Buttons
    @FXML
    private Button editStudyHabitsBtn;
    @FXML
    private Button editSleepScheduleBtn;
    @FXML
    private Button editSocialPrefBtn;
    @FXML
    private Button editCleanlinessBtn;
    @FXML
    private Button editAllPreferencesBtn;

    // Tab Navigation
    @FXML
    private TabPane mainTabPane;
    @FXML
    private TabPane personalInfoTabPane;
    @FXML
    private TabPane preferencesTabPane;

    // Timeline
    @FXML
    private VBox timelineContainer;

    // History
    @FXML
    private TableView<HistoryEntry> historyTable;
    @FXML
    private ComboBox<String> historyFilterCombo;

    // Action Buttons
    @FXML
    private Button saveBtn;
    @FXML
    private Button cancelBtn;

    // Personal Information "All" tab labels
    @FXML
    private Label fullNameLabelAll;
    @FXML
    private Label emailLabelAll;
    @FXML
    private Label studentIdLabelAll;
    @FXML
    private Label dobLabelAll;
    @FXML
    private Label departmentLabelAll;
    @FXML
    private Label phoneLabelAll;
    @FXML
    private Label roomLabelAll;
    @FXML
    private Label buildingLabelAll;

    // Additional preference labels for "All" subtab
    @FXML
    private Label studyHabitsLabelAll;
    @FXML
    private Label sleepScheduleLabelAll;
    @FXML
    private Label socialPrefLabelAll;
    @FXML
    private Label cleanlinessLabelAll;
    @FXML
    private Label hobbiesLabelAll;
    @FXML
    private Label smokingLabelAll;
    @FXML
    private Label alcoholLabelAll;
    @FXML
    private Label musicLabelAll;
    @FXML
    private Label guestLabelAll;
    @FXML
    private Label temperatureLabelAll;
    @FXML
    private Label roomTypeLabelAll;
    @FXML
    private Label floorPrefLabelAll;

    // Individual tab fields and buttons - Name & Surname
    @FXML
    private Label currentNameLabel;
    @FXML
    private TextField firstNameField;
    // Remove duplicate field reference
    // private TextField lastNameField; // This is already defined above
    @FXML
    private TextField preferredNameField;
    @FXML
    private Button saveNameBtn;
    @FXML
    private Button cancelNameBtn;

    // Email tab fields
    @FXML
    private Label currentEmailLabel;
    @FXML
    private TextField primaryEmailField;
    @FXML
    private TextField schoolEmailField;
    @FXML
    private CheckBox primaryContactCheckbox;
    @FXML
    private Button saveEmailBtn;
    @FXML
    private Button cancelEmailBtn;

    // Student ID tab fields
    @FXML
    private Label currentStudentIdLabel;
    @FXML
    private DatePicker idIssueDatePicker;
    @FXML
    private Button saveStudentIdBtn;
    @FXML
    private Button cancelStudentIdBtn;

    // Date of Birth tab fields
    @FXML
    private Label currentDobLabel;
    @FXML
    private Label ageLabel;
    @FXML
    private Button saveDobBtn;
    @FXML
    private Button cancelDobBtn;

    // Department tab fields
    @FXML
    private Label currentDepartmentLabel;
    @FXML
    private ComboBox<String> schoolComboBox;
    @FXML
    private ComboBox<String> departmentComboBox;
    @FXML
    private TextField majorField;
    @FXML
    private TextField minorField;
    @FXML
    private ComboBox<String> gradYearComboBox;
    @FXML
    private Button saveDepartmentBtn;
    @FXML
    private Button cancelDepartmentBtn;

    // Phone Number tab fields
    @FXML
    private Label currentPhoneLabel;
    @FXML
    private TextField mobilePhoneField;
    @FXML
    private TextField homePhoneField;
    @FXML
    private TextField emergencyContactField;
    @FXML
    private TextField emergencyPhoneField;
    @FXML
    private Button savePhoneBtn;
    @FXML
    private Button cancelPhoneBtn;

    // Room tab fields
    @FXML
    private Label currentRoomLabel;
    @FXML
    private TextField roomNumberField;
    @FXML
    private ComboBox<String> roomTypeComboBox;
    @FXML
    private ComboBox<String> roomCapacityComboBox;
    @FXML
    private TextField floorField;
    @FXML
    private TextField wingField;
    @FXML
    private Button saveRoomBtn;
    @FXML
    private Button cancelRoomBtn;

    // Building tab fields
    @FXML
    private Label currentBuildingLabel;
    @FXML
    private ComboBox<String> buildingNameComboBox;
    @FXML
    private TextField buildingAddressField;
    @FXML
    private ComboBox<String> buildingTypeComboBox;
    @FXML
    private CheckBox elevatorCheckBox;
    @FXML
    private CheckBox studyLoungeCheckBox;
    @FXML
    private CheckBox kitchenAccessCheckBox;
    @FXML
    private CheckBox laundryFacilityCheckBox;
    @FXML
    private CheckBox gymAccessCheckBox;
    @FXML
    private Button saveBuildingBtn;
    @FXML
    private Button cancelBuildingBtn;

    // Preference detail fields for specific subtabs
    @FXML
    private Label studyHabitsDetailLabel;
    @FXML
    private Label sleepScheduleDetailLabel;
    @FXML
    private Label socialPrefDetailLabel;
    @FXML
    private Label cleanlinessDetailLabel;
    @FXML
    private Label hobbiesLabel;
    @FXML
    private Label smokingPrefLabel;
    @FXML
    private Label alcoholPrefLabel;
    @FXML
    private Label musicPrefLabel;
    @FXML
    private Label guestPrefLabel;
    @FXML
    private Label tempPrefLabel;
    @FXML
    private Label roomTypePrefLabel;
    @FXML
    private Label floorPrefLabel;

    // Study Habits radio buttons
    @FXML
    private RadioButton earlyMorningRadio;
    @FXML
    private RadioButton lateNightRadio;
    @FXML
    private RadioButton regularStudierRadio;
    @FXML
    private RadioButton weekendStudierRadio;

    // Sleep Schedule radio buttons
    @FXML
    private RadioButton earlySleeperRadio;
    @FXML
    private RadioButton midSleeperRadio;
    @FXML
    private RadioButton lateSleeperRadio;
    @FXML
    private RadioButton irregularSleeperRadio;

    // Social Preference radio buttons
    @FXML
    private RadioButton veryOutgoingRadio;
    @FXML
    private RadioButton moderatelyOutgoingRadio;
    @FXML
    private RadioButton reservedRadio;
    @FXML
    private RadioButton introvertRadio;

    // Cleanliness radio buttons
    @FXML
    private RadioButton veryNeatRadio;
    @FXML
    private RadioButton neatRadio;
    @FXML
    private RadioButton averageCleanRadio;
    @FXML
    private RadioButton relaxedCleanRadio;
    @FXML
    private RadioButton messyRadio;

    // Hobbies checkboxes
    @FXML
    private CheckBox readingCheckbox;
    @FXML
    private CheckBox gamingCheckbox;
    @FXML
    private CheckBox sportsCheckbox;
    @FXML
    private CheckBox musicHobbyCheckbox;
    @FXML
    private CheckBox artCheckbox;
    @FXML
    private CheckBox cookingCheckbox;
    @FXML
    private CheckBox travelCheckbox;
    @FXML
    private CheckBox hobbyMovies;
    @FXML
    private TextField otherHobbiesField;

    // Smoking radio buttons
    @FXML
    private RadioButton smokerRadio;
    @FXML
    private RadioButton nonSmokerRadio;
    @FXML
    private RadioButton occasionalSmokerRadio;

    // Alcohol radio buttons
    @FXML
    private RadioButton drinkerRadio;
    @FXML
    private RadioButton nonDrinkerRadio;
    @FXML
    private RadioButton occasionalDrinkerRadio;

    // Music radio buttons
    @FXML
    private RadioButton musicLoud;
    @FXML
    private RadioButton musicModerate;
    @FXML
    private RadioButton musicEarphones;
    @FXML
    private RadioButton musicRarely;

    // Guest radio buttons
    @FXML
    private RadioButton guestFrequently;
    @FXML
    private RadioButton guestOccasionally;
    @FXML
    private RadioButton guestRarely;
    @FXML
    private RadioButton noGuestRadio;

    // Temperature radio buttons
    @FXML
    private RadioButton warmRoomRadio;
    @FXML
    private RadioButton coolRoomRadio;
    @FXML
    private RadioButton moderateTempRadio;
    @FXML
    private RadioButton coldRoomRadio;

    // Room Type radio buttons
    @FXML
    private RadioButton singleRoomRadio;
    @FXML
    private RadioButton doubleRoomRadio;
    @FXML
    private RadioButton tripleRoomRadio;
    @FXML
    private RadioButton suiteRadio;
    @FXML
    private RadioButton apartmentRadio;

    // Floor preference radio buttons
    @FXML
    private RadioButton floorLower;
    @FXML
    private RadioButton floorMiddle;
    @FXML
    private RadioButton floorUpper;
    @FXML
    private RadioButton floorAny;

    // Controller state
    private Student currentStudent;
    private String originalBio;
    private boolean isEditingBio = false;
    private boolean isEditingField = false;
    private Map<String, Boolean> editingStates = new HashMap<>();
    private Map<String, String> originalValues = new HashMap<>();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    @FXML
    public void initialize() {
        setupTabListeners();
        setupEditingControls();
        setupHeaderControls();
        setupDarkModeToggle();
        setupHistoryTable();
        setupSubtabControls(); // Add new method to set up subtab controls
        initializeEditingStates();
        loadCurrentUserData();
    }

    private void initializeEditingStates() {
        // Initialize all editing state trackers
        editingStates.put("name", false);
        editingStates.put("email", false);
        editingStates.put("studentId", false);
        editingStates.put("dob", false);
        editingStates.put("department", false);
        editingStates.put("phone", false);
        editingStates.put("bio", false);

        // Initialize original values map
        originalValues.put("name", "");
        originalValues.put("lastName", "");
        originalValues.put("email", "");
        originalValues.put("studentId", "");
        originalValues.put("department", "");
        originalValues.put("phone", "");
        originalValues.put("bio", "");
    }

    private void setupTabListeners() {
        // Set up main tab selection behavior
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            // Save any pending edits when switching tabs
            if (isAnyFieldInEditMode()) {
                saveCurrentFieldEdits();
            }

            // Special handling for tab changes
            if (newTab.getText().equals("Personal Timeline")) {
                loadTimelineData();
            } else if (newTab.getText().equals("History")) {
                loadHistoryData();
            } else if (newTab.getText().equals("Preferences")) {
                updatePreferencesLabels();
            }
        });

        // Set up personal info subtabs selection behavior
        personalInfoTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (oldTab != null) {
                // Save any active edits when changing subtabs
                saveCurrentFieldEdits();

                // If not on "All" tab, show just the specific field in its own tab
                if (!newTab.getText().equals("All")) {
                    showSpecificFieldTab(newTab.getText());
                }
            }
        });

        // Set up preferences subtabs selection behavior
        preferencesTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (oldTab != null && !newTab.getText().equals("All")) {
                showSpecificPreferenceTab(newTab.getText());
            }
        });
    }

    private void setupHistoryTable() {
        // Set up history filter
        historyFilterCombo.setItems(FXCollections.observableArrayList(
                "All", "Room Assignments", "Maintenance", "Facilities", "Preferences"
        ));
        historyFilterCombo.setValue("All");

        historyFilterCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            filterHistoryTable(newVal);
        });

        // Initialize table columns
        if (historyTable != null && historyTable.getColumns().size() > 0) {
            TableColumn<HistoryEntry, String> dateCol = (TableColumn<HistoryEntry, String>) historyTable.getColumns().get(0);
            TableColumn<HistoryEntry, String> typeCol = (TableColumn<HistoryEntry, String>) historyTable.getColumns().get(1);
            TableColumn<HistoryEntry, String> descCol = (TableColumn<HistoryEntry, String>) historyTable.getColumns().get(2);
            TableColumn<HistoryEntry, String> statusCol = (TableColumn<HistoryEntry, String>) historyTable.getColumns().get(3);

            dateCol.setCellValueFactory(new PropertyValueFactory<>("dateFormatted"));
            typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
            descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
            statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        }
    }

    private void filterHistoryTable(String filterValue) {
        loadHistoryData(filterValue);
    }

    private void showSpecificFieldTab(String fieldName) {
        // Update the UI to show the specific field in its subtab
        switch (fieldName) {
            case "Name and Surname":
                if (currentStudent != null) {
                    currentNameLabel.setText(currentStudent.getFullName());
                    firstNameField.setText(currentStudent.getFirstName());
                    lastNameField.setText(currentStudent.getLastName());
                }
                break;
            case "Email":
                if (currentStudent != null) {
                    currentEmailLabel.setText(currentStudent.getEmail());
                    primaryEmailField.setText(currentStudent.getEmail());
                    schoolEmailField.setText(currentStudent.getSchoolEmail() != null
                            ? currentStudent.getSchoolEmail() : "");
                }
                break;
            case "Student ID":
                if (currentStudent != null) {
                    currentStudentIdLabel.setText(currentStudent.getId());
                    studentIdField.setText(currentStudent.getId());
                }
                break;
            case "Date of Birth":
                if (currentStudent != null) {
                    currentDobLabel.setText(currentStudent.getDob() != null
                            ? currentStudent.getDob().format(dateFormatter) : "Not set");
                    dobPicker.setValue(currentStudent.getDob());

                    // Calculate age if DOB is set
                    if (currentStudent.getDob() != null) {
                        int age = java.time.Period.between(currentStudent.getDob(), LocalDate.now()).getYears();
                        ageLabel.setText(String.valueOf(age) + " years old");
                    } else {
                        ageLabel.setText("Age will be calculated automatically");
                    }
                }
                break;
            case "Department":
                if (currentStudent != null) {
                    currentDepartmentLabel.setText(currentStudent.getDepartment() != null
                            ? currentStudent.getDepartment() : "Not set");

                    // Populate department combo boxes if empty
                    if (schoolComboBox.getItems().isEmpty()) {
                        schoolComboBox.setItems(FXCollections.observableArrayList(
                                "School of Engineering", "School of Business", "Liberal Arts",
                                "Faculty of Science", "School of Social Sciences", "Fine Arts"
                        ));
                    }

                    // Set selected values if student has a department
                    if (currentStudent.getDepartment() != null) {
                        majorField.setText(currentStudent.getDepartment());
                    }
                }
                break;
            case "Phone Number":
                if (currentStudent != null) {
                    currentPhoneLabel.setText(currentStudent.getPhoneNumber() != null
                            ? currentStudent.getPhoneNumber() : "Not set");
                    mobilePhoneField.setText(currentStudent.getPhoneNumber());
                }
                break;
            case "Room":
                if (currentStudent != null && currentStudent.getRoom() != null) {
                    Room room = currentStudent.getRoom();
                    currentRoomLabel.setText(room.getRoomNumber() != null
                            ? "Room " + room.getRoomNumber() : "Not assigned");

                    if (room.getRoomNumber() != null) {
                        roomNumberField.setText(room.getRoomNumber());
                    }

                    // Populate room type combos if empty
                    if (roomTypeComboBox.getItems().isEmpty()) {
                        roomTypeComboBox.setItems(FXCollections.observableArrayList(
                                "Single", "Double", "Triple", "Suite", "Apartment"
                        ));
                    }

                    if (roomCapacityComboBox.getItems().isEmpty()) {
                        roomCapacityComboBox.setItems(FXCollections.observableArrayList(
                                "1", "2", "3", "4", "5+"
                        ));
                    }
                } else {
                    currentRoomLabel.setText("Not assigned");
                }
                break;
            case "Building":
                if (currentStudent != null && currentStudent.getRoom() != null
                        && currentStudent.getRoom().getBuilding() != null) {

                    String buildingName = currentStudent.getRoom().getBuilding().getName();
                    currentBuildingLabel.setText(buildingName != null ? buildingName : "Not assigned");

                    // Populate building combo boxes if empty
                    if (buildingNameComboBox.getItems().isEmpty()) {
                        buildingNameComboBox.setItems(FXCollections.observableArrayList(
                                "North Hall", "South Hall", "East Hall", "West Hall",
                                "Central Dormitory", "Graduate Housing"
                        ));
                    }

                    if (buildingTypeComboBox.getItems().isEmpty()) {
                        buildingTypeComboBox.setItems(FXCollections.observableArrayList(
                                "Traditional", "Suite-Style", "Apartment-Style", "Townhouse"
                        ));
                    }

                    // Set selected values if student has a building
                    if (buildingName != null) {
                        buildingNameComboBox.setValue(buildingName);
                    }
                } else {
                    currentBuildingLabel.setText("Not assigned");
                }
                break;
        }
    }

    private void showSpecificPreferenceTab(String prefName) {
        if (currentStudent == null || currentStudent.getPreferences() == null) {
            return;
        }

        Preferences prefs = currentStudent.getPreferences();

        switch (prefName) {
            case "Study Habits":
                if (studyHabitsDetailLabel != null) {
                    studyHabitsDetailLabel.setText(prefs.getStudyHabit() != null
                            ? prefs.getStudyHabit() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getStudyHabit() != null) {
                    if (earlyMorningRadio != null && prefs.getStudyHabit().contains("Early")) {
                        earlyMorningRadio.setSelected(true);
                    } else if (lateNightRadio != null && prefs.getStudyHabit().contains("Night")) {
                        lateNightRadio.setSelected(true);
                    } else if (regularStudierRadio != null && prefs.getStudyHabit().contains("Flex")) {
                        regularStudierRadio.setSelected(true);
                    } else if (weekendStudierRadio != null && prefs.getStudyHabit().contains("weekend")) {
                        weekendStudierRadio.setSelected(true);
                    }
                }
                break;

            case "Sleep Schedule":
                if (sleepScheduleDetailLabel != null) {
                    sleepScheduleDetailLabel.setText(prefs.getSleepSchedule() != null
                            ? prefs.getSleepSchedule() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getSleepSchedule() != null) {
                    if (earlySleeperRadio != null && prefs.getSleepSchedule().contains("early to bed")) {
                        earlySleeperRadio.setSelected(true);
                    } else if (midSleeperRadio != null && prefs.getSleepSchedule().contains("average")) {
                        midSleeperRadio.setSelected(true);
                    } else if (lateSleeperRadio != null && prefs.getSleepSchedule().contains("late to bed")) {
                        lateSleeperRadio.setSelected(true);
                    } else if (irregularSleeperRadio != null && prefs.getSleepSchedule().contains("Mixed")) {
                        irregularSleeperRadio.setSelected(true);
                    }
                }
                break;

            case "Social Preference":
                if (socialPrefDetailLabel != null) {
                    socialPrefDetailLabel.setText(prefs.getSocialPreference() != null
                            ? prefs.getSocialPreference() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getSocialPreference() != null) {
                    if (veryOutgoingRadio != null && prefs.getSocialPreference().contains("Outgoing")) {
                        veryOutgoingRadio.setSelected(true);
                    } else if (moderatelyOutgoingRadio != null && prefs.getSocialPreference().contains("Moderate")) {
                        moderatelyOutgoingRadio.setSelected(true);
                    } else if (reservedRadio != null && prefs.getSocialPreference().contains("Reserved")) {
                        reservedRadio.setSelected(true);
                    } else if (introvertRadio != null && prefs.getSocialPreference().contains("Quiet")) {
                        introvertRadio.setSelected(true);
                    }
                }
                break;

            case "Cleanliness":
                if (cleanlinessDetailLabel != null) {
                    cleanlinessDetailLabel.setText(prefs.getCleanlinessLevel() != null
                            ? prefs.getCleanlinessLevel() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getCleanlinessLevel() != null) {
                    if (veryNeatRadio != null && prefs.getCleanlinessLevel().contains("Very Clean")) {
                        veryNeatRadio.setSelected(true);
                    } else if (neatRadio != null && prefs.getCleanlinessLevel().contains("Neat")) {
                        neatRadio.setSelected(true);
                    } else if (averageCleanRadio != null && prefs.getCleanlinessLevel().contains("Moderate")) {
                        averageCleanRadio.setSelected(true);
                    } else if (relaxedCleanRadio != null && prefs.getCleanlinessLevel().contains("Relaxed")) {
                        relaxedCleanRadio.setSelected(true);
                    } else if (messyRadio != null && prefs.getCleanlinessLevel().contains("Messy")) {
                        messyRadio.setSelected(true);
                    }
                }
                break;

            case "Hobbies":
                if (hobbiesLabel != null) {
                    List<String> hobbies = prefs.getHobbies();
                    if (hobbies != null && !hobbies.isEmpty()) {
                        hobbiesLabel.setText(String.join(", ", hobbies));

                        // Select the appropriate checkboxes based on the preferences
                        if (readingCheckbox != null) {
                            readingCheckbox.setSelected(hobbies.contains("Reading"));
                        }
                        if (gamingCheckbox != null) {
                            gamingCheckbox.setSelected(hobbies.contains("Gaming"));
                        }
                        if (sportsCheckbox != null) {
                            sportsCheckbox.setSelected(hobbies.contains("Sports"));
                        }
                        if (musicHobbyCheckbox != null) {
                            musicHobbyCheckbox.setSelected(hobbies.contains("Music"));
                        }
                        if (artCheckbox != null) {
                            artCheckbox.setSelected(hobbies.contains("Art"));
                        }
                        if (cookingCheckbox != null) {
                            cookingCheckbox.setSelected(hobbies.contains("Cooking"));
                        }
                        if (travelCheckbox != null) {
                            travelCheckbox.setSelected(hobbies.contains("Travel"));
                        }
                        if (hobbyMovies != null) {
                            hobbyMovies.setSelected(hobbies.contains("Movies"));
                        }

                        // Find other hobbies
                        for (String hobby : hobbies) {
                            if (!(hobby.equals("Reading") || hobby.equals("Gaming")
                                    || hobby.equals("Sports") || hobby.equals("Music")
                                    || hobby.equals("Art") || hobby.equals("Cooking")
                                    || hobby.equals("Travel") || hobby.equals("Movies"))) {
                                if (otherHobbiesField != null) {
                                    otherHobbiesField.setText(hobby);
                                }
                                break;
                            }
                        }
                    } else {
                        hobbiesLabel.setText("Not set");
                    }
                }
                break;

            case "Smoking":
                if (smokingPrefLabel != null) {
                    smokingPrefLabel.setText(prefs.getSmokingHabit() != null
                            ? prefs.getSmokingHabit() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getSmokingHabit() != null) {
                    if (smokerRadio != null && prefs.getSmokingHabit().contains("Regular")) {
                        smokerRadio.setSelected(true);
                    } else if (occasionalSmokerRadio != null && prefs.getSmokingHabit().contains("Occasional")) {
                        occasionalSmokerRadio.setSelected(true);
                    } else if (nonSmokerRadio != null && prefs.getSmokingHabit().contains("Non")) {
                        nonSmokerRadio.setSelected(true);
                    }
                }
                break;

            case "Alcohol":
                if (alcoholPrefLabel != null) {
                    alcoholPrefLabel.setText(prefs.getAlcoholConsumption() != null
                            ? prefs.getAlcoholConsumption() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getAlcoholConsumption() != null) {
                    if (drinkerRadio != null && prefs.getAlcoholConsumption().contains("Regular")) {
                        drinkerRadio.setSelected(true);
                    } else if (occasionalDrinkerRadio != null && prefs.getAlcoholConsumption().contains("Occasional")) {
                        occasionalDrinkerRadio.setSelected(true);
                    } else if (nonDrinkerRadio != null && prefs.getAlcoholConsumption().contains("Don't")) {
                        nonDrinkerRadio.setSelected(true);
                    }
                }
                break;

            case "Music":
                if (musicPrefLabel != null) {
                    musicPrefLabel.setText(prefs.getMusicPreference() != null
                            ? prefs.getMusicPreference() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getMusicPreference() != null) {
                    if (musicLoud != null && prefs.getMusicPreference().contains("loudly")) {
                        musicLoud.setSelected(true);
                    } else if (musicModerate != null && prefs.getMusicPreference().contains("moderate")) {
                        musicModerate.setSelected(true);
                    } else if (musicEarphones != null && prefs.getMusicPreference().contains("earphones")) {
                        musicEarphones.setSelected(true);
                    } else if (musicRarely != null && prefs.getMusicPreference().contains("Rarely")) {
                        musicRarely.setSelected(true);
                    }
                }
                break;

            case "Guest":
                if (guestPrefLabel != null) {
                    guestPrefLabel.setText(prefs.getGuestFrequency() != null
                            ? prefs.getGuestFrequency() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getGuestFrequency() != null) {
                    if (guestFrequently != null && prefs.getGuestFrequency().contains("frequently")) {
                        guestFrequently.setSelected(true);
                    } else if (guestOccasionally != null && prefs.getGuestFrequency().contains("occasionally")) {
                        guestOccasionally.setSelected(true);
                    } else if (guestRarely != null && prefs.getGuestFrequency().contains("Rarely")) {
                        guestRarely.setSelected(true);
                    } else if (noGuestRadio != null && prefs.getGuestFrequency().contains("no guests")) {
                        noGuestRadio.setSelected(true);
                    }
                }
                break;

            case "Temperature":
                if (tempPrefLabel != null) {
                    tempPrefLabel.setText(prefs.getTemperaturePreference() != null
                            ? prefs.getTemperaturePreference() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getTemperaturePreference() != null) {
                    if (warmRoomRadio != null && prefs.getTemperaturePreference().contains("Warm")) {
                        warmRoomRadio.setSelected(true);
                    } else if (moderateTempRadio != null && prefs.getTemperaturePreference().contains("Moderate")) {
                        moderateTempRadio.setSelected(true);
                    } else if (coolRoomRadio != null && prefs.getTemperaturePreference().contains("Cool")) {
                        coolRoomRadio.setSelected(true);
                    } else if (coldRoomRadio != null && prefs.getTemperaturePreference().contains("Cold")) {
                        coldRoomRadio.setSelected(true);
                    }
                }
                break;

            case "Room Type":
                if (roomTypePrefLabel != null) {
                    roomTypePrefLabel.setText(prefs.getRoomType() != null
                            ? prefs.getRoomType() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getRoomType() != null) {
                    if (singleRoomRadio != null && prefs.getRoomType().contains("Single")) {
                        singleRoomRadio.setSelected(true);
                    } else if (doubleRoomRadio != null && prefs.getRoomType().contains("Double")) {
                        doubleRoomRadio.setSelected(true);
                    } else if (tripleRoomRadio != null && prefs.getRoomType().contains("Triple")) {
                        tripleRoomRadio.setSelected(true);
                    } else if (suiteRadio != null && prefs.getRoomType().contains("Suite")) {
                        suiteRadio.setSelected(true);
                    } else if (apartmentRadio != null && prefs.getRoomType().contains("Apartment")) {
                        apartmentRadio.setSelected(true);
                    }
                }
                break;

            case "Floor Preference":
                if (floorPrefLabel != null) {
                    floorPrefLabel.setText(prefs.getFloorPreference() != null
                            ? prefs.getFloorPreference() : "Not set");
                }

                // Select the appropriate radio button based on the preference
                if (prefs.getFloorPreference() != null) {
                    if (floorLower != null && prefs.getFloorPreference().contains("Lower")) {
                        floorLower.setSelected(true);
                    } else if (floorMiddle != null && prefs.getFloorPreference().contains("Middle")) {
                        floorMiddle.setSelected(true);
                    } else if (floorUpper != null && prefs.getFloorPreference().contains("Upper")) {
                        floorUpper.setSelected(true);
                    } else if (floorAny != null && (prefs.getFloorPreference().contains("No preference")
                            || prefs.getFloorPreference().contains("Any"))) {
                        floorAny.setSelected(true);
                    }
                }
                break;
        }
    }

    private void setupEditingControls() {
        // Set up the editing buttons for each field
        if (editNameBtn != null) {
            editNameBtn.setOnAction(e -> toggleFieldEditing("name"));
        }

        if (editEmailBtn != null) {
            editEmailBtn.setOnAction(e -> toggleFieldEditing("email"));
        }

        if (editStudentIdBtn != null) {
            editStudentIdBtn.setOnAction(e -> toggleFieldEditing("studentId"));
        }

        if (editDobBtn != null) {
            editDobBtn.setOnAction(e -> toggleFieldEditing("dob"));
        }

        if (editDepartmentBtn != null) {
            editDepartmentBtn.setOnAction(e -> toggleFieldEditing("department"));
        }

        if (editPhoneBtn != null) {
            editPhoneBtn.setOnAction(e -> toggleFieldEditing("phone"));
        }

        // Preference editing buttons
        if (editStudyHabitsBtn != null) {
            editStudyHabitsBtn.setOnAction(e -> editPreference("studyHabit"));
        }

        if (editSleepScheduleBtn != null) {
            editSleepScheduleBtn.setOnAction(e -> editPreference("sleepSchedule"));
        }

        if (editSocialPrefBtn != null) {
            editSocialPrefBtn.setOnAction(e -> editPreference("socialPreference"));
        }

        if (editCleanlinessBtn != null) {
            editCleanlinessBtn.setOnAction(e -> editPreference("cleanlinessLevel"));
        }

        if (editAllPreferencesBtn != null) {
            editAllPreferencesBtn.setOnAction(e -> editAllPreferences());
        }

        // Global action buttons
        if (saveBtn != null) {
            saveBtn.setOnAction(e -> saveAllChanges());
        }

        if (cancelBtn != null) {
            cancelBtn.setOnAction(e -> revertAllChanges());
        }
    }

    private void setupHeaderControls() {
        // Set up bio editing
        if (bioTextArea != null) {
            bioTextArea.setEditable(false);

            // Limit bio to 300 characters
            bioTextArea.textProperty().addListener((obs, oldText, newText) -> {
                if (newText != null && newText.length() > 300) {
                    bioTextArea.setText(newText.substring(0, 300));
                }
            });
        }

        if (editBioBtn != null) {
            editBioBtn.setOnAction(e -> toggleBioEditing());
        }

        if (editProfilePhotoBtn != null) {
            editProfilePhotoBtn.setOnAction(e -> chooseProfilePhoto());
        }
    }

    private void setupDarkModeToggle() {
        if (darkModeToggle != null) {
            darkModeToggle.setOnAction(e -> toggleDarkMode());
        }
    }

    private void toggleDarkMode() {
        boolean isDarkMode = darkModeToggle.isSelected();

        // Apply dark mode styling to the application
        if (darkModeToggle.getScene() != null) {
            if (isDarkMode) {
                // Add dark mode class to the scene root
                darkModeToggle.getScene().getRoot().getStyleClass().add("dark");
                darkModeToggle.setText("☀️"); // Switch to sun icon
            } else {
                // Remove dark mode class
                darkModeToggle.getScene().getRoot().getStyleClass().removeAll("dark");
                darkModeToggle.setText("🌙"); // Switch to moon icon
            }
        }

        // Store the preference
        if (currentStudent != null) {
            Preferences prefs = currentStudent.getPreferences();
            if (prefs == null) {
                prefs = new Preferences();
            }
            prefs.setDarkModeEnabled(isDarkMode);
            currentStudent.updatePreferences(prefs);

            // In a real application, save this preference to the database
            System.out.println("Dark mode preference saved: " + isDarkMode);
        }
    }

    private void toggleBioEditing() {
        if (!isEditingBio) {
            // Start editing
            originalBio = bioTextArea.getText();
            bioTextArea.setEditable(true);
            bioTextArea.requestFocus();
            editBioBtn.setText("Save");
            isEditingBio = true;
            editingStates.put("bio", true);
        } else {
            // Save changes
            saveBioChanges();
            bioTextArea.setEditable(false);
            editBioBtn.setText("✏️");
            isEditingBio = false;
            editingStates.put("bio", false);
        }
    }

    private void saveBioChanges() {
        if (currentStudent != null) {
            currentStudent.setBio(bioTextArea.getText());
            // In a real app, save to database here
        }
    }

    private void toggleFieldEditing(String fieldName) {
        boolean isCurrentlyEditing = editingStates.getOrDefault(fieldName, false);

        if (!isCurrentlyEditing) {
            // Start editing
            startFieldEditing(fieldName);
        } else {
            // Save changes
            saveFieldEditing(fieldName);
        }
    }

    private void startFieldEditing(String fieldName) {
        // Store original value before editing
        switch (fieldName) {
            case "name":
                originalValues.put("name", nameField.getText());
                originalValues.put("lastName", lastNameField.getText());
                setFieldEditable(nameField, true);
                setFieldEditable(lastNameField, true);
                editNameBtn.setText("Save");
                break;
            case "email":
                originalValues.put("email", emailField.getText());
                setFieldEditable(emailField, true);
                editEmailBtn.setText("Save");
                break;
            case "studentId":
                originalValues.put("studentId", studentIdField.getText());
                setFieldEditable(studentIdField, true);
                editStudentIdBtn.setText("Save");
                break;
            case "dob":
                // Date picker is always editable, just store original
                if (dobPicker.getValue() != null) {
                    originalValues.put("dob", dobPicker.getValue().toString());
                }
                editDobBtn.setText("Save");
                break;
            case "department":
                originalValues.put("department", departmentField.getText());
                setFieldEditable(departmentField, true);
                editDepartmentBtn.setText("Save");
                break;
            case "phone":
                originalValues.put("phone", phoneNumberField.getText());
                setFieldEditable(phoneNumberField, true);
                editPhoneBtn.setText("Save");
                break;
        }

        // Update editing state
        editingStates.put(fieldName, true);
        isEditingField = true;
    }

    private void saveFieldEditing(String fieldName) {
        // Apply changes
        switch (fieldName) {
            case "name":
                if (currentStudent != null) {
                    currentStudent.setFirstName(nameField.getText());
                    currentStudent.setLastName(lastNameField.getText());

                    // Update name label in header
                    updateNameLabel();
                }
                setFieldEditable(nameField, false);
                setFieldEditable(lastNameField, false);
                editNameBtn.setText("✏️");
                break;
            case "email":
                if (currentStudent != null) {
                    currentStudent.setEmail(emailField.getText());
                }
                setFieldEditable(emailField, false);
                editEmailBtn.setText("✏️");
                break;
            case "studentId":
                if (currentStudent != null) {
                    currentStudent.setId(studentIdField.getText());
                }
                setFieldEditable(studentIdField, false);
                editStudentIdBtn.setText("✏️");
                break;
            case "dob":
                if (currentStudent != null) {
                    currentStudent.setDob(dobPicker.getValue());
                }
                editDobBtn.setText("✏️");
                break;
            case "department":
                if (currentStudent != null) {
                    currentStudent.setDepartment(departmentField.getText());
                }
                setFieldEditable(departmentField, false);
                editDepartmentBtn.setText("✏️");
                break;
            case "phone":
                if (currentStudent != null) {
                    currentStudent.setPhoneNumber(phoneNumberField.getText());
                }
                setFieldEditable(phoneNumberField, false);
                editPhoneBtn.setText("✏️");
                break;
        }

        // Update editing state
        editingStates.put(fieldName, false);

        // Check if any other fields are still being edited
        checkIfStillEditing();
    }

    private void setFieldEditable(TextField field, boolean editable) {
        field.setEditable(editable);

        if (editable) {
            field.requestFocus();
            field.getStyleClass().add("field-editing");
        } else {
            field.getStyleClass().remove("field-editing");
        }
    }

    private void checkIfStillEditing() {
        isEditingField = false;

        for (Boolean editing : editingStates.values()) {
            if (editing) {
                isEditingField = true;
                break;
            }
        }
    }

    private boolean isAnyFieldInEditMode() {
        for (Boolean editing : editingStates.values()) {
            if (editing) {
                return true;
            }
        }
        return false;
    }

    private void saveCurrentFieldEdits() {
        for (Map.Entry<String, Boolean> entry : editingStates.entrySet()) {
            if (entry.getValue()) {
                saveFieldEditing(entry.getKey());
            }
        }
    }

    private void chooseProfilePhoto() {
        try {
            // Load the avatar selection dialog
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AvatarSelectionDialog.fxml"));
            Parent dialogRoot = loader.load();

            // Get the controller
            AvatarSelectionController controller = loader.getController();

            // Create and set up the scene and stage
            Scene scene = new Scene(dialogRoot);
            Stage dialogStage = new Stage();
            dialogStage.setScene(scene);
            dialogStage.setTitle("Choose Your Avatar");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(profileImageView.getScene().getWindow());
            dialogStage.setResizable(false);

            // Set callback for when an avatar is selected
            controller.setCallback(selectionData -> {
                String avatarPath = (String) selectionData[0];
                LinearGradient gradient = (LinearGradient) selectionData[1];
                Color color = (Color) selectionData[2];
                String type = (String) selectionData[3];

                if (type != null) {
                    updateProfileAvatar(avatarPath, gradient, color, type);
                }
            });

            // Show the dialog
            dialogStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open avatar selection: " + e.getMessage());
        }
    }

    private void updateProfileAvatar(String avatarPath, LinearGradient gradient, Color color, String type) {
        if (currentStudent == null) {
            return;
        }

        // Apply a subtle animation effect for feedback
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), profileImageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.7);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(150), profileImageView);
        fadeIn.setFromValue(0.7);
        fadeIn.setToValue(1.0);

        fadeOut.setOnFinished(e -> {
            // Update the avatar based on selection type
            if (type.equals("avatar")) {
                // Set the avatar image
                try {
                    Image image = new Image(getClass().getResourceAsStream(avatarPath));

                    // Ensure the image fills the circle properly
                    profileImageView.setPreserveRatio(true);

                    // Calculate the scale factor to ensure the image completely fills the circle
                    double size = avatarCircle.getRadius() * 2;
                    double widthRatio = size / image.getWidth();
                    double heightRatio = size / image.getHeight();
                    double scaleFactor = Math.max(widthRatio, heightRatio);

                    // Apply the scaling to ensure the image fills the circle
                    profileImageView.setFitWidth(image.getWidth() * scaleFactor);
                    profileImageView.setFitHeight(image.getHeight() * scaleFactor);

                    // Set the image
                    profileImageView.setImage(image);

                    // Make sure the circle clip is properly sized and positioned
                    Circle clip = new Circle(avatarCircle.getRadius());
                    clip.setCenterX(avatarCircle.getRadius());
                    clip.setCenterY(avatarCircle.getRadius());
                    profileImageView.setClip(clip);

                    // Store avatar path in student
                    currentStudent.setProfileImagePath(avatarPath);
                    currentStudent.setAvatarType("avatar");
                    Session.getInstance().setAttribute("avatarPath", avatarPath);
                    Session.getInstance().setAttribute("avatarType", "avatar");

                    // Clear any previous fill on avatar circle
                    avatarCircle.setFill(Color.TRANSPARENT);
                } catch (Exception ex) {
                    System.err.println("Failed to load avatar image: " + ex.getMessage());
                }
            } else if (type.equals("gradient")) {
                // Clear any existing image
                profileImageView.setImage(null);
                profileImageView.setClip(null);

                // Set gradient on avatar circle
                avatarCircle.setFill(gradient);

                // Store gradient info in session
                currentStudent.setAvatarType("gradient");
                currentStudent.setProfileImagePath(null);
                Session.getInstance().setAttribute("avatarGradient", gradient);
                Session.getInstance().setAttribute("avatarType", "gradient");
            } else if (type.equals("plain")) {
                // Clear any existing image
                profileImageView.setImage(null);
                profileImageView.setClip(null);

                // Set color on avatar circle
                avatarCircle.setFill(color);

                // Store color info in session
                currentStudent.setAvatarType("plain");
                currentStudent.setProfileImagePath(null);
                Session.getInstance().setAttribute("avatarColor", color);
                Session.getInstance().setAttribute("avatarType", "plain");
            }

            fadeIn.play();
        });

        fadeOut.play();
    }

    private void editPreference(String preferenceName) {
        // In a real implementation, display a dialog or navigate to preferences
        // For now, navigate to the preferences selection page
        navigateToPreferencesSelection(preferenceName);
    }

    private void editAllPreferences() {
        navigateToPreferencesSelection(null);
    }

    private void navigateToPreferencesSelection(String highlightedPreference) {
        // In a real implementation, this would navigate to the preferences page
        // For now, just print a message
        System.out.println("Navigating to preferences selection with focus: " + highlightedPreference);

        // Store the current tab index to return to later
        int currentTabIndex = mainTabPane.getSelectionModel().getSelectedIndex();

        // Create a dialog or navigate to preferences selection screen
        // For example:
        // NavigationHelper.switchScene(primaryStage, "PreferencesSelection.fxml");
    }

    /**
     * Load the current user data from session and database
     */
    private void loadCurrentUserData() {
        // Get the student ID from the session
        Session session = Session.getInstance();
        String studentId = session.getUserId();

        if (studentId != null && !studentId.isEmpty()) {
            // Create a DatabaseService instance to interact with Supabase
            DatabaseService dbService = new DatabaseService();

            // First, check if we have a Bilkent ID
            // If we do, use that for the database query
            String bilkentId = (String) session.getAttribute("bilkentId");

            if (bilkentId != null && !bilkentId.isEmpty()) {
                // If we have a Bilkent ID, query directly by Bilkent ID
                LOGGER.info("Querying database for student with Bilkent ID: " + bilkentId);

                dbService.getStudentProfileByBilkentId(bilkentId)
                        .thenAccept(studentFromDb -> {
                            if (studentFromDb != null) {
                                this.currentStudent = studentFromDb;

                                // Update UI with data
                                Platform.runLater(() -> {
                                    updateAllFields();
                                    loadTimelineData();
                                    loadHistoryData();
                                });

                                // Store the current student in the session
                                session.setCurrentStudent(currentStudent);
                            } else {
                                handleNoStudentFoundInDatabase(dbService, session, studentId);
                            }
                        })
                        .exceptionally(e -> {
                            LOGGER.log(Level.SEVERE, "Error fetching student profile by Bilkent ID", e);
                            handleNoStudentFoundInDatabase(dbService, session, studentId);
                            return null;
                        });
            } else {
                // No Bilkent ID available, try fetching by student ID as before
                dbService.getStudentProfile(studentId)
                        .thenAccept(studentFromDb -> {
                            if (studentFromDb != null) {
                                // Use the fetched student
                                this.currentStudent = studentFromDb;

                                // If the student is missing any basic information, try to get it from session
                                if (currentStudent.getFirstName() == null || currentStudent.getFirstName().isEmpty()) {
                                    if (session.hasAttribute("name")) {
                                        currentStudent.setFirstName((String) session.getAttribute("name"));
                                    }
                                }

                                if (currentStudent.getLastName() == null || currentStudent.getLastName().isEmpty()) {
                                    if (session.hasAttribute("lastName")) {
                                        currentStudent.setLastName((String) session.getAttribute("lastName"));
                                    }
                                }

                                if (currentStudent.getEmail() == null || currentStudent.getEmail().isEmpty()) {
                                    if (session.hasAttribute("email")) {
                                        currentStudent.setEmail((String) session.getAttribute("email"));
                                    }
                                }

                                // Now ensure we have the Bilkent ID by querying with the email if it's not already set
                                if ((currentStudent.getBilkentId() == null || currentStudent.getBilkentId().isEmpty())
                                        && currentStudent.getEmail() != null && !currentStudent.getEmail().isEmpty()) {

                                    // First, check if we can extract Bilkent ID from a Bilkent email format
                                    String email = currentStudent.getEmail();
                                    if (email.matches("\\d+@.*\\.bilkent\\.edu\\.tr")) {
                                        // Extract ID from email like "12345678@ug.bilkent.edu.tr"
                                        String extractedBilkentId = email.substring(0, email.indexOf('@'));
                                        currentStudent.setBilkentId(extractedBilkentId);
                                        LOGGER.info("Extracted Bilkent ID from email: " + extractedBilkentId);
                                    } else {
                                        // Need to query database to get the Bilkent ID associated with this email
                                        LOGGER.info("Querying database for Bilkent ID by email: " + email);

                                        // Use the email to look up the Bilkent ID in the database
                                        // This is an asynchronous operation so we need to handle it properly
                                        dbService.getBilkentIdByEmail(email)
                                                .thenAccept(retrievedBilkentId -> {
                                                    if (retrievedBilkentId != null && !retrievedBilkentId.isEmpty()) {
                                                        LOGGER.info("Found Bilkent ID from database: " + retrievedBilkentId);
                                                        currentStudent.setBilkentId(retrievedBilkentId);

                                                        // Store Bilkent ID in session for future use
                                                        session.setAttribute("bilkentId", retrievedBilkentId);

                                                        // Now update the UI since we have the Bilkent ID
                                                        Platform.runLater(() -> {
                                                            updateAllFields();
                                                        });
                                                    } else {
                                                        LOGGER.warning("No Bilkent ID found for email: " + email);
                                                    }
                                                })
                                                .exceptionally(e -> {
                                                    LOGGER.log(Level.SEVERE, "Error fetching Bilkent ID by email", e);
                                                    return null;
                                                });
                                    }
                                }

                                // Update the UI with the loaded data
                                Platform.runLater(() -> {
                                    updateAllFields();
                                    loadTimelineData();
                                    loadHistoryData();
                                });
                            } else {
                                handleNoStudentFoundInDatabase(dbService, session, studentId);
                            }

                            // Store the current student in the session
                            session.setCurrentStudent(currentStudent);
                        })
                        .exceptionally(e -> {
                            // Handle any errors that occur during fetching
                            LOGGER.log(Level.SEVERE, "Error fetching student profile from database", e);
                            handleNoStudentFoundInDatabase(dbService, session, studentId);
                            return null;
                        });
            }
        } else {
            // No student ID in session, can't fetch from database
            // Use default student or session data if available
            this.currentStudent = session.getCurrentStudent();
            if (this.currentStudent == null) {
                this.currentStudent = new Student();
                updateFieldsFromSignupData();
            }

            updateAllFields();
            loadTimelineData();
            loadHistoryData();
        }
    }

    /**
     * Helper method to handle case when no student is found in database
     */
    private void handleNoStudentFoundInDatabase(DatabaseService dbService, Session session, String studentId) {
        // No student found in the database, create a new one with session data
        this.currentStudent = new Student();
        currentStudent.setId(studentId);
        updateFieldsFromSignupData();

        // Update the UI with the loaded data
        Platform.runLater(() -> {
            updateAllFields();
            loadTimelineData();
            loadHistoryData();
        });

        // Store the current student in the session
        session.setCurrentStudent(currentStudent);
    }

    /**
     * Try to retrieve information that was provided during signup
     */
    private void updateFieldsFromSignupData() {
        // This would normally fetch data from a database
        // For now, just use the session data if available
        Session session = Session.getInstance();

        if (session.hasAttribute("name")) {
            currentStudent.setFirstName((String) session.getAttribute("name"));
        }

        if (session.hasAttribute("lastName")) {
            currentStudent.setLastName((String) session.getAttribute("lastName"));
        }

        if (session.hasAttribute("email")) {
            currentStudent.setEmail((String) session.getAttribute("email"));
        }

        // Clear any default room assignment
        currentStudent.setRoom(null);
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
        updateAllFields();
        loadTimelineData();
        loadHistoryData();
    }

    private void updateAllFields() {
        if (currentStudent != null) {
            updatePersonalInformation();
            updateNameLabel();
            updateBioText();
            updateProfileImage();
            updateRoomInformation();
            updatePreferencesLabels();

            // Update "All" tab labels with current values
            updateAllTabLabels();
        } else {
            clearAllFields();
        }
    }

    /**
     * Update all the labels in the "All" tab with current student data
     */
    private void updateAllTabLabels() {
        // Update Personal Information tab labels
        if (fullNameLabelAll != null) {
            fullNameLabelAll.setText(currentStudent.getFullName());
        }

        if (emailLabelAll != null) {
            emailLabelAll.setText(currentStudent.getEmail() != null
                    ? currentStudent.getEmail() : "Not set");
        }

        if (studentIdLabelAll != null) {
            studentIdLabelAll.setText(currentStudent.getId() != null
                    ? currentStudent.getId() : "Not set");
        }

        if (dobLabelAll != null) {
            dobLabelAll.setText(currentStudent.getDob() != null
                    ? currentStudent.getDob().format(dateFormatter) : "Not set");
        }

        if (departmentLabelAll != null) {
            departmentLabelAll.setText(currentStudent.getDepartment() != null
                    ? currentStudent.getDepartment() : "Not set");
        }

        if (phoneLabelAll != null) {
            phoneLabelAll.setText(currentStudent.getPhoneNumber() != null
                    ? currentStudent.getPhoneNumber() : "Not set");
        }

        // Update room and building information
        Room studentRoom = currentStudent.getRoom();

        if (roomLabelAll != null) {
            if (studentRoom != null && studentRoom.getRoomNumber() != null) {
                roomLabelAll.setText("Room " + studentRoom.getRoomNumber());
            } else {
                roomLabelAll.setText("Not assigned");
            }
        }

        if (buildingLabelAll != null) {
            if (studentRoom != null && studentRoom.getBuilding() != null
                    && studentRoom.getBuilding().getName() != null) {
                buildingLabelAll.setText(studentRoom.getBuilding().getName());
            } else {
                buildingLabelAll.setText("Not assigned");
            }
        }
    }

    private void updateNameLabel() {
        if (nameLabel != null) {
            nameLabel.setText(currentStudent.getFullName());
        }
    }

    private void updateBioText() {
        if (bioTextArea != null) {
            if (currentStudent.getBio() != null && !currentStudent.getBio().isEmpty()) {
                bioTextArea.setText(currentStudent.getBio());
            } else {
                bioTextArea.setText("");
            }
        }
    }

    private void updateProfileImage() {
        if (profileImageView == null || avatarCircle == null) {
            return;
        }

        // Get avatar type from student or session
        String avatarType = currentStudent.getAvatarType();
        if (avatarType == null) {
            avatarType = (String) Session.getInstance().getAttribute("avatarType");
        }

        // If no avatar type set for the current user, assign a random gradient
        if (avatarType == null) {
            avatarType = "gradient";
            currentStudent.setAvatarType("gradient");
            Session.getInstance().setAttribute("avatarType", "gradient");

            // Generate and apply a random gradient
            LinearGradient randomGradient = AvatarSelectionController.getRandomGradient();
            avatarCircle.setFill(randomGradient);
            profileImageView.setImage(null);
            Session.getInstance().setAttribute("avatarGradient", randomGradient);
            return;
        }

        // Load avatar based on type
        if (avatarType.equals("avatar")) {
            // Load profile image if available
            String avatarPath = currentStudent.getProfileImagePath();
            if (avatarPath == null) {
                avatarPath = (String) Session.getInstance().getAttribute("avatarPath");
            }

            if (avatarPath != null && !avatarPath.isEmpty()) {
                try {
                    Image image = new Image(getClass().getResourceAsStream(avatarPath));
                    profileImageView.setImage(image);
                    avatarCircle.setFill(Color.WHITE);
                } catch (Exception e) {
                    System.err.println("Failed to load avatar image: " + e.getMessage());
                    // Fall back to default gradient
                    avatarType = "gradient";
                    LinearGradient randomGradient = AvatarSelectionController.getRandomGradient();
                    avatarCircle.setFill(randomGradient);
                    profileImageView.setImage(null);
                }
            }
        } else if (avatarType.equals("gradient")) {
            // Get gradient from session
            LinearGradient gradient = (LinearGradient) Session.getInstance().getAttribute("avatarGradient");
            if (gradient != null) {
                avatarCircle.setFill(gradient);
                profileImageView.setImage(null);
            } else {
                // Fall back to random gradient
                LinearGradient randomGradient = AvatarSelectionController.getRandomGradient();
                avatarCircle.setFill(randomGradient);
                profileImageView.setImage(null);
                Session.getInstance().setAttribute("avatarGradient", randomGradient);
            }
        } else if (avatarType.equals("plain")) {
            // Get color from session
            Color color = (Color) Session.getInstance().getAttribute("avatarColor");
            if (color != null) {
                avatarCircle.setFill(color);
                profileImageView.setImage(null);
            } else {
                // Fall back to random gradient
                LinearGradient randomGradient = AvatarSelectionController.getRandomGradient();
                avatarCircle.setFill(randomGradient);
                profileImageView.setImage(null);
                Session.getInstance().setAttribute("avatarGradient", randomGradient);
                Session.getInstance().setAttribute("avatarType", "gradient");
            }
        }
    }

    private void updatePersonalInformation() {
        // Only set fields if student has actual data, avoid displaying defaults
        if (nameField != null) {
            nameField.setText(currentStudent.getFirstName() != null ? currentStudent.getFirstName() : "");
        }

        if (lastNameField != null) {
            lastNameField.setText(currentStudent.getLastName() != null ? currentStudent.getLastName() : "");
        }

        if (emailField != null) {
            emailField.setText(currentStudent.getEmail() != null ? currentStudent.getEmail() : "");
        }

        if (studentIdField != null) {
            if (currentStudent.getId() != null && !currentStudent.getId().isEmpty()) {
                studentIdField.setText(currentStudent.getId());
            } else {
                String sessionId = Session.getInstance().getUserId();
                if (sessionId != null && !sessionId.isEmpty()) {
                    studentIdField.setText(sessionId);
                    // Update the student object with the ID from session
                    currentStudent.setId(sessionId);
                } else {
                    studentIdField.setText("");
                }
            }
        }

        if (dobPicker != null) {
            dobPicker.setValue(currentStudent.getDob());
        }

        if (departmentField != null) {
            departmentField.setText(currentStudent.getDepartment() != null ? currentStudent.getDepartment() : "");
        }

        if (phoneNumberField != null) {
            phoneNumberField.setText(currentStudent.getPhoneNumber() != null ? currentStudent.getPhoneNumber() : "");
        }
    }

    private void updateRoomInformation() {
        // Make sure room information is correct and not default data
        Room studentRoom = currentStudent.getRoom();

        if (roomLabel != null) {
            if (studentRoom != null
                    && studentRoom.getRoomNumber() != null && !studentRoom.getRoomNumber().isEmpty()) {
                roomLabel.setText("Room " + studentRoom.getRoomNumber());
            } else {
                roomLabel.setText("Not assigned");
                // Force room to be null to prevent any default assignment
                currentStudent.setRoom(null);
            }
        }

        if (buildingLabel != null) {
            if (studentRoom != null
                    && studentRoom.getBuilding() != null
                    && studentRoom.getBuilding().getName() != null
                    && !studentRoom.getBuilding().getName().isEmpty()) {

                buildingLabel.setText(studentRoom.getBuilding().getName());
            } else {
                buildingLabel.setText("Not assigned");
            }
        }
    }

    private void updatePreferencesLabels() {
        Preferences prefs = currentStudent.getPreferences();
        if (prefs != null) {
            // Update the main preference labels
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

            // Update "All" subtab preference labels
            if (studyHabitsLabelAll != null) {
                studyHabitsLabelAll.setText(prefs.getStudyHabit() != null ? prefs.getStudyHabit() : "Not set");
            }

            if (sleepScheduleLabelAll != null) {
                sleepScheduleLabelAll.setText(prefs.getSleepSchedule() != null ? prefs.getSleepSchedule() : "Not set");
            }

            if (socialPrefLabelAll != null) {
                socialPrefLabelAll.setText(prefs.getSocialPreference() != null ? prefs.getSocialPreference() : "Not set");
            }

            if (cleanlinessLabelAll != null) {
                cleanlinessLabelAll.setText(prefs.getCleanlinessLevel() != null ? prefs.getCleanlinessLevel() : "Not set");
            }

            // Update additional preference fields directly from the Preferences object
            // Hobbies
            if (hobbiesLabelAll != null) {
                List<String> hobbies = prefs.getHobbies();
                if (hobbies != null && !hobbies.isEmpty()) {
                    hobbiesLabelAll.setText(String.join(", ", hobbies));
                } else {
                    hobbiesLabelAll.setText("Not set");
                }
            }

            // Smoking
            if (smokingLabelAll != null) {
                smokingLabelAll.setText(prefs.getSmokingHabit() != null ? prefs.getSmokingHabit() : "Not set");
            }

            // Alcohol
            if (alcoholLabelAll != null) {
                alcoholLabelAll.setText(prefs.getAlcoholConsumption() != null ? prefs.getAlcoholConsumption() : "Not set");
            }

            // Music
            if (musicLabelAll != null) {
                musicLabelAll.setText(prefs.getMusicPreference() != null ? prefs.getMusicPreference() : "Not set");
            }

            // Guest
            if (guestLabelAll != null) {
                guestLabelAll.setText(prefs.getGuestFrequency() != null ? prefs.getGuestFrequency() : "Not set");
            }

            // Temperature
            if (temperatureLabelAll != null) {
                temperatureLabelAll.setText(prefs.getTemperaturePreference() != null ? prefs.getTemperaturePreference() : "Not set");
            }

            // Room Type
            if (roomTypeLabelAll != null) {
                roomTypeLabelAll.setText(prefs.getRoomType() != null ? prefs.getRoomType() : "Not set");
            }

            // Floor Preference
            if (floorPrefLabelAll != null) {
                floorPrefLabelAll.setText(prefs.getFloorPreference() != null ? prefs.getFloorPreference() : "Not set");
            }

            // Update dark mode toggle
            if (darkModeToggle != null) {
                darkModeToggle.setSelected(prefs.isDarkModeEnabled());
            }
        } else {
            // Default values when no preferences are set for main labels
            if (studyHabitsLabel != null) {
                studyHabitsLabel.setText("Not set");
            }
            if (sleepScheduleLabel != null) {
                sleepScheduleLabel.setText("Not set");
            }
            if (socialPrefLabel != null) {
                socialPrefLabel.setText("Not set");
            }
            if (cleanlinessLabel != null) {
                cleanlinessLabel.setText("Not set");
            }

            // Default values when no preferences are set for "All" subtab
            if (studyHabitsLabelAll != null) {
                studyHabitsLabelAll.setText("Not set");
            }
            if (sleepScheduleLabelAll != null) {
                sleepScheduleLabelAll.setText("Not set");
            }
            if (socialPrefLabelAll != null) {
                socialPrefLabelAll.setText("Not set");
            }
            if (cleanlinessLabelAll != null) {
                cleanlinessLabelAll.setText("Not set");
            }
            if (hobbiesLabelAll != null) {
                hobbiesLabelAll.setText("Not set");
            }
            if (guestLabelAll != null) {
                guestLabelAll.setText("Not set");
            }
            if (temperatureLabelAll != null) {
                temperatureLabelAll.setText("Not set");
            }
            if (roomTypeLabelAll != null) {
                roomTypeLabelAll.setText("Not set");
            }
            if (floorPrefLabelAll != null) {
                floorPrefLabelAll.setText("Not set");
            }
        }
    }

    private void clearAllFields() {
        if (nameField != null) {
            nameField.setText("");
        }
        if (lastNameField != null) {
            lastNameField.setText("");
        }
        if (emailField != null) {
            emailField.setText("");
        }
        if (studentIdField != null) {
            studentIdField.setText("");
        }
        if (dobPicker != null) {
            dobPicker.setValue(null);
        }
        if (departmentField != null) {
            departmentField.setText("");
        }
        if (phoneNumberField != null) {
            phoneNumberField.setText("");
        }
        if (bioTextArea != null) {
            bioTextArea.setText("");
        }
        if (roomLabel != null) {
            roomLabel.setText("Not assigned");
        }
        if (buildingLabel != null) {
            buildingLabel.setText("Not assigned");
        }

        // Reset preference labels
        if (studyHabitsLabel != null) {
            studyHabitsLabel.setText("Not set");
        }
        if (sleepScheduleLabel != null) {
            sleepScheduleLabel.setText("Not set");
        }
        if (socialPrefLabel != null) {
            socialPrefLabel.setText("Not set");
        }
        if (cleanlinessLabel != null) {
            cleanlinessLabel.setText("Not set");
        }
    }

    private void loadTimelineData() {
        if (currentStudent == null || timelineContainer == null) {
            return;
        }

        // Clear existing timeline entries
        timelineContainer.getChildren().clear();

        List<TimelineEvent> events = new ArrayList<>();

        // Load room assignment events
        Room room = currentStudent.getRoom();
        if (room != null) {
            TimelineEvent roomEvent = new TimelineEvent(
                    "Room Assignment",
                    "Assigned to Room " + room.getRoomNumber() + " in " + room.getBuilding().getName(),
                    LocalDate.now().minusDays(14), // Placeholder date for demo
                    "room"
            );
            events.add(roomEvent);
        }

        // Load maintenance requests
        List<MaintenanceReport> reports = getMaintenanceReports();
        if (reports != null) {
            for (MaintenanceReport report : reports) {
                TimelineEvent maintenanceEvent = new TimelineEvent(
                        "Maintenance Request",
                        report.getDescription() + " - Status: " + report.getStatus(),
                        report.getTimestamp().toLocalDate(),
                        "maintenance"
                );
                events.add(maintenanceEvent);
            }
        }

        // Load facility reservations
        List<Reservation> reservations = getReservations();
        if (reservations != null) {
            for (Reservation reservation : reservations) {
                TimelineEvent reservationEvent = new TimelineEvent(
                        "Facility Reservation",
                        reservation.getFacility().getName() + " - " + reservation.getTimeSlot(),
                        reservation.getDate(),
                        "facility"
                );
                events.add(reservationEvent);
            }
        }

        // Sort events by date (most recent first)
        events.sort(Comparator.comparing(TimelineEvent::getDate).reversed());

        // Add events to the timeline container
        for (TimelineEvent event : events) {
            timelineContainer.getChildren().add(createTimelineEntryNode(event));
        }

        // If no events, add a placeholder
        if (events.isEmpty()) {
            Label placeholder = new Label("No activity found in your timeline yet.");
            placeholder.getStyleClass().add("timeline-placeholder");
            timelineContainer.getChildren().add(placeholder);
        }
    }

    private HBox createTimelineEntryNode(TimelineEvent event) {
        HBox entryContainer = new HBox();
        entryContainer.setSpacing(15);
        entryContainer.setPadding(new Insets(10));
        entryContainer.getStyleClass().add("timeline-entry");

        // Activity icon
        StackPane iconContainer = new StackPane();
        iconContainer.getStyleClass().add("timeline-icon-container");

        Circle iconBg = new Circle(20);
        iconBg.getStyleClass().add("timeline-icon-bg");

        ImageView icon = new ImageView();
        String iconUrl = null;
        switch (event.getType()) {
            case "room":
                iconUrl = "/images/dorm_icon.png";
                break;
            case "maintenance":
                iconUrl = "/images/maintenance_icon.png";
                break;
            case "facility":
                iconUrl = "/images/campus_icon.png";
                break;
            default:
                iconUrl = "/images/student_icon.png";
        }

        try {
            icon.setImage(new Image(getClass().getResourceAsStream(iconUrl)));
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + e.getMessage());
        }

        icon.setFitHeight(24);
        icon.setFitWidth(24);
        icon.getStyleClass().add("timeline-icon");

        iconContainer.getChildren().addAll(iconBg, icon);

        // Event content
        VBox contentBox = new VBox();
        contentBox.setSpacing(5);
        HBox.setHgrow(contentBox, Priority.ALWAYS);
        contentBox.getStyleClass().add("timeline-content");

        HBox headerBox = new HBox();
        headerBox.setSpacing(10);
        headerBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label titleLabel = new Label(event.getTitle());
        titleLabel.getStyleClass().add("timeline-title");

        Label dateLabel = new Label(event.getDate().format(dateFormatter));
        dateLabel.getStyleClass().add("timeline-date");

        headerBox.getChildren().addAll(titleLabel, dateLabel);

        Label descriptionLabel = new Label(event.getDescription());
        descriptionLabel.getStyleClass().add("timeline-description");
        descriptionLabel.setWrapText(true);

        contentBox.getChildren().addAll(headerBox, descriptionLabel);

        // Animate the entry when it's added
        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), entryContainer);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setDelay(Duration.millis(50 * timelineContainer.getChildren().size())); // Staggered effect

        // Add all components to the entry container
        entryContainer.getChildren().addAll(iconContainer, contentBox);

        // Play animation after adding to scene
        entryContainer.setOpacity(0);
        fadeIn.play();

        return entryContainer;
    }

    private void loadHistoryData() {
        loadHistoryData("All");
    }

    private void loadHistoryData(String filter) {
        if (historyTable == null || currentStudent == null) {
            return;
        }

        // Clear existing entries
        historyTable.getItems().clear();

        List<HistoryEntry> historyEntries = new ArrayList<>();

        // Add room assignment history
        if (filter.equals("All") || filter.equals("Room Assignments")) {
            HistoryEntry roomEntry = new HistoryEntry(
                    LocalDate.now().minusDays(14),
                    "Room Assignment",
                    "Assigned to Room 101 in Building A",
                    "Completed"
            );
            historyEntries.add(roomEntry);
        }

        // Add maintenance history
        if (filter.equals("All") || filter.equals("Maintenance")) {
            List<MaintenanceReport> reports = getMaintenanceReports();
            if (reports != null) {
                for (MaintenanceReport report : reports) {
                    HistoryEntry maintenanceEntry = new HistoryEntry(
                            report.getTimestamp().toLocalDate(),
                            "Maintenance",
                            report.getDescription(),
                            report.getStatus()
                    );
                    historyEntries.add(maintenanceEntry);
                }
            }
        }

        // Add facilities history
        if (filter.equals("All") || filter.equals("Facilities")) {
            List<Reservation> reservations = getReservations();
            if (reservations != null) {
                for (Reservation reservation : reservations) {
                    HistoryEntry reservationEntry = new HistoryEntry(
                            reservation.getDate(),
                            "Facility",
                            "Reserved " + reservation.getFacility().getName() + " for " + reservation.getTimeSlot(),
                            "Confirmed"
                    );
                    historyEntries.add(reservationEntry);
                }
            }
        }

        // Add preference updates history
        if (filter.equals("All") || filter.equals("Preferences")) {
            HistoryEntry prefEntry = new HistoryEntry(
                    LocalDate.now().minusDays(20),
                    "Preferences",
                    "Updated room preferences",
                    "Saved"
            );
            historyEntries.add(prefEntry);
        }

        // Sort events by date (most recent first)
        historyEntries.sort(Comparator.comparing(HistoryEntry::getDate).reversed());

        // Add to table
        historyTable.getItems().addAll(historyEntries);
    }

    private List<MaintenanceReport> getMaintenanceReports() {
        // In a real app, fetch from database
        // For demo purposes, return sample data
        if (currentStudent == null) {
            return null;
        }

        List<MaintenanceReport> reports = new ArrayList<>();

        MaintenanceReport report1 = new MaintenanceReport(
                "REP123",
                currentStudent,
                "Leaking faucet in bathroom",
                LocalDateTime.now().minusDays(5).format(dateTimeFormatter) // Convert LocalDateTime to String using formatter
        );
        report1.setStatus("COMPLETED");

        MaintenanceReport report2 = new MaintenanceReport(
                "REP456",
                currentStudent,
                "Heating not working properly",
                LocalDateTime.now().minusDays(10).format(dateTimeFormatter) // Convert LocalDateTime to String using formatter
        );
        report2.setStatus("IN_PROGRESS");

        reports.add(report1);
        reports.add(report2);

        return reports;
    }

    private List<Reservation> getReservations() {
        // In a real app, fetch from database
        // For demo purposes, return sample data
        if (currentStudent == null) {
            return null;
        }

        List<Reservation> reservations = new ArrayList<>();

        // Sample facility
        Facility studyRoom = new Facility(
                "study-1",
                "Study Room",
                "Study Room", // Add name parameter
                8,
                "A quiet space for individual or group study",
                "Building A, Floor 2"
        );

        Facility laundromat = new Facility(
                "laundry-1",
                "Laundromat", 
                "Laundromat", // Add name parameter
                10,
                "Self-service laundry facility",
                "Building A, Ground Floor"
        );

        // Sample reservations
        Reservation res1 = new Reservation(
                "RES123",
                studyRoom,
                currentStudent,
                LocalDate.now().minusDays(5),
                "14:00 - 16:00",
                "2 hours"
        );

        Reservation res2 = new Reservation(
                "RES456",
                laundromat,
                currentStudent,
                LocalDate.now().minusDays(2),
                "10:00 - 11:00",
                "1 hour"
        );

        reservations.add(res1);
        reservations.add(res2);

        return reservations;
    }

    private void saveAllChanges() {
        if (currentStudent != null) {
            // Save any field currently being edited
            saveCurrentFieldEdits();

            // Save bio if it's being edited
            if (isEditingBio) {
                saveBioChanges();
                bioTextArea.setEditable(false);
                editBioBtn.setText("✏️");
                isEditingBio = false;
                editingStates.put("bio", false);
            }

            // Save to session so it persists during the current session
            Session session = Session.getInstance();
            session.setAttribute("name", nameField.getText());
            session.setAttribute("lastName", lastNameField.getText());
            session.setAttribute("email", emailField.getText());

            // Save changes to Supabase database
            DatabaseService dbService = new DatabaseService();
            dbService.updateStudentProfile(currentStudent)
                    .thenRun(() -> {
                        // Run on JavaFX thread
                        Platform.runLater(() -> {
                            showSuccess("Profile Updated", "Your profile changes have been saved successfully to the database.");
                        });
                    })
                    .exceptionally(e -> {
                        // Handle errors
                        Platform.runLater(() -> {
                            showAlert(Alert.AlertType.ERROR, "Error Saving Profile",
                                    "There was an error saving your profile: " + e.getMessage());
                        });
                        LOGGER.log(Level.SEVERE, "Error saving profile to database", e);
                        return null;
                    });
        }
    }

    private void revertAllChanges() {
        // Revert any edited fields
        for (Map.Entry<String, Boolean> entry : editingStates.entrySet()) {
            if (entry.getValue()) {
                revertFieldEditing(entry.getKey());
            }
        }

        // Revert bio if it's being edited
        if (isEditingBio) {
            bioTextArea.setText(originalBio);
            bioTextArea.setEditable(false);
            editBioBtn.setText("✏️");
            isEditingBio = false;
            editingStates.put("bio", false);
        }

        // Reset all editing states
        for (String key : editingStates.keySet()) {
            editingStates.put(key, false);
        }

        isEditingField = false;
    }

    private void revertFieldEditing(String fieldName) {
        switch (fieldName) {
            case "name":
                nameField.setText(originalValues.get("name"));
                lastNameField.setText(originalValues.get("lastName"));
                setFieldEditable(nameField, false);
                setFieldEditable(lastNameField, false);
                editNameBtn.setText("✏️");
                break;
            case "email":
                emailField.setText(originalValues.get("email"));
                setFieldEditable(emailField, false);
                editEmailBtn.setText("✏️");
                break;
            case "studentId":
                studentIdField.setText(originalValues.get("studentId"));
                setFieldEditable(studentIdField, false);
                editStudentIdBtn.setText("✏️");
                break;
            case "dob":
                // Try to parse the stored date string
                try {
                    if (originalValues.get("dob") != null) {
                        dobPicker.setValue(LocalDate.parse(originalValues.get("dob")));
                    }
                } catch (Exception e) {
                    System.err.println("Error parsing date: " + e.getMessage());
                }
                editDobBtn.setText("✏️");
                break;
            case "department":
                departmentField.setText(originalValues.get("department"));
                setFieldEditable(departmentField, false);
                editDepartmentBtn.setText("✏️");
                break;
            case "phone":
                phoneNumberField.setText(originalValues.get("phone"));
                setFieldEditable(phoneNumberField, false);
                editPhoneBtn.setText("✏️");
                break;
        }

        // Update editing state
        editingStates.put(fieldName, false);
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Inner class to represent a timeline event
     */
    private static class TimelineEvent {

        private final String title;
        private final String description;
        private final LocalDate date;
        private final String type;

        public TimelineEvent(String title, String description, LocalDate date, String type) {
            this.title = title;
            this.description = description;
            this.date = date;
            this.type = type;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getType() {
            return type;
        }
    }

    /**
     * Inner class to represent a history entry
     */
    public static class HistoryEntry {

        private final LocalDate date;
        private final String type;
        private final String description;
        private final String status;

        public HistoryEntry(LocalDate date, String type, String description, String status) {
            this.date = date;
            this.type = type;
            this.description = description;
            this.status = status;
        }

        public HistoryEntry(LocalDateTime dateTime, String type, String description, String status) {
            this.date = dateTime.toLocalDate();
            this.type = type;
            this.description = description;
            this.status = status;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getDateFormatted() {
            return date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
        }

        public String getType() {
            return type;
        }

        public String getDescription() {
            return description;
        }

        public String getStatus() {
            return status;
        }
    }

    /**
     * Set up event handlers for all subtab buttons
     */
    private void setupSubtabControls() {
        // Name and Surname tab
        if (saveNameBtn != null) {
            saveNameBtn.setOnAction(e -> saveSubtabChanges("name"));
        }
        if (cancelNameBtn != null) {
            cancelNameBtn.setOnAction(e -> cancelSubtabChanges("name"));
        }

        // Email tab
        if (saveEmailBtn != null) {
            saveEmailBtn.setOnAction(e -> saveSubtabChanges("email"));
        }
        if (cancelEmailBtn != null) {
            cancelEmailBtn.setOnAction(e -> cancelSubtabChanges("email"));
        }

        // Student ID tab
        if (saveStudentIdBtn != null) {
            saveStudentIdBtn.setOnAction(e -> saveSubtabChanges("studentId"));
        }
        if (cancelStudentIdBtn != null) {
            cancelStudentIdBtn.setOnAction(e -> cancelSubtabChanges("studentId"));
        }

        // Date of Birth tab
        if (saveDobBtn != null) {
            saveDobBtn.setOnAction(e -> saveSubtabChanges("dob"));
        }
        if (cancelDobBtn != null) {
            cancelDobBtn.setOnAction(e -> cancelSubtabChanges("dob"));
        }

        // Department tab
        if (saveDepartmentBtn != null) {
            saveDepartmentBtn.setOnAction(e -> saveSubtabChanges("department"));
        }
        if (cancelDepartmentBtn != null) {
            cancelDepartmentBtn.setOnAction(e -> cancelSubtabChanges("department"));
        }

        // Phone Number tab
        if (savePhoneBtn != null) {
            savePhoneBtn.setOnAction(e -> saveSubtabChanges("phone"));
        }
        if (cancelPhoneBtn != null) {
            cancelPhoneBtn.setOnAction(e -> cancelSubtabChanges("phone"));
        }

        // Room tab
        if (saveRoomBtn != null) {
            saveRoomBtn.setOnAction(e -> saveSubtabChanges("room"));
        }
        if (cancelRoomBtn != null) {
            cancelRoomBtn.setOnAction(e -> cancelSubtabChanges("room"));
        }

        // Building tab
        if (saveBuildingBtn != null) {
            saveBuildingBtn.setOnAction(e -> saveSubtabChanges("building"));
        }
        if (cancelBuildingBtn != null) {
            cancelBuildingBtn.setOnAction(e -> cancelSubtabChanges("building"));
        }

        // Setup combo box listeners where applicable
        setupComboBoxListeners();
    }

    /**
     * Set up combo box listeners for dependent fields
     */
    private void setupComboBoxListeners() {
        // Setup department combobox to respond to school combobox changes
        if (schoolComboBox != null && departmentComboBox != null) {
            schoolComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    switch (newVal) {
                        case "School of Engineering":
                            departmentComboBox.setItems(FXCollections.observableArrayList(
                                    "Computer Engineering", "Electrical Engineering", "Mechanical Engineering",
                                    "Civil Engineering", "Chemical Engineering"
                            ));
                            break;
                        case "School of Business":
                            departmentComboBox.setItems(FXCollections.observableArrayList(
                                    "Business Administration", "Economics", "Finance",
                                    "Management", "Marketing"
                            ));
                            break;
                        case "Liberal Arts":
                            departmentComboBox.setItems(FXCollections.observableArrayList(
                                    "English Literature", "History", "Philosophy",
                                    "Psychology", "Sociology"
                            ));
                            break;
                        case "Faculty of Science":
                            departmentComboBox.setItems(FXCollections.observableArrayList(
                                    "Biology", "Chemistry", "Physics",
                                    "Mathematics", "Computer Science"
                            ));
                            break;
                        default:
                            departmentComboBox.setItems(FXCollections.observableArrayList(
                                    "Department 1", "Department 2", "Department 3",
                                    "Department 4", "Department 5"
                            ));
                    }
                    departmentComboBox.getSelectionModel().selectFirst();
                }
            });
        }

        // Add graduation year options (current year to current year + 6)
        if (gradYearComboBox != null) {
            List<String> years = new ArrayList<>();
            int currentYear = LocalDate.now().getYear();
            for (int i = 0; i < 7; i++) {
                years.add(String.valueOf(currentYear + i));
            }
            gradYearComboBox.setItems(FXCollections.observableArrayList(years));
        }

        // Set up date of birth picker to update age automatically
        if (dobPicker != null && ageLabel != null) {
            dobPicker.valueProperty().addListener((obs, oldDate, newDate) -> {
                if (newDate != null) {
                    int age = java.time.Period.between(newDate, LocalDate.now()).getYears();
                    ageLabel.setText(String.valueOf(age) + " years old");
                } else {
                    ageLabel.setText("Age will be calculated automatically");
                }
            });
        }
    }

    /**
     * Save changes from a specific subtab
     */
    private void saveSubtabChanges(String tabName) {
        if (currentStudent == null) {
            return;
        }

        switch (tabName) {
            case "name":
                currentStudent.setFirstName(firstNameField.getText());
                currentStudent.setLastName(lastNameField.getText());
                // Store preferred name in session since it's not in Student model
                Session.getInstance().setAttribute("preferredName", preferredNameField.getText());
                showSuccess("Updated Name", "Name information has been updated successfully.");
                break;

            case "email":
                currentStudent.setEmail(primaryEmailField.getText());
                // Store school email in session since it's not in Student model
                Session.getInstance().setAttribute("schoolEmail", schoolEmailField.getText());
                showSuccess("Updated Email", "Email information has been updated successfully.");
                break;

            case "studentId":
                currentStudent.setId(studentIdField.getText());
                // Store ID issue date in session
                if (idIssueDatePicker.getValue() != null) {
                    Session.getInstance().setAttribute("idIssueDate", idIssueDatePicker.getValue().toString());
                }
                showSuccess("Updated Student ID", "Student ID information has been updated successfully.");
                break;

            case "dob":
                currentStudent.setDob(dobPicker.getValue());
                showSuccess("Updated Date of Birth", "Date of birth has been updated successfully.");
                break;

            case "department":
                String department = departmentComboBox.getValue();
                if (department != null) {
                    currentStudent.setDepartment(department);
                }
                // Store major/minor in session since they're not in Student model
                if (majorField.getText() != null && !majorField.getText().isEmpty()) {
                    Session.getInstance().setAttribute("major", majorField.getText());
                }
                if (minorField.getText() != null && !minorField.getText().isEmpty()) {
                    Session.getInstance().setAttribute("minor", minorField.getText());
                }
                showSuccess("Updated Department", "Department information has been updated successfully.");
                break;

            case "phone":
                currentStudent.setPhoneNumber(mobilePhoneField.getText());
                // Store other phone fields in session
                if (homePhoneField.getText() != null && !homePhoneField.getText().isEmpty()) {
                    Session.getInstance().setAttribute("homePhone", homePhoneField.getText());
                }
                if (emergencyContactField.getText() != null && !emergencyContactField.getText().isEmpty()) {
                    Session.getInstance().setAttribute("emergencyContact", emergencyContactField.getText());
                }
                if (emergencyPhoneField.getText() != null && !emergencyPhoneField.getText().isEmpty()) {
                    Session.getInstance().setAttribute("emergencyPhone", emergencyPhoneField.getText());
                }
                showSuccess("Updated Phone", "Phone information has been updated successfully.");
                break;

            case "room":
                if (currentStudent.getRoom() == null) {
                    // Create a Room with roomNumber
                    Room newRoom = createRoom(roomNumberField.getText());
                    currentStudent.setRoom(newRoom);
                } else {
                    // Update existing room number via session since setRoomNumber doesn't exist
                    Session.getInstance().setAttribute("roomNumber", roomNumberField.getText());
                }
                // Store other room details in session
                if (roomTypeComboBox.getValue() != null) {
                    Session.getInstance().setAttribute("roomType", roomTypeComboBox.getValue());
                }
                if (roomCapacityComboBox.getValue() != null) {
                    Session.getInstance().setAttribute("roomCapacity", roomCapacityComboBox.getValue());
                }
                showSuccess("Updated Room", "Room information has been updated successfully.");
                break;

            case "building":
                if (currentStudent.getRoom() == null) {
                    // Create a Room with Building
                    Room newRoom = createRoom("");
                    currentStudent.setRoom(newRoom);
                }

                // Store building info in session since direct access isn't available
                if (buildingNameComboBox.getValue() != null) {
                    Session.getInstance().setAttribute("buildingName", buildingNameComboBox.getValue());
                }
                if (buildingAddressField.getText() != null) {
                    Session.getInstance().setAttribute("buildingAddress", buildingAddressField.getText());
                }
                if (buildingTypeComboBox.getValue() != null) {
                    Session.getInstance().setAttribute("buildingType", buildingTypeComboBox.getValue());
                }

                // Store checkboxes state
                Session.getInstance().setAttribute("hasElevator", elevatorCheckBox.isSelected());
                Session.getInstance().setAttribute("hasStudyLounge", studyLoungeCheckBox.isSelected());
                Session.getInstance().setAttribute("hasKitchenAccess", kitchenAccessCheckBox.isSelected());
                Session.getInstance().setAttribute("hasLaundry", laundryFacilityCheckBox.isSelected());
                Session.getInstance().setAttribute("hasGym", gymAccessCheckBox.isSelected());

                showSuccess("Updated Building", "Building information has been updated successfully.");
                break;
        }

        // After saving, update all relevant UI elements
        updateAllFields();

        // Return to the "All" subtab
        Tab allTab = personalInfoTabPane.getTabs().get(0); // First tab should be "All"
        personalInfoTabPane.getSelectionModel().select(allTab);
    }

    /**
     * Helper method to create a Room with the given room number
     */
    private Room createRoom(String roomNumber) {
        // We need to check what constructor is available for Room
        try {
            // Try to create a room with appropriate building
            com.dormland.model.Building building = null;

            // Get building name from session if available
            String buildingName = (String) Session.getInstance().getAttribute("buildingName");
            if (buildingName != null && !buildingName.isEmpty()) {
                building = new com.dormland.model.Building();
                // Use reflection to set name if setName isn't available
                try {
                    java.lang.reflect.Field nameField = building.getClass().getDeclaredField("name");
                    nameField.setAccessible(true);
                    nameField.set(building, buildingName);
                } catch (Exception e) {
                    System.err.println("Error setting building name: " + e.getMessage());
                }
            }

            // Create room object (will need to adjust based on available constructors)
            Room room = null;
            if (building != null) {
                room = new Room(roomNumber, building);
            } else {
                // Try to create with just room number
                room = new Room(roomNumber);
            }

            return room;
        } catch (Exception e) {
            System.err.println("Error creating Room: " + e.getMessage());
            return null;
        }
    }

    /**
     * Cancel changes from a specific subtab and revert to the last saved values
     */
    private void cancelSubtabChanges(String tabName) {
        // For each tab, reset fields to current student values
        switch (tabName) {
            case "name":
                if (currentStudent != null) {
                    firstNameField.setText(currentStudent.getFirstName());
                    lastNameField.setText(currentStudent.getLastName());

                    // Get preferred name from session
                    String prefName = (String) Session.getInstance().getAttribute("preferredName");
                    preferredNameField.setText(prefName != null ? prefName : "");
                }
                break;

            case "email":
                if (currentStudent != null) {
                    primaryEmailField.setText(currentStudent.getEmail());

                    // Get school email from session
                    String schoolEmail = (String) Session.getInstance().getAttribute("schoolEmail");
                    schoolEmailField.setText(schoolEmail != null ? schoolEmail : "");
                }
                break;

            case "studentId":
                if (currentStudent != null) {
                    studentIdField.setText(currentStudent.getId());

                    // Get ID issue date from session
                    String issueDate = (String) Session.getInstance().getAttribute("idIssueDate");
                    if (issueDate != null) {
                        try {
                            idIssueDatePicker.setValue(LocalDate.parse(issueDate));
                        } catch (Exception e) {
                            System.err.println("Error parsing issue date: " + e.getMessage());
                        }
                    }
                }
                break;

            case "dob":
                if (currentStudent != null) {
                    dobPicker.setValue(currentStudent.getDob());
                }
                break;

            case "department":
                if (currentStudent != null) {
                    // Set department from student model
                    String dept = currentStudent.getDepartment();
                    if (dept != null && !dept.isEmpty() && departmentComboBox != null) {
                        // Try to find and select matching item
                        for (String item : departmentComboBox.getItems()) {
                            if (item.equals(dept)) {
                                departmentComboBox.setValue(item);
                                break;
                            }
                        }
                    }

                    // Get major/minor from session
                    String major = (String) Session.getInstance().getAttribute("major");
                    String minor = (String) Session.getInstance().getAttribute("minor");

                    majorField.setText(major != null ? major : "");
                    minorField.setText(minor != null ? minor : "");
                }
                break;

            case "phone":
                if (currentStudent != null) {
                    mobilePhoneField.setText(currentStudent.getPhoneNumber());

                    // Get other phone fields from session
                    String homePhone = (String) Session.getInstance().getAttribute("homePhone");
                    String emergContact = (String) Session.getInstance().getAttribute("emergencyContact");
                    String emergPhone = (String) Session.getInstance().getAttribute("emergencyPhone");

                    homePhoneField.setText(homePhone != null ? homePhone : "");
                    emergencyContactField.setText(emergContact != null ? emergContact : "");
                    emergencyPhoneField.setText(emergPhone != null ? emergPhone : "");
                }
                break;

            case "room":
                if (currentStudent != null && currentStudent.getRoom() != null) {
                    roomNumberField.setText(currentStudent.getRoom().getRoomNumber());

                    // Get other room details from session
                    String roomType = (String) Session.getInstance().getAttribute("roomType");
                    String roomCapacity = (String) Session.getInstance().getAttribute("roomCapacity");

                    if (roomType != null && roomTypeComboBox != null) {
                        roomTypeComboBox.setValue(roomType);
                    }

                    if (roomCapacity != null && roomCapacityComboBox != null) {
                        roomCapacityComboBox.setValue(roomCapacity);
                    }
                }
                break;

            case "building":
                if (currentStudent != null && currentStudent.getRoom() != null
                        && currentStudent.getRoom().getBuilding() != null) {

                    // Get building name directly if available
                    String buildingName = currentStudent.getRoom().getBuilding().getName();

                    // If not available in model, try session
                    if (buildingName == null || buildingName.isEmpty()) {
                        buildingName = (String) Session.getInstance().getAttribute("buildingName");
                    }

                    if (buildingName != null && buildingNameComboBox != null) {
                        buildingNameComboBox.setValue(buildingName);
                    }

                    // Get other building info from session
                    String buildingAddr = (String) Session.getInstance().getAttribute("buildingAddress");
                    String buildingType = (String) Session.getInstance().getAttribute("buildingType");

                    if (buildingAddressField != null) {
                        buildingAddressField.setText(buildingAddr != null ? buildingAddr : "");
                    }

                    if (buildingType != null && buildingTypeComboBox != null) {
                        buildingTypeComboBox.setValue(buildingType);
                    }

                    // Set checkbox states from session
                    Boolean hasElevator = (Boolean) Session.getInstance().getAttribute("hasElevator");
                    Boolean hasStudyLounge = (Boolean) Session.getInstance().getAttribute("hasStudyLounge");
                    Boolean hasKitchenAccess = (Boolean) Session.getInstance().getAttribute("hasKitchenAccess");
                    Boolean hasLaundry = (Boolean) Session.getInstance().getAttribute("hasLaundry");
                    Boolean hasGym = (Boolean) Session.getInstance().getAttribute("hasGym");

                    if (elevatorCheckBox != null) {
                        elevatorCheckBox.setSelected(hasElevator != null ? hasElevator : false);
                    }
                    if (studyLoungeCheckBox != null) {
                        studyLoungeCheckBox.setSelected(hasStudyLounge != null ? hasStudyLounge : false);
                    }
                    if (kitchenAccessCheckBox != null) {
                        kitchenAccessCheckBox.setSelected(hasKitchenAccess != null ? hasKitchenAccess : false);
                    }
                    if (laundryFacilityCheckBox != null) {
                        laundryFacilityCheckBox.setSelected(hasLaundry != null ? hasLaundry : false);
                    }
                    if (gymAccessCheckBox != null) {
                        gymAccessCheckBox.setSelected(hasGym != null ? hasGym : false);
                    }
                }
                break;
        }

        // Return to the "All" subtab
        Tab allTab = personalInfoTabPane.getTabs().get(0); // First tab should be "All"
        personalInfoTabPane.getSelectionModel().select(allTab);
    }
}
