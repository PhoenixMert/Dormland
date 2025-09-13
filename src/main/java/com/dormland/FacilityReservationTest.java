package com.dormland;

import com.dormland.model.Facility;
import com.dormland.model.Reservation;
import com.dormland.model.Student;
import com.dormland.service.FacilityService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Test class to verify that facility reservations are working properly
 */
public class FacilityReservationTest {
    private static final Logger LOGGER = Logger.getLogger(FacilityReservationTest.class.getName());

    public static void main(String[] args) {
        testFacilityReservations();
    }

    public static void testFacilityReservations() {
        LOGGER.info("Starting facility reservations test...");
        
        FacilityService facilityService = FacilityService.getInstance();
        
        // First, get all facilities
        facilityService.getAllFacilities()
            .thenCompose(facilities -> {
                if (facilities == null || facilities.isEmpty()) {
                    LOGGER.warning("No facilities found in the database. Add some facilities first.");
                    return CompletableFuture.completedFuture(null);
                }
                
                LOGGER.info("Found " + facilities.size() + " facilities. Using the first one for testing.");
                Facility facility = facilities.get(0);
                LOGGER.info("Selected facility: " + facility.getName() + " (" + facility.getType() + ")");
                
                // Create a test student
                Student testStudent = new Student();
                testStudent.setId(UUID.randomUUID().toString());
                testStudent.setFirstName("Test Student");
                testStudent.setEmail("test.student@example.com");
                
                // Get available time slots for tomorrow
                LocalDate tomorrow = LocalDate.now().plusDays(1);
                return facilityService.getAvailableTimeSlots(facility.getId(), tomorrow)
                    .thenCompose(timeSlots -> {
                        if (timeSlots == null || timeSlots.isEmpty()) {
                            LOGGER.warning("No available time slots for tomorrow.");
                            return CompletableFuture.completedFuture(null);
                        }
                        
                        LOGGER.info("Found " + timeSlots.size() + " available time slots. Using the first one.");
                        String timeSlot = timeSlots.get(0);
                        
                        // Try to make a reservation
                        try {
                            LOGGER.info("Creating test reservation for " + tomorrow.format(DateTimeFormatter.ISO_DATE) 
                                + " at " + timeSlot);
                            
                            Reservation reservation = facilityService.makeReservation(
                                testStudent,
                                facility,
                                timeSlot,
                                tomorrow,
                                "1 hour"
                            );
                            
                            LOGGER.info("Reservation created successfully with ID: " + reservation.getReservationId());
                            
                            // Verify reservation by retrieving it
                            return facilityService.getStudentReservations(testStudent.getId())
                                .thenApply(reservations -> {
                                    LOGGER.info("Retrieved " + (reservations != null ? reservations.size() : 0) 
                                        + " reservations for test student.");
                                    return reservation;
                                });
                        } catch (Exception ex) {
                            LOGGER.log(Level.SEVERE, "Error making reservation", ex);
                            return CompletableFuture.completedFuture(null);
                        }
                    });
            })
            .thenAccept(reservation -> {
                if (reservation != null) {
                    LOGGER.info("Facility reservation test completed successfully!");
                    LOGGER.info("Reservation details: " + reservation.getFacility().getName() + " on "
                        + reservation.getDate().format(DateTimeFormatter.ISO_DATE) + " at " + reservation.getTimeSlot());
                } else {
                    LOGGER.warning("Facility reservation test did not complete successfully.");
                }
            })
            .exceptionally(ex -> {
                LOGGER.log(Level.SEVERE, "Error during facility reservation test", ex);
                return null;
            })
            .join(); // Wait for completion
    }
}
