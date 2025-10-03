package com.appointment.system.service;

import com.appointment.system.exception.AppointmentException;
import com.appointment.system.model.Appointment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AppointmentService class
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
@DisplayName("AppointmentService class tests")
class AppointmentServiceTest {
    
    private AppointmentService service;
    private LocalDate tomorrow;
    private static final String TEST_DATA_FILE = "appointments_data.json";
    
    @BeforeEach
    void setUp() {
        // Delete data file before each test
        deleteDataFile();
        service = new AppointmentService();
        tomorrow = LocalDate.now().plusDays(1);
    }
    
    @AfterEach
    void tearDown() {
        // Clean up data file after each test
        deleteDataFile();
    }
    
    /**
     * Delete test data file
     */
    private void deleteDataFile() {
        File dataFile = new File(TEST_DATA_FILE);
        if (dataFile.exists()) {
            dataFile.delete();
        }
    }
    
    @Test
    @DisplayName("Test add user - success")
    void testAddUserSuccess() throws AppointmentException {
        service.addUser("john");
        List<String> users = service.getAllUsernames();
        
        assertEquals(1, users.size());
        assertTrue(users.contains("john"));
    }
    
    @Test
    @DisplayName("Test add user - username converted to lowercase")
    void testAddUserLowercase() throws AppointmentException {
        service.addUser("JOHN");
        List<String> users = service.getAllUsernames();
        
        assertTrue(users.contains("john"));
        assertFalse(users.contains("JOHN"));
    }
    
    @Test
    @DisplayName("Test add user - empty username failure")
    void testAddUserEmptyUsername() {
        assertThrows(AppointmentException.class, () -> {
            service.addUser("");
        });
        
        assertThrows(AppointmentException.class, () -> {
            service.addUser("   ");
        });
    }
    
    @Test
    @DisplayName("Test add user - user already exists")
    void testAddUserDuplicate() throws AppointmentException {
        service.addUser("john");
        
        assertThrows(AppointmentException.class, () -> {
            service.addUser("john");
        });
    }
    
    @Test
    @DisplayName("Test add user - invalid username")
    void testAddUserInvalidUsername() {
        assertThrows(AppointmentException.class, () -> {
            service.addUser("user@name");
        });
    }
    
    @Test
    @DisplayName("Test delete user - success")
    void testDeleteUserSuccess() throws AppointmentException {
        service.addUser("john");
        service.deleteUser("john");
        
        List<String> users = service.getAllUsernames();
        assertFalse(users.contains("john"));
    }
    
    @Test
    @DisplayName("Test delete user - user not found")
    void testDeleteUserNotFound() {
        assertThrows(AppointmentException.class, () -> {
            service.deleteUser("nonexistent");
        });
    }
    
    @Test
    @DisplayName("Test get all usernames")
    void testGetAllUsernames() throws AppointmentException {
        service.addUser("alice");
        service.addUser("bob");
        service.addUser("charlie");
        
        List<String> users = service.getAllUsernames();
        assertEquals(3, users.size());
        
        // Should be sorted alphabetically
        assertEquals("alice", users.get(0));
        assertEquals("bob", users.get(1));
        assertEquals("charlie", users.get(2));
    }
    
    @Test
    @DisplayName("Test get user - success")
    void testGetUserSuccess() throws AppointmentException {
        service.addUser("john");
        assertNotNull(service.getUser("john"));
    }
    
    @Test
    @DisplayName("Test get user - user not found")
    void testGetUserNotFound() {
        assertThrows(AppointmentException.class, () -> {
            service.getUser("nonexistent");
        });
    }
    
    @Test
    @DisplayName("Test schedule appointment - success")
    void testScheduleAppointmentSuccess() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        List<Appointment> appointments = service.listAllAppointments("john");
        assertEquals(1, appointments.size());
    }
    
    @Test
    @DisplayName("Test schedule appointment - with category")
    void testScheduleAppointmentWithCategory() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting",
            "Work"
        );
        
        List<Appointment> appointments = service.listAllAppointments("john");
        assertEquals("Work", appointments.get(0).getCategory());
    }
    
    @Test
    @DisplayName("Test schedule appointment - time conflict")
    void testScheduleAppointmentConflict() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting1"
        );
        
        assertThrows(AppointmentException.class, () -> {
            service.scheduleAppointment(
                "john", 
                tomorrow, 
                LocalTime.of(10, 30), 
                LocalTime.of(11, 30), 
                "Meeting2"
            );
        });
    }
    
    @Test
    @DisplayName("Test schedule appointment - past date")
    void testScheduleAppointmentPastDate() throws AppointmentException {
        service.addUser("john");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        
        assertThrows(AppointmentException.class, () -> {
            service.scheduleAppointment(
                "john", 
                yesterday, 
                LocalTime.of(10, 0), 
                LocalTime.of(11, 0), 
                "Meeting"
            );
        });
    }
    
    @Test
    @DisplayName("Test schedule appointment - invalid time range")
    void testScheduleAppointmentInvalidTimeRange() throws AppointmentException {
        service.addUser("john");
        
        assertThrows(AppointmentException.class, () -> {
            service.scheduleAppointment(
                "john", 
                tomorrow, 
                LocalTime.of(11, 0), 
                LocalTime.of(10, 0), 
                "Meeting"
            );
        });
    }
    
    @Test
    @DisplayName("Test cancel appointment - success")
    void testCancelAppointmentSuccess() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        service.cancelAppointment("john", tomorrow, LocalTime.of(10, 0));
        
        List<Appointment> appointments = service.listAllAppointments("john");
        assertEquals(0, appointments.size());
    }
    
    @Test
    @DisplayName("Test cancel appointment - appointment not found")
    void testCancelAppointmentNotFound() throws AppointmentException {
        service.addUser("john");
        
        assertThrows(AppointmentException.class, () -> {
            service.cancelAppointment("john", tomorrow, LocalTime.of(10, 0));
        });
    }
    
    @Test
    @DisplayName("Test reschedule appointment - success")
    void testRescheduleAppointmentSuccess() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Old meeting"
        );
        
        service.rescheduleAppointment(
            "john",
            tomorrow,
            LocalTime.of(10, 0),
            tomorrow,
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            "New meeting"
        );
        
        List<Appointment> appointments = service.listAllAppointments("john");
        assertEquals(1, appointments.size());
        assertEquals("New meeting", appointments.get(0).getPurpose());
    }
    
    @Test
    @DisplayName("Test get appointment purpose")
    void testGetAppointmentPurpose() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        String purpose = service.getAppointmentPurpose("john", tomorrow, LocalTime.of(10, 0));
        assertEquals("Meeting", purpose);
    }
    
    @Test
    @DisplayName("Test check appointment")
    void testCheckAppointment() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment(
            "john", 
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        // Should use start time to find appointment
        Appointment found = service.checkAppointment("john", tomorrow, LocalTime.of(10, 0));
        assertNotNull(found);
        assertEquals("Meeting", found.getPurpose());
        
        // Non-existent time should return null
        Appointment notFound = service.checkAppointment("john", tomorrow, LocalTime.of(14, 0));
        assertNull(notFound);
    }
    
    @Test
    @DisplayName("Test list all appointments")
    void testListAllAppointments() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment("john", tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1");
        service.scheduleAppointment("john", tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Meeting2");
        
        List<Appointment> appointments = service.listAllAppointments("john");
        assertEquals(2, appointments.size());
    }
    
    @Test
    @DisplayName("Test get upcoming appointments")
    void testGetUpcomingAppointments() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment("john", tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1");
        service.scheduleAppointment("john", tomorrow.plusDays(10), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting2");
        
        List<Appointment> upcoming = service.getUpcomingAppointments("john");
        assertEquals(1, upcoming.size()); // Only within 7 days
    }
    
    @Test
    @DisplayName("Test search appointments")
    void testSearchAppointments() throws AppointmentException {
        service.addUser("john");
        service.scheduleAppointment("john", tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Team meeting");
        service.scheduleAppointment("john", tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Client visit");
        
        List<Appointment> results = service.searchAppointments("john", "meeting");
        assertEquals(1, results.size());
    }
    
    @Test
    @DisplayName("Test get system statistics")
    void testGetStatistics() throws AppointmentException {
        service.addUser("alice");
        service.addUser("bob");
        service.scheduleAppointment("alice", tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting");
        
        String stats = service.getStatistics();
        assertNotNull(stats);
        assertTrue(stats.contains("2")); // 2 users
        assertTrue(stats.contains("1")); // 1 appointment
    }
}
