package com.appointment.system.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DateTimeValidator utility class
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
@DisplayName("DateTimeValidator utility class tests")
class DateTimeValidatorTest {
    
    @Test
    @DisplayName("Test parse valid date")
    void testParseValidDate() {
        LocalDate date = DateTimeValidator.parseDate("2025-10-03");
        assertNotNull(date);
        assertEquals(2025, date.getYear());
        assertEquals(10, date.getMonthValue());
        assertEquals(3, date.getDayOfMonth());
    }
    
    @Test
    @DisplayName("Test parse invalid date format")
    void testParseInvalidDateFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseDate("03/10/2025");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseDate("2025-13-01");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseDate("invalid");
        });
    }
    
    @Test
    @DisplayName("Test parse valid 12-hour time")
    void testParseValidTime12H() {
        LocalTime time1 = DateTimeValidator.parseTime12H("09:30 AM");
        assertEquals(9, time1.getHour());
        assertEquals(30, time1.getMinute());
        
        LocalTime time2 = DateTimeValidator.parseTime12H("02:15 PM");
        assertEquals(14, time2.getHour());
        assertEquals(15, time2.getMinute());
        
        LocalTime time3 = DateTimeValidator.parseTime12H("12:00 AM");
        assertEquals(0, time3.getHour());
        assertEquals(0, time3.getMinute());
        
        LocalTime time4 = DateTimeValidator.parseTime12H("12:00 PM");
        assertEquals(12, time4.getHour());
        assertEquals(0, time4.getMinute());
    }
    
    @Test
    @DisplayName("Test parse invalid 12-hour time format")
    void testParseInvalidTime12H() {
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseTime12H("25:00 AM");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseTime12H("09:60 AM");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseTime12H("09:30");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            DateTimeValidator.parseTime12H("invalid");
        });
    }
    
    @Test
    @DisplayName("Test format date")
    void testFormatDate() {
        LocalDate date = LocalDate.of(2025, 10, 3);
        String formatted = DateTimeValidator.formatDate(date);
        assertEquals("2025-10-03", formatted);
    }
    
    @Test
    @DisplayName("Test format 12-hour time")
    void testFormatTime12H() {
        LocalTime time1 = LocalTime.of(9, 30);
        String formatted1 = DateTimeValidator.formatTime12H(time1);
        assertEquals("09:30 AM", formatted1);
        
        LocalTime time2 = LocalTime.of(14, 15);
        String formatted2 = DateTimeValidator.formatTime12H(time2);
        assertEquals("02:15 PM", formatted2);
        
        LocalTime time3 = LocalTime.of(0, 0);
        String formatted3 = DateTimeValidator.formatTime12H(time3);
        assertEquals("12:00 AM", formatted3);
        
        LocalTime time4 = LocalTime.of(12, 0);
        String formatted4 = DateTimeValidator.formatTime12H(time4);
        assertEquals("12:00 PM", formatted4);
    }
    
    @Test
    @DisplayName("Test validate future date")
    void testValidateFutureDate() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate yesterday = today.minusDays(1);
        
        // Valid future date
        assertTrue(DateTimeValidator.isValidFutureDate(tomorrow));
        
        // Invalid past date
        assertFalse(DateTimeValidator.isValidFutureDate(yesterday));
        
        // Today should be valid
        assertTrue(DateTimeValidator.isValidFutureDate(today));
    }
    
    @Test
    @DisplayName("Test validate time range")
    void testValidateTimeRange() {
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        LocalTime invalidEndTime = LocalTime.of(9, 0);
        
        assertTrue(DateTimeValidator.isValidTimeRange(startTime, endTime));
        assertFalse(DateTimeValidator.isValidTimeRange(startTime, invalidEndTime));
        assertFalse(DateTimeValidator.isValidTimeRange(startTime, startTime));
    }
    
    @Test
    @DisplayName("Test validate appointment time range")
    void testValidateAppointmentTimeRange() {
        LocalTime startTime = LocalTime.of(10, 0);
        LocalTime endTime = LocalTime.of(11, 0);
        LocalTime invalidEndTime = LocalTime.of(9, 0);
        
        assertTrue(DateTimeValidator.isValidTimeRange(startTime, endTime));
        assertFalse(DateTimeValidator.isValidTimeRange(startTime, invalidEndTime));
        assertFalse(DateTimeValidator.isValidTimeRange(startTime, startTime));
    }
    
    @Test
    @DisplayName("Test get friendly date string")
    void testGetFriendlyDateString() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate yesterday = today.minusDays(1);
        LocalDate otherDate = today.plusDays(5);
        
        assertEquals("Today", DateTimeValidator.getFriendlyDateString(today));
        assertEquals("Tomorrow", DateTimeValidator.getFriendlyDateString(tomorrow));
        assertEquals("Yesterday", DateTimeValidator.getFriendlyDateString(yesterday));
        assertEquals("2025-10-07", DateTimeValidator.getFriendlyDateString(otherDate));
    }
    
    
    @Test
    @DisplayName("Test utility class cannot be instantiated")
    void testCannotInstantiate() {
        try {
            java.lang.reflect.Constructor<DateTimeValidator> constructor =
                DateTimeValidator.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            constructor.newInstance();
            fail("Should throw an exception");
        } catch (Exception e) {
            // Should throw InvocationTargetException, whose cause is AssertionError
            assertTrue(e.getCause() instanceof AssertionError);
        }
    }
    
    @Test
    @DisplayName("Test edge cases for time parsing")
    void testEdgeCasesForTimeParsing() {
        // Test midnight
        LocalTime midnight = DateTimeValidator.parseTime12H("12:00 AM");
        assertEquals(0, midnight.getHour());
        assertEquals(0, midnight.getMinute());
        
        // Test noon
        LocalTime noon = DateTimeValidator.parseTime12H("12:00 PM");
        assertEquals(12, noon.getHour());
        assertEquals(0, noon.getMinute());
        
        // Test 1 minute before midnight
        LocalTime beforeMidnight = DateTimeValidator.parseTime12H("11:59 PM");
        assertEquals(23, beforeMidnight.getHour());
        assertEquals(59, beforeMidnight.getMinute());
        
        // Test 1 minute after midnight
        LocalTime afterMidnight = DateTimeValidator.parseTime12H("12:01 AM");
        assertEquals(0, afterMidnight.getHour());
        assertEquals(1, afterMidnight.getMinute());
    }
    
}