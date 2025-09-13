package com.dormland.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a floor in a dormitory building
 */
public class Floor {
    private int floorNumber;
    private Dorm dorm;
    private List<Room> rooms;
    
    public Floor(int floorNumber, Dorm dorm) {
        this.floorNumber = floorNumber;
        this.dorm = dorm;
        this.rooms = new ArrayList<>();
    }
    
    // Getters and setters
    public int getFloorNumber() {
        return floorNumber;
    }
    
    public Dorm getDorm() {
        return dorm;
    }
    
    public List<Room> getRooms() {
        return rooms;
    }
    
    public void addRoom(Room room) {
        rooms.add(room);
    }
    
    public void removeRoom(Room room) {
        rooms.remove(room);
    }
    
    /**
     * Get a human-readable name for the floor
     * @return the floor name (e.g., "Floor 1")
     */
    public String getName() {
        return "Floor " + floorNumber;
    }
}