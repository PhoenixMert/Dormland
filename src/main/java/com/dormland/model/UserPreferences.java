package com.dormland.model;

/**
 * Singleton class to hold user preferences.
 */
public class UserPreferences {

    private static UserPreferences instance;

    private String studyHabit;
    private String sleepSchedule;
    private String socialPreference;
    private String cleanlinessLevel;
    private String roomType;
    private String floorPreference;
    private String[] priorities;

    // Private constructor to enforce singleton pattern
    private UserPreferences() {
    }

    /**
     * Get the singleton instance of UserPreferences.
     */
    public static UserPreferences getInstance() {
        if (instance == null) {
            instance = new UserPreferences();
        }
        return instance;
    }

    /**
     * Get the user's study habit preference.
     */
    public String getStudyHabit() {
        return studyHabit;
    }

    /**
     * Set the user's study habit preference.
     */
    public void setStudyHabit(String studyHabit) {
        this.studyHabit = studyHabit;
    }

    /**
     * Get the user's sleep schedule preference.
     */
    public String getSleepSchedule() {
        return sleepSchedule;
    }

    /**
     * Set the user's sleep schedule preference.
     */
    public void setSleepSchedule(String sleepSchedule) {
        this.sleepSchedule = sleepSchedule;
    }

    /**
     * Get the user's social preference.
     */
    public String getSocialPreference() {
        return socialPreference;
    }

    /**
     * Set the user's social preference.
     */
    public void setSocialPreference(String socialPreference) {
        this.socialPreference = socialPreference;
    }

    /**
     * Get the user's cleanliness level preference.
     */
    public String getCleanlinessLevel() {
        return cleanlinessLevel;
    }

    /**
     * Set the user's cleanliness level preference.
     */
    public void setCleanlinessLevel(String cleanlinessLevel) {
        this.cleanlinessLevel = cleanlinessLevel;
    }

    /**
     * Get the user's room type preference.
     */
    public String getRoomType() {
        return roomType;
    }

    /**
     * Set the user's room type preference.
     */
    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    /**
     * Get the user's floor preference.
     */
    public String getFloorPreference() {
        return floorPreference;
    }

    /**
     * Set the user's floor preference.
     */
    public void setFloorPreference(String floorPreference) {
        this.floorPreference = floorPreference;
    }

    /**
     * Get the user's priorities.
     */
    public String[] getPriorities() {
        return priorities;
    }

    /**
     * Set the user's priorities.
     */
    public void setPriorities(String[] priorities) {
        this.priorities = priorities;
    }

    /**
     * Get the user's priorities as a comma-separated string.
     */
    public String getPrioritiesAsString() {
        if (priorities == null || priorities.length == 0) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < priorities.length; i++) {
            sb.append(priorities[i]);
            if (i < priorities.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    /**
     * Reset all preferences.
     */
    public void reset() {
        studyHabit = null;
        sleepSchedule = null;
        socialPreference = null;
        cleanlinessLevel = null;
        roomType = null;
        floorPreference = null;
        priorities = null;
    }
}
