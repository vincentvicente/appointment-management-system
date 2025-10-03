package com.appointment.system.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.io.Serializable;

/**
 * Appointment Diary class
 * Manages all appointments for a user
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class AppointmentDiary implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /** Appointment list */
    private List<Appointment> appointments;
    
    /**
     * Constructor
     */
    public AppointmentDiary() {
        this.appointments = new ArrayList<>();
    }
    
    /**
     * Add an appointment
     * 
     * @param appointment the appointment to add
     * @return true if added successfully, false if there's a conflict
     */
    public boolean addAppointment(Appointment appointment) {
        // Check for conflicts
        if (hasConflict(appointment)) {
            return false;
        }
        
        appointments.add(appointment);
        Collections.sort(appointments); // Keep appointments sorted by time
        return true;
    }
    
    /**
     * Remove an appointment
     * 
     * @param date appointment date
     * @param startTime start time
     * @return true if removed successfully, false otherwise
     */
    public boolean removeAppointment(LocalDate date, LocalTime startTime) {
        return appointments.removeIf(appt -> 
            appt.getDate().equals(date) && appt.getStartTime().equals(startTime));
    }
    
    /**
     * Update an appointment
     * 
     * @param oldDate original appointment date
     * @param oldStartTime original start time
     * @param newAppointment new appointment information
     * @return true if updated successfully, false otherwise
     */
    public boolean updateAppointment(LocalDate oldDate, LocalTime oldStartTime, 
                                    Appointment newAppointment) {
        // Find the old appointment first
        Appointment oldAppt = findAppointment(oldDate, oldStartTime);
        if (oldAppt == null) {
            return false;
        }
        
        // Temporarily remove old appointment and check for conflicts with new one
        appointments.remove(oldAppt);
        if (hasConflict(newAppointment)) {
            appointments.add(oldAppt); // Restore old appointment
            Collections.sort(appointments);
            return false;
        }
        
        // Add new appointment
        appointments.add(newAppointment);
        Collections.sort(appointments);
        return true;
    }
    
    /**
     * Find an appointment at specified date and time
     * 
     * @param date date
     * @param startTime start time
     * @return the found appointment, or null if not found
     */
    public Appointment findAppointment(LocalDate date, LocalTime startTime) {
        return appointments.stream()
            .filter(appt -> appt.getDate().equals(date) && 
                           appt.getStartTime().equals(startTime))
            .findFirst()
            .orElse(null);
    }
    
    /**
     * Get all appointments on a specified date
     * 
     * @param date date
     * @return list of all appointments on that date
     */
    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.stream()
            .filter(appt -> appt.getDate().equals(date))
            .collect(Collectors.toList());
    }
    
    /**
     * Get appointments within a specified date range
     * 
     * @param startDate start date
     * @param endDate end date
     * @return all appointments within the date range
     */
    public List<Appointment> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return appointments.stream()
            .filter(appt -> !appt.getDate().isBefore(startDate) && 
                           !appt.getDate().isAfter(endDate))
            .collect(Collectors.toList());
    }
    
    /**
     * Search appointments by keyword
     * 
     * @param keyword search keyword
     * @return list of appointments containing the keyword
     */
    public List<Appointment> searchByKeyword(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return appointments.stream()
            .filter(appt -> appt.getPurpose().toLowerCase().contains(lowerKeyword) ||
                           appt.getCategory().toLowerCase().contains(lowerKeyword))
            .collect(Collectors.toList());
    }
    
    /**
     * Get appointments by category
     * 
     * @param category appointment category
     * @return all appointments of that category
     */
    public List<Appointment> getAppointmentsByCategory(String category) {
        return appointments.stream()
            .filter(appt -> appt.getCategory().equalsIgnoreCase(category))
            .collect(Collectors.toList());
    }
    
    /**
     * Get all appointments
     * 
     * @return unmodifiable copy of the appointment list
     */
    public List<Appointment> getAllAppointments() {
        return Collections.unmodifiableList(new ArrayList<>(appointments));
    }
    
    /**
     * Get upcoming appointments (within the next 7 days)
     * 
     * @return list of upcoming appointments
     */
    public List<Appointment> getUpcomingAppointments() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        return getAppointmentsByDateRange(today, nextWeek);
    }
    
    /**
     * Get expired appointments
     * 
     * @return list of expired appointments
     */
    public List<Appointment> getExpiredAppointments() {
        LocalDate today = LocalDate.now();
        return appointments.stream()
            .filter(appt -> appt.getDate().isBefore(today))
            .collect(Collectors.toList());
    }
    
    /**
     * Check if a new appointment conflicts with existing appointments
     * 
     * @param newAppointment new appointment
     * @return true if there's a conflict, false otherwise
     */
    public boolean hasConflict(Appointment newAppointment) {
        return appointments.stream()
            .anyMatch(appt -> appt.conflictsWith(newAppointment));
    }
    
    /**
     * Get total number of appointments
     * 
     * @return number of appointments
     */
    public int getAppointmentCount() {
        return appointments.size();
    }
    
    /**
     * Clear all appointments
     */
    public void clearAllAppointments() {
        appointments.clear();
    }
    
    /**
     * Clear all expired appointments
     * 
     * @return number of deleted appointments
     */
    public int clearExpiredAppointments() {
        int initialSize = appointments.size();
        appointments.removeIf(Appointment::isExpired);
        return initialSize - appointments.size();
    }
}
