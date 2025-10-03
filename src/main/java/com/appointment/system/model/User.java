package com.appointment.system.model;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * User class
 * Represents a user in the system, each user has their own appointment diary
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class User implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Username validation pattern (only allows letters, numbers, dots and underscores) */
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9._]+$");
    
    /** Username */
    private String username;
    
    /** User's appointment diary */
    private AppointmentDiary appointmentDiary;
    
    /** User email (optional) */
    private String email;
    
    /**
     * Constructor
     * 
     * @param username username
     * @throws IllegalArgumentException if username is invalid
     */
    public User(String username) {
        if (!isValidUsername(username)) {
            throw new IllegalArgumentException(
                "Invalid username. Username can only contain letters, numbers, dots and underscores");
        }
        this.username = username.toLowerCase();
        this.appointmentDiary = new AppointmentDiary();
    }
    
    /**
     * Full constructor with email
     */
    public User(String username, String email) {
        this(username);
        this.email = email;
    }
    
    /**
     * Validate if username is valid
     * 
     * @param username username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }
    
    // Getter and Setter methods
    
    public String getUsername() {
        return username;
    }
    
    public AppointmentDiary getAppointmentDiary() {
        return appointmentDiary;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get user's appointment statistics
     * 
     * @return number of appointments
     */
    public int getAppointmentCount() {
        return appointmentDiary.getAppointmentCount();
    }
    
    @Override
    public String toString() {
        return String.format("User: %s (Appointments: %d)", 
            username, getAppointmentCount());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        User other = (User) obj;
        return username.equals(other.username);
    }
    
    @Override
    public int hashCode() {
        return username.hashCode();
    }
}

