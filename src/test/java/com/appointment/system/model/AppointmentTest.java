package com.appointment.system.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Appointment class
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
@DisplayName("Appointment class tests")
class AppointmentTest {
    
    private LocalDate today;
    private LocalTime startTime;
    private LocalTime endTime;
    private Appointment appointment;
    
    @BeforeEach
    void setUp() {
        today = LocalDate.now().plusDays(1); // Tomorrow
        startTime = LocalTime.of(10, 0);
        endTime = LocalTime.of(11, 0);
        appointment = new Appointment(today, startTime, endTime, "Meeting", "Work");
    }
    
    @Test
    @DisplayName("Test appointment creation - full constructor")
    void testCreateAppointmentWithFullConstructor() {
        assertNotNull(appointment);
        assertEquals(today, appointment.getDate());
        assertEquals(startTime, appointment.getStartTime());
        assertEquals(endTime, appointment.getEndTime());
        assertEquals("Meeting", appointment.getPurpose());
        assertEquals("Work", appointment.getCategory());
    }
    
    @Test
    @DisplayName("Test appointment creation - basic constructor (with default category)")
    void testCreateAppointmentWithBasicConstructor() {
        Appointment basicAppt = new Appointment(today, startTime, endTime, "Test");
        assertEquals("General", basicAppt.getCategory());
    }
    
    @Test
    @DisplayName("Test appointment conflict detection - with conflict")
    void testConflictsWithOverlapping() {
        // Complete overlap
        Appointment appt1 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment1");
        Appointment appt2 = new Appointment(today, LocalTime.of(10, 30), LocalTime.of(11, 30), "Appointment2");
        assertTrue(appt1.conflictsWith(appt2));
        assertTrue(appt2.conflictsWith(appt1));
        
        // Same start time
        Appointment appt3 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment3");
        Appointment appt4 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(10, 30), "Appointment4");
        assertTrue(appt3.conflictsWith(appt4));
    }
    
    @Test
    @DisplayName("Test appointment conflict detection - no conflict")
    void testConflictsWithNoOverlap() {
        // Different dates
        Appointment appt1 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment1");
        Appointment appt2 = new Appointment(today.plusDays(1), LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment2");
        assertFalse(appt1.conflictsWith(appt2));
        
        // Non-overlapping times
        Appointment appt3 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment3");
        Appointment appt4 = new Appointment(today, LocalTime.of(11, 0), LocalTime.of(12, 0), "Appointment4");
        assertFalse(appt3.conflictsWith(appt4));
    }
    
    @Test
    @DisplayName("Test appointment is on specified date")
    void testIsOnDate() {
        assertTrue(appointment.isOnDate(today));
        assertFalse(appointment.isOnDate(today.plusDays(1)));
    }
    
    @Test
    @DisplayName("Test appointment is expired")
    void testIsExpired() {
        // Future appointment should not be expired
        Appointment futureAppt = new Appointment(
            LocalDate.now().plusDays(1), 
            startTime, 
            endTime, 
            "Future appointment"
        );
        assertFalse(futureAppt.isExpired());
        
        // Past appointment should be expired
        Appointment pastAppt = new Appointment(
            LocalDate.now().minusDays(1), 
            startTime, 
            endTime, 
            "Past appointment"
        );
        assertTrue(pastAppt.isExpired());
    }
    
    @Test
    @DisplayName("Test setter methods")
    void testSetters() {
        LocalDate newDate = today.plusDays(1);
        LocalTime newStart = LocalTime.of(14, 0);
        LocalTime newEnd = LocalTime.of(15, 0);
        
        appointment.setDate(newDate);
        appointment.setStartTime(newStart);
        appointment.setEndTime(newEnd);
        appointment.setPurpose("New purpose");
        appointment.setCategory("Personal");
        
        assertEquals(newDate, appointment.getDate());
        assertEquals(newStart, appointment.getStartTime());
        assertEquals(newEnd, appointment.getEndTime());
        assertEquals("New purpose", appointment.getPurpose());
        assertEquals("Personal", appointment.getCategory());
    }
    
    @Test
    @DisplayName("Test appointment sorting (compareTo)")
    void testCompareTo() {
        Appointment appt1 = new Appointment(today, LocalTime.of(10, 0), LocalTime.of(11, 0), "Appointment1");
        Appointment appt2 = new Appointment(today, LocalTime.of(14, 0), LocalTime.of(15, 0), "Appointment2");
        Appointment appt3 = new Appointment(today.plusDays(1), LocalTime.of(9, 0), LocalTime.of(10, 0), "Appointment3");
        
        assertTrue(appt1.compareTo(appt2) < 0); // appt1 before appt2
        assertTrue(appt2.compareTo(appt1) > 0);
        assertTrue(appt1.compareTo(appt3) < 0); // Different dates
        assertEquals(0, appt1.compareTo(appt1)); // Same appointment
    }
    
    @Test
    @DisplayName("Test appointment equals method")
    void testEquals() {
        Appointment appt1 = new Appointment(today, startTime, endTime, "Meeting", "Work");
        Appointment appt2 = new Appointment(today, startTime, endTime, "Different purpose", "Different category");
        Appointment appt3 = new Appointment(today.plusDays(1), startTime, endTime, "Meeting", "Work");
        
        assertEquals(appt1, appt2); // Same date and time considered equal
        assertNotEquals(appt1, appt3); // Different date
        assertEquals(appt1, appt1);
        assertNotEquals(appt1, null);
    }
    
    @Test
    @DisplayName("Test appointment hashCode method")
    void testHashCode() {
        Appointment appt1 = new Appointment(today, startTime, endTime, "Meeting", "Work");
        Appointment appt2 = new Appointment(today, startTime, endTime, "Different purpose", "Different category");
        
        assertEquals(appt1.hashCode(), appt2.hashCode());
    }
    
    @Test
    @DisplayName("Test appointment toString method")
    void testToString() {
        String result = appointment.toString();
        assertNotNull(result);
        assertTrue(result.contains("Meeting"));
        assertTrue(result.contains("Work"));
    }
}
