// src/main/java/com/dormland/model/Student.java
package com.dormland.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Student extends User {

    private Preferences preferences = new Preferences();
    private Room room;
    private List<Reservation> reservations = new ArrayList<>();
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String bilkentId; // Added Bilkent ID field
    private LocalDate dob;
    private String department;
    private String bio; // Student's about me / bio text
    private String profileImagePath; // Path to the student's profile image
    private String phoneNumber;
    private String schoolEmail;
    private String preferredName;
    private String major;
    private String minor;
    private String avatarType; // "avatar", "gradient", or "plain"

    public Student(String userID, String firstName, String lastName, String email, String password) {
        super(userID, firstName, lastName, email, password);
        this.id = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    // Default constructor for session persistence
    public Student() {
        super("", "", "", "", "");
        this.room = null; // Explicitly set room to null
    }

    @Override
    public boolean login(String email, String password) {
        return getEmail().equals(email) && /* check hashed password */ true;
    }

    public void updatePreferences(Preferences prefs) {
        this.preferences = prefs;
    }

    public Preferences getPreferences() {
        return preferences;
    }

    public void setPreferences(Preferences preferences) {
        this.preferences = preferences;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfileImagePath() {
        return profileImagePath;
    }

    public void setProfileImagePath(String profileImagePath) {
        this.profileImagePath = profileImagePath;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getSchoolEmail() {
        return schoolEmail;
    }

    public void setSchoolEmail(String schoolEmail) {
        this.schoolEmail = schoolEmail;
    }

    public String getPreferredName() {
        return preferredName;
    }

    public void setPreferredName(String preferredName) {
        this.preferredName = preferredName;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getMinor() {
        return minor;
    }

    public void setMinor(String minor) {
        this.minor = minor;
    }

    public String getAvatarType() {
        return avatarType;
    }

    public void setAvatarType(String avatarType) {
        this.avatarType = avatarType;
    }

    public String getBilkentId() {
        return bilkentId;
    }

    public void setBilkentId(String bilkentId) {
        this.bilkentId = bilkentId;
    }

    // Helper method to get full name with proper capitalization
    public String getFullName() {
        String fullName = "";

        if (firstName != null && !firstName.isEmpty()) {
            fullName += capitalizeWord(firstName);
        }

        if (lastName != null && !lastName.isEmpty()) {
            if (!fullName.isEmpty()) {
                fullName += " ";
            }
            fullName += capitalizeWord(lastName);
        }

        return fullName.isEmpty() ? "Student" : fullName;
    }

    private String capitalizeWord(String word) {
        if (word == null || word.isEmpty()) {
            return "";
        }
        return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
    }
}
