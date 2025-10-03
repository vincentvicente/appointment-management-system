package com.appointment.system.util;

import com.appointment.system.model.User;
import com.appointment.system.model.Appointment;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * File Manager utility class
 * Responsible for saving and loading user data (using JSON format)
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class FileManager {
    
    private static final Logger LOGGER = Logger.getLogger(FileManager.class.getName());
    private static final String DEFAULT_DATA_FILE = "appointments_data.json";
    private static final Gson gson;
    
    static {
        // Configure Gson to support LocalDate and LocalTime serialization
        gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDate.class, 
                (JsonSerializer<LocalDate>) (src, typeOfSrc, context) -> 
                    context.serialize(src.toString()))
            .registerTypeAdapter(LocalDate.class,
                (JsonDeserializer<LocalDate>) (json, typeOfT, context) ->
                    LocalDate.parse(json.getAsString()))
            .registerTypeAdapter(LocalTime.class,
                (JsonSerializer<LocalTime>) (src, typeOfSrc, context) ->
                    context.serialize(src.toString()))
            .registerTypeAdapter(LocalTime.class,
                (JsonDeserializer<LocalTime>) (json, typeOfT, context) ->
                    LocalTime.parse(json.getAsString()))
            .create();
    }
    
    /**
     * Private constructor to prevent instantiation
     */
    private FileManager() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Save user data to JSON file
     * 
     * @param users user map
     * @param filename filename (optional, default is "appointments_data.json")
     * @return true if save successful, false otherwise
     */
    public static boolean saveData(Map<String, User> users, String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            filename = DEFAULT_DATA_FILE;
        }
        
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(users, writer);
            LOGGER.info("Data successfully saved to file: " + filename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to save data: " + e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Save user data to default file
     * 
     * @param users user map
     * @return true if save successful, false otherwise
     */
    public static boolean saveData(Map<String, User> users) {
        return saveData(users, DEFAULT_DATA_FILE);
    }
    
    /**
     * Load user data from JSON file
     * 
     * @param filename filename (optional, default is "appointments_data.json")
     * @return user map, or empty map if load fails
     */
    public static Map<String, User> loadData(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            filename = DEFAULT_DATA_FILE;
        }
        
        // Check if file exists
        if (!Files.exists(Paths.get(filename))) {
            LOGGER.info("Data file does not exist, returning empty user list");
            return new HashMap<>();
        }
        
        try (Reader reader = new FileReader(filename)) {
            Map<String, User> users = gson.fromJson(reader, 
                new com.google.gson.reflect.TypeToken<HashMap<String, User>>(){}.getType());
            
            if (users == null) {
                users = new HashMap<>();
            }
            
            LOGGER.info("Successfully loaded " + users.size() + " users from file");
            return users;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load data: " + e.getMessage(), e);
            return new HashMap<>();
        }
    }
    
    /**
     * Load user data from default file
     * 
     * @return user map
     */
    public static Map<String, User> loadData() {
        return loadData(DEFAULT_DATA_FILE);
    }
    
    /**
     * Export user data to CSV format
     * 
     * @param users user map
     * @param filename CSV filename
     * @return true if export successful, false otherwise
     */
    public static boolean exportToCSV(Map<String, User> users, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Write CSV header
            writer.println("Username,Date,StartTime,EndTime,Purpose,Category");
            
            // Write each user's appointments
            for (User user : users.values()) {
                for (Appointment appt : user.getAppointmentDiary().getAllAppointments()) {
                    writer.printf("%s,%s,%s,%s,%s,%s%n",
                        user.getUsername(),
                        DateTimeValidator.formatDate(appt.getDate()),
                        DateTimeValidator.formatTime24H(appt.getStartTime()),
                        DateTimeValidator.formatTime24H(appt.getEndTime()),
                        appt.getPurpose(),
                        appt.getCategory());
                }
            }
            
            LOGGER.info("Data successfully exported to CSV file: " + filename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to export CSV: " + e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Backup current data file
     * 
     * @return true if backup successful, false otherwise
     */
    public static boolean backupData() {
        String timestamp = java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupFilename = "appointments_backup_" + timestamp + ".json";
        
        try {
            Files.copy(Paths.get(DEFAULT_DATA_FILE), Paths.get(backupFilename));
            LOGGER.info("Data backed up to: " + backupFilename);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to backup data: " + e.getMessage(), e);
            return false;
        }
    }
}
