package com.dormland.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Preferences {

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
    
    public Preferences() {
        // Default constructor
    }

    // Original methods
    public void setQuietFloor(boolean q) {
        this.quietFloor = q;
    }

    public void setProximityToFacilities(String p) {
        this.proximityToFacilities = p;
    }

    public void setRoommatePreferences(Map<String, String> prefs) {
        this.roommatePreferences = prefs;
    }

    public boolean isQuietFloor() {
        return quietFloor;
    }

    public String getProximityToFacilities() {
        return proximityToFacilities;
    }

    public Map<String, String> getRoommatePreferences() {
        return roommatePreferences;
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
    
    // New getters and setters for preference fields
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
    
    public void addHobby(String hobby) {
        if (!hobbies.contains(hobby)) {
            hobbies.add(hobby);
        }
    }
    
    public void removeHobby(String hobby) {
        hobbies.remove(hobby);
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
    
    /**
     * Calculate compatibility score with another student's preferences
     * Higher score means higher compatibility
     * @param other other student's preferences
     * @return compatibility score (0-100)
     */
    public int calculateCompatibilityScore(Preferences other) {
        int score = 0;
        int maxPossibleScore = 0;
        
        // Study habits comparison
        if (this.studyHabit != null && other.studyHabit != null) {
            maxPossibleScore += 20;
            if (this.studyHabit.equals(other.studyHabit)) {
                score += 20;
            } else if ((this.studyHabit.equals("Flexible") || other.studyHabit.equals("Flexible"))) {
                score += 15; // Flexible students can adapt
            } else {
                score += 5; // Some compatibility, but could be challenging
            }
        }
        
        // Sleep schedule comparison
        if (this.sleepSchedule != null && other.sleepSchedule != null) {
            maxPossibleScore += 20;
            if (this.sleepSchedule.equals(other.sleepSchedule)) {
                score += 20;
            } else if (this.sleepSchedule.equals("Mixed/irregular schedule") || 
                       other.sleepSchedule.equals("Mixed/irregular schedule")) {
                score += 10; // Mixed schedule might adapt
            } else {
                score += 5; // Conflicting sleep schedules
            }
        }
        
        // Social preference comparison
        if (this.socialPreference != null && other.socialPreference != null) {
            maxPossibleScore += 15;
            if (this.socialPreference.equals(other.socialPreference)) {
                score += 15;
            } else if ((this.socialPreference.equals("Moderately Social") || 
                       other.socialPreference.equals("Moderately Social"))) {
                score += 10; // Moderate can adapt to either extreme
            } else {
                score += 3; // Conflicting social styles
            }
        }
        
        // Cleanliness comparison
        if (this.cleanlinessLevel != null && other.cleanlinessLevel != null) {
            maxPossibleScore += 15;
            if (this.cleanlinessLevel.equals(other.cleanlinessLevel)) {
                score += 15;
            } else if ((this.cleanlinessLevel.equals("Moderately Clean") || 
                       other.cleanlinessLevel.equals("Moderately Clean"))) {
                score += 10; // Moderate can adapt
            } else if ((this.cleanlinessLevel.equals("Very Clean") && 
                       other.cleanlinessLevel.equals("Moderately Clean")) ||
                      (this.cleanlinessLevel.equals("Moderately Clean") && 
                       other.cleanlinessLevel.equals("Very Clean"))) {
                score += 8; // Close enough
            } else {
                score += 3; // Significant difference
            }
        }
        
        // Smoking habits comparison
        if (this.smokingHabit != null && other.smokingHabit != null) {
            maxPossibleScore += 10;
            if (this.smokingHabit.equals(other.smokingHabit)) {
                score += 10;
            } else if (this.smokingHabit.equals("Non-smoker") && 
                      other.smokingHabit.equals("Occasional smoker") ||
                      this.smokingHabit.equals("Occasional smoker") && 
                      other.smokingHabit.equals("Non-smoker")) {
                score += 5; // Maybe compatible
            } else {
                score += 0; // Incompatible
            }
        }
        
        // Alcohol comparison
        if (this.alcoholConsumption != null && other.alcoholConsumption != null) {
            maxPossibleScore += 10;
            if (this.alcoholConsumption.equals(other.alcoholConsumption)) {
                score += 10;
            } else if (this.alcoholConsumption.equals("Don't drink") && 
                      other.alcoholConsumption.equals("Occasional drinker") ||
                      this.alcoholConsumption.equals("Occasional drinker") && 
                      other.alcoholConsumption.equals("Don't drink")) {
                score += 6; // Potentially compatible
            } else {
                score += 3; // Potentially incompatible
            }
        }
        
        // Music preference
        if (this.musicPreference != null && other.musicPreference != null) {
            maxPossibleScore += 5;
            if (this.musicPreference.equals(other.musicPreference)) {
                score += 5;
            } else if (this.musicPreference.equals("Use earphones") || 
                      other.musicPreference.equals("Use earphones") ||
                      this.musicPreference.equals("Rarely play music") || 
                      other.musicPreference.equals("Rarely play music")) {
                score += 4; // Usually compatible
            } else {
                score += 2; // Possibly incompatible
            }
        }
        
        // Guest frequency comparison
        if (this.guestFrequency != null && other.guestFrequency != null) {
            maxPossibleScore += 5;
            if (this.guestFrequency.equals(other.guestFrequency)) {
                score += 5;
            } else if ((this.guestFrequency.equals("Host guests occasionally") || 
                       other.guestFrequency.equals("Host guests occasionally"))) {
                score += 3; // Moderate is adaptable
            } else {
                score += 1; // Conflicting
            }
        }
        
        // Final score normalization to 0-100 scale
        if (maxPossibleScore > 0) {
            return (score * 100) / maxPossibleScore;
        } else {
            return 0;
        }
    }
}
