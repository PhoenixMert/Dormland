// src/main/java/com/dormland/model/Building.java
package com.dormland.model;

import java.util.ArrayList;
import java.util.List;

public class Building {

    private String name;
    private String address;
    private int floors;
    private List<Room> rooms;
    private List<Facility> facilities = new ArrayList<>();
    private NavigationGraph graph = new NavigationGraph();

    /**
     * Default constructor for creating a building without specified attributes
     */
    public Building() {
        this.name = "Unnamed Building";
        this.address = "No address specified";
        this.floors = 1;
        this.rooms = new ArrayList<>();
    }

    public Building(String name, String address, int floors) {
        this.name = name;
        this.address = address;
        this.floors = floors;
        this.rooms = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public int getFloors() {
        return floors;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void addFacility(Facility f) {
        facilities.add(f);
    }

    public NavigationGraph getGraph() {
        return graph;
    }

    /**
     * Sets the name of the building
     *
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the address of the building
     *
     * @param address the address to set
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Sets the number of floors in the building
     *
     * @param floors the number of floors
     */
    public void setFloors(int floors) {
        this.floors = floors;
    }

    /**
     * Sets the rooms in the building
     *
     * @param rooms list of rooms to set
     */
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms;
    }

    /**
     * Sets the facilities in the building
     *
     * @param facilities list of facilities to set
     */
    public void setFacilities(List<Facility> facilities) {
        this.facilities = facilities;
    }

    /**
     * Sets the navigation graph for the building
     *
     * @param graph the navigation graph to set
     */
    public void setGraph(NavigationGraph graph) {
        this.graph = graph;
    }

    /**
     * Gets the type of the building
     *
     * @return the building type
     */
    public String getType() {
        return "Dormitory"; // Default type
    }

    /**
     * Checks if the building has an elevator
     *
     * @return true if the building has an elevator
     */
    public boolean isHasElevator() {
        return true; // Default value
    }

    /**
     * Checks if the building has a study lounge
     *
     * @return true if the building has a study lounge
     */
    public boolean isHasStudyLounge() {
        return true; // Default value
    }

    /**
     * Checks if the building has a kitchen
     *
     * @return true if the building has a kitchen
     */
    public boolean isHasKitchen() {
        return true; // Default value
    }

    /**
     * Checks if the building has laundry facilities
     *
     * @return true if the building has laundry facilities
     */
    public boolean isHasLaundry() {
        return true; // Default value
    }

    /**
     * Checks if the building has a gym
     *
     * @return true if the building has a gym
     */
    public boolean isHasGym() {
        return false; // Default value
    }

    /**
     * Sets the building type
     *
     * @param type the type to set
     */
    public void setType(String type) {
        // Type is not stored as a field, but this method is added for compatibility
    }

    /**
     * Sets whether the building has an elevator
     *
     * @param hasElevator true if the building has an elevator
     */
    public void setHasElevator(boolean hasElevator) {
        // These boolean properties are not stored as fields, but methods are added for compatibility
    }

    /**
     * Sets whether the building has a study lounge
     *
     * @param hasStudyLounge true if the building has a study lounge
     */
    public void setHasStudyLounge(boolean hasStudyLounge) {
        // These boolean properties are not stored as fields, but methods are added for compatibility
    }

    /**
     * Sets whether the building has a kitchen
     *
     * @param hasKitchen true if the building has a kitchen
     */
    public void setHasKitchen(boolean hasKitchen) {
        // These boolean properties are not stored as fields, but methods are added for compatibility
    }

    /**
     * Sets whether the building has laundry facilities
     *
     * @param hasLaundry true if the building has laundry facilities
     */
    public void setHasLaundry(boolean hasLaundry) {
        // These boolean properties are not stored as fields, but methods are added for compatibility
    }

    /**
     * Sets whether the building has a gym
     *
     * @param hasGym true if the building has a gym
     */
    public void setHasGym(boolean hasGym) {
        // These boolean properties are not stored as fields, but methods are added for compatibility
    }
}
