package com.dormland.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * StudentPreferences class used for storing student preferences in the database.
 * This class is specifically structured to match the database schema.
 */
public class StudentPreferences {

    private boolean quietFloor;
    private String proximityToFacilities;
    private Map<String, String> roommatePreferences = new HashMap<>();
    private boolean notificationsEnabled = true;
    private boolean darkModeEnabled = false;
    private boolean emailAlertsEnabled = true;
    private String language = "English";
    
    // Lifestyle preferences (used for roommate matching)
    private String studyHabit;
    private String sleepSchedule;
    private String socialPreference;
    private String cleanlinessLevel;
    private List<String> hobbies = new ArrayList<>();
    private String smokingHabit;
    private String alcoholConsumption;
    private String musicPreference;
    private String guestFrequency;
    private String temperaturePreference;
    
    // Room preferences
    private String roomType;
    private String floorPreference;
    
    public StudentPreferences() {
        // Default constructor
    }

    // Getters and setters
    public boolean isQuietFloor() {
        return quietFloor;
    }

    public void setQuietFloor(boolean quietFloor) {
        this.quietFloor = quietFloor;
    }

    public String getProximityToFacilities() {
        return proximityToFacilities;
    }

    public void setProximityToFacilities(String proximityToFacilities) {
        this.proximityToFacilities = proximityToFacilities;
    }

    public Map<String, String> getRoommatePreferences() {
        return roommatePreferences;
    }

    public void setRoommatePreferences(Map<String, String> roommatePreferences) {
        this.roommatePreferences = roommatePreferences;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public boolean isDarkModeEnabled() {
        return darkModeEnabled;
    }

    public void setDarkModeEnabled(boolean darkModeEnabled) {
        this.darkModeEnabled = darkModeEnabled;
    }

    public boolean isEmailAlertsEnabled() {
        return emailAlertsEnabled;
    }

    public void setEmailAlertsEnabled(boolean emailAlertsEnabled) {
        this.emailAlertsEnabled = emailAlertsEnabled;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getStudyHabit() {
        return studyHabit;
    }

    public void setStudyHabit(String studyHabit) {
        this.studyHabit = studyHabit;
    }

    public String getSleepSchedule() {
        return sleepSchedule;
    }

    public void setSleepSchedule(String sleepSchedule) {
        this.sleepSchedule = sleepSchedule;
    }

    public String getSocialPreference() {
        return socialPreference;
    }

    public void setSocialPreference(String socialPreference) {
        this.socialPreference = socialPreference;
    }

    public String getCleanlinessLevel() {
        return cleanlinessLevel;
    }

    public void setCleanlinessLevel(String cleanlinessLevel) {
        this.cleanlinessLevel = cleanlinessLevel;
    }

    public List<String> getHobbies() {
        return hobbies;
    }

    public void setHobbies(List<String> hobbies) {
        this.hobbies = hobbies;
    }

    public String getSmokingHabit() {
        return smokingHabit;
    }

    public void setSmokingHabit(String smokingHabit) {
        this.smokingHabit = smokingHabit;
    }

    public String getAlcoholConsumption() {
        return alcoholConsumption;
    }

    public void setAlcoholConsumption(String alcoholConsumption) {
        this.alcoholConsumption = alcoholConsumption;
    }

    public String getMusicPreference() {
        return musicPreference;
    }

    public void setMusicPreference(String musicPreference) {
        this.musicPreference = musicPreference;
    }

    public String getGuestFrequency() {
        return guestFrequency;
    }

    public void setGuestFrequency(String guestFrequency) {
        this.guestFrequency = guestFrequency;
    }

    public String getTemperaturePreference() {
        return temperaturePreference;
    }

    public void setTemperaturePreference(String temperaturePreference) {
        this.temperaturePreference = temperaturePreference;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public String getFloorPreference() {
        return floorPreference;
    }

    public void setFloorPreference(String floorPreference) {
        this.floorPreference = floorPreference;
    }
}
