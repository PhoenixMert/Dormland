package com.dormland.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import com.dormland.model.MaintenanceReport;
import com.dormland.model.MaintenanceRequest;
import com.dormland.model.Room;
import com.dormland.model.Student;

/**
 * Implementation of the Maintainable service interface
 */
public class MaintenanceService implements Maintainable {

    private static final Logger LOGGER = Logger.getLogger(MaintenanceService.class.getName());
    private static MaintenanceService instance;
    private List<MaintenanceReport> reports = new ArrayList<>(); // For backward compatibility
    private DatabaseService databaseService;

    // Private constructor for singleton pattern
    private MaintenanceService() {
        databaseService = new DatabaseService();
    }

    public static MaintenanceService getInstance() {
        if (instance == null) {
            instance = new MaintenanceService();
        }
        return instance;
    }

    @Override
    public MaintenanceReport submitRequest(Student student, String description, String imagePath) {
        // Generate a unique ID with timestamp and random number
        String reportId = "REQ" + System.currentTimeMillis() + "-" + (int) (Math.random() * 1000);

        // Create a report object for backward compatibility
        MaintenanceReport report = new MaintenanceReport(reportId, student, description, imagePath);
        reports.add(report);
        
        // Create and save a maintenance request to the database
        try {
            MaintenanceRequest dbRequest = new MaintenanceRequest(student.getId(), description, report.getLocation());
            dbRequest.setRequestType(getRequestTypeFromDescription(description));
              // Set room and building information
            if (student.getRoom() != null) {
                Room room = student.getRoom();
                // Use room number as reference since we don't have room ID directly
                dbRequest.setLocation("Room " + room.getRoomNumber());
                
                // Set building name in location
                if (room.getBuilding() != null) {
                    dbRequest.setLocation(room.getBuilding().getName() + " - Room " + room.getRoomNumber());
                }
            }
            
            // Set image URL if provided
            if (imagePath != null && !imagePath.isEmpty()) {
                dbRequest.setImageUrls(new String[]{imagePath});
            }
            
            // Save to database asynchronously
            CompletableFuture<String> future = databaseService.createMaintenanceRequest(dbRequest);            future.thenAccept(requestId -> {
                LOGGER.info("Maintenance request saved to database with ID: " + requestId);
                report.setId(requestId); // Update the report ID with the database ID
            }).exceptionally(ex -> {
                LOGGER.log(Level.SEVERE, "Failed to save maintenance request to database", ex);
                return null;
            });
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating maintenance request", e);
        }
        
        return report;
    }
    
    /**
     * Determine a request type based on the description
     * @param description The maintenance request description
     * @return A categorized request type
     */
    private String getRequestTypeFromDescription(String description) {
        String desc = description.toLowerCase();
        
        if (desc.contains("plumb") || desc.contains("sink") || desc.contains("toilet") || desc.contains("shower") || desc.contains("leak")) {
            return "Plumbing";
        } else if (desc.contains("electric") || desc.contains("light") || desc.contains("power") || desc.contains("outlet")) {
            return "Electrical";
        } else if (desc.contains("heat") || desc.contains("ac") || desc.contains("cold") || desc.contains("hot") || desc.contains("temperature")) {
            return "HVAC";
        } else if (desc.contains("internet") || desc.contains("wifi") || desc.contains("network") || desc.contains("connection")) {
            return "Internet";
        } else if (desc.contains("key") || desc.contains("lock") || desc.contains("door") || desc.contains("window")) {
            return "Security";
        } else if (desc.contains("clean") || desc.contains("trash") || desc.contains("dirty")) {
            return "Cleaning";
        } else if (desc.contains("furniture") || desc.contains("chair") || desc.contains("desk") || desc.contains("bed")) {
            return "Furniture";
        } else {
            return "General";
        }
    }

    @Override
    public List<MaintenanceReport> getStudentReports(Student student) {
        List<MaintenanceReport> result = new ArrayList<>();
        
        if (student == null || student.getId() == null) {
            LOGGER.log(Level.WARNING, "getStudentReports called with null student or student ID.");
            return result; // Return empty list if student or ID is null
        }

        LOGGER.log(Level.INFO, "Fetching reports for student ID: " + student.getId());

        // First add any in-memory reports (for backward compatibility)
        List<MaintenanceReport> memoryReports = reports.stream()
                .filter(report -> report.getReporter().getId().equals(student.getId()))
                .collect(Collectors.toList());
        
        result.addAll(memoryReports);
        if (!memoryReports.isEmpty()) {
            LOGGER.log(Level.INFO, "Added " + memoryReports.size() + " reports from in-memory cache for student ID: " + student.getId());
        }
        
        // Then fetch from the database
        try {
            // Get reports from the database
            CompletableFuture<List<MaintenanceRequest>> future = databaseService.getStudentMaintenanceRequests(student.getId());
            List<MaintenanceRequest> dbRequests = future.get(); // Wait for the result
            
            if (dbRequests != null) {
                LOGGER.log(Level.INFO, "Fetched " + dbRequests.size() + " requests from database for student ID: " + student.getId());
            } else {
                LOGGER.log(Level.WARNING, "Received null dbRequests from databaseService for student ID: " + student.getId());
                // Still proceed, as dbRequests might be an empty list if null is not expected
            }

            // Convert DB requests to maintenance reports
            for (MaintenanceRequest dbRequest : dbRequests) {
                MaintenanceReport report = new MaintenanceReport(
                    dbRequest.getId(),
                    student,
                    dbRequest.getDescription(),
                    dbRequest.getImageUrls() != null && dbRequest.getImageUrls().length > 0 ? dbRequest.getImageUrls()[0] : null,
                    dbRequest.getLocation()
                );
                
                // Set status
                report.setStatus(dbRequest.getStatus());
                  // Add to result if not already present (avoid duplicates)
                if (result.stream().noneMatch(r -> r.getId().equals(report.getId()))) {
                    result.add(report);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching maintenance requests from database for student ID: " + student.getId(), e);
        }
        
        LOGGER.log(Level.INFO, "Returning " + result.size() + " total reports for student ID: " + student.getId());
        return result;
    }

    @Override
    public boolean updateRequestStatus(String reportId, String newStatus) {
        Optional<MaintenanceReport> report = findReportById(reportId);
        if (report.isPresent()) {
            report.get().setStatus(newStatus);

            // Update timestamp to reflect the change
            updateTimestamp(report.get());
            
            // Also update in the database
            try {
                CompletableFuture<Boolean> future = databaseService.updateMaintenanceRequestStatus(reportId, newStatus, null);
                future.thenAccept(success -> {
                    if (success) {
                        LOGGER.info("Updated maintenance request status in database: " + reportId);
                    } else {
                        LOGGER.warning("Failed to update maintenance request status in database: " + reportId);
                    }
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, "Error updating maintenance status in database", ex);
                    return null;
                });
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error updating maintenance request status", e);
            }
            
            return true;
        }
        
        // If not found in memory, try to update directly in the database
        try {
            CompletableFuture<Boolean> future = databaseService.updateMaintenanceRequestStatus(reportId, newStatus, null);
            return future.get(); // Wait for the result
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error updating maintenance request status in database", e);
            return false;
        }
    }

    @Override
    public boolean cancelRequest(String reportId) {
        return updateRequestStatus(reportId, "CANCELLED");
    }

    @Override
    public List<MaintenanceReport> getAllReports() {
        return new ArrayList<>(reports);
    }    private Optional<MaintenanceReport> findReportById(String reportId) {
        return reports.stream()
                .filter(report -> reportId.equals(report.getId()))
                .findFirst();
    }

    private void updateTimestamp(MaintenanceReport report) {
        // Implementation depends on MaintenanceReport, might need a setter for timestamp
        // For now, using reflection to update the timestamp
        try {
            java.lang.reflect.Field timestampField = MaintenanceReport.class.getDeclaredField("timestamp");
            timestampField.setAccessible(true);
            timestampField.set(report, LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("Failed to update timestamp: " + e.getMessage());
        }
    }

    // For testing purposes
    public void addSampleData(Student student) {
        if (reports.isEmpty()) {
            MaintenanceReport report1 = new MaintenanceReport(
                    "REQ" + System.currentTimeMillis() + "-1",
                    student,
                    "Leaking faucet in bathroom",
                    null);

            MaintenanceReport report2 = new MaintenanceReport(
                    "REQ" + System.currentTimeMillis() + "-2",
                    student,
                    "Light bulb replacement needed in study area",
                    null);
            report2.setStatus("PENDING");

            MaintenanceReport report3 = new MaintenanceReport(
                    "REQ" + System.currentTimeMillis() + "-3",
                    student,
                    "Air conditioner not cooling properly",
                    null);
            report3.setStatus("RESOLVED");

            reports.add(report1);
            reports.add(report2);
            reports.add(report3);
        }
    }

    /**
     * Gets all maintenance requests from the database (admin function)
     * 
     * @return List of all maintenance reports from the database
     */
    public List<MaintenanceReport> getAllDatabaseReports() {
        List<MaintenanceReport> result = new ArrayList<>();
        
        try {
            // Get all maintenance requests from the database
            CompletableFuture<List<MaintenanceRequest>> future = databaseService.getAllMaintenanceRequests();
            List<MaintenanceRequest> dbRequests = future.get(); // Wait for the result
            
            // Convert database requests to maintenance reports
            for (MaintenanceRequest dbRequest : dbRequests) {
                // Create a temporary student just for display purposes
                Student student = new Student();
                student.setId(dbRequest.getStudentId());
                
                // Use the student from the request if available
                if (dbRequest.getStudent() != null) {
                    student = dbRequest.getStudent();
                }
                
                MaintenanceReport report = new MaintenanceReport(
                    dbRequest.getId(),
                    student,
                    dbRequest.getDescription(),
                    dbRequest.getImageUrls() != null && dbRequest.getImageUrls().length > 0 ? dbRequest.getImageUrls()[0] : null,
                    dbRequest.getLocation()
                );
                
                // Set status
                report.setStatus(dbRequest.getStatus());
                
                result.add(report);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error fetching all maintenance requests from database", e);
        }
        
        return result;
    }
}
