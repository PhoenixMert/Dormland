package com.dormland.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service for authenticating with Supabase using REST API
 */
public class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    // Updated Supabase URL and anon key with correct credentials
    private static final String SUPABASE_URL = "https://eyjhegleboldaosulepc.supabase.co";
    private static final String ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5amhlZ2xlYm9sZGFvc3VsZXBjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDYzNzEyMTQsImV4cCI6MjA2MTk0NzIxNH0.8c85y30tXOl-Q_KfqETVwoSUnSxzKVDIb9rp6HLatOs";

    // Some debug info to help troubleshoot
    static {
        LOGGER.info("Initializing AuthService with URL: " + SUPABASE_URL);
        // Don't log the full key for security reasons
        LOGGER.info("Using API key starting with: " + (ANON_KEY.length() > 10 ? ANON_KEY.substring(0, 10) + "..." : "invalid key"));
    }

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private static AuthSession currentSession = null;

    /**
     * Sign in a user with email and password
     */
    public static AuthSession signIn(String email, String password) throws Exception {
        LOGGER.info("Attempting to sign in user: " + email);

        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/auth/v1/token?grant_type=password"))
                .header("apikey", ANON_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        // Log the response status code and parts of the body for debugging
        LOGGER.info("Login response status: " + response.statusCode());

        if (response.statusCode() != 200) {
            LOGGER.log(Level.SEVERE, "Login failed: " + response.body());
            throw new RuntimeException("Login failed: " + response.body());
        }

        JsonNode json = MAPPER.readTree(response.body());

        // For debugging - print structure but omit sensitive values
        LOGGER.info("Login response contains keys: " + json.fieldNames());

        // Handle different response formats - safely access fields
        String accessToken = null;
        String refreshToken = null;
        String userId = null;
        String userEmail = null;

        // Check if the expected fields exist before accessing them
        if (json.has("access_token")) {
            accessToken = json.get("access_token").asText();
        } else {
            LOGGER.warning("Response does not contain access_token");
        }

        if (json.has("refresh_token")) {
            refreshToken = json.get("refresh_token").asText();
        } else {
            LOGGER.warning("Response does not contain refresh_token");
        }

        // Safely navigate nested JSON fields
        if (json.has("user")) {
            JsonNode user = json.get("user");
            if (user != null && user.has("id")) {
                userId = user.get("id").asText();
            } else {
                LOGGER.warning("User object does not contain id");
            }

            if (user != null && user.has("email")) {
                userEmail = user.get("email").asText();
            } else {
                LOGGER.warning("User object does not contain email");
            }
        } else {
            LOGGER.warning("Response does not contain user object");
        }

        // If email is not in the response, use the one provided for login
        if (userEmail == null) {
            userEmail = email;
            LOGGER.info("Using provided email as userEmail is null");
        }

        if (userId == null) {
            // This should rarely happen in a successful login, but just in case
            userId = "unknown_" + java.util.UUID.randomUUID().toString();
            LOGGER.warning("Generated placeholder userId: " + userId);
        }

        AuthSession session = new AuthSession(
                accessToken,
                refreshToken,
                userId,
                userEmail
        );

        currentSession = session;
        LOGGER.info("User signed in successfully: " + session.email);

        return session;
    }

    /**
     * Sign up a new user
     */
    public static AuthSession signUp(String email, String password, String name, String bilkentId) throws Exception {
        LOGGER.info("Attempting to sign up user: " + email);

        String metadata = String.format("{\"name\":\"%s\",\"bilkent_id\":\"%s\"}", name, bilkentId);
        String body = String.format(
                "{\"email\":\"%s\",\"password\":\"%s\",\"data\":%s}",
                email, password, metadata
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/auth/v1/signup"))
                .header("apikey", ANON_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        // Log the response status code and body for debugging
        LOGGER.info("Signup response status: " + response.statusCode());
        LOGGER.info("Signup response body: " + response.body());

        if (response.statusCode() != 200) {
            LOGGER.log(Level.SEVERE, "Signup failed: " + response.body());
            throw new RuntimeException("Signup failed: " + response.body());
        }

        JsonNode json = MAPPER.readTree(response.body());

        // For debugging - print the structure of the JSON response
        LOGGER.info("Response JSON structure: " + json.toString());

        // Handle different response formats - Supabase may have different response structures
        // based on whether email confirmation is required or not
        String accessToken = null;
        String refreshToken = null;
        String userId = null;
        String userEmail = null;

        // Check if the expected fields exist before accessing them
        if (json.has("access_token")) {
            accessToken = json.get("access_token").asText();
        } else {
            LOGGER.warning("Response does not contain access_token");
        }

        if (json.has("refresh_token")) {
            refreshToken = json.get("refresh_token").asText();
        } else {
            LOGGER.warning("Response does not contain refresh_token");
        }

        // Safely navigate nested JSON fields
        if (json.has("user")) {
            JsonNode user = json.get("user");
            if (user != null && user.has("id")) {
                userId = user.get("id").asText();
            } else {
                LOGGER.warning("User object does not contain id");
            }

            if (user != null && user.has("email")) {
                userEmail = user.get("email").asText();
            } else {
                LOGGER.warning("User object does not contain email");
            }
        } else {
            LOGGER.warning("Response does not contain user object");
        }

        // If email confirmation is required, Supabase may not return tokens immediately
        // In that case, we can use the provided email
        if (userEmail == null) {
            userEmail = email;
            LOGGER.info("Using provided email as userEmail is null");
        }

        if (userId == null) {
            // Generate a temporary ID until we can get the real one upon confirmation/login
            userId = "pending_" + java.util.UUID.randomUUID().toString();
            LOGGER.info("Generated temporary userId: " + userId);
        }

        AuthSession session = new AuthSession(
                accessToken,
                refreshToken,
                userId,
                userEmail
        );

        currentSession = session;
        LOGGER.info("User registration process initiated for: " + session.email);

        return session;
    }

    /**
     * Get the current authenticated session
     */
    public static AuthSession getCurrentSession() {
        return currentSession;
    }

    /**
     * Sign out the current user
     */
    public static void signOut() {
        currentSession = null;
        LOGGER.info("User signed out");
    }

    /**
     * Class representing an authenticated session
     */
    public static class AuthSession {

        public final String accessToken;
        public final String refreshToken;
        public final String userId;
        public final String email;

        public AuthSession(String accessToken, String refreshToken, String userId, String email) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.userId = userId;
            this.email = email;
        }
    }
}
