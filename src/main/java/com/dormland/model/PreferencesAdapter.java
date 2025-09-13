package com.dormland.model;

/**
 * Adapter class to convert between Preferences and StudentPreferences objects.
 * This allows for separation between the internal model and the database representation.
 */
public class PreferencesAdapter {

    /**
     * Convert Preferences object to StudentPreferences object for database storage.
     * 
     * @param preferences The internal Preferences object
     * @return StudentPreferences object suitable for database storage
     */
    public static StudentPreferences toStudentPreferences(Preferences preferences) {
        if (preferences == null) {
            return null;
        }
        
        StudentPreferences studentPreferences = new StudentPreferences();
        
        // Copy all properties
        studentPreferences.setQuietFloor(preferences.isQuietFloor());
        studentPreferences.setProximityToFacilities(preferences.getProximityToFacilities());
        studentPreferences.setRoommatePreferences(preferences.getRoommatePreferences());
        studentPreferences.setNotificationsEnabled(preferences.isNotificationsEnabled());
        studentPreferences.setDarkModeEnabled(preferences.isDarkModeEnabled());
        studentPreferences.setEmailAlertsEnabled(preferences.isEmailAlertsEnabled());
        studentPreferences.setLanguage(preferences.getLanguage());
        
        // Lifestyle preferences
        studentPreferences.setStudyHabit(preferences.getStudyHabit());
        studentPreferences.setSleepSchedule(preferences.getSleepSchedule());
        studentPreferences.setSocialPreference(preferences.getSocialPreference());
        studentPreferences.setCleanlinessLevel(preferences.getCleanlinessLevel());
        studentPreferences.setHobbies(preferences.getHobbies());
        studentPreferences.setSmokingHabit(preferences.getSmokingHabit());
        studentPreferences.setAlcoholConsumption(preferences.getAlcoholConsumption());
        studentPreferences.setMusicPreference(preferences.getMusicPreference());
        studentPreferences.setGuestFrequency(preferences.getGuestFrequency());
        studentPreferences.setTemperaturePreference(preferences.getTemperaturePreference());
        
        // Room preferences
        studentPreferences.setRoomType(preferences.getRoomType());
        studentPreferences.setFloorPreference(preferences.getFloorPreference());
        
        return studentPreferences;
    }
    
    /**
     * Convert StudentPreferences object from database to internal Preferences object.
     * 
     * @param studentPreferences The StudentPreferences object from database
     * @return Internal Preferences object
     */
    public static Preferences toPreferences(StudentPreferences studentPreferences) {
        if (studentPreferences == null) {
            return null;
        }
        
        Preferences preferences = new Preferences();
        
        // Copy all properties
        preferences.setQuietFloor(studentPreferences.isQuietFloor());
        preferences.setProximityToFacilities(studentPreferences.getProximityToFacilities());
        preferences.setRoommatePreferences(studentPreferences.getRoommatePreferences());
        preferences.setNotificationsEnabled(studentPreferences.isNotificationsEnabled());
        preferences.setDarkModeEnabled(studentPreferences.isDarkModeEnabled());
        preferences.setEmailAlertsEnabled(studentPreferences.isEmailAlertsEnabled());
        preferences.setLanguage(studentPreferences.getLanguage());
        
        // Lifestyle preferences
        preferences.setStudyHabit(studentPreferences.getStudyHabit());
        preferences.setSleepSchedule(studentPreferences.getSleepSchedule());
        preferences.setSocialPreference(studentPreferences.getSocialPreference());
        preferences.setCleanlinessLevel(studentPreferences.getCleanlinessLevel());
        preferences.setHobbies(studentPreferences.getHobbies());
        preferences.setSmokingHabit(studentPreferences.getSmokingHabit());
        preferences.setAlcoholConsumption(studentPreferences.getAlcoholConsumption());
        preferences.setMusicPreference(studentPreferences.getMusicPreference());
        preferences.setGuestFrequency(studentPreferences.getGuestFrequency());
        preferences.setTemperaturePreference(studentPreferences.getTemperaturePreference());
        
        // Room preferences
        preferences.setRoomType(studentPreferences.getRoomType());
        preferences.setFloorPreference(studentPreferences.getFloorPreference());
        
        return preferences;
    }
}