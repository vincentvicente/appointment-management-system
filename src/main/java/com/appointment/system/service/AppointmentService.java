package com.appointment.system.service;

import com.appointment.system.model.Appointment;
import com.appointment.system.model.User;
import com.appointment.system.exception.AppointmentException;
import com.appointment.system.util.DateTimeValidator;
import com.appointment.system.util.FileManager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Appointment Service class
 * Provides core business logic for the appointment management system
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class AppointmentService {
    
    private static final Logger LOGGER = Logger.getLogger(AppointmentService.class.getName());
    
    /** User map (username -> user object) */
    private Map<String, User> users;
    
    /**
     * Constructor
     */
    public AppointmentService() {
        this.users = new HashMap<>();
        loadDataFromFile();
    }
    
    /**
     * Add a new user
     * 
     * @param username username
     * @throws AppointmentException if username is invalid or user already exists
     */
    public void addUser(String username) throws AppointmentException {
        if (username == null || username.trim().isEmpty()) {
            throw new AppointmentException("Username cannot be empty");
        }
        
        String normalizedUsername = username.toLowerCase().trim();
        
        if (users.containsKey(normalizedUsername)) {
            throw new AppointmentException("User already exists: " + normalizedUsername);
        }
        
        try {
            User newUser = new User(normalizedUsername);
            users.put(normalizedUsername, newUser);
            LOGGER.info("Successfully added user: " + normalizedUsername);
            
            // Auto-save data to file
            saveData();
        } catch (IllegalArgumentException e) {
            throw new AppointmentException(e.getMessage());
        }
    }
    
    /**
     * Delete a user
     * 
     * @param username username
     * @throws AppointmentException if user does not exist
     */
    public void deleteUser(String username) throws AppointmentException {
        String normalizedUsername = username.toLowerCase().trim();
        
        if (!users.containsKey(normalizedUsername)) {
            throw new AppointmentException("User not found: " + normalizedUsername);
        }
        
        users.remove(normalizedUsername);
        LOGGER.info("Successfully deleted user: " + normalizedUsername);
        
        // Auto-save data to file
        saveData();
    }
    
    /**
     * Get all usernames
     * 
     * @return sorted list of usernames
     */
    public List<String> getAllUsernames() {
        return users.keySet().stream()
            .sorted()
            .collect(Collectors.toList());
    }
    
    /**
     * Get user object
     * 
     * @param username username
     * @return user object
     * @throws AppointmentException if user does not exist
     */
    public User getUser(String username) throws AppointmentException {
        String normalizedUsername = username.toLowerCase().trim();
        User user = users.get(normalizedUsername);
        
        if (user == null) {
            throw new AppointmentException("User not found: " + normalizedUsername);
        }
        
        return user;
    }
    
    /**
     * Schedule an appointment
     * 
     * @param username username
     * @param date appointment date
     * @param startTime start time
     * @param endTime end time
     * @param purpose appointment purpose
     * @throws AppointmentException if an error occurs
     */
    public void scheduleAppointment(String username, LocalDate date, 
                                   LocalTime startTime, LocalTime endTime, 
                                   String purpose) throws AppointmentException {
        scheduleAppointment(username, date, startTime, endTime, purpose, "General");
    }
    
    /**
     * Schedule an appointment (with category)
     * 
     * @param username username
     * @param date appointment date
     * @param startTime start time
     * @param endTime end time
     * @param purpose appointment purpose
     * @param category appointment category
     * @throws AppointmentException if an error occurs
     */
    public void scheduleAppointment(String username, LocalDate date, 
                                   LocalTime startTime, LocalTime endTime, 
                                   String purpose, String category) throws AppointmentException {
        // Validate input
        validateAppointmentInput(date, startTime, endTime, purpose);
        
        // Get user
        User user = getUser(username);
        
        // Create appointment
        Appointment newAppointment = new Appointment(date, startTime, endTime, purpose, category);
        
        // Add appointment
        if (!user.getAppointmentDiary().addAppointment(newAppointment)) {
            throw new AppointmentException("Appointment time conflict! There is already an appointment at this time.");
        }
        
        LOGGER.info(String.format("Successfully added appointment for user %s: %s", username, newAppointment));
        
        // Auto-save data to file
        saveData();
    }
    
    /**
     * Cancel an appointment
     * 
     * @param username username
     * @param date appointment date
     * @param startTime start time
     * @throws AppointmentException if an error occurs
     */
    public void cancelAppointment(String username, LocalDate date, LocalTime startTime) 
            throws AppointmentException {
        User user = getUser(username);
        
        if (!user.getAppointmentDiary().removeAppointment(date, startTime)) {
            throw new AppointmentException("Matching appointment not found");
        }
        
        LOGGER.info(String.format("Successfully cancelled appointment for user %s: %s %s", 
            username, date, startTime));
        
        // Auto-save data to file
        saveData();
    }
    
    /**
     * Reschedule an appointment
     * 
     * @param username username
     * @param oldDate original appointment date
     * @param oldStartTime original start time
     * @param newDate new appointment date
     * @param newStartTime new start time
     * @param newEndTime new end time
     * @param newPurpose new appointment purpose
     * @throws AppointmentException if an error occurs
     */
    public void rescheduleAppointment(String username, LocalDate oldDate, 
                                     LocalTime oldStartTime, LocalDate newDate,
                                     LocalTime newStartTime, LocalTime newEndTime,
                                     String newPurpose) throws AppointmentException {
        // Validate new appointment input
        validateAppointmentInput(newDate, newStartTime, newEndTime, newPurpose);
        
        User user = getUser(username);
        
        // Get category from original appointment
        Appointment oldAppt = user.getAppointmentDiary().findAppointment(oldDate, oldStartTime);
        if (oldAppt == null) {
            throw new AppointmentException("Original appointment not found");
        }
        
        String category = oldAppt.getCategory();
        Appointment newAppointment = new Appointment(newDate, newStartTime, 
                                                     newEndTime, newPurpose, category);
        
        if (!user.getAppointmentDiary().updateAppointment(oldDate, oldStartTime, newAppointment)) {
            throw new AppointmentException("Rescheduling failed, possible time conflict");
        }
        
        LOGGER.info(String.format("Successfully rescheduled appointment for user %s", username));
        
        // Auto-save data to file
        saveData();
    }
    
    /**
     * Get appointment purpose
     * 
     * @param username username
     * @param date appointment date
     * @param startTime start time
     * @return appointment purpose
     * @throws AppointmentException if appointment not found
     */
    public String getAppointmentPurpose(String username, LocalDate date, LocalTime startTime) 
            throws AppointmentException {
        User user = getUser(username);
        Appointment appointment = user.getAppointmentDiary().findAppointment(date, startTime);
        
        if (appointment == null) {
            throw new AppointmentException("Matching appointment not found");
        }
        
        return appointment.getPurpose();
    }
    
    /**
     * Check if there's an appointment at specified time
     * 
     * @param username username
     * @param date date
     * @param time time
     * @return appointment object, or null if not found
     * @throws AppointmentException if user does not exist
     */
    public Appointment checkAppointment(String username, LocalDate date, LocalTime time) 
            throws AppointmentException {
        User user = getUser(username);
        return user.getAppointmentDiary().findAppointment(date, time);
    }
    
    /**
     * List all appointments for a user
     * 
     * @param username username
     * @return list of appointments
     * @throws AppointmentException if user does not exist
     */
    public List<Appointment> listAllAppointments(String username) throws AppointmentException {
        User user = getUser(username);
        return user.getAppointmentDiary().getAllAppointments();
    }
    
    /**
     * Get upcoming appointments for a user
     * 
     * @param username username
     * @return list of upcoming appointments
     * @throws AppointmentException if user does not exist
     */
    public List<Appointment> getUpcomingAppointments(String username) throws AppointmentException {
        User user = getUser(username);
        return user.getAppointmentDiary().getUpcomingAppointments();
    }
    
    /**
     * Search appointments
     * 
     * @param username username
     * @param keyword search keyword
     * @return list of matching appointments
     * @throws AppointmentException if user does not exist
     */
    public List<Appointment> searchAppointments(String username, String keyword) 
            throws AppointmentException {
        User user = getUser(username);
        return user.getAppointmentDiary().searchByKeyword(keyword);
    }
    
    /**
     * Get system statistics
     * 
     * @return statistics string
     */
    public String getStatistics() {
        int totalUsers = users.size();
        int totalAppointments = users.values().stream()
            .mapToInt(User::getAppointmentCount)
            .sum();
        
        return String.format("System Statistics:\nTotal Users: %d\nTotal Appointments: %d\nAverage Appointments per User: %.2f",
            totalUsers, totalAppointments, 
            totalUsers > 0 ? (double) totalAppointments / totalUsers : 0);
    }
    
    /**
     * Save data to file
     * 
     * @return true if save successful
     */
    public boolean saveData() {
        return FileManager.saveData(users);
    }
    
    /**
     * Load data from file
     */
    public void loadDataFromFile() {
        this.users = FileManager.loadData();
        LOGGER.info("Loaded " + users.size() + " users from file");
    }
    
    /**
     * Export data to CSV format
     * 
     * @param filename filename
     * @return true if export successful
     */
    public boolean exportToCSV(String filename) {
        return FileManager.exportToCSV(users, filename);
    }
    
    /**
     * Clean expired appointments for all users
     * 
     * @return total number of cleaned appointments
     */
    public int cleanExpiredAppointments() {
        int totalCleaned = 0;
        for (User user : users.values()) {
            totalCleaned += user.getAppointmentDiary().clearExpiredAppointments();
        }
        LOGGER.info("Cleaned " + totalCleaned + " expired appointments");
        return totalCleaned;
    }
    
    /**
     * Validate appointment input
     */
    private void validateAppointmentInput(LocalDate date, LocalTime startTime, 
                                         LocalTime endTime, String purpose) 
            throws AppointmentException {
        // Validate date
        if (!DateTimeValidator.isValidFutureDate(date)) {
            throw new AppointmentException("Appointment date cannot be earlier than today");
        }
        
        // Validate time range
        if (!DateTimeValidator.isValidTimeRange(startTime, endTime)) {
            throw new AppointmentException("End time must be later than start time");
        }
        
        // Validate purpose
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new AppointmentException("Appointment purpose cannot be empty");
        }
    }
}
