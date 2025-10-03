package com.appointment.system.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AppointmentDiary class
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
@DisplayName("AppointmentDiary class tests")
class AppointmentDiaryTest {
    
    private AppointmentDiary diary;
    private LocalDate today;
    private LocalDate tomorrow;
    
    @BeforeEach
    void setUp() {
        diary = new AppointmentDiary();
        today = LocalDate.now();
        tomorrow = today.plusDays(1);
    }
    
    @Test
    @DisplayName("Test create empty appointment diary")
    void testCreateEmptyDiary() {
        assertEquals(0, diary.getAppointmentCount());
        assertTrue(diary.getAllAppointments().isEmpty());
    }
    
    @Test
    @DisplayName("Test add appointment - success")
    void testAddAppointmentSuccess() {
        Appointment appt = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        assertTrue(diary.addAppointment(appt));
        assertEquals(1, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test add appointment - conflict failure")
    void testAddAppointmentConflict() {
        Appointment appt1 = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting1"
        );
        Appointment appt2 = new Appointment(
            tomorrow, 
            LocalTime.of(10, 30), 
            LocalTime.of(11, 30), 
            "Meeting2"
        );
        
        assertTrue(diary.addAppointment(appt1));
        assertFalse(diary.addAppointment(appt2)); // Should fail
        assertEquals(1, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test remove appointment - success")
    void testRemoveAppointmentSuccess() {
        Appointment appt = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        diary.addAppointment(appt);
        assertTrue(diary.removeAppointment(tomorrow, LocalTime.of(10, 0)));
        assertEquals(0, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test remove appointment - not found")
    void testRemoveAppointmentNotFound() {
        assertFalse(diary.removeAppointment(tomorrow, LocalTime.of(10, 0)));
    }
    
    @Test
    @DisplayName("Test update appointment - success")
    void testUpdateAppointmentSuccess() {
        Appointment oldAppt = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Old meeting"
        );
        Appointment newAppt = new Appointment(
            tomorrow, 
            LocalTime.of(14, 0), 
            LocalTime.of(15, 0), 
            "New meeting"
        );
        
        diary.addAppointment(oldAppt);
        assertTrue(diary.updateAppointment(tomorrow, LocalTime.of(10, 0), newAppt));
        
        Appointment found = diary.findAppointment(tomorrow, LocalTime.of(14, 0));
        assertNotNull(found);
        assertEquals("New meeting", found.getPurpose());
    }
    
    @Test
    @DisplayName("Test update appointment - conflict failure")
    void testUpdateAppointmentConflict() {
        Appointment appt1 = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting1"
        );
        Appointment appt2 = new Appointment(
            tomorrow, 
            LocalTime.of(14, 0), 
            LocalTime.of(15, 0), 
            "Meeting2"
        );
        Appointment conflictAppt = new Appointment(
            tomorrow, 
            LocalTime.of(14, 30), 
            LocalTime.of(15, 30), 
            "Conflict meeting"
        );
        
        diary.addAppointment(appt1);
        diary.addAppointment(appt2);
        
        assertFalse(diary.updateAppointment(tomorrow, LocalTime.of(10, 0), conflictAppt));
        assertEquals(2, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test find appointment")
    void testFindAppointment() {
        Appointment appt = new Appointment(
            tomorrow, 
            LocalTime.of(10, 0), 
            LocalTime.of(11, 0), 
            "Meeting"
        );
        
        diary.addAppointment(appt);
        
        Appointment found = diary.findAppointment(tomorrow, LocalTime.of(10, 0));
        assertNotNull(found);
        assertEquals("Meeting", found.getPurpose());
        
        Appointment notFound = diary.findAppointment(tomorrow, LocalTime.of(14, 0));
        assertNull(notFound);
    }
    
    @Test
    @DisplayName("Test get appointments by date")
    void testGetAppointmentsByDate() {
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Meeting2"));
        diary.addAppointment(new Appointment(tomorrow.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting3"));
        
        List<Appointment> appointments = diary.getAppointmentsByDate(tomorrow);
        assertEquals(2, appointments.size());
    }
    
    @Test
    @DisplayName("Test get appointments by date range")
    void testGetAppointmentsByDateRange() {
        LocalDate start = tomorrow;
        LocalDate end = tomorrow.plusDays(3);
        
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1"));
        diary.addAppointment(new Appointment(tomorrow.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting2"));
        diary.addAppointment(new Appointment(tomorrow.plusDays(2), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting3"));
        diary.addAppointment(new Appointment(tomorrow.plusDays(5), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting4"));
        
        List<Appointment> appointments = diary.getAppointmentsByDateRange(start, end);
        assertEquals(3, appointments.size());
    }
    
    @Test
    @DisplayName("Test search appointments by keyword")
    void testSearchByKeyword() {
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Team meeting", "Work"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Client meeting", "Work"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(16, 0), LocalTime.of(17, 0), "Gym", "Personal"));
        
        List<Appointment> results = diary.searchByKeyword("meeting");
        assertEquals(2, results.size());
        
        List<Appointment> workResults = diary.searchByKeyword("Work");
        assertEquals(2, workResults.size());
    }
    
    @Test
    @DisplayName("Test get appointments by category")
    void testGetAppointmentsByCategory() {
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting", "Work"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Training", "Work"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(16, 0), LocalTime.of(17, 0), "Gym", "Personal"));
        
        List<Appointment> workAppointments = diary.getAppointmentsByCategory("Work");
        assertEquals(2, workAppointments.size());
    }
    
    @Test
    @DisplayName("Test get upcoming appointments")
    void testGetUpcomingAppointments() {
        diary.addAppointment(new Appointment(today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1"));
        diary.addAppointment(new Appointment(today.plusDays(3), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting2"));
        diary.addAppointment(new Appointment(today.plusDays(10), LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting3"));
        
        List<Appointment> upcoming = diary.getUpcomingAppointments();
        assertEquals(2, upcoming.size()); // Only within 7 days
    }
    
    @Test
    @DisplayName("Test get expired appointments")
    void testGetExpiredAppointments() {
        diary.addAppointment(new Appointment(today.minusDays(2), LocalTime.of(10, 0), LocalTime.of(11, 0), "Expired1"));
        diary.addAppointment(new Appointment(today.minusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Expired2"));
        diary.addAppointment(new Appointment(today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Future"));
        
        List<Appointment> expired = diary.getExpiredAppointments();
        assertEquals(2, expired.size());
    }
    
    @Test
    @DisplayName("Test check for conflicts")
    void testHasConflict() {
        Appointment appt1 = new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1");
        Appointment appt2 = new Appointment(tomorrow, LocalTime.of(10, 30), LocalTime.of(11, 30), "Meeting2");
        
        diary.addAppointment(appt1);
        assertTrue(diary.hasConflict(appt2));
        
        Appointment appt3 = new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Meeting3");
        assertFalse(diary.hasConflict(appt3));
    }
    
    @Test
    @DisplayName("Test clear all appointments")
    void testClearAllAppointments() {
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Meeting2"));
        
        assertEquals(2, diary.getAppointmentCount());
        
        diary.clearAllAppointments();
        assertEquals(0, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test clear expired appointments")
    void testClearExpiredAppointments() {
        diary.addAppointment(new Appointment(today.minusDays(2), LocalTime.of(10, 0), LocalTime.of(11, 0), "Expired1"));
        diary.addAppointment(new Appointment(today.minusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Expired2"));
        diary.addAppointment(new Appointment(today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Future"));
        
        int cleared = diary.clearExpiredAppointments();
        assertEquals(2, cleared);
        assertEquals(1, diary.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test appointments auto-sorting")
    void testAppointmentsSorted() {
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(14, 0), LocalTime.of(15, 0), "Meeting2"));
        diary.addAppointment(new Appointment(tomorrow, LocalTime.of(10, 0), LocalTime.of(11, 0), "Meeting1"));
        diary.addAppointment(new Appointment(tomorrow.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0), "Meeting3"));
        
        List<Appointment> all = diary.getAllAppointments();
        assertEquals("Meeting1", all.get(0).getPurpose());
        assertEquals("Meeting2", all.get(1).getPurpose());
        assertEquals("Meeting3", all.get(2).getPurpose());
    }
}
