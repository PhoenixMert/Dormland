// src/main/java/com/dormland/model/Room.java
package com.dormland.model;

import java.util.ArrayList;
import java.util.List;

public class Room {

    private String roomID;
    private Building building;
    private int floor;
    private String type;
    private boolean isQuietFloor;
    private boolean isOccupied;
    private List<Student> occupants = new ArrayList<>();
    private List<String> features = new ArrayList<>();
    private List<String> facilities = new ArrayList<>();
    private int capacity;

    public Room(String roomID, Building building, int floor, String type, int capacity) {
        this.roomID = roomID;
        this.building = building;
        this.floor = floor;
        this.type = type;
        this.capacity = capacity;
        this.isOccupied = false;

        // Add default facilities
        this.facilities.add("Wi-Fi");
        this.facilities.add("Desk");
        this.facilities.add("Wardrobe");

        if (type.equals("Triple") || type.equals("Quad")) {
            this.facilities.add("Mini-fridge");
        }
    }

    /**
     * Constructor for creating a room with just a room number
     *
     * @param roomID the room identifier
     */
    public Room(String roomID) {
        this.roomID = roomID;
        this.floor = 1;
        this.type = "Standard";
        this.capacity = 1;
        this.isOccupied = false;

        // Add default facilities
        this.facilities.add("Wi-Fi");
        this.facilities.add("Desk");
        this.facilities.add("Wardrobe");
    }

    /**
     * Constructor for creating a room with a room number and building
     *
     * @param roomID the room identifier
     * @param building the building this room is in
     */
    public Room(String roomID, Building building) {
        this(roomID);
        this.building = building;
    }

    // Default constructor for database operations
    public Room() {
        this.roomID = "";
        this.floor = 1;
        this.type = "Standard";
        this.capacity = 1;
        this.isOccupied = false;
        this.occupants = new ArrayList<>();
        this.features = new ArrayList<>();
        this.facilities = new ArrayList<>();

        // Add default facilities
        this.facilities.add("Wi-Fi");
        this.facilities.add("Desk");
        this.facilities.add("Wardrobe");
    }

    public boolean isAvailable() {
        return !isOccupied;
    }

    /**
     * Checks if the room is at full capacity
     *
     * @return true if the room has reached its capacity
     */
    public boolean isFull() {
        return occupants.size() >= capacity;
    }

    /**
     * Gets the current number of students assigned to this room
     *
     * @return the current occupancy count
     */
    public int getCurrentOccupancy() {
        return occupants.size();
    }

    public void addOccupant(Student s) {
        occupants.add(s);
        isOccupied = true;
    }

    public void removeOccupant(Student s) {
        occupants.remove(s);
        isOccupied = !occupants.isEmpty();
    }

    /**
     * Gets the facilities available in this room
     *
     * @return a list of facility strings
     */
    public List<String> getFacilities() {
        return facilities;
    }

    /**
     * Adds a new facility to the room
     *
     * @param facility the facility to add
     */
    public void addFacility(String facility) {
        facilities.add(facility);
    }

    // getters...
    public String getRoomID() {
        return roomID;
    }

    public String getType() {
        return type;
    }

    public int getFloor() {
        return floor;
    }

    public List<Student> getOccupants() {
        return occupants;
    }

    public Building getBuilding() {
        return building;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }

    public String getRoomNumber() {
        return roomID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomID = roomNumber;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    // Overload for string parameter to handle database string conversion
    public void setFloor(String floor) {
        try {
            this.floor = Integer.parseInt(floor);
        } catch (NumberFormatException e) {
            this.floor = 1; // Default to 1st floor if parsing fails
        }
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setQuietFloor(boolean quietFloor) {
        isQuietFloor = quietFloor;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public void setFacilities(List<String> facilities) {
        this.facilities = facilities;
    }

    public void setOccupants(List<Student> occupants) {
        this.occupants = occupants;
    }

    // Added for database compatibility
    public String getWing() {
        // Parse wing information from room ID if available
        if (roomID != null && roomID.length() > 1) {
            return roomID.substring(0, 1); // Assuming first character is wing identifier
        }
        return "A"; // Default wing
    }

    public void setWing(String wing) {
        // Wing is typically part of the room ID, so this is a no-op
        // or might be implemented to update the room ID with the wing prefix
    }
}
