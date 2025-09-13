package com.dormland.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Simple session management class to handle user login state
 */
public class Session {

    private static Session instance;
    private boolean loggedIn = false;
    private String userId;
    private String userType; // "student", "admin", or "staff"

    // Store user objects for consistent retrieval
    private Map<String, Object> sessionData = new HashMap<>();
    private Map<String, Object> userAttributes = new HashMap<>();
    
    // Store registered users with their credentials (userId -> credentials map)
    // This ensures registered users are remembered even after logout
    private static Map<String, Map<String, Object>> registeredUsers = new HashMap<>();

    private Session() {
        // Private constructor for singleton pattern
        // Add default users
        addDefaultUsers();
    }
    
    private void addDefaultUsers() {
        // Add the demo student account
        Map<String, Object> demoStudent = new HashMap<>();
        demoStudent.put("password", "dormland");
        demoStudent.put("userType", "student");
        demoStudent.put("name", "Demo");
        demoStudent.put("lastName", "Student");
        demoStudent.put("email", "demo.student@example.com");
        registeredUsers.put("student", demoStudent);
        
        // Add the default student with ID 12345678
        Map<String, Object> defaultStudent = new HashMap<>();
        defaultStudent.put("password", "12345678");
        defaultStudent.put("userType", "student");
        defaultStudent.put("name", "John");
        defaultStudent.put("lastName", "Doe");
        defaultStudent.put("email", "john.doe@example.com");
        registeredUsers.put("12345678", defaultStudent);
        
        // Add the admin account
        Map<String, Object> adminUser = new HashMap<>();
        adminUser.put("password", "admin123");
        adminUser.put("userType", "admin");
        registeredUsers.put("admin", adminUser);
        
        // Add the staff account
        Map<String, Object> staffUser = new HashMap<>();
        staffUser.put("password", "dormland");
        staffUser.put("userType", "staff");
        registeredUsers.put("staff", staffUser);
    }

    public static Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public void login(String userId, String userType) {
        this.loggedIn = true;
        this.userId = userId;
        this.userType = userType;
    }

    public void logout() {
        // Save the current user's attributes to the registered users map before logging out
        if (userId != null && !userId.isEmpty()) {
            Map<String, Object> userData = registeredUsers.getOrDefault(userId, new HashMap<>());
            
            // Copy all user attributes to the persistent storage
            for (Map.Entry<String, Object> entry : userAttributes.entrySet()) {
                userData.put(entry.getKey(), entry.getValue());
            }
            
            // Store back the user data
            registeredUsers.put(userId, userData);
        }
        
        // Clear session state
        this.loggedIn = false;
        this.userId = null;
        this.userType = null;
        this.sessionData.clear();
        this.userAttributes.clear();
    }
    
    /**
     * Register a new user in the system
     * 
     * @param userId The user ID
     * @param password The user's password
     * @param userType The user type (student, admin, staff)
     * @param attributes Additional user attributes
     */
    public void registerUser(String userId, String password, String userType, Map<String, Object> attributes) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("password", password);
        userData.put("userType", userType);
        
        // Add all additional attributes
        if (attributes != null) {
            userData.putAll(attributes);
        }
        
        // Save to registered users
        registeredUsers.put(userId, userData);
    }
    
    /**
     * Check if a user exists and the password matches
     * 
     * @param userId The user ID to check
     * @param password The password to verify
     * @return True if credentials are valid
     */
    public boolean validateCredentials(String userId, String password) {
        // Check if user exists
        if (!registeredUsers.containsKey(userId)) {
            return false;
        }
        
        // Get stored credentials
        Map<String, Object> userData = registeredUsers.get(userId);
        String storedPassword = (String) userData.get("password");
        
        // Validate password (in a real app, you would use password hashing)
        return password != null && password.equals(storedPassword);
    }
    
    /**
     * Get user type for a registered user
     * 
     * @param userId The user ID
     * @return The user type, or null if not found
     */
    public String getRegisteredUserType(String userId) {
        if (registeredUsers.containsKey(userId)) {
            return (String) registeredUsers.get(userId).get("userType");
        }
        return null;
    }
    
    /**
     * Get attribute for a registered user
     * 
     * @param userId The user ID
     * @param key The attribute key
     * @return The attribute value, or null if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getRegisteredUserAttribute(String userId, String key) {
        if (registeredUsers.containsKey(userId)) {
            return (T) registeredUsers.get(userId).get(key);
        }
        return null;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserType() {
        return userType;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(userType) || "staff".equalsIgnoreCase(userType);
    }

    /**
     * Store an object in the session
     *
     * @param key The key to store the object under
     * @param value The object to store
     */
    public void setData(String key, Object value) {
        sessionData.put(key, value);
    }

    /**
     * Retrieve an object from the session
     *
     * @param key The key the object is stored under
     * @return The stored object, or null if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getData(String key) {
        return (T) sessionData.get(key);
    }
    
    /**
     * Store an attribute for the current user
     * 
     * @param key The key to store the attribute under
     * @param value The attribute value
     */
    public void setAttribute(String key, Object value) {
        userAttributes.put(key, value);
    }
    
    /**
     * Check if an attribute exists
     * 
     * @param key The key to check
     * @return True if the attribute exists
     */
    public boolean hasAttribute(String key) {
        return userAttributes.containsKey(key);
    }
    
    /**
     * Get a user attribute
     * 
     * @param key The key to get the attribute for
     * @return The attribute value, or null if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String key) {
        return (T) userAttributes.get(key);
    }

    /**
     * Store the current student in the session
     *
     * @param student The student to store
     */
    public void setCurrentStudent(Student student) {
        setData("currentStudent", student);
    }

    /**
     * Get the current student from the session
     *
     * @return The current student, or null if not set
     */
    public Student getCurrentStudent() {
        return getData("currentStudent");
    }
    
    /**
     * Store the current room in the session
     * 
     * @param room The room to store
     */
    public void setCurrentRoom(Room room) {
        setData("currentRoom", room);
    }
    
    /**
     * Get the current room from the session
     * 
     * @return The current room, or null if not set
     */
    public Room getCurrentRoom() {
        return getData("currentRoom");
    }
}
