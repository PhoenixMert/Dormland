package com.dormland.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a maintenance request submitted by a student
 */
public class MaintenanceRequest {
    private String id;
    private String studentId;
    private String roomId;
    private String buildingId;
    private String requestType;
    private String description;
    private String location;
    private String status;
    private String priority;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;
    private LocalDate scheduledDate;
    private String assignedTo;
    private String notes;
    private String[] imageUrls;
    
    // Additional transient fields for UI display
    private Student student;
    private Room room;
    private Building building;

    public MaintenanceRequest() {
        // Default constructor
    }    public MaintenanceRequest(String studentId, String requestType, String description, String location) {
        this.studentId = studentId;
        this.requestType = requestType;
        this.description = description;
        this.location = location;
        this.status = "Pending";
        this.priority = "Medium";
        this.submittedAt = LocalDateTime.now();
    }
    
    public MaintenanceRequest(String studentId, String description, String location) {
        this.studentId = studentId;
        this.requestType = "General";
        this.description = description;
        this.location = location;
        this.status = "Pending";
        this.priority = "Medium";
        this.submittedAt = LocalDateTime.now();
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(String buildingId) {
        this.buildingId = buildingId;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String[] getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(String[] imageUrls) {
        this.imageUrls = imageUrls;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }
    
    @Override
    public String toString() {
        return "MaintenanceRequest{" +
                "id='" + id + '\'' +
                ", requestType='" + requestType + '\'' +
                ", status='" + status + '\'' +
                ", submittedAt=" + submittedAt +
                '}';
    }
}
