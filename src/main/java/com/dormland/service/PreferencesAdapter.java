package com.dormland.service;

import com.dormland.model.Preferences;
import com.dormland.model.StudentPreferences;

/**
 * Adapter class to convert between Preferences and StudentPreferences
 */
public class PreferencesAdapter {
    
    /**
     * Convert from Preferences to StudentPreferences
     * @param preferences The source Preferences object
     * @return A new StudentPreferences object with copied values
     */
    public static StudentPreferences toStudentPreferences(Preferences preferences) {
        if (preferences == null) {
            return null;
        }
        
        StudentPreferences studentPrefs = new StudentPreferences();
        
        // Copy all relevant fields
        studentPrefs.setStudyHabit(preferences.getStudyHabit());
        studentPrefs.setSleepSchedule(preferences.getSleepSchedule());
        studentPrefs.setSocialPreference(preferences.getSocialPreference());
        studentPrefs.setCleanlinessLevel(preferences.getCleanlinessLevel());
        studentPrefs.setSmokingHabit(preferences.getSmokingHabit());
        studentPrefs.setAlcoholConsumption(preferences.getAlcoholConsumption());
        studentPrefs.setMusicPreference(preferences.getMusicPreference());
        studentPrefs.setGuestFrequency(preferences.getGuestFrequency());
        studentPrefs.setTemperaturePreference(preferences.getTemperaturePreference());
        studentPrefs.setRoomType(preferences.getRoomType());
        studentPrefs.setFloorPreference(preferences.getFloorPreference());
        studentPrefs.setRoommatePreferences(preferences.getRoommatePreferences());
        
        return studentPrefs;
    }
    
    /**
     * Convert from StudentPreferences to Preferences
     * @param studentPreferences The source StudentPreferences object
     * @return A new Preferences object with copied values
     */
    public static Preferences toPreferences(StudentPreferences studentPreferences) {
        if (studentPreferences == null) {
            return null;
        }
        
        Preferences preferences = new Preferences();
        
        // Copy all relevant fields
        preferences.setStudyHabit(studentPreferences.getStudyHabit());
        preferences.setSleepSchedule(studentPreferences.getSleepSchedule());
        preferences.setSocialPreference(studentPreferences.getSocialPreference());
        preferences.setCleanlinessLevel(studentPreferences.getCleanlinessLevel());
        preferences.setSmokingHabit(studentPreferences.getSmokingHabit());
        preferences.setAlcoholConsumption(studentPreferences.getAlcoholConsumption());
        preferences.setMusicPreference(studentPreferences.getMusicPreference());
        preferences.setGuestFrequency(studentPreferences.getGuestFrequency());
        preferences.setTemperaturePreference(studentPreferences.getTemperaturePreference());
        preferences.setRoomType(studentPreferences.getRoomType());
        preferences.setFloorPreference(studentPreferences.getFloorPreference());
        preferences.setRoommatePreferences(studentPreferences.getRoommatePreferences());
        
        return preferences;
    }
}