package com.appointment.system.exception;

/**
 * Custom exception class for appointment system
 * Handles business exceptions related to appointments
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
public class AppointmentException extends Exception {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructor
     * 
     * @param message exception message
     */
    public AppointmentException(String message) {
        super(message);
    }
    
    /**
     * Constructor with cause
     * 
     * @param message exception message
     * @param cause the cause of the exception
     */
    public AppointmentException(String message, Throwable cause) {
        super(message, cause);
    }
}
