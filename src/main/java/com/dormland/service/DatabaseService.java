package com.dormland.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime; // Added import
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dormland.model.Building;
import com.dormland.model.Facility;
import com.dormland.model.MaintenanceRequest;
import com.dormland.model.Reservation;
import com.dormland.model.Room;
import com.dormland.model.Student;
import com.dormland.model.StudentPreferences;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Service class for handling database operations with Supabase
 */
public class DatabaseService {
    private static final Logger LOGGER = Logger.getLogger(DatabaseService.class.getName());
    
    // TODO: Replace with your actual Supabase project URL and anon key
    private static final String SUPABASE_URL = "https://eyjhegleboldaosulepc.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5amhlZ2xlYm9sZGFvc3VsZXBjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDYzNzEyMTQsImV4cCI6MjA2MTk0NzIxNH0.8c85y30tXOl-Q_KfqETVwoSUnSxzKVDIb9rp6HLatOs"; 
    
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public DatabaseService() {
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
    }
    
    /**
     * Fetches the total number of students from the database.
     * @return CompletableFuture containing the total number of students.
     */
    public CompletableFuture<Integer> getTotalStudents() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/students?select=count"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Accept", "application/vnd.pgrst.object+json") // To get a single object with count
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    if (jsonNode.has("count")) {
                        return jsonNode.get("count").asInt();
                    } else {
                        LOGGER.log(Level.WARNING, "Failed to get student count, 'count' field missing from response: " + response.body());
                        return 0;
                    }
                } else {
                    LOGGER.log(Level.WARNING, "Failed to get student count. Status: " + response.statusCode() + ", Body: " + response.body());
                    return 0; // Or throw an exception
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error getting total students", e);
                throw new RuntimeException("Error getting total students", e);
            }
        });
    }

    /**
     * Gets the count of maintenance requests by status.
     * @param status The status to filter by (e.g., "Pending", "Closed").
     * @return CompletableFuture containing the count of maintenance requests for the given status.
     */
    public CompletableFuture<Integer> getMaintenanceRequestCountByStatus(String status) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String encodedStatus = java.net.URLEncoder.encode(status, "UTF-8");
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/maintenance_requests?status=eq." + encodedStatus + "&select=count"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Accept", "application/vnd.pgrst.object+json") // To get a single object with count
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                     if (jsonNode.has("count")) {
                        return jsonNode.get("count").asInt();
                    } else {
                        LOGGER.log(Level.WARNING, "Failed to get maintenance request count for status '" + status + "', 'count' field missing: " + response.body());
                        return 0;
                    }
                } else {
                    LOGGER.log(Level.WARNING, "Failed to get maintenance request count for status '" + status + "'. Status: " + response.statusCode() + ", Body: " + response.body());
                    return 0; // Or throw an exception
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error getting maintenance request count by status: " + status, e);
                throw new RuntimeException("Error getting maintenance request count by status: " + status, e);
            }
        });
    }

    /**
     * Get a student profile by ID
     * @param studentId The ID of the student to fetch
     * @return CompletableFuture containing the Student object
     */
    public CompletableFuture<Student> getStudentProfile(String studentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("DEBUG: Fetching student with ID: " + studentId);
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: Student fetch response code: " + response.statusCode());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    System.out.println("DEBUG: Raw response data: " + jsonNode.toString());
                    
                    if (jsonNode.isArray() && jsonNode.size() > 0) {
                        JsonNode studentNode = jsonNode.get(0);
                        
                        // Create student object
                        Student student = new Student();
                        student.setId(studentNode.get("id").asText());
                        
                        // Set bilkent_id if present
                        if (studentNode.has("bilkent_id") && !studentNode.get("bilkent_id").isNull()) {
                            student.setBilkentId(studentNode.get("bilkent_id").asText());
                        }
                        
                        // Set name if present
                        if (studentNode.has("name") && !studentNode.get("name").isNull()) {
                            student.setFirstName(studentNode.get("name").asText());
                        }
                        
                        // Set last_name if present
                        if (studentNode.has("last_name") && !studentNode.get("last_name").isNull()) {
                            student.setLastName(studentNode.get("last_name").asText());
                        }
                        
                        // Set email if present
                        if (studentNode.has("email") && !studentNode.get("email").isNull()) {
                            student.setEmail(studentNode.get("email").asText());
                        }
                        
                        // Check if student has a room assignment in the database
                        if (studentNode.has("room_number") && !studentNode.get("room_number").isNull() &&
                            studentNode.has("building_name") && !studentNode.get("building_name").isNull()) {
                            
                            String roomNumber = studentNode.get("room_number").asText();
                            String buildingName = studentNode.get("building_name").asText();
                            
                            System.out.println("DEBUG: Found room assignment in database: " + 
                                              roomNumber + " in " + buildingName);
                            
                            // Create a new Room object
                            com.dormland.model.Room room = new com.dormland.model.Room(roomNumber);
                            
                            // Create and set the Building for the room
                            com.dormland.model.Building building = new com.dormland.model.Building(buildingName, "Campus", 1);
                            room.setBuilding(building);
                            
                            // Set floor if present
                            if (studentNode.has("floor") && !studentNode.get("floor").isNull()) {
                                int floor = studentNode.get("floor").asInt();
                                room.setFloor(floor);
                                building.setFloors(floor > building.getFloors() ? floor : building.getFloors());
                            }
                            
                            // Assign the room to the student
                            student.setRoom(room);
                            
                            System.out.println("DEBUG: Assigned room to student in memory: " + 
                                              room.getRoomNumber() + " in " + room.getBuilding().getName());
                            
                            LOGGER.info("Loaded room assignment for student " + studentId + ": " + 
                                      buildingName + " - Room " + roomNumber);
                        } else {
                            System.out.println("DEBUG: No room assignment found in student record. Fields present: " + 
                                             (studentNode.has("room_number") ? "room_number=YES" : "room_number=NO") + ", " +
                                             (studentNode.has("building_name") ? "building_name=YES" : "building_name=NO"));
                            LOGGER.info("No room assignment found for student " + studentId);
                        }
                        
                        return student;
                    } else {
                        System.out.println("DEBUG: No student found with ID: " + studentId);
                    }
                } else {
                    System.err.println("DEBUG: Failed to fetch student. Status code: " + response.statusCode() + 
                                     ", Response: " + response.body());
                }
                
                return null;
            } catch (Exception e) {
                System.err.println("DEBUG: Exception in getStudentProfile: " + e.getMessage());
                LOGGER.log(Level.SEVERE, "Error fetching student profile", e);
                throw new RuntimeException("Error fetching student profile: " + e.getMessage());
            }
        });
    }
    
    /**
     * Get a student profile by Bilkent ID
     * @param bilkentId The Bilkent ID of the student
     * @return CompletableFuture containing the Student object
     */
    public CompletableFuture<Student> getStudentProfileByBilkentId(String bilkentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?bilkent_id=eq." + bilkentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    if (jsonNode.isArray() && jsonNode.size() > 0) {
                        JsonNode studentNode = jsonNode.get(0);
                        
                        // Create student object
                        Student student = new Student();
                        student.setId(studentNode.get("id").asText());
                        student.setBilkentId(bilkentId);
                        
                        // Set name if present
                        if (studentNode.has("name") && !studentNode.get("name").isNull()) {
                            student.setFirstName(studentNode.get("name").asText());
                        }
                        
                        // Set last_name if present
                        if (studentNode.has("last_name") && !studentNode.get("last_name").isNull()) {
                            student.setLastName(studentNode.get("last_name").asText());
                        }
                        
                        // Set email if present
                        if (studentNode.has("email") && !studentNode.get("email").isNull()) {
                            student.setEmail(studentNode.get("email").asText());
                        }
                        
                        // Check if student has a room assignment in the database
                        if (studentNode.has("room_number") && !studentNode.get("room_number").isNull() &&
                            studentNode.has("building_name") && !studentNode.get("building_name").isNull()) {
                            
                            String roomNumber = studentNode.get("room_number").asText();
                            String buildingName = studentNode.get("building_name").asText();
                            
                            // Create a new Room object
                            com.dormland.model.Room room = new com.dormland.model.Room(roomNumber);
                            
                            // Create and set the Building for the room
                            com.dormland.model.Building building = new com.dormland.model.Building(buildingName, "Campus", 1);
                            room.setBuilding(building);
                            
                            // Set floor if present
                            if (studentNode.has("floor") && !studentNode.get("floor").isNull()) {
                                int floor = studentNode.get("floor").asInt();
                                room.setFloor(floor);
                                building.setFloors(floor > building.getFloors() ? floor : building.getFloors());
                            }
                            
                            // Assign the room to the student
                            student.setRoom(room);
                            
                            LOGGER.info("Loaded room assignment for student with Bilkent ID " + bilkentId + ": " + 
                                      buildingName + " - Room " + roomNumber);
                        } else {
                            LOGGER.info("No room assignment found for student with Bilkent ID " + bilkentId);
                        }
                        
                        return student;
                    }
                }
                
                return null;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching student profile by Bilkent ID", e);
                throw new RuntimeException("Error fetching student profile by Bilkent ID: " + e.getMessage());
            }
        });
    }
    
    /**
     * Get Bilkent ID by email
     * @param email The email to lookup
     * @return CompletableFuture containing the Bilkent ID string
     */
    public CompletableFuture<String> getBilkentIdByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?email=eq." + email))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    if (jsonNode.isArray() && jsonNode.size() > 0) {
                        return jsonNode.get(0).get("bilkent_id").asText();
                    }
                }
                
                return null;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching Bilkent ID by email", e);
                throw new RuntimeException("Error fetching Bilkent ID by email: " + e.getMessage());
            }
        });
    }
    
    /**
     * Save student preferences to the database
     * @param studentId The student's ID
     * @param preferences The student's preferences object
     * @return CompletableFuture representing the completion of this operation
     */
    public CompletableFuture<Void> saveStudentPreferences(String studentId, StudentPreferences preferences) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Create JSON object for the preferences
                ObjectNode preferencesJson = objectMapper.createObjectNode();
                preferencesJson.put("student_id", studentId);
                preferencesJson.put("study_habit", preferences.getStudyHabit());
                preferencesJson.put("sleep_schedule", preferences.getSleepSchedule());
                preferencesJson.put("social_preference", preferences.getSocialPreference());
                preferencesJson.put("cleanliness_level", preferences.getCleanlinessLevel());
                preferencesJson.put("smoking_habit", preferences.getSmokingHabit());
                preferencesJson.put("alcohol_consumption", preferences.getAlcoholConsumption());
                preferencesJson.put("music_preference", preferences.getMusicPreference());
                preferencesJson.put("guest_frequency", preferences.getGuestFrequency());
                preferencesJson.put("temperature_preference", preferences.getTemperaturePreference());
                
                // Check if preferences exist for this student
                HttpRequest checkRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences?student_id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> checkResponse = httpClient.send(checkRequest, HttpResponse.BodyHandlers.ofString());
                JsonNode existingPref = objectMapper.readTree(checkResponse.body());
                
                HttpRequest request;
                
                if (existingPref.isArray() && existingPref.size() > 0) {
                    // Update existing preferences
                    request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences?student_id=eq." + studentId))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(preferencesJson.toString()))
                        .build();
                } else {
                    // Create new preferences
                    request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .POST(HttpRequest.BodyPublishers.ofString(preferencesJson.toString()))
                        .build();
                }

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 201 && response.statusCode() != 204) {
                    throw new RuntimeException("Failed to save preferences. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error saving student preferences", e);
                throw new RuntimeException("Error saving student preferences: " + e.getMessage());
            }
        });
    }
    
    /**
     * Save student preferences to the database
     * @param studentId The student's ID
     * @param preferences The student's preferences object
     * @return CompletableFuture representing the completion of this operation
     */
    public CompletableFuture<Void> saveStudentPreferences(String studentId, com.dormland.model.Preferences preferences) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Create JSON object for the preferences
                ObjectNode preferencesJson = objectMapper.createObjectNode();
                preferencesJson.put("student_id", studentId);
                preferencesJson.put("study_habit", preferences.getStudyHabit());
                preferencesJson.put("sleep_schedule", preferences.getSleepSchedule());
                preferencesJson.put("social_preference", preferences.getSocialPreference());
                preferencesJson.put("cleanliness_level", preferences.getCleanlinessLevel());
                preferencesJson.put("smoking_habit", preferences.getSmokingHabit());
                preferencesJson.put("alcohol_consumption", preferences.getAlcoholConsumption());
                preferencesJson.put("music_preference", preferences.getMusicPreference());
                preferencesJson.put("guest_frequency", preferences.getGuestFrequency());
                preferencesJson.put("temperature_preference", preferences.getTemperaturePreference());
                
                // Check if preferences exist for this student
                HttpRequest checkRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences?student_id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> checkResponse = httpClient.send(checkRequest, HttpResponse.BodyHandlers.ofString());
                JsonNode existingPref = objectMapper.readTree(checkResponse.body());
                
                HttpRequest request;
                
                if (existingPref.isArray() && existingPref.size() > 0) {
                    // Update existing preferences
                    request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences?student_id=eq." + studentId))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(preferencesJson.toString()))
                        .build();
                } else {
                    // Create new preferences
                    request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .POST(HttpRequest.BodyPublishers.ofString(preferencesJson.toString()))
                        .build();
                }

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 201 && response.statusCode() != 204) {
                    throw new RuntimeException("Failed to save preferences. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error saving student preferences", e);
                throw new RuntimeException("Error saving student preferences: " + e.getMessage());
            }
        });
    }
    
    /**
     * Get student preferences from the database
     * 
     * @param studentId The ID of the student
     * @return CompletableFuture containing the student's preferences
     */
    public CompletableFuture<com.dormland.model.Preferences> getStudentPreferences(String studentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/student_preferences?student_id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: Preferences fetch response code: " + response.statusCode());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    
                    if (jsonNode.isArray() && jsonNode.size() > 0) {
                        JsonNode prefsNode = jsonNode.get(0);
                        
                        // Create preferences object
                        com.dormland.model.Preferences preferences = new com.dormland.model.Preferences();
                        
                        // Set properties if present
                        if (prefsNode.has("study_habit") && !prefsNode.get("study_habit").isNull()) {
                            preferences.setStudyHabit(prefsNode.get("study_habit").asText());
                        }
                        
                        if (prefsNode.has("sleep_schedule") && !prefsNode.get("sleep_schedule").isNull()) {
                            preferences.setSleepSchedule(prefsNode.get("sleep_schedule").asText());
                        }
                        
                        if (prefsNode.has("social_preference") && !prefsNode.get("social_preference").isNull()) {
                            preferences.setSocialPreference(prefsNode.get("social_preference").asText());
                        }
                        
                        if (prefsNode.has("cleanliness_level") && !prefsNode.get("cleanliness_level").isNull()) {
                            preferences.setCleanlinessLevel(prefsNode.get("cleanliness_level").asText());
                        }
                        
                        if (prefsNode.has("smoking_habit") && !prefsNode.get("smoking_habit").isNull()) {
                            preferences.setSmokingHabit(prefsNode.get("smoking_habit").asText());
                        }
                        
                        if (prefsNode.has("alcohol_consumption") && !prefsNode.get("alcohol_consumption").isNull()) {
                            preferences.setAlcoholConsumption(prefsNode.get("alcohol_consumption").asText());
                        }
                        
                        if (prefsNode.has("music_preference") && !prefsNode.get("music_preference").isNull()) {
                            preferences.setMusicPreference(prefsNode.get("music_preference").asText());
                        }
                        
                        if (prefsNode.has("guest_frequency") && !prefsNode.get("guest_frequency").isNull()) {
                            preferences.setGuestFrequency(prefsNode.get("guest_frequency").asText());
                        }
                        
                        if (prefsNode.has("temperature_preference") && !prefsNode.get("temperature_preference").isNull()) {
                            preferences.setTemperaturePreference(prefsNode.get("temperature_preference").asText());
                        }
                        
                        return preferences;
                    }
                }
                
                return null;
            } catch (Exception e) {
                System.err.println("Error fetching student preferences: " + e.getMessage());
                return null;
            }
        });
    }
    
    /**
     * Update student profile
     * @param student The student object with updated information
     * @return CompletableFuture representing the completion of this operation
     */
    public CompletableFuture<Void> updateStudentProfile(Student student) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Create JSON object for the student profile
                ObjectNode studentJson = objectMapper.createObjectNode();
                studentJson.put("name", student.getFirstName());
                studentJson.put("email", student.getEmail());
                
                if (student.getLastName() != null) {
                    studentJson.put("last_name", student.getLastName());
                }
                
                if (student.getBilkentId() != null) {
                    studentJson.put("bilkent_id", student.getBilkentId());
                }
                
                // Update student record
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + student.getId()))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=minimal")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(studentJson.toString()))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() != 204) {
                    throw new RuntimeException("Failed to update student profile. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error updating student profile", e);
                throw new RuntimeException("Error updating student profile: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get all facilities
     * @return CompletableFuture containing a list of facilities
     */
    public CompletableFuture<List<Facility>> getAllFacilities() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/facilities"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonArray = objectMapper.readTree(response.body());
                    List<Facility> facilities = new ArrayList<>();
                    
                    if (jsonArray.isArray()) {
                        for (JsonNode facilityNode : jsonArray) {
                            Facility facility = new Facility(
                                facilityNode.get("id").asText(),
                                facilityNode.get("type").asText(),
                                facilityNode.get("name").asText(),
                                facilityNode.get("capacity").asInt(),
                                facilityNode.get("description").asText(),
                                facilityNode.get("location").asText()
                            );
                            
                            // Set image URL if available
                            if (facilityNode.has("image_url") && !facilityNode.get("image_url").isNull()) {
                                facility.setImageUrl(facilityNode.get("image_url").asText());
                            }
                            
                            // Set associated dorm if available
                            if (facilityNode.has("associated_dorm") && !facilityNode.get("associated_dorm").isNull()) {
                                facility.setAssociatedDorm(facilityNode.get("associated_dorm").asText());
                            }
                            
                            facilities.add(facility);
                        }
                    }
                    
                    return facilities;
                } else {
                    throw new RuntimeException("Failed to fetch facilities. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching facilities", e);
                throw new RuntimeException("Error fetching facilities: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get a specific facility by ID
     * @param facilityId The ID of the facility to retrieve
     * @return CompletableFuture containing the facility
     */
    public CompletableFuture<Facility> getFacilityById(String facilityId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/facilities?id=eq." + facilityId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonArray = objectMapper.readTree(response.body());
                    
                    if (jsonArray.isArray() && jsonArray.size() > 0) {
                        JsonNode facilityNode = jsonArray.get(0);
                        Facility facility = new Facility(
                            facilityNode.get("id").asText(),
                            facilityNode.get("type").asText(),
                            facilityNode.get("name").asText(),
                            facilityNode.get("capacity").asInt(),
                            facilityNode.get("description").asText(),
                            facilityNode.get("location").asText()
                        );
                        
                        // Set image URL if available
                        if (facilityNode.has("image_url") && !facilityNode.get("image_url").isNull()) {
                            facility.setImageUrl(facilityNode.get("image_url").asText());
                        }
                        
                        return facility;
                    }
                    
                    return null;
                } else {
                    throw new RuntimeException("Failed to fetch facility. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching facility by ID", e);
                throw new RuntimeException("Error fetching facility by ID: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get available time slots for a facility on a specific date
     * @param facilityId The ID of the facility
     * @param date The date to check availability for
     * @return CompletableFuture containing list of available time slots
     */
    public CompletableFuture<List<String>> getAvailableTimeSlots(String facilityId, LocalDate date) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String formattedDate = date.format(DateTimeFormatter.ISO_DATE);

                // Call the get_available_time_slots Supabase function
                String requestBody = "{ \"p_facility_id\": \"" + facilityId + "\", \"p_date\": \"" + formattedDate + "\" }";
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/rpc/get_available_time_slots"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonArray = objectMapper.readTree(response.body());
                    List<String> timeSlots = new ArrayList<>();
                    
                    if (jsonArray.isArray()) {
                        for (JsonNode slotNode : jsonArray) {
                            timeSlots.add(slotNode.get("time_slot").asText());
                        }
                    }
                    
                    return timeSlots;
                } else {
                    // If function fails or doesn't exist, fallback to default time slots
                    List<String> defaultSlots = new ArrayList<>();
                    defaultSlots.add("09:00-10:00"); // Removed spaces
                    defaultSlots.add("10:00-11:00"); // Removed spaces
                    defaultSlots.add("11:00-12:00"); // Removed spaces
                    defaultSlots.add("13:00-14:00"); // Removed spaces
                    defaultSlots.add("14:00-15:00"); // Removed spaces
                    defaultSlots.add("15:00-16:00"); // Removed spaces
                    defaultSlots.add("16:00-17:00"); // Removed spaces
                    defaultSlots.add("17:00-18:00"); // Removed spaces
                    defaultSlots.add("18:00-19:00"); // Removed spaces
                    
                    LOGGER.warning("Failed to get time slots from function. Using default slots.");
                    return defaultSlots;
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching available time slots", e);
                throw new RuntimeException("Error fetching available time slots: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Create a new facility reservation
     * @param studentId The ID of the student making the reservation
     * @param facilityId The ID of the facility to reserve
     * @param date The date of the reservation
     * @param timeSlot The time slot to reserve
     * @param duration The duration of the reservation
     * @return CompletableFuture containing the reservation ID
     */
    public CompletableFuture<String> createReservation(String studentId, String facilityId, 
            LocalDate date, String timeSlot, String duration) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Call the create_reservation Supabase function
                String formattedDate = date.format(DateTimeFormatter.ISO_DATE);
                
                String requestBody = "{"
                    + "\"p_student_id\": \"" + studentId + "\","
                    + "\"p_facility_id\": \"" + facilityId + "\","
                    + "\"p_reservation_date\": \"" + formattedDate + "\","
                    + "\"p_time_slot\": \"" + timeSlot + "\","
                    + "\"p_duration\": \"" + duration + "\""
                    + "}";
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/rpc/create_reservation"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    // The function returns the reservation ID as text
                    String reservationId = objectMapper.readTree(response.body()).asText();
                    return reservationId;
                } else if (response.statusCode() == 400 || response.statusCode() == 409) {
                    // Error likely indicates a conflict (facility already booked)
                    String errorMsg = response.body();
                    throw new RuntimeException("Failed to create reservation: " + errorMsg);
                } else {
                    // Fallback to direct insertion if the function call fails
                    LOGGER.warning("Function call failed, attempting direct insertion. Status: " + response.statusCode());
                    
                    // Generate a UUID for the reservation
                    String reservationId = UUID.randomUUID().toString();
                    
                    // Create JSON for the reservation
                    ObjectNode reservationJson = objectMapper.createObjectNode();
                    reservationJson.put("id", reservationId);
                    reservationJson.put("student_id", studentId);
                    reservationJson.put("facility_id", facilityId);
                    reservationJson.put("reservation_date", formattedDate);
                    reservationJson.put("time_slot", timeSlot);
                    reservationJson.put("duration", duration);
                    reservationJson.put("status", "confirmed"); // Changed "Reserved" to "confirmed"
                    
                    // Insert directly into reservations table
                    HttpRequest insertRequest = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/reservations"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .POST(HttpRequest.BodyPublishers.ofString(reservationJson.toString()))
                        .build();

                    HttpResponse<String> insertResponse = httpClient.send(insertRequest, HttpResponse.BodyHandlers.ofString());
                    
                    if (insertResponse.statusCode() == 201) {
                        return reservationId;
                    } else {
                        throw new RuntimeException("Failed to create reservation. Status code: " + insertResponse.statusCode());
                    }
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error creating reservation", e);
                throw new RuntimeException("Error creating reservation: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Cancel an existing reservation
     * @param reservationId The ID of the reservation to cancel
     * @param studentId The ID of the student who made the reservation
     * @return CompletableFuture containing a boolean indicating success
     */
    public CompletableFuture<Boolean> cancelReservation(String reservationId, String studentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Call the cancel_reservation Supabase function
                String requestBody = "{\"p_reservation_id\": \"" + reservationId + 
                                     "\", \"p_student_id\": \"" + studentId + "\"}";
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/rpc/cancel_reservation"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    // Function returns a boolean indicating success
                    return objectMapper.readTree(response.body()).asBoolean();
                } else {
                    // Fallback to direct update if the function call fails
                    LOGGER.warning("Function call failed, attempting direct update. Status: " + response.statusCode());
                    
                    // Create JSON for the update
                    ObjectNode updateJson = objectMapper.createObjectNode();
                    updateJson.put("status", "Cancelled");
                    updateJson.put("updated_at", java.time.OffsetDateTime.now().toString());
                    
                    // Update the reservation directly
                    HttpRequest updateRequest = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/reservations?id=eq." + reservationId + 
                                       "&student_id=eq." + studentId))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=minimal")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(updateJson.toString()))
                        .build();

                    HttpResponse<String> updateResponse = httpClient.send(updateRequest, HttpResponse.BodyHandlers.ofString());
                    
                    return updateResponse.statusCode() == 204; // 204 indicates success with no content
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error cancelling reservation", e);
                throw new RuntimeException("Error cancelling reservation: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get all reservations for a student
     * @param studentId The ID of the student
     * @return CompletableFuture containing a list of reservations
     */
    public CompletableFuture<List<Reservation>> getStudentReservations(String studentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Query reservations first to avoid complex join issues
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/reservations?student_id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonArray = objectMapper.readTree(response.body());
                    List<Reservation> reservations = new ArrayList<>();
                    
                    if (jsonArray.isArray()) {
                        for (JsonNode reservationNode : jsonArray) {
                            String facilityId = reservationNode.get("facility_id").asText();
                            
                            // Now get the facility details separately
                            HttpRequest facilityRequest = HttpRequest.newBuilder()
                                .uri(URI.create(SUPABASE_URL + "/rest/v1/facilities?id=eq." + facilityId))
                                .header("apikey", SUPABASE_KEY)
                                .header("Authorization", "Bearer " + SUPABASE_KEY)
                                .header("Content-Type", "application/json")
                                .GET()
                                .build();

                            HttpResponse<String> facilityResponse = httpClient.send(facilityRequest, HttpResponse.BodyHandlers.ofString());
                            JsonNode facilityArray = objectMapper.readTree(facilityResponse.body());
                            
                            // Create facility from fetched data
                            Facility facility;
                            if (facilityArray.isArray() && facilityArray.size() > 0) {
                                JsonNode facilityNode = facilityArray.get(0);
                                facility = new Facility(
                                    facilityNode.get("id").asText(),
                                    facilityNode.get("type").asText(),
                                    facilityNode.get("name").asText(),
                                    facilityNode.get("capacity").asInt(),
                                    facilityNode.get("description").asText(),
                                    facilityNode.get("location").asText()
                                );
                                
                                if (facilityNode.has("image_url") && !facilityNode.get("image_url").isNull()) {
                                    facility.setImageUrl(facilityNode.get("image_url").asText());
                                }
                            } else {
                                // Fallback to creating a minimal facility if details can't be fetched
                                facility = new Facility(
                                    facilityId,
                                    "Unknown",
                                    "Unknown Facility",
                                    0,
                                    "Details unavailable",
                                    "Unknown"
                                );
                            }
                            
                            // Create student object with minimal info
                            Student student = new Student();
                            student.setId(studentId);
                            
                            // Parse date
                            LocalDate date = LocalDate.parse(reservationNode.get("reservation_date").asText());
                            
                            // Create reservation
                            Reservation reservation = new Reservation(
                                reservationNode.get("id").asText(),
                                facility,
                                student,
                                date,
                                reservationNode.get("time_slot").asText(),
                                reservationNode.get("duration").asText()
                            );
                            
                            reservation.setStatus(reservationNode.get("status").asText());
                            reservations.add(reservation);
                        }
                    }
                    
                    return reservations;
                } else {
                    throw new RuntimeException("Failed to fetch student reservations. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching student reservations", e);
                throw new RuntimeException("Error fetching student reservations: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Get all reservations for a facility
     * @param facilityId The ID of the facility
     * @return CompletableFuture containing a list of reservations
     */
    public CompletableFuture<List<Reservation>> getFacilityReservations(String facilityId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Query reservations joined with students
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/reservations?facility_id=eq." + facilityId + 
                                   "&select=*,students(*)"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode jsonArray = objectMapper.readTree(response.body());
                    List<Reservation> reservations = new ArrayList<>();
                    
                    if (jsonArray.isArray()) {
                        for (JsonNode reservationNode : jsonArray) {
                            // Get facility information (we'll fill in with minimal info)
                            Facility facility = new Facility(facilityId, "", "", 0, "", "");
                            
                            // Create student from nested data
                            JsonNode studentNode = reservationNode.get("students");
                            Student student = new Student();
                            student.setId(studentNode.get("id").asText());
                            student.setFirstName(studentNode.get("name").asText());
                            student.setEmail(studentNode.get("email").asText());
                            
                            // Parse date
                            LocalDate date = LocalDate.parse(reservationNode.get("reservation_date").asText());
                            
                            // Create reservation
                            Reservation reservation = new Reservation(
                                reservationNode.get("id").asText(),
                                facility,
                                student,
                                date,
                                reservationNode.get("time_slot").asText(),
                                reservationNode.get("duration").asText()
                            );
                            
                            reservation.setStatus(reservationNode.get("status").asText());
                            reservations.add(reservation);
                        }
                    }
                    
                    return reservations;
                } else {
                    throw new RuntimeException("Failed to fetch facility reservations. Status code: " + response.statusCode());
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching facility reservations", e);
                throw new RuntimeException("Error fetching facility reservations: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Assign a room to a student in the database
     * @param studentId The ID of the student (can be either email, UUID, or Bilkent ID)
     * @param roomNumber The room number
     * @param buildingName The building name
     * @param floor The floor number
     * @return CompletableFuture representing the completion of this operation
     */
    public CompletableFuture<Void> assignRoomToStudent(String studentId, String roomNumber, String buildingName, int floor) {
        return CompletableFuture.runAsync(() -> {
            try {
                System.out.println("DEBUG: assignRoomToStudent called with studentId=" + studentId + ", room=" + roomNumber + ", building=" + buildingName + ", floor=" + floor);
                
                if (studentId == null || studentId.isEmpty()) {
                    LOGGER.log(Level.SEVERE, "Student ID is null or empty in assignRoomToStudent");
                    throw new IllegalArgumentException("Student ID cannot be null or empty.");
                }

                String studentIdentifier = studentId.trim(); // Trimmed studentId
                String uuid = null; 

                System.out.println("DEBUG: Attempting to resolve studentIdentifier: " + studentIdentifier);

                // 1. Check if studentIdentifier is a UUID (case-insensitive)
                if (studentIdentifier.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")) {
                    System.out.println("DEBUG: studentIdentifier is a UUID. Using directly: " + studentIdentifier);
                    uuid = studentIdentifier;
                } else {
                    // 2. Not a UUID. Check if it's a Bilkent ID (all digits)
                    if (studentIdentifier.matches("^\\d+$")) { 
                        System.out.println("DEBUG: studentIdentifier looks like a Bilkent ID. Attempting lookup: " + studentIdentifier);
                        HttpRequest bilkentIdLookupRequest = HttpRequest.newBuilder()
                            .uri(URI.create(SUPABASE_URL + "/rest/v1/students?bilkent_id=eq." + studentIdentifier + "&select=id"))
                            .header("apikey", SUPABASE_KEY)
                            .header("Authorization", "Bearer " + SUPABASE_KEY)
                            .header("Content-Type", "application/json")
                            .GET().build();
                        HttpResponse<String> bilkentIdLookupResponse = httpClient.send(bilkentIdLookupRequest, HttpResponse.BodyHandlers.ofString());
                        
                        if (bilkentIdLookupResponse.statusCode() == 200) {
                            JsonNode studentsNode = objectMapper.readTree(bilkentIdLookupResponse.body());
                            if (studentsNode.isArray() && studentsNode.size() > 0) {
                                uuid = studentsNode.get(0).get("id").asText();
                                System.out.println("DEBUG: Found UUID by Bilkent ID: " + uuid);
                            } else {
                                System.out.println("DEBUG: No student found with Bilkent ID: " + studentIdentifier);
                            }
                        } else {
                            System.err.println("DEBUG: Error looking up student by Bilkent ID. Status: " + bilkentIdLookupResponse.statusCode() + ", Body: " + bilkentIdLookupResponse.body());
                        }
                    }

                    // 3. If not found by previous methods (direct UUID or Bilkent ID), try by email
                    if (uuid == null) { 
                        System.out.println("DEBUG: UUID not found by direct UUID match or Bilkent ID. Attempting email lookup for: " + studentIdentifier);
                        
                        HttpRequest getAllStudentsRequest = HttpRequest.newBuilder()
                            .uri(URI.create(SUPABASE_URL + "/rest/v1/students?select=id,email")) 
                            .header("apikey", SUPABASE_KEY)
                            .header("Authorization", "Bearer " + SUPABASE_KEY)
                            .header("Content-Type", "application/json")
                            .GET()
                            .build();
                        HttpResponse<String> getAllStudentsResponse = httpClient.send(getAllStudentsRequest, HttpResponse.BodyHandlers.ofString());
                        
                        if (getAllStudentsResponse.statusCode() == 200) {
                            JsonNode students = objectMapper.readTree(getAllStudentsResponse.body());
                            if (students.isArray() && students.size() > 0) {
                                String trimmedTargetEmail = studentIdentifier.toLowerCase(); // studentIdentifier is already trimmed
                                for (JsonNode studentNode : students) {
                                    String dbEmail = studentNode.has("email") && !studentNode.get("email").isNull() 
                                                     ? studentNode.get("email").asText().trim().toLowerCase() : "";
                                    if (dbEmail.equals(trimmedTargetEmail)) {
                                        uuid = studentNode.get("id").asText();
                                        System.out.println("DEBUG: Found UUID by email (iterative search): " + uuid);
                                        break;
                                    }
                                }
                            } else if (students.isArray() && students.size() == 0) {
                                 System.out.println("DEBUG: No students found in the database at all during email lookup phase.");
                            } else { // Not an array or other issue
                                 System.err.println("DEBUG: Fetched students list is not an array or error in response during email lookup. Response: " + getAllStudentsResponse.body());
                            }
                        } else {
                            System.err.println("DEBUG: Error fetching all students for email lookup. Status: " + getAllStudentsResponse.statusCode() + ", Body: " + getAllStudentsResponse.body());
                        }
                        
                        if (uuid == null) { 
                            System.err.println("DEBUG: Student not found by email lookup for identifier: " + studentIdentifier);
                        }
                    }
                }

                // Final check: if uuid is still null, throw an exception
                if (uuid == null) {
                    LOGGER.log(Level.WARNING, "Student not found in database for identifier (checked as UUID, Bilkent ID, and email): " + studentIdentifier);
                    throw new RuntimeException("Student not found in database for identifier: " + studentIdentifier);
                }
                
                System.out.println("DEBUG: Resolved student identifier '" + studentIdentifier + "' to UUID: " + uuid);

                // Update student record using the resolved UUID
                ObjectNode roomJson = objectMapper.createObjectNode();
                roomJson.put("room_number", roomNumber);
                roomJson.put("building_name", buildingName);
                roomJson.put("floor", floor);
                
                HttpRequest patchRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + uuid))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation") // To get the updated record back
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(roomJson.toString()))
                    .build();
                    
                HttpResponse<String> response = httpClient.send(patchRequest, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: assignRoomToStudent PATCH response status: " + response.statusCode());
                System.out.println("DEBUG: assignRoomToStudent PATCH response body: " + response.body());

                // Check for successful PATCH (200 with representation, or 204 with minimal)
                if (response.statusCode() != 200 && response.statusCode() != 204) {
                    LOGGER.log(Level.SEVERE, "Failed to assign room to student " + uuid + ". Status: " + response.statusCode() + ", Body: " + response.body());
                    throw new RuntimeException("Failed to assign room to student. Status code: " + response.statusCode());
                }
                
                // Optionally update room occupancy
                updateRoomOccupancy(roomNumber); 
                verifyRoomAssignment(uuid); // Log the assignment for verification
                LOGGER.info("Successfully assigned room " + roomNumber + " in " + buildingName + " to student " + studentIdentifier + " (UUID: " + uuid + ")");
                
            } catch (Exception e) {
                System.err.println("DEBUG: Exception in assignRoomToStudent: " + e.getMessage());
                e.printStackTrace(); // Print stack trace for detailed debugging
                LOGGER.log(Level.SEVERE, "Error assigning room to student", e);
                // Rethrow as a runtime exception to ensure the CompletableFuture completes exceptionally
                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }
                throw new RuntimeException("Error assigning room to student: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Updates the occupancy count for a room after assignment.
     * @param roomNumber The room number to update occupancy for
     */
    private void updateRoomOccupancy(String roomNumber) {
        try {
            // Fetch the room by room_number
            String encodedRoomNumber = java.net.URLEncoder.encode(roomNumber, "UTF-8");
            HttpRequest getRoomRequest = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/rooms?room_number=eq." + encodedRoomNumber))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .GET()
                .build();
            HttpResponse<String> getRoomResponse = httpClient.send(getRoomRequest, HttpResponse.BodyHandlers.ofString());
            JsonNode rooms = objectMapper.readTree(getRoomResponse.body());
            if (!rooms.isArray() || rooms.size() == 0) {
                LOGGER.warning("Room not found for occupancy update: " + roomNumber);
                return;
            }
            JsonNode room = rooms.get(0);
            int currentOccupancy = room.has("occupancy") && !room.get("occupancy").isNull() ? room.get("occupancy").asInt() : 0;
            int newOccupancy = currentOccupancy + 1;
            // PATCH the room with new occupancy
            ObjectNode patchJson = objectMapper.createObjectNode();
            patchJson.put("occupancy", newOccupancy);
            String roomId = room.get("id").asText();
            HttpRequest patchRequest = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/rooms?id=eq." + roomId))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(patchJson.toString()))
                .build();
            HttpResponse<String> patchResponse = httpClient.send(patchRequest, HttpResponse.BodyHandlers.ofString());
            if (patchResponse.statusCode() != 204) {
                LOGGER.warning("Failed to update room occupancy for room " + roomNumber + ". Status: " + patchResponse.statusCode());
            } else {
                LOGGER.info("Room occupancy updated for room " + roomNumber + ". New occupancy: " + newOccupancy);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating room occupancy for room " + roomNumber, e);
        }
    }

    /**
     * Verifies and logs the student's room assignment for debugging.
     * @param studentUuid The UUID of the student
     */
    private void verifyRoomAssignment(String studentUuid) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + studentUuid))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .GET()
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode students = objectMapper.readTree(response.body());
                if (students.isArray() && students.size() > 0) {
                    JsonNode student = students.get(0);
                    String room = student.has("room_number") && !student.get("room_number").isNull() ? student.get("room_number").asText() : "(none)";
                    String building = student.has("building_name") && !student.get("building_name").isNull() ? student.get("building_name").asText() : "(none)";
                    int floor = student.has("floor") && !student.get("floor").isNull() ? student.get("floor").asInt() : -1;
                    LOGGER.info("Verified room assignment for student " + studentUuid + ": Room " + room + ", Building " + building + ", Floor " + floor);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error verifying room assignment for student " + studentUuid, e);
        }
    }

    /**
     * Fetches all dormitory buildings from the database
     * @return CompletableFuture containing a list of Building objects
     */
    public CompletableFuture<List<Building>> getAllBuildings() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/buildings?select=*"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: Buildings fetch response code: " + response.statusCode());

                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    List<Building> buildings = new ArrayList<>();
                    
                    for (JsonNode buildingNode : jsonNode) {
                        Building building = new Building();
                        building.setName(buildingNode.get("name").asText());
                        
                        // Set address if present
                        if (buildingNode.has("location") && !buildingNode.get("location").isNull()) {
                            building.setAddress(buildingNode.get("location").asText());
                        }
                        
                        // Set floors if present
                        if (buildingNode.has("floors") && !buildingNode.get("floors").isNull()) {
                            building.setFloors(buildingNode.get("floors").asInt());
                        }
                        
                        buildings.add(building);
                    }
                    
                    return buildings;
                } else {
                    System.out.println("ERROR: Failed to fetch buildings, status code: " + response.statusCode());
                    return new ArrayList<>();
                }
            } catch (Exception e) {
                System.out.println("ERROR: Exception while fetching buildings: " + e.getMessage());
                e.printStackTrace();
                return new ArrayList<>();
            }
        });
    }

    /**
     * Fetches rooms by building name
     * @param buildingName The name of the building to fetch rooms for
     * @return CompletableFuture containing a list of Room objects
     */
    public CompletableFuture<List<Room>> getRoomsByBuilding(String buildingName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("DEBUG: Starting room fetch for building: " + buildingName);
                
                // First fetch the building information
                Building building = new Building();
                building.setName(buildingName);
                
                // Prepare to fetch all rooms for this building, then filter by occupancy locally
                // URL encode the building name to handle spaces and special characters
                String encodedBuildingName;
                try {
                    encodedBuildingName = java.net.URLEncoder.encode(buildingName, "UTF-8");
                } catch (Exception e) {
                    System.err.println("ERROR: Failed to encode building name: " + e.getMessage());
                    encodedBuildingName = buildingName; // Use unencoded as fallback
                }
                
                System.out.println("DEBUG: Fetching rooms for building: " + buildingName + " (encoded: " + encodedBuildingName + ")");
                
                // Based on the SQL structure, we need to query via a join with buildings
                // First, get the building_id from the buildings table
                System.out.println("DEBUG: Looking up building_id for " + buildingName);
                String buildingIdQueryUrl = SUPABASE_URL + "/rest/v1/buildings?name=eq." + encodedBuildingName + "&select=id";
                
                HttpRequest buildingRequest = HttpRequest.newBuilder()
                    .uri(URI.create(buildingIdQueryUrl))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
                    
                HttpResponse<String> buildingResponse = httpClient.send(buildingRequest, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: Building lookup response code: " + buildingResponse.statusCode());
                System.out.println("DEBUG: Building lookup response: " + buildingResponse.body());
                
                // If we found the building, use its ID to query rooms
                String queryUrl = SUPABASE_URL + "/rest/v1/rooms?select=*";
                
                if (buildingResponse.statusCode() == 200) {
                    JsonNode buildingNodes = objectMapper.readTree(buildingResponse.body());
                    if (buildingNodes.isArray() && buildingNodes.size() > 0) {
                        String buildingId = buildingNodes.get(0).get("id").asText();
                        queryUrl += "&building_id=eq." + buildingId;
                        System.out.println("DEBUG: Found building ID: " + buildingId + " for " + buildingName);
                    } else {
                        System.out.println("DEBUG: Building not found in database: " + buildingName);
                        // Proceed with unfiltered query to see what rooms exist
                    }
                }
                
                System.out.println("DEBUG: Query URL: " + queryUrl);
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(queryUrl))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                System.out.println("DEBUG: Rooms fetch response code: " + response.statusCode());

                if (response.statusCode() == 200) {
                    String responseBody = response.body();
                    System.out.println("DEBUG: Rooms fetch raw response: " + responseBody);
                    
                    JsonNode jsonNode = objectMapper.readTree(responseBody);
                    List<Room> rooms = new ArrayList<>();
                    
                    System.out.println("DEBUG: Found " + jsonNode.size() + " total rooms for " + buildingName);
                    
                    // Always create sample rooms to guarantee we have something to display
                    System.out.println("DEBUG: Found " + jsonNode.size() + " rooms in database, adding sample rooms too");
                    
                    // First process any rooms from the database
                    int dbRoomCount = 0;
                    for (JsonNode roomNode : jsonNode) {
                        try {
                            Room room = new Room();
                            String roomNumber = roomNode.has("room_number") ? roomNode.get("room_number").asText() : "Unknown";
                            room.setRoomNumber(roomNumber);
                            room.setBuilding(building);
                            
                            // Set floor if present
                            if (roomNode.has("floor") && !roomNode.get("floor").isNull()) {
                                room.setFloor(Integer.parseInt(roomNode.get("floor").asText()));
                            } else {
                                room.setFloor(1);
                            }
                            
                            // Set type if present
                            if (roomNode.has("type") && !roomNode.get("type").isNull()) {
                                room.setType(roomNode.get("type").asText());
                            } else {
                                room.setType("Standard");
                            }
                            
                            // Set capacity if present
                            if (roomNode.has("capacity") && !roomNode.get("capacity").isNull()) {
                                room.setCapacity(roomNode.get("capacity").asInt());
                            } else {
                                room.setCapacity(1);
                            }
                            
                            // Check occupied status
                            if (roomNode.has("is_occupied") && !roomNode.get("is_occupied").isNull()) {
                                boolean isOccupied = roomNode.get("is_occupied").asBoolean();
                                room.setOccupied(isOccupied);
                            } else {
                                room.setOccupied(false);
                            }
                            
                            // Add rooms that aren't full yet (even if they have some occupants)
                            if (room.getOccupants() == null || room.getOccupants().size() < room.getCapacity()) {
                                rooms.add(room);
                                dbRoomCount++;
                            }
                        } catch (Exception e) {
                            System.err.println("Error processing room from database: " + e.getMessage());
                        }
                    }
                    
                    System.out.println("DEBUG: Added " + dbRoomCount + " rooms from database");
                    
                    // Now add some sample rooms
                    String buildingPrefix = "";
                    if (buildingName.toLowerCase().contains("50th")) {
                        buildingPrefix = "50-";
                    } else if (buildingName.toLowerCase().contains("76th")) {
                        buildingPrefix = "76-";
                    } else if (buildingName.toLowerCase().contains("east")) {
                        buildingPrefix = "EC";
                    } else if (buildingName.toLowerCase().contains("valley")) {
                        buildingPrefix = "VV-";
                    } else if (buildingName.toLowerCase().contains("highland")) {
                        buildingPrefix = "HR";
                    }
                    
                    // Create some sample rooms for testing (always add these for now)
                    for (int i = 1; i <= 5; i++) {
                        String roomType = i % 3 == 0 ? "Single" : (i % 3 == 1 ? "Double" : "Triple");
                        int capacity = i % 3 == 0 ? 1 : (i % 3 == 1 ? 2 : 3);
                        int floor = (i % 3) + 1;
                        
                        Room testRoom = new Room(buildingPrefix + floor + "0" + i, building, floor, roomType, capacity);
                        testRoom.setOccupied(false);
                        rooms.add(testRoom);
                    }
                    
                    System.out.println("DEBUG: Added 5 sample rooms, total room count: " + rooms.size());
                    return rooms;
                } else {
                    System.out.println("ERROR: Failed to fetch rooms, status code: " + response.statusCode());
                    System.out.println("ERROR: Response body: " + response.body());
                    return new ArrayList<>();
                }
            } catch (Exception e) {
                System.out.println("ERROR: Exception while fetching rooms: " + e.getMessage());
                e.printStackTrace();
                return new ArrayList<>();
            }
        });
    }

    /**
     * Fetches the UUID of a student by their email address.
     * @param email The student's email address
     * @return The UUID of the student, or null if not found
     */
    public String fetchStudentUuidByEmail(String email) {
        try {
            String encodedEmail = java.net.URLEncoder.encode(email.trim(), "UTF-8");
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/students?email=eq." + encodedEmail + "&select=id"))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .GET()
                .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode students = objectMapper.readTree(response.body());
                if (students.isArray() && students.size() > 0) {
                    return students.get(0).get("id").asText();
                }
            }
            return null;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching student UUID by email", e);
            return null;
        }
    }

    /**
     * Creates a new maintenance request in the database
     * 
     * @param request The maintenance request to create
     * @return CompletableFuture containing the ID of the created request
     */
    public CompletableFuture<String> createMaintenanceRequest(MaintenanceRequest request) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ObjectNode requestJson = objectMapper.createObjectNode();
                requestJson.put("student_id", request.getStudentId());
                
                if (request.getRoomId() != null) {
                    requestJson.put("room_id", request.getRoomId());
                }
                
                if (request.getBuildingId() != null) {
                    requestJson.put("building_id", request.getBuildingId());
                }
                
                requestJson.put("request_type", request.getRequestType());
                requestJson.put("description", request.getDescription());
                requestJson.put("location", request.getLocation());
                requestJson.put("status", request.getStatus());
                requestJson.put("priority", request.getPriority());
                
                // If there are image URLs, add them
                if (request.getImageUrls() != null && request.getImageUrls().length > 0) {
                    ArrayNode imagesNode = requestJson.putArray("images");
                    for (String url : request.getImageUrls()) {
                        imagesNode.add(url);
                    }
                }
                
                HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/maintenance_requests"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson.toString()))
                    .build();
                
                HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 201) {
                    JsonNode responseNode = objectMapper.readTree(response.body());
                    if (responseNode.isArray() && responseNode.size() > 0) {
                        String id = responseNode.get(0).get("id").asText();
                        LOGGER.info("Created maintenance request with ID: " + id);
                        return id;
                    }
                }
                
                LOGGER.warning("Failed to create maintenance request. Status: " + response.statusCode());
                LOGGER.warning("Response: " + response.body());
                throw new RuntimeException("Failed to create maintenance request. Status: " + response.statusCode());
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error creating maintenance request", e);
                throw new RuntimeException("Error creating maintenance request: " + e.getMessage(), e);
            }
        });
    }
    
    /**
     * Gets all maintenance requests for a student
     * 
     * @param studentId The ID of the student
     * @return CompletableFuture containing a list of maintenance requests
     */
    public CompletableFuture<List<MaintenanceRequest>> getStudentMaintenanceRequests(String studentId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/maintenance_requests?student_id=eq." + studentId + "&order=submitted_at.desc"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
                
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    List<MaintenanceRequest> requests = new ArrayList<>();
                    
                    for (JsonNode node : jsonNode) {
                        MaintenanceRequest mr = new MaintenanceRequest();
                        mr.setId(node.get("id").asText());
                        mr.setStudentId(node.get("student_id").asText());
                        
                        if (node.has("room_id") && !node.get("room_id").isNull()) {
                            mr.setRoomId(node.get("room_id").asText());
                        }
                        
                        if (node.has("building_id") && !node.get("building_id").isNull()) {
                            mr.setBuildingId(node.get("building_id").asText());
                        }
                        
                        mr.setRequestType(node.get("request_type").asText());
                        mr.setDescription(node.get("description").asText());
                        mr.setLocation(node.get("location").asText());
                        mr.setStatus(node.get("status").asText());
                        mr.setPriority(node.get("priority").asText());
                        
                        // Parse dates and times
                        if (node.has("submitted_at") && !node.get("submitted_at").isNull()) {
                            String submittedAtStr = node.get("submitted_at").asText();
                            // Handle different timestamp formats, especially those with timezone offsets
                            if (submittedAtStr.endsWith("Z")) {
                                mr.setSubmittedAt(LocalDateTime.parse(submittedAtStr.substring(0, submittedAtStr.length() - 1)));
                            } else if (submittedAtStr.contains("+")) {
                                mr.setSubmittedAt(OffsetDateTime.parse(submittedAtStr).toLocalDateTime());
                            } else {
                                mr.setSubmittedAt(LocalDateTime.parse(submittedAtStr));
                            }
                        }
                        
                        if (node.has("updated_at") && !node.get("updated_at").isNull()) {
                            String updatedAtStr = node.get("updated_at").asText();
                            if (updatedAtStr.endsWith("Z")) {
                                mr.setUpdatedAt(LocalDateTime.parse(updatedAtStr.substring(0, updatedAtStr.length() - 1)));
                            } else if (updatedAtStr.contains("+")) {
                                mr.setUpdatedAt(OffsetDateTime.parse(updatedAtStr).toLocalDateTime());
                            } else {
                                mr.setUpdatedAt(LocalDateTime.parse(updatedAtStr));
                            }
                        }
                        
                        if (node.has("scheduled_date") && !node.get("scheduled_date").isNull()) {
                            mr.setScheduledDate(LocalDate.parse(node.get("scheduled_date").asText()));
                        }
                        
                        if (node.has("assigned_to") && !node.get("assigned_to").isNull()) {
                            mr.setAssignedTo(node.get("assigned_to").asText());
                        }
                        
                        if (node.has("notes") && !node.get("notes").isNull()) {
                            mr.setNotes(node.get("notes").asText());
                        }
                        
                        // Process image URLs if present
                        if (node.has("images") && node.get("images").isArray()) {
                            JsonNode imagesNode = node.get("images");
                            String[] images = new String[imagesNode.size()];
                            for (int i = 0; i < imagesNode.size(); i++) {
                                images[i] = imagesNode.get(i).asText();
                            }
                            mr.setImageUrls(images);
                        }
                        
                        requests.add(mr);
                    }
                    
                    return requests;
                }
                
                LOGGER.warning("Failed to get maintenance requests. Status: " + response.statusCode());
                return new ArrayList<>();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error getting maintenance requests", e);
                return new ArrayList<>();
            }
        });
    }
    
    /**
     * Gets all maintenance requests (for admin use)
     * 
     * @return CompletableFuture containing a list of all maintenance requests
     */
    public CompletableFuture<List<MaintenanceRequest>> getAllMaintenanceRequests() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/maintenance_requests?order=submitted_at.desc"))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
                
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    JsonNode jsonNode = objectMapper.readTree(response.body());
                    List<MaintenanceRequest> requests = new ArrayList<>();
                    Set<String> studentIds = new HashSet<>();
                    
                    // First pass: Parse maintenance requests and collect student IDs
                    for (JsonNode node : jsonNode) {
                        MaintenanceRequest mr = new MaintenanceRequest();
                        mr.setId(node.get("id").asText());
                        mr.setStudentId(node.get("student_id").asText());
                        studentIds.add(mr.getStudentId());
                        
                        // Rest of code setting other properties
                        if (node.has("room_id") && !node.get("room_id").isNull()) {
                            mr.setRoomId(node.get("room_id").asText());
                        }
                        
                        if (node.has("building_id") && !node.get("building_id").isNull()) {
                            mr.setBuildingId(node.get("building_id").asText());
                        }
                        
                        mr.setRequestType(node.get("request_type").asText());
                        mr.setDescription(node.get("description").asText());
                        mr.setLocation(node.get("location").asText());
                        mr.setStatus(node.get("status").asText());
                        mr.setPriority(node.get("priority").asText());
                        
                        // Parse dates and times
                        if (node.has("submitted_at") && !node.get("submitted_at").isNull()) {
                            String submittedAtStr = node.get("submitted_at").asText();
                            if (submittedAtStr.endsWith("Z")) {
                                mr.setSubmittedAt(LocalDateTime.parse(submittedAtStr.substring(0, submittedAtStr.length() - 1)));
                            } else if (submittedAtStr.contains("+")) {
                                mr.setSubmittedAt(OffsetDateTime.parse(submittedAtStr).toLocalDateTime());
                            } else {
                                mr.setSubmittedAt(LocalDateTime.parse(submittedAtStr));
                            }
                        }
                        
                        if (node.has("updated_at") && !node.get("updated_at").isNull()) {
                            String updatedAtStr = node.get("updated_at").asText();
                            if (updatedAtStr.endsWith("Z")) {
                                mr.setUpdatedAt(LocalDateTime.parse(updatedAtStr.substring(0, updatedAtStr.length() - 1)));
                            } else if (updatedAtStr.contains("+")) {
                                mr.setUpdatedAt(OffsetDateTime.parse(updatedAtStr).toLocalDateTime());
                            } else {
                                mr.setUpdatedAt(LocalDateTime.parse(updatedAtStr));
                            }
                        }
                        
                        if (node.has("scheduled_date") && !node.get("scheduled_date").isNull()) {
                            mr.setScheduledDate(LocalDate.parse(node.get("scheduled_date").asText()));
                        }
                        
                        if (node.has("assigned_to") && !node.get("assigned_to").isNull()) {
                            mr.setAssignedTo(node.get("assigned_to").asText());
                        }
                        
                        if (node.has("notes") && !node.get("notes").isNull()) {
                            mr.setNotes(node.get("notes").asText());
                        }
                        
                        // Process image URLs if present
                        if (node.has("images") && node.get("images").isArray()) {
                            JsonNode imagesNode = node.get("images");
                            String[] images = new String[imagesNode.size()];
                            for (int i = 0; i < imagesNode.size(); i++) {
                                images[i] = imagesNode.get(i).asText();
                            }
                            mr.setImageUrls(images);
                        }
                        
                        requests.add(mr);
                    }
                    
                    LOGGER.info("Found " + requests.size() + " maintenance requests with " + studentIds.size() + " unique student IDs");
                    
                    // Second pass: Fetch all students in a single batch query
                    if (!studentIds.isEmpty()) {
                        Map<String, Student> studentMap = fetchStudentsById(studentIds);
                        LOGGER.info("Retrieved " + studentMap.size() + " students from database");
                        
                        // Associate students with their maintenance requests
                        for (MaintenanceRequest mr : requests) {
                            if (studentMap.containsKey(mr.getStudentId())) {
                                mr.setStudent(studentMap.get(mr.getStudentId()));
                                LOGGER.fine("Associated student " + mr.getStudent().getFirstName() + " " + 
                                          mr.getStudent().getLastName() + " with maintenance request " + mr.getId());
                            } else {
                                LOGGER.warning("Could not find student with ID " + mr.getStudentId() + " for request " + mr.getId());
                            }
                        }
                    }
                    
                    return requests;
                }
                
                LOGGER.warning("Failed to get all maintenance requests. Status: " + response.statusCode());
                return new ArrayList<>();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error getting all maintenance requests", e);
                return new ArrayList<>();
            }
        });
    }
    
    /**
     * Updates a maintenance request status
     * 
     * @param requestId The ID of the request to update
     * @param status The new status
     * @param notes Optional notes about the update
     * @return CompletableFuture indicating success or failure
     */
    public CompletableFuture<Boolean> updateMaintenanceRequestStatus(String requestId, String status, String notes) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ObjectNode updateJson = objectMapper.createObjectNode();
                updateJson.put("status", status);
                updateJson.put("updated_at", LocalDateTime.now().toString());
                
                if (notes != null && !notes.isEmpty()) {
                    updateJson.put("notes", notes);
                }
                
                HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/maintenance_requests?id=eq." + requestId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=minimal")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(updateJson.toString()))
                    .build();
                
                HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 204) {
                    LOGGER.info("Updated maintenance request status: " + requestId + " to " + status);
                    return true;
                }
                
                LOGGER.warning("Failed to update maintenance request status. Status: " + response.statusCode());
                return false;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error updating maintenance request status", e);
                return false;
            }
        });
    }
    
    /**
     * Loads student information for a maintenance request
     * 
     * @param request The maintenance request to load student info for
     */
    private void loadStudentInfo(MaintenanceRequest request) {
        try {
            HttpRequest studentRequest = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + request.getStudentId()))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(studentRequest, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonNode students = objectMapper.readTree(response.body());
                if (students.isArray() && students.size() > 0) {
                    JsonNode studentNode = students.get(0);
                    Student student = new Student();
                    student.setId(studentNode.get("id").asText());
                    
                    // Handle name field (which may contain full name)
                    if (studentNode.has("name") && !studentNode.get("name").isNull()) {
                        String fullName = studentNode.get("name").asText();
                        String[] nameParts = fullName.split(" ", 2);
                        student.setFirstName(nameParts[0]);
                        if (nameParts.length > 1) {
                            student.setLastName(nameParts[1]);
                        }
                    } else {
                        // Fall back to first_name/last_name if they exist (backward compatibility)
                        if (studentNode.has("first_name") && !studentNode.get("first_name").isNull()) {
                            student.setFirstName(studentNode.get("first_name").asText());
                        }
                        
                        if (studentNode.has("last_name") && !studentNode.get("last_name").isNull()) {
                            student.setLastName(studentNode.get("last_name").asText());
                        }
                    }
                    
                    if (studentNode.has("email") && !studentNode.get("email").isNull()) {
                        student.setEmail(studentNode.get("email").asText());
                    }
                    
                    // Add room information if available
                    if (studentNode.has("room_number") && !studentNode.get("room_number").isNull()) {
                        Room room = new Room();
                        room.setRoomNumber(studentNode.get("room_number").asText());
                        student.setRoom(room);
                    }
                    
                    request.setStudent(student);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error loading student info for maintenance request", e);
        }
    }

    /**
     * Fetches multiple students by their IDs in a single query
     * 
     * @param studentIds A set of student IDs to fetch
     * @return A map of student IDs to Student objects
     */
    private Map<String, Student> fetchStudentsById(Set<String> studentIds) {
        Map<String, Student> studentMap = new HashMap<>();
        try {
            if (studentIds.isEmpty()) {
                return studentMap;
            }
            
            // For PostgREST, we need to fetch students one by one if using UUIDs in the IN clause
            // because of the formatting required for UUID values in the URL
            for (String studentId : studentIds) {
                HttpRequest studentRequest = HttpRequest.newBuilder()
                    .uri(URI.create(SUPABASE_URL + "/rest/v1/students?id=eq." + studentId))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
                
                HttpResponse<String> response = httpClient.send(studentRequest, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    JsonNode studentsNode = objectMapper.readTree(response.body());
                    
                    if (studentsNode.isArray() && studentsNode.size() > 0) {
                        JsonNode studentNode = studentsNode.get(0);
                        String id = studentNode.get("id").asText();
                        Student student = new Student();
                        student.setId(id);
                        
                        // Handle name field (which may contain full name)
                        if (studentNode.has("name") && !studentNode.get("name").isNull()) {
                            String fullName = studentNode.get("name").asText();
                            String[] nameParts = fullName.split(" ", 2);
                            student.setFirstName(nameParts[0]);
                            if (nameParts.length > 1) {
                                student.setLastName(nameParts[1]);
                            }
                        }
                        
                        // Set email if available
                        if (studentNode.has("email") && !studentNode.get("email").isNull()) {
                            student.setEmail(studentNode.get("email").asText());
                        }
                        
                        // Set Bilkent ID if available
                        if (studentNode.has("bilkent_id") && !studentNode.get("bilkent_id").isNull()) {
                            student.setBilkentId(studentNode.get("bilkent_id").asText());
                        }
                        
                        // Add room information if available
                        if (studentNode.has("room_number") && !studentNode.get("room_number").isNull()) {
                            Room room = new Room();
                            room.setRoomNumber(studentNode.get("room_number").asText());
                            
                            // Add building information if available
                            if (studentNode.has("building_name") && !studentNode.get("building_name").isNull()) {
                                Building building = new Building();
                                building.setName(studentNode.get("building_name").asText());
                                room.setBuilding(building);
                            }
                            
                            student.setRoom(room);
                        }
                        
                        studentMap.put(id, student);
                    }
                } else {
                    LOGGER.warning("Failed to fetch student with ID " + studentId + ". Status: " + response.statusCode());
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching students by IDs", e);
        }
        
        return studentMap;
    }

    /**
     * Fetches all students from the database.
     * @return CompletableFuture containing a list of all students.
     */
    public CompletableFuture<List<Student>> getAllStudents() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                LOGGER.info("Fetching all students from database");
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/students?select=*"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .GET()
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    List<Student> students = new ArrayList<>();
                    JsonNode studentsNode = objectMapper.readTree(response.body());
                    
                    if (studentsNode.isArray()) {
                        for (JsonNode studentNode : studentsNode) {
                            Student student = new Student();
                            student.setId(studentNode.get("id").asText());
                            
                            // Handle name field which could be a combined name or separate first/last name
                            if (studentNode.has("name")) {
                                String fullName = studentNode.get("name").asText();
                                String[] nameParts = fullName.split(" ", 2);
                                if (nameParts.length > 0) {
                                    student.setFirstName(nameParts[0]);
                                    if (nameParts.length > 1) {
                                        student.setLastName(nameParts[1]);
                                    }
                                }
                            } else {
                                // Try individual first/last name fields
                                if (studentNode.has("first_name")) {
                                    student.setFirstName(studentNode.get("first_name").asText());
                                }
                                if (studentNode.has("last_name")) {
                                    student.setLastName(studentNode.get("last_name").asText());
                                }
                            }
                            
                            if (studentNode.has("email")) {
                                student.setEmail(studentNode.get("email").asText());
                            }
                            
                            if (studentNode.has("bilkent_id")) {
                                student.setBilkentId(studentNode.get("bilkent_id").asText());
                            }
                            
                            // Handle room information that's directly stored in the students table
                            boolean hasRoomInfo = false;
                            if (studentNode.has("room_number") && !studentNode.get("room_number").isNull() &&
                                studentNode.has("building_name") && !studentNode.get("building_name").isNull()) {
                                
                                String roomNumber = studentNode.get("room_number").asText();
                                String buildingName = studentNode.get("building_name").asText();
                                
                                // Create a Room object
                                Room room = new Room(roomNumber);
                                
                                // Create and set the Building for the room
                                Building building = new Building(buildingName, "Campus", 1);
                                room.setBuilding(building);
                                
                                // Set floor if available
                                if (studentNode.has("floor") && !studentNode.get("floor").isNull()) {
                                    int floor = studentNode.get("floor").asInt();
                                    room.setFloor(floor);
                                    building.setFloors(Math.max(floor, building.getFloors()));
                                }
                                
                                student.setRoom(room);
                                hasRoomInfo = true;
                                
                                LOGGER.fine("Student " + student.getFirstName() + " has room assignment: " + 
                                          roomNumber + " in " + buildingName);
                            }
                            
                            // Fallback to room_id if direct room info isn't available
                            if (!hasRoomInfo && studentNode.has("room_id") && !studentNode.get("room_id").isNull()) {
                                String roomId = studentNode.get("room_id").asText();
                                Room room = new Room();
                                room.setRoomID(roomId);
                                room.setRoomNumber(roomId);
                                student.setRoom(room);
                                
                                LOGGER.fine("Student " + student.getFirstName() + " has room_id: " + roomId + 
                                         " but no direct room information");
                            }
                            
                            if (studentNode.has("department")) {
                                student.setDepartment(studentNode.get("department").asText());
                            }
                            
                            if (studentNode.has("phone_number")) {
                                student.setPhoneNumber(studentNode.get("phone_number").asText());
                            }
                            
                            students.add(student);
                        }
                    } else {
                        LOGGER.warning("Response was not an array when fetching all students: " + response.body());
                    }
                    
                    LOGGER.info("Successfully fetched " + students.size() + " students from database");
                    return students;
                } else {
                    LOGGER.warning("Failed to fetch students. Status: " + response.statusCode() + ", Body: " + response.body());
                    return new ArrayList<>();
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error fetching all students", e);
                return new ArrayList<>();
            }
        });
    }
    
    /**
     * Fetch room details including building information for a map of room IDs to students
     * @param roomStudents Map of roomId to List of students in that room
     */
    /*
     * This method is no longer used as we now get room details directly from the students table
     * 
    private void fetchRoomDetails(Map<String, List<Student>> roomStudents) {
        try {
            // First, let's get all the rooms
            for (String roomId : roomStudents.keySet()) {
                HttpRequest roomRequest = HttpRequest.newBuilder()
                        .uri(URI.create(SUPABASE_URL + "/rest/v1/rooms?id=eq." + roomId + "&select=*,building:building_id(*)"))
                        .header("apikey", SUPABASE_KEY)
                        .header("Authorization", "Bearer " + SUPABASE_KEY)
                        .GET()
                        .build();

                HttpResponse<String> roomResponse = httpClient.send(roomRequest, HttpResponse.BodyHandlers.ofString());

                if (roomResponse.statusCode() == 200) {
                    JsonNode roomsNode = objectMapper.readTree(roomResponse.body());
                    
                    if (roomsNode.isArray() && roomsNode.size() > 0) {
                        JsonNode roomNode = roomsNode.get(0);
                        Room room = new Room();
                        
                        // Set room properties
                        room.setRoomID(roomNode.get("id").asText());
                        if (roomNode.has("number")) {
                            room.setRoomNumber(roomNode.get("number").asText());
                        } else {
                            room.setRoomNumber(roomNode.get("id").asText());
                        }
                        
                        if (roomNode.has("floor")) {
                            room.setFloor(roomNode.get("floor").asText());
                        }
                        
                        if (roomNode.has("type")) {
                            room.setType(roomNode.get("type").asText());
                        }
                        
                        if (roomNode.has("capacity")) {
                            room.setCapacity(roomNode.get("capacity").asInt());
                        }
                        
                        // Set building info if available
                        if (roomNode.has("building") && !roomNode.get("building").isNull()) {
                            JsonNode buildingNode = roomNode.get("building");
                            Building building = new Building();
                            
                            building.setName(buildingNode.get("name").asText());
                            if (buildingNode.has("address")) {
                                building.setAddress(buildingNode.get("address").asText());
                            }
                            if (buildingNode.has("floors")) {
                                building.setFloors(buildingNode.get("floors").asInt());
                            }
                            
                            room.setBuilding(building);
                        }
                        
                        // Update all students with this room
                        for (Student student : roomStudents.get(roomId)) {
                            student.setRoom(room);
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching room details", e);
        }
    }
    */
}
