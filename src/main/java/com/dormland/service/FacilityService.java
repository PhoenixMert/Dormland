package com.dormland.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.dormland.model.Facility;
import com.dormland.model.Reservation;
import com.dormland.model.Student;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Service for managing facility operations and reservations.
 * Implements the Reservable interface for reservation operations.
 */
public class FacilityService implements Reservable {
    private static final Logger LOGGER = Logger.getLogger(FacilityService.class.getName());
    private static FacilityService instance;
    private final DatabaseService dbService;
    private static final String SUPABASE_URL = "https://eyjhegleboldaosulepc.supabase.co";
    private static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV5amhlZ2xlYm9sZGFvc3VsZXBjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDYzNzEyMTQsImV4cCI6MjA2MTk0NzIxNH0.8c85y30tXOl-Q_KfqETVwoSUnSxzKVDIb9rp6HLatOs";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // Private constructor for singleton pattern
    private FacilityService() {
        dbService = new DatabaseService();
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
    }

    /**
     * Get the singleton instance of FacilityService
     * @return The FacilityService instance
     */
    public static FacilityService getInstance() {
        if (instance == null) {
            instance = new FacilityService();
        }
        return instance;
    }

    /**
     * Get all facilities from the database
     * @return CompletableFuture containing a list of facilities
     */
    public CompletableFuture<List<Facility>> getAllFacilities() {
        return dbService.getAllFacilities();
    }

    /**
     * Get a specific facility by ID
     * @param facilityId The ID of the facility to retrieve
     * @return CompletableFuture containing the requested facility
     */
    public CompletableFuture<Facility> getFacilityById(String facilityId) {
        return dbService.getFacilityById(facilityId);
    }

    /**
     * Get available time slots for a facility on a specific date
     * @param facilityId The ID of the facility
     * @param date The date to check availability for
     * @return CompletableFuture containing list of available time slots
     */
    public CompletableFuture<List<String>> getAvailableTimeSlots(String facilityId, LocalDate date) {
        return dbService.getAvailableTimeSlots(facilityId, date);
    }

    /**
     * Make a facility reservation
     * @param student The student making the reservation
     * @param facility The facility to reserve
     * @param timeSlot The time slot to reserve (e.g., "09:00 - 10:00")
     * @param date The date of the reservation
     * @param duration The duration of the reservation (e.g., "1 hour")
     * @return The created reservation
     */
    @Override
    public Reservation makeReservation(Student student, Facility facility, String timeSlot, LocalDate date, String duration) {
        try {
            // Create local reservation object
            Reservation reservation = new Reservation(student, facility, date, timeSlot, duration);

            // Save to database
            String reservationId = dbService.createReservation(
                student.getId(),
                facility.getId(),
                date,
                timeSlot,
                duration
            ).get(); // Block to get ID

            // Update the local object with the DB-generated ID
            reservation.setReservationId(reservationId);

            // Add to facility's local cache
            facility.addReservation(reservation);

            return reservation;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to make reservation", e);
            throw new RuntimeException("Failed to create reservation: " + e.getMessage(), e);
        }
    }

    /**
     * Cancel an existing reservation
     * @param reservationId The ID of the reservation to cancel
     * @param studentId The ID of the student who made the reservation
     * @return true if cancellation was successful
     */
    @Override
    public boolean cancelReservation(String reservationId, String studentId) {
        try {
            // Try direct update first, which is more reliable than function call
            // Create JSON for the update
            ObjectNode updateJson = objectMapper.createObjectNode();
            updateJson.put("status", "Cancelled");
            updateJson.put("updated_at", java.time.OffsetDateTime.now().toString());

            // Update the reservation directly
            HttpRequest updateRequest = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/reservations?id=eq." + reservationId))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=minimal")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(updateJson.toString()))
                .build();

            HttpResponse<String> updateResponse = httpClient.send(updateRequest, HttpResponse.BodyHandlers.ofString());

            if (updateResponse.statusCode() == 204) {
                LOGGER.info("Successfully cancelled reservation: " + reservationId);
                return true;
            } else {
                LOGGER.warning("Direct update failed with status: " + updateResponse.statusCode() + ", response: " + updateResponse.body());

                // Try using the function call as fallback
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
                    return objectMapper.readTree(response.body()).asBoolean();
                }

                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error cancelling reservation", e);
            throw new RuntimeException("Error cancelling reservation: " + e.getMessage(), e);
        }
    }

    /**
     * Get all reservations for a student
     * @param studentId The ID of the student
     * @return CompletableFuture containing list of the student's reservations
     */
    public CompletableFuture<List<Reservation>> getStudentReservations(String studentId) {
        return dbService.getStudentReservations(studentId);
    }

    /**
     * Get all reservations for a facility
     * @param facilityId The ID of the facility
     * @return CompletableFuture containing list of the facility's reservations
     */
    public CompletableFuture<List<Reservation>> getFacilityReservations(String facilityId) {
        return dbService.getFacilityReservations(facilityId);
    }
}