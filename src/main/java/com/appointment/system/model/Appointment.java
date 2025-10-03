package com.appointment.system.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable;

/**
 * Appointment Entity Class
 * Represents an appointment with date, start time, end time, and purpose
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class Appointment implements Serializable, Comparable<Appointment> {
    
    private static final long serialVersionUID = 1L;
    
    /** Appointment date */
    private LocalDate date;
    
    /** Start time */
    private LocalTime startTime;
    
    /** End time */
    private LocalTime endTime;
    
    /** Purpose of appointment */
    private String purpose;
    
    /** Appointment category (work, personal, medical, etc.) */
    private String category;
    
    /**
     * Constructor
     * 
     * @param date appointment date
     * @param startTime start time
     * @param endTime end time
     * @param purpose purpose of appointment
     */
    public Appointment(LocalDate date, LocalTime startTime, LocalTime endTime, String purpose) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.category = "General"; // Default category
    }
    
    /**
     * Full constructor with category
     */
    public Appointment(LocalDate date, LocalTime startTime, LocalTime endTime, 
                      String purpose, String category) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.purpose = purpose;
        this.category = category;
    }
    
    /**
     * Check if this appointment conflicts with another appointment
     * 
     * @param other the other appointment
     * @return true if there is a conflict, false otherwise
     */
    public boolean conflictsWith(Appointment other) {
        // No conflict if dates are different
        if (!this.date.equals(other.date)) {
            return false;
        }
        
        // Check if time periods overlap
        return this.startTime.isBefore(other.endTime) && 
               this.endTime.isAfter(other.startTime);
    }
    
    /**
     * Check if appointment is on specified date
     */
    public boolean isOnDate(LocalDate date) {
        return this.date.equals(date);
    }
    
    /**
     * Check if appointment has expired
     */
    public boolean isExpired() {
        LocalDate today = LocalDate.now();
        return this.date.isBefore(today);
    }
    
    // Getter and Setter methods
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public LocalTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
    
    public String getPurpose() {
        return purpose;
    }
    
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    /**
     * Implements Comparable interface to sort by date and time
     */
    @Override
    public int compareTo(Appointment other) {
        int dateCompare = this.date.compareTo(other.date);
        if (dateCompare != 0) {
            return dateCompare;
        }
        return this.startTime.compareTo(other.startTime);
    }
    
    @Override
    public String toString() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        
        return String.format("[%s] %s-%s: %s (Category: %s)%s",
            date.format(dateFormatter),
            startTime.format(timeFormatter),
            endTime.format(timeFormatter),
            purpose,
            category,
            isExpired() ? " [EXPIRED]" : "");
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Appointment other = (Appointment) obj;
        return date.equals(other.date) && 
               startTime.equals(other.startTime) &&
               endTime.equals(other.endTime);
    }
    
    @Override
    public int hashCode() {
        int result = date.hashCode();
        result = 31 * result + startTime.hashCode();
        result = 31 * result + endTime.hashCode();
        return result;
    }
}

