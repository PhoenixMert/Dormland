package com.dormland.service;

import com.dormland.model.Building;
import com.dormland.model.Dorm;
import com.dormland.model.Floor;
import com.dormland.model.Room;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Service class for managing dorms and room operations
 */
public class DormService {
    
    private List<Dorm> dorms;
    private static DormService instance;
    
    private DormService() {
        dorms = new ArrayList<>();
        initializeSampleData();
    }
    
    public static DormService getInstance() {
        if (instance == null) {
            instance = new DormService();
        }
        return instance;
    }
    
    private void initializeSampleData() {
        // Create sample dorms
        Dorm dormA = new Dorm("D1", "Hall A", "East Campus", 4);
        Dorm dormB = new Dorm("D2", "Hall B", "West Campus", 5);
        Dorm dormC = new Dorm("D3", "Hall C", "North Campus", 3);
        
        dorms.add(dormA);
        dorms.add(dormB);
        dorms.add(dormC);
    }
    
    public List<Dorm> getAllDorms() {
        return dorms;
    }
    
    public Dorm getDormById(String id) {
        for (Dorm dorm : dorms) {
            if (dorm.getId().equals(id)) {
                return dorm;
            }
        }
        return null;
    }
    
    public Dorm getDormByName(String name) {
        for (Dorm dorm : dorms) {
            if (dorm.getName().equals(name)) {
                return dorm;
            }
        }
        return null;
    }
    
    public List<Room> getAvailableRooms() {
        List<Room> availableRooms = new ArrayList<>();
        
        for (Dorm dorm : dorms) {
            for (Floor floor : dorm.getFloors()) {
                for (Room room : floor.getRooms()) {
                    if (!room.isFull()) {
                        availableRooms.add(room);
                    }
                }
            }
        }
        
        return availableRooms;
    }
    
    public void addDorm(Dorm dorm) {
        dorms.add(dorm);
    }
    
    public void removeDorm(Dorm dorm) {
        dorms.remove(dorm);
    }
}