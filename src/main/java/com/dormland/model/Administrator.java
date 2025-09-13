// src/main/java/com/dormland/model/Administrator.java
package com.dormland.model;

public class Administrator extends User {

    private int adminLevel;

    public Administrator(String userID, String firstName, String lastName, String email, String password, int level) {
        super(userID, firstName, lastName, email, password);
        this.adminLevel = level;
    }

    @Override
    public boolean login(String email, String password) {
        return getEmail().equals(email) && /* check hashed password */ true;
    }

    public void manageRoomAssignments() {
        /* ... */ }
}
