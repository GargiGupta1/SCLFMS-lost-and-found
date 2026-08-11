package com.kiit.sclfms.model;

import java.io.Serializable;

/**
 * Represents a registered user of the system (student/staff or admin).
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String rollNumber;
    private String username;
    private String password;   // stored as a simple hash, see DataStore.hashPassword()
    private boolean admin;

    public User(String fullName, String rollNumber, String username,
                String password, boolean admin) {
        this.fullName = fullName;
        this.rollNumber = rollNumber;
        this.username = username;
        this.password = password;
        this.admin = admin;
    }

    public String getFullName() { return fullName; }
    public String getRollNumber() { return rollNumber; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public boolean isAdmin() { return admin; }
}
