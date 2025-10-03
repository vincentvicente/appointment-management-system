package com.appointment.system;

import com.appointment.system.model.Appointment;
import com.appointment.system.service.AppointmentService;
import com.appointment.system.exception.AppointmentException;
import com.appointment.system.util.DateTimeValidator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Appointment Management System Main Program
 * Provides command-line interface for user interaction
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 * @email zhu.qiyu@northeastern.edu
 */
public class AppointmentManagementSystem {
    
    private static final Logger LOGGER = Logger.getLogger(AppointmentManagementSystem.class.getName());
    private final AppointmentService service;
    private final Scanner scanner;
    
    /**
     * Constructor
     */
    public AppointmentManagementSystem() {
        this.service = new AppointmentService();
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Main function
     */
    public static void main(String[] args) {
        AppointmentManagementSystem system = new AppointmentManagementSystem();
        system.run();
    }
    
    /**
     * Run main loop
     */
    public void run() {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("    Welcome to Appointment Management System v2.0 (Java)");
        System.out.println("═══════════════════════════════════════════\n");
        
        boolean running = true;
        
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim().toLowerCase();
            
            try {
                switch (choice) {
                    case "a":
                        addNewUser();
                        break;
                    case "d":
                        deleteUser();
                        break;
                    case "l":
                        listUsers();
                        break;
                    case "s":
                        scheduleAppointment();
                        break;
                    case "c":
                        cancelAppointment();
                        break;
                    case "f":
                        checkAppointment();
                        break;
                    case "p":
                        retrievePurpose();
                        break;
                    case "r":
                        rescheduleAppointment();
                        break;
                    case "v":
                        viewAllAppointments();
                        break;
                    case "u":
                        viewUpcomingAppointments();
                        break;
                    case "e":
                        exportData();
                        break;
                    case "t":
                        showStatistics();
                        break;
                    case "k":
                        searchAppointments();
                        break;
                    case "x":
                        exit();
                        running = false;
                        break;
                    default:
                        System.out.println("❌ Invalid option, please try again");
                }
                
                if (running) {
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
                
            } catch (AppointmentException e) {
                System.out.println("❌ Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("❌ System error: " + e.getMessage());
                LOGGER.severe("Unexpected error: " + e.getMessage());
            }
        }
    }
    
    /**
     * Display menu
     */
    private void displayMenu() {
        System.out.println("\n═══════════════════════════════════════════");
        System.out.println("             Main Menu");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("User Management:");
        System.out.println("  [a] Add new user");
        System.out.println("  [d] Delete existing user");
        System.out.println("  [l] List all users");
        System.out.println("\nAppointment Management:");
        System.out.println("  [s] Schedule appointment");
        System.out.println("  [c] Cancel appointment");
        System.out.println("  [r] Reschedule appointment");
        System.out.println("  [v] View all appointments");
        System.out.println("  [u] View upcoming appointments");
        System.out.println("\nQuery Functions:");
        System.out.println("  [f] Check appointment at specific time");
        System.out.println("  [p] Get appointment purpose");
        System.out.println("  [k] Search appointments");
        System.out.println("\nSystem Functions:");
        System.out.println("  [t] Show statistics");
        System.out.println("  [e] Export data");
        System.out.println("  [x] Exit system");
        System.out.println("═══════════════════════════════════════════");
        System.out.print("Please enter option: ");
    }
    
    /**
     * Add new user
     */
    private void addNewUser() throws AppointmentException {
        System.out.print("Please enter new username: ");
        String username = scanner.nextLine().trim();
        
        service.addUser(username);
        System.out.println("✓ User '" + username + "' added successfully!");
    }
    
    /**
     * Delete user
     */
    private void deleteUser() throws AppointmentException {
        System.out.print("Please enter username to delete: ");
        String username = scanner.nextLine().trim();
        
        service.deleteUser(username);
        System.out.println("✓ User '" + username + "' deleted successfully!");
    }
    
    /**
     * List all users
     */
    private void listUsers() {
        List<String> usernames = service.getAllUsernames();
        
        if (usernames.isEmpty()) {
            System.out.println("No users found");
            return;
        }
        
        System.out.println("\nCurrent Users List:");
        System.out.println("─────────────────────────────────────────");
        for (int i = 0; i < usernames.size(); i++) {
            System.out.printf("%3d. %s%n", i + 1, usernames.get(i));
        }
        System.out.println("─────────────────────────────────────────");
        System.out.println("Total users: " + usernames.size());
    }
    
    /**
     * Schedule appointment
     */
    private void scheduleAppointment() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Please enter appointment date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = DateTimeValidator.parseDate(dateStr);
        
        System.out.print("Please enter start time (HH:mm, 24-hour format): ");
        String startTimeStr = scanner.nextLine().trim();
        LocalTime startTime = DateTimeValidator.parseTime24H(startTimeStr);
        
        System.out.print("Please enter end time (HH:mm, 24-hour format): ");
        String endTimeStr = scanner.nextLine().trim();
        LocalTime endTime = DateTimeValidator.parseTime24H(endTimeStr);
        
        System.out.print("Please enter appointment purpose: ");
        String purpose = scanner.nextLine().trim();
        
        System.out.print("Please enter appointment category (work/personal/medical/other, default: general): ");
        String category = scanner.nextLine().trim();
        if (category.isEmpty()) {
            category = "General";
        }
        
        service.scheduleAppointment(username, date, startTime, endTime, purpose, category);
        System.out.println("✓ Appointment scheduled successfully!");
    }
    
    /**
     * Cancel appointment
     */
    private void cancelAppointment() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Please enter appointment date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = DateTimeValidator.parseDate(dateStr);
        
        System.out.print("Please enter start time (HH:mm): ");
        String startTimeStr = scanner.nextLine().trim();
        LocalTime startTime = DateTimeValidator.parseTime24H(startTimeStr);
        
        service.cancelAppointment(username, date, startTime);
        System.out.println("✓ Appointment cancelled successfully!");
    }
    
    /**
     * Reschedule appointment
     */
    private void rescheduleAppointment() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.println("\nCurrent appointment information:");
        System.out.print("Please enter current appointment date (yyyy-MM-dd): ");
        String oldDateStr = scanner.nextLine().trim();
        LocalDate oldDate = DateTimeValidator.parseDate(oldDateStr);
        
        System.out.print("Please enter current start time (HH:mm): ");
        String oldStartTimeStr = scanner.nextLine().trim();
        LocalTime oldStartTime = DateTimeValidator.parseTime24H(oldStartTimeStr);
        
        System.out.println("\nNew appointment information:");
        System.out.print("Please enter new appointment date (yyyy-MM-dd): ");
        String newDateStr = scanner.nextLine().trim();
        LocalDate newDate = DateTimeValidator.parseDate(newDateStr);
        
        System.out.print("Please enter new start time (HH:mm): ");
        String newStartTimeStr = scanner.nextLine().trim();
        LocalTime newStartTime = DateTimeValidator.parseTime24H(newStartTimeStr);
        
        System.out.print("Please enter new end time (HH:mm): ");
        String newEndTimeStr = scanner.nextLine().trim();
        LocalTime newEndTime = DateTimeValidator.parseTime24H(newEndTimeStr);
        
        System.out.print("Please enter new appointment purpose: ");
        String newPurpose = scanner.nextLine().trim();
        
        service.rescheduleAppointment(username, oldDate, oldStartTime, 
                                     newDate, newStartTime, newEndTime, newPurpose);
        System.out.println("✓ Appointment rescheduled successfully!");
    }
    
    /**
     * View all appointments
     */
    private void viewAllAppointments() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        List<Appointment> appointments = service.listAllAppointments(username);
        
        if (appointments.isEmpty()) {
            System.out.println("This user has no appointments");
            return;
        }
        
        System.out.println("\nAll appointments for user '" + username + "':");
        System.out.println("═══════════════════════════════════════════════════════════════");
        for (int i = 0; i < appointments.size(); i++) {
            Appointment appt = appointments.get(i);
            System.out.printf("%3d. %s %s-%s%n     Purpose: %s (Category: %s)%n",
                i + 1,
                DateTimeValidator.getFriendlyDateString(appt.getDate()),
                DateTimeValidator.formatTime24H(appt.getStartTime()),
                DateTimeValidator.formatTime24H(appt.getEndTime()),
                appt.getPurpose(),
                appt.getCategory());
        }
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("Total appointments: " + appointments.size());
    }
    
    /**
     * View upcoming appointments
     */
    private void viewUpcomingAppointments() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        List<Appointment> appointments = service.getUpcomingAppointments(username);
        
        if (appointments.isEmpty()) {
            System.out.println("No appointments in the next 7 days");
            return;
        }
        
        System.out.println("\nUpcoming appointments for user '" + username + "' (next 7 days):");
        System.out.println("═══════════════════════════════════════════════════════════════");
        for (Appointment appt : appointments) {
            System.out.printf("📅 %s %s-%s%n   %s (Category: %s)%n%n",
                DateTimeValidator.getFriendlyDateString(appt.getDate()),
                DateTimeValidator.formatTime24H(appt.getStartTime()),
                DateTimeValidator.formatTime24H(appt.getEndTime()),
                appt.getPurpose(),
                appt.getCategory());
        }
    }
    
    /**
     * Check appointment
     */
    private void checkAppointment() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Please enter date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = DateTimeValidator.parseDate(dateStr);
        
        System.out.print("Please enter time (HH:mm): ");
        String timeStr = scanner.nextLine().trim();
        LocalTime time = DateTimeValidator.parseTime24H(timeStr);
        
        Appointment appointment = service.checkAppointment(username, date, time);
        
        if (appointment != null) {
            System.out.println("\n✓ Found appointment:");
            System.out.println("  Date: " + DateTimeValidator.formatDate(appointment.getDate()));
            System.out.println("  Time: " + DateTimeValidator.formatTime24H(appointment.getStartTime()) +
                             " - " + DateTimeValidator.formatTime24H(appointment.getEndTime()));
            System.out.println("  Purpose: " + appointment.getPurpose());
            System.out.println("  Category: " + appointment.getCategory());
        } else {
            System.out.println("✗ No appointment at this time");
        }
    }
    
    /**
     * Get appointment purpose
     */
    private void retrievePurpose() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Please enter appointment date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine().trim();
        LocalDate date = DateTimeValidator.parseDate(dateStr);
        
        System.out.print("Please enter start time (HH:mm): ");
        String startTimeStr = scanner.nextLine().trim();
        LocalTime startTime = DateTimeValidator.parseTime24H(startTimeStr);
        
        String purpose = service.getAppointmentPurpose(username, date, startTime);
        System.out.println("Appointment purpose: " + purpose);
    }
    
    /**
     * Search appointments
     */
    private void searchAppointments() throws AppointmentException {
        System.out.print("Please enter username: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("Please enter search keyword: ");
        String keyword = scanner.nextLine().trim();
        
        List<Appointment> results = service.searchAppointments(username, keyword);
        
        if (results.isEmpty()) {
            System.out.println("No matching appointments found");
            return;
        }
        
        System.out.println("\nSearch results:");
        System.out.println("═══════════════════════════════════════════════════════════════");
        for (Appointment appt : results) {
            System.out.printf("📅 %s %s-%s%n   %s (Category: %s)%n%n",
                DateTimeValidator.formatDate(appt.getDate()),
                DateTimeValidator.formatTime24H(appt.getStartTime()),
                DateTimeValidator.formatTime24H(appt.getEndTime()),
                appt.getPurpose(),
                appt.getCategory());
        }
        System.out.println("Found " + results.size() + " matching appointments");
    }
    
    /**
     * Show statistics
     */
    private void showStatistics() {
        System.out.println("\n" + service.getStatistics());
        System.out.println("\nCleaning expired appointments...");
        int cleaned = service.cleanExpiredAppointments();
        System.out.println("Cleaned " + cleaned + " expired appointments");
    }
    
    /**
     * Export data
     */
    private void exportData() {
        System.out.print("Please enter export filename (e.g., appointments.csv): ");
        String filename = scanner.nextLine().trim();
        
        if (filename.isEmpty()) {
            filename = "appointments_export.csv";
        }
        
        if (service.exportToCSV(filename)) {
            System.out.println("✓ Data successfully exported to: " + filename);
        } else {
            System.out.println("✗ Failed to export data");
        }
    }
    
    /**
     * Exit system
     */
    private void exit() {
        System.out.println("\nSaving data...");
        if (service.saveData()) {
            System.out.println("✓ Data saved successfully");
        } else {
            System.out.println("✗ Failed to save data");
        }
        System.out.println("\nThank you for using the Appointment Management System! Goodbye!");
        scanner.close();
    }
}

