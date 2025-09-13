// src/main/java/com/dormland/model/User.java
package com.dormland.model;

public abstract class User {

    private String userID;
    private String firstName, lastName;
    private String email, password;
    private Profile profile;

    public User(String userID, String firstName, String lastName, String email, String password) {
        this.userID = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.profile = new Profile();
    }

    public abstract boolean login(String email, String password);

    public void logout() {
        /* clear session... */ }

    public String getUserID() {
        return userID;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Profile getProfile() {
        return profile;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
