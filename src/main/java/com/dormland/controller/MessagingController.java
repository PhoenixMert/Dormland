package com.dormland.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.dormland.model.Student;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Popup;
import javafx.stage.Window;

public class MessagingController {

    @FXML
    private TextField searchContactField;
    @FXML
    private ListView<String> contactsList;
    @FXML
    private Label chatHeaderLabel;
    @FXML
    private Label contactStatusLabel;
    @FXML
    private Circle contactAvatar;
    @FXML
    private Text avatarInitials;
    @FXML
    private Button infoButton;
    @FXML
    private ScrollPane messagesScrollPane;
    @FXML
    private VBox messagesContainer;
    @FXML
    private TextField messageField;
    @FXML
    private Button sendButton;
    @FXML
    private Button attachButton;

    private Student currentStudent;
    private Map<String, String> contactColors = new HashMap<>();
    private Map<String, ContactInfo> contactInfoMap = new HashMap<>();
    private Random random = new Random();
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");
    private String currentContact;
    private Popup contactInfoPopup;

    @FXML
    public void initialize() {
        setupSearch();
        setupMessageSending();
        setupContactSelection();
        setupContactsListCellFactory();
        setupInfoButton();
        populateContactInfo();
    }

    private void setupSearch() {
        searchContactField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isEmpty()) {
                loadDefaultContacts();
            } else {
                String searchText = newVal.toLowerCase();
                contactsList.setItems(FXCollections.observableArrayList(
                        contactsList.getItems().filtered(contact
                                -> contact.toLowerCase().contains(searchText))
                ));
            }
        });
    }

    private void setupMessageSending() {
        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnAction(e -> sendMessage());
        
        // Enable/disable send button based on text field content
        messageField.textProperty().addListener((obs, oldVal, newVal) -> {
            sendButton.setDisable(newVal == null || newVal.trim().isEmpty() || currentContact == null);
        });
        
        // Initialize button as disabled
        sendButton.setDisable(true);
    }

    private void setupContactsListCellFactory() {
        contactsList.setCellFactory(listView -> new javafx.scene.control.ListCell<String>() {
            private final HBox container = new HBox(10);
            
            {
                container.getStyleClass().add("contact-item");
            }
            
            @Override
            protected void updateItem(String contact, boolean empty) {
                super.updateItem(contact, empty);
                if (empty || contact == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    // Create a custom layout for contact items
                    container.getChildren().clear();
                    
                    // Contact details - simplified without avatar
                    VBox details = new VBox(2);
                    Label name = new Label(contact);
                    name.getStyleClass().add("contact-name");
                    
                    Label status = new Label("Online");
                    status.getStyleClass().add("contact-status");
                    
                    details.getChildren().addAll(name, status);
                    container.getChildren().add(details);
                    
                    setGraphic(container);
                    setText(null);
                    
                    // Update selection style
                    updateSelectionStyle();
                }
            }
            
            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                updateSelectionStyle();
            }
            
            private void updateSelectionStyle() {
                if (isSelected()) {
                    container.getStyleClass().add("selected");
                } else {
                    container.getStyleClass().remove("selected");
                }
            }
        });
    }

    private void setupContactSelection() {
        contactsList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        currentContact = newVal;
                        chatHeaderLabel.setText(newVal);
                        contactStatusLabel.setText("Online");
                        
                        // Update avatar
                        contactAvatar.setFill(getContactColor(newVal));
                        avatarInitials.setText(getInitials(newVal));
                        
                        // Enable message field
                        messageField.setDisable(false);
                        
                        // Load messages
                        loadMockMessages(newVal);
                        
                        // Scroll to bottom
                        Platform.runLater(() -> {
                            messagesScrollPane.setVvalue(1.0);
                        });
                        
                        // Enable info button
                        infoButton.setDisable(false);
                    }
                });
    }
    
    private void setupInfoButton() {
        infoButton.setOnAction(e -> showContactInfo());
        infoButton.setDisable(true); // Initially disabled until a contact is selected
    }
    
    private void showContactInfo() {
        if (currentContact == null) return;
        
        if (contactInfoPopup != null && contactInfoPopup.isShowing()) {
            contactInfoPopup.hide();
            return;
        }
        
        ContactInfo info = contactInfoMap.getOrDefault(currentContact, 
                new ContactInfo("Not available", "No email available", "Location not specified"));
        
        // Create a contact info panel
        VBox infoPanel = new VBox(10);
        infoPanel.setStyle("-fx-background-color: white; -fx-padding: 15; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2); " +
                "-fx-background-radius: 8;");
        infoPanel.setPrefWidth(300);
        
        // Contact header with avatar
        HBox contactHeader = new HBox(15);
        contactHeader.setAlignment(Pos.CENTER_LEFT);
        
        StackPane avatar = new StackPane();
        Circle avatarCircle = new Circle(25);
        avatarCircle.setFill(getContactColor(currentContact));
        
        Text initials = new Text(getInitials(currentContact));
        initials.setFill(Color.WHITE);
        initials.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        avatar.getChildren().addAll(avatarCircle, initials);
        
        VBox nameContainer = new VBox(3);
        Label nameLabel = new Label(currentContact);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label statusLabel = new Label("Online");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #65676b;");
        
        nameContainer.getChildren().addAll(nameLabel, statusLabel);
        contactHeader.getChildren().addAll(avatar, nameContainer);
        
        // Contact details
        VBox detailsContainer = new VBox(15);
        detailsContainer.setStyle("-fx-padding: 10 0 0 0;");
        
        // Phone
        HBox phoneBox = new HBox(10);
        phoneBox.setAlignment(Pos.CENTER_LEFT);
        Label phoneIcon = new Label("📞");
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setStyle("-fx-font-weight: bold;");
        Label phoneValue = new Label(info.getPhone());
        
        phoneBox.getChildren().addAll(phoneIcon, phoneLabel, phoneValue);
        
        // Email
        HBox emailBox = new HBox(10);
        emailBox.setAlignment(Pos.CENTER_LEFT);
        Label emailIcon = new Label("✉️");
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: bold;");
        Label emailValue = new Label(info.getEmail());
        
        emailBox.getChildren().addAll(emailIcon, emailLabel, emailValue);
        
        // Location
        HBox locationBox = new HBox(10);
        locationBox.setAlignment(Pos.CENTER_LEFT);
        Label locationIcon = new Label("📍");
        Label locationLabel = new Label("Location:");
        locationLabel.setStyle("-fx-font-weight: bold;");
        Label locationValue = new Label(info.getLocation());
        
        locationBox.getChildren().addAll(locationIcon, locationLabel, locationValue);
        
        detailsContainer.getChildren().addAll(phoneBox, emailBox, locationBox);
        
        // Close button
        Button closeButton = new Button("Close");
        closeButton.setStyle("-fx-background-color: #f0f2f5; -fx-text-fill: #050505; " +
                "-fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 4;");
        closeButton.setOnAction(event -> contactInfoPopup.hide());
        
        HBox buttonBox = new HBox();
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.getChildren().add(closeButton);
        
        infoPanel.getChildren().addAll(contactHeader, new Separator(), detailsContainer, buttonBox);
        
        // Show popup
        contactInfoPopup = new Popup();
        contactInfoPopup.getContent().add(infoPanel);
        contactInfoPopup.setAutoHide(true);
        
        Window window = infoButton.getScene().getWindow();
        contactInfoPopup.show(window, 
                window.getX() + window.getWidth() - 320,
                window.getY() + infoButton.localToScene(0, 0).getY() + 50);
    }
    
    private void populateContactInfo() {
        // Adding sample contact information
        contactInfoMap.put("Resident Advisor", new ContactInfo("+90 (212) 123-4567", "advisor@dormland.edu", "Building A, Office 101"));
        contactInfoMap.put("Building Manager", new ContactInfo("+90 (212) 123-5678", "manager@dormland.edu", "Administration Building, Office 205"));
        contactInfoMap.put("Maintenance Staff", new ContactInfo("+90 (212) 123-6789", "maintenance@dormland.edu", "Maintenance Building, Room 10"));
        contactInfoMap.put("John Doe", new ContactInfo("+90 (533) 456-7890", "john.doe@student.edu", "Building B, Room 102"));
        contactInfoMap.put("Jane Smith", new ContactInfo("+90 (532) 567-8901", "jane.smith@student.edu", "Building B, Room 104"));
        contactInfoMap.put("Alex Johnson", new ContactInfo("+90 (535) 678-9012", "alex.johnson@student.edu", "Building C, Room 203"));
        contactInfoMap.put("Taylor Williams", new ContactInfo("+90 (534) 789-0123", "taylor.williams@student.edu", "Building C, Room 205"));
    }

    private void sendMessage() {
        String message = messageField.getText().trim();

        if (!message.isEmpty() && currentContact != null) {
            addMessage(message, true);
            messageField.clear();

            // Simulate reply after a short delay
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    Platform.runLater(() -> {
                        simulateReply(currentContact);
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
    
    private void addMessage(String message, boolean isSent) {
        // Message container
        HBox messageBox = new HBox();
        messageBox.setMaxWidth(Double.MAX_VALUE);
        messageBox.setPadding(new Insets(5, 0, 5, 0));
        
        if (isSent) {
            // Sent message (right-aligned)
            messageBox.setAlignment(Pos.CENTER_RIGHT);
            
            // Time first
            VBox timeAndMessageBox = new VBox(3);
            timeAndMessageBox.setAlignment(Pos.CENTER_RIGHT);
            
            // Message bubble
            Text messageText = new Text(message);
            Label messageLabel = new Label();
            messageLabel.setGraphic(messageText);
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(400);
            messageLabel.getStyleClass().addAll("message-bubble", "message-sent");
            
            // Timestamp
            Label timestamp = new Label(LocalDateTime.now().format(timeFormatter));
            timestamp.getStyleClass().add("message-timestamp");
            
            timeAndMessageBox.getChildren().addAll(messageLabel, timestamp);
            messageBox.getChildren().add(timeAndMessageBox);
            
        } else {
            // Received message (left-aligned)
            messageBox.setAlignment(Pos.CENTER_LEFT);
            
            // Avatar
            StackPane avatar = new StackPane();
            Circle circle = new Circle(15);
            circle.setFill(getContactColor(currentContact));
            
            Text initials = new Text(getInitials(currentContact));
            initials.setFill(Color.WHITE);
            initials.setStyle("-fx-font-size: 10px;");
            
            avatar.getChildren().addAll(circle, initials);
            avatar.setPadding(new Insets(0, 10, 0, 0));
            
            // Message and timestamp container
            VBox messageAndTimeBox = new VBox(3);
            
            // Message bubble
            Text messageText = new Text(message);
            Label messageLabel = new Label();
            messageLabel.setGraphic(messageText);
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(400);
            messageLabel.getStyleClass().addAll("message-bubble", "message-received");
            
            // Timestamp
            Label timestamp = new Label(LocalDateTime.now().format(timeFormatter));
            timestamp.getStyleClass().add("message-timestamp");
            
            messageAndTimeBox.getChildren().addAll(messageLabel, timestamp);
            messageBox.getChildren().addAll(avatar, messageAndTimeBox);
        }
        
        // Add to messages container
        messagesContainer.getChildren().add(messageBox);
        
        // Scroll to bottom
        Platform.runLater(() -> {
            messagesScrollPane.setVvalue(1.0);
        });
    }

    private void loadMockMessages(String contact) {
        messagesContainer.getChildren().clear();
        
        // Add welcome messages
        addMessage("Hello!", false);
        addMessage("Hi there!", true);
        addMessage("How can I help you today?", false);
    }

    private void simulateReply(String contact) {
        String[] possibleReplies = {
            "Thanks for your message! I'll get back to you soon.",
            "Got it, let me check that for you.",
            "I understand. Let's schedule a time to discuss this further.",
            "I'm working on it right now.",
            "Is there anything else you'd like to know?"
        };
        
        int index = random.nextInt(possibleReplies.length);
        addMessage(possibleReplies[index], false);
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
        loadDefaultContacts();
    }

    private void loadDefaultContacts() {
        List<String> mockContacts = new ArrayList<>();
        mockContacts.add("Resident Advisor");
        mockContacts.add("Building Manager");
        mockContacts.add("Maintenance Staff");

        // Add some mock student contacts from the same building
        if (currentStudent != null && currentStudent.getRoom() != null) {
            String building = currentStudent.getRoom().getBuilding().getName();
            mockContacts.add("John Doe");
            mockContacts.add("Jane Smith");
            mockContacts.add("Alex Johnson");
            mockContacts.add("Taylor Williams");
        }

        contactsList.setItems(FXCollections.observableArrayList(mockContacts));
    }
    
    private String getInitials(String name) {
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0));
        } else {
            return String.valueOf(name.charAt(0));
        }
    }
    
    private javafx.scene.paint.Color getContactColor(String contact) {
        if (!contactColors.containsKey(contact)) {
            String[] colorOptions = {
                "#90cdf4", // Light blue
                "#9ae6b4", // Light green
                "#fbd38d", // Light orange
                "#feb2b2", // Light red
                "#d6bcfa", // Light purple
                "#faf089", // Light yellow
                "#81e6d9", // Light teal
                "#b2f5ea"  // Light mint
            };
            
            int colorIndex = Math.abs(contact.hashCode()) % colorOptions.length;
            contactColors.put(contact, colorOptions[colorIndex]);
        }
        
        return javafx.scene.paint.Color.web(contactColors.get(contact));
    }
    
    // Helper class to store contact information
    private static class ContactInfo {
        private final String phone;
        private final String email;
        private final String location;
        
        public ContactInfo(String phone, String email, String location) {
            this.phone = phone;
            this.email = email;
            this.location = location;
        }
        
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getLocation() { return location; }
    }
    
    // Simple separator component
    private static class Separator extends Region {
        public Separator() {
            setPrefHeight(1);
            setPrefWidth(Double.MAX_VALUE);
            setStyle("-fx-background-color: #e4e6eb;");
            setPadding(new Insets(10, 0, 10, 0));
        }
    }
}
