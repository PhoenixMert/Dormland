// src/main/java/com/dormland/model/MaintenanceReport.java
package com.dormland.model;

import java.time.LocalDateTime;

public class MaintenanceReport {

    private String reportID;
    private Student reporter;
    private String description, imagePath;
    private String status;
    private LocalDateTime timestamp;
    private String location; // Building and room information
    
    public MaintenanceReport(String id, Student reporter, String desc, String img) {
        this.reportID = id;
        this.reporter = reporter;
        this.description = desc;
        this.imagePath = img;
        this.status = "OPEN";
        this.timestamp = LocalDateTime.now();
        
        // Set location from reporter's room if available
        if (reporter != null && reporter.getRoom() != null) {
            Room room = reporter.getRoom();
            String buildingName = room.getBuilding() != null ? room.getBuilding().getName() : "Unknown Building";
            this.location = buildingName + " - Room " + room.getRoomNumber();
        } else {
            this.location = "Unknown Location";
        }
    }
    
    public MaintenanceReport(String id, Student reporter, String desc, String img, String location) {
        this.reportID = id;
        this.reporter = reporter;
        this.description = desc;
        this.imagePath = img;
        this.status = "OPEN";
        this.timestamp = LocalDateTime.now();
        this.location = location;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // getters
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getId() {
        return reportID;
    }

    public void setId(String id) {
        this.reportID = id;
    }

    public Student getReporter() {
        return reporter;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }

    public void setReporter(Student reporter) {
        this.reporter = reporter;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
