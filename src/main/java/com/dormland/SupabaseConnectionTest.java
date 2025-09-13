package com.dormland;

import com.dormland.model.Facility;
import com.dormland.service.FacilityService;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Simple test class to verify Supabase connection and facility loading
 */
public class SupabaseConnectionTest {
    private static final Logger LOGGER = Logger.getLogger(SupabaseConnectionTest.class.getName());
    
    public static void main(String[] args) {
        testFacilityConnection();
    }
    
    public static void testFacilityConnection() {
        LOGGER.info("Testing Supabase connection for facilities...");
        
        FacilityService facilityService = FacilityService.getInstance();
        
        // Get all facilities
        CompletableFuture<List<Facility>> facilitiesFuture = facilityService.getAllFacilities();
        
        facilitiesFuture.thenAccept(facilities -> {
            if (facilities == null || facilities.isEmpty()) {
                LOGGER.info("Connection successful but no facilities found. You may need to add facilities to your database.");
            } else {
                LOGGER.info("Connection successful! Found " + facilities.size() + " facilities:");
                
                for (Facility facility : facilities) {
                    LOGGER.info(String.format("Facility: %s, Type: %s, Location: %s", 
                        facility.getName(), facility.getType(), facility.getLocation()));
                }
            }
        }).exceptionally(ex -> {
            LOGGER.log(Level.SEVERE, "Connection test failed", ex);
            return null;
        }).join(); // Wait for completion
        
        LOGGER.info("Test complete.");
    }
}