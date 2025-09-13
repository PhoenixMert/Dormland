package com.dormland.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import com.dormland.model.Preferences;

/**
 * Test utility to verify Supabase connection and student preferences storage
 * Run this from the terminal to test database connectivity without using the UI
 */
public class TestSupabaseConnection {

    public static void main(String[] args) {
        System.out.println("Starting Supabase connection and preference storage test...");

        try {
            // Create a test database service
            DatabaseService dbService = new DatabaseService();

            // Generate a test student ID
            String testStudentId = "test-" + UUID.randomUUID().toString().substring(0, 8);
            System.out.println("Using test student ID: " + testStudentId);

            // Create test preferences data
            Preferences testPrefs = createTestPreferences();

            // Test the connection and save preferences
            System.out.println("Attempting to save preferences to Supabase...");

            try {
                // Convert Preferences to StudentPreferences using our adapter
                com.dormland.model.StudentPreferences dbPrefs = PreferencesAdapter.toStudentPreferences(testPrefs);
                
                // Call the saveStudentPreferences method and wait for it to complete
                dbService.saveStudentPreferences(testStudentId, dbPrefs).get();
                System.out.println("✅ SUCCESS: Successfully connected to Supabase and saved preferences!");
                System.out.println("Check the student_preferences table in Supabase for student_id: " + testStudentId);
            } catch (InterruptedException | ExecutionException e) {
                System.out.println("❌ ERROR: Failed to save preferences to Supabase:");
                Throwable cause = e.getCause();
                while (cause != null) {
                    System.out.println("  → " + cause.getMessage());
                    cause = cause.getCause();
                }
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.out.println("❌ ERROR: An unexpected error occurred:");
            e.printStackTrace();
        }
    }

    /**
     * Create a test preferences object with sample data
     */
    private static Preferences createTestPreferences() {
        Preferences prefs = new Preferences();

        // Set basic preference values
        prefs.setStudyHabit("Night Owl");
        prefs.setSleepSchedule("Late to bed/late to rise");
        prefs.setSocialPreference("Moderately Social");
        prefs.setCleanlinessLevel("Moderately Clean");
        prefs.setSmokingHabit("Non-smoker");
        prefs.setAlcoholConsumption("Occasional drinker");
        prefs.setMusicPreference("Play music at moderate volume");
        prefs.setGuestFrequency("Host guests occasionally");
        prefs.setTemperaturePreference("Moderate temperature");
        prefs.setRoomType("Double Room (shared)");
        prefs.setFloorPreference("Middle floor");

        // Set hobbies
        List<String> hobbies = new ArrayList<>();
        hobbies.add("Reading");
        hobbies.add("Gaming");
        hobbies.add("Music");
        hobbies.add("Terminal Testing");
        prefs.setHobbies(hobbies);

        return prefs;
    }
}
