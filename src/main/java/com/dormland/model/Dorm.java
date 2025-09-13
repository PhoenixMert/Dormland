package com.dormland.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a dormitory in the system
 */
public class Dorm {
    private String id;
    private String name;
    private String location;
    private int numberOfFloors;
    private List<Floor> floors;
    
    public Dorm(String id, String name, String location, int numberOfFloors) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.numberOfFloors = numberOfFloors;
        this.floors = new ArrayList<>();
        
        // Initialize floors
        for (int i = 1; i <= numberOfFloors; i++) {
            floors.add(new Floor(i, this));
        }
    }
    
    // Getters and setters
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getLocation() {
        return location;
    }
    
    public int getNumberOfFloors() {
        return numberOfFloors;
    }
    
    public List<Floor> getFloors() {
        return floors;
    }
    
    public Floor getFloor(int floorNumber) {
        for (Floor floor : floors) {
            if (floor.getFloorNumber() == floorNumber) {
                return floor;
            }
        }
        return null;
    }
    
    /**
     * Get a floor by its name (e.g., "Floor 1")
     * @param floorName the name of the floor to find
     * @return the Floor object, or null if not found
     */
    public Floor getFloorByName(String floorName) {
        if (floorName != null && floorName.startsWith("Floor ")) {
            try {
                int floorNumber = Integer.parseInt(floorName.substring(6).trim());
                return getFloor(floorNumber);
            } catch (NumberFormatException e) {
                // If the floor name doesn't contain a valid number
                return null;
            }
        }
        return null;
    }
    
    public void addFloor(Floor floor) {
        floors.add(floor);
    }
}