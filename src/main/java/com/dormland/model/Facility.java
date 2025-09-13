// src/main/java/com/dormland/model/Facility.java
package com.dormland.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Facility {
    private final String id;
    private final String type;
    private String name;
    private final int capacity;
    private String description;
    private String location;
    private String imageUrl;
    private String associatedDorm;
    private List<Reservation> reservations = new ArrayList<>();

    public Facility(String id, String type, String name, int capacity, String description, String location) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.capacity = capacity;
        this.description = description;
        this.location = location;
        this.reservations = new ArrayList<>();
    }
    
    // Constructor that includes associatedDorm
    public Facility(String id, String type, String name, int capacity, String description, String location, String associatedDorm) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.capacity = capacity;
        this.description = description;
        this.location = location;
        this.associatedDorm = associatedDorm;
        this.reservations = new ArrayList<>();
    }

    public boolean isAvailable(LocalDate date, String timeSlot) {
        return reservations.stream()
                .filter(r -> r.getDate().equals(date))
                .filter(r -> r.getStatus().equals("Reserved") || r.getStatus().equals("Active"))
                .noneMatch(r -> r.getTimeSlot().equals(timeSlot));
    }

    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getAssociatedDorm() {
        return associatedDorm;
    }
    
    public void setAssociatedDorm(String associatedDorm) {
        this.associatedDorm = associatedDorm;
    }

    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }
}
