// src/main/java/com/dormland/model/Profile.java
package com.dormland.model;

import java.util.HashMap;
import java.util.Map;

public class Profile {
    private String bio;
    private Map<String,String> lifestylePreferences = new HashMap<>();
    private double rating;

    public void updateBio(String bio) { this.bio = bio; }
    public void updateLifestylePreferences(Map<String,String> prefs) {
        this.lifestylePreferences = prefs;
    }
    public void updateRating(double rating) { this.rating = rating; }

    public String getBio() { return bio; }
    public double getRating() { return rating; }
    public Map<String,String> getLifestylePreferences() { return lifestylePreferences; }
}
