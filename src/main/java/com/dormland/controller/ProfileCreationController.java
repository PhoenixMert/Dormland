package com.dormland.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.collections.ObservableList;
import com.dormland.model.Profile;
import com.dormland.model.Student;

public class ProfileCreationController {
    @FXML
    private ListView<String> interestsListView;
    @FXML
    private Button continueButton;

    private Student currentStudent;

    public void initialize() {
        interestsListView.getItems().addAll(
                "Art & Design",
                "Books & Literature",
                "Business & Entrepreneurship",
                "Fashion & Beauty",
                "Food & Drink",
                "Health & Wellness",
                "Music & Audio",
                "Photography");
        interestsListView.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);
    }

    @FXML
    private void onContinue() {
        ObservableList<String> selected = interestsListView.getSelectionModel().getSelectedItems();
        if (currentStudent == null) {
            // Mock student for demo
            currentStudent = new Student("1", "Jane", "Doe", "jane@example.com", "pass");
        }
        Profile profile = currentStudent.getProfile();
        for (String interest : selected) {
            profile.getLifestylePreferences().put(interest, "true");
        }
        System.out.println("Profile updated with interests: " + selected);
    }

    public void setStudent(Student student) {
        this.currentStudent = student;
    }
}