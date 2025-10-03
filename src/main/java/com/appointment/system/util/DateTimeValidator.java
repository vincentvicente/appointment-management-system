package com.appointment.system.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Date and time validation utility class
 * Provides date and time validation functionality
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class DateTimeValidator {
    
    /** Date formatter */
    public static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /** Time formatter (12-hour format) */
    public static final DateTimeFormatter TIME_FORMATTER_12H = 
        DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US);
    
    /** Time formatter (24-hour format) */
    public static final DateTimeFormatter TIME_FORMATTER_24H = 
        DateTimeFormatter.ofPattern("HH:mm");
    
    /**
     * Private constructor to prevent instantiation
     */
    private DateTimeValidator() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Validate and parse date string
     * 
     * @param dateStr date string (format: yyyy-MM-dd)
     * @return parsed LocalDate object
     * @throws IllegalArgumentException if date format is invalid
     */
    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid date format. Please use yyyy-MM-dd format (e.g., 2025-10-03)");
        }
    }
    
    /**
     * Validate and parse time string (12-hour format)
     * 
     * @param timeStr time string (format: HH:mm AM/PM)
     * @return parsed LocalTime object
     * @throws IllegalArgumentException if time format is invalid
     */
    public static LocalTime parseTime12H(String timeStr) {
        try {
            return LocalTime.parse(timeStr, TIME_FORMATTER_12H);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid time format. Please use HH:mm AM/PM format (e.g., 09:30 AM)");
        }
    }
    
    /**
     * Validate and parse time string (24-hour format)
     * 
     * @param timeStr time string (format: HH:mm)
     * @return parsed LocalTime object
     * @throws IllegalArgumentException if time format is invalid
     */
    public static LocalTime parseTime24H(String timeStr) {
        try {
            return LocalTime.parse(timeStr, TIME_FORMATTER_24H);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "Invalid time format. Please use HH:mm format (e.g., 14:30)");
        }
    }
    
    /**
     * Validate if date is in the future (today or later)
     * 
     * @param date date to validate
     * @return true if date is valid, false otherwise
     */
    public static boolean isValidFutureDate(LocalDate date) {
        return !date.isBefore(LocalDate.now());
    }
    
    /**
     * Validate if time range is valid (end time is later than start time)
     * 
     * @param startTime start time
     * @param endTime end time
     * @return true if time range is valid, false otherwise
     */
    public static boolean isValidTimeRange(LocalTime startTime, LocalTime endTime) {
        return endTime.isAfter(startTime);
    }
    
    /**
     * Format date to string
     * 
     * @param date date object
     * @return formatted date string
     */
    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }
    
    /**
     * Format time to string (12-hour format)
     * 
     * @param time time object
     * @return formatted time string
     */
    public static String formatTime12H(LocalTime time) {
        return time.format(TIME_FORMATTER_12H);
    }
    
    /**
     * Format time to string (24-hour format)
     * 
     * @param time time object
     * @return formatted time string
     */
    public static String formatTime24H(LocalTime time) {
        return time.format(TIME_FORMATTER_24H);
    }
    
    /**
     * Get friendly date display string
     * 
     * @param date date object
     * @return friendly date display (e.g., "Today", "Tomorrow" or specific date)
     */
    public static String getFriendlyDateString(LocalDate date) {
        LocalDate today = LocalDate.now();
        
        if (date.equals(today)) {
            return "Today";
        } else if (date.equals(today.plusDays(1))) {
            return "Tomorrow";
        } else if (date.equals(today.minusDays(1))) {
            return "Yesterday";
        } else {
            return formatDate(date);
        }
    }
}
