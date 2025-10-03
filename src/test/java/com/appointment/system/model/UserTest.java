package com.appointment.system.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for User class
 * 
 * @author QIYUAN ZHU
 * @date 2025-10-03
 */
@DisplayName("User class tests")
class UserTest {
    
    private User user;
    
    @BeforeEach
    void setUp() {
        user = new User("testuser");
    }
    
    @Test
    @DisplayName("Test user creation - valid username")
    void testCreateUserWithValidUsername() {
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertNotNull(user.getAppointmentDiary());
    }
    
    @Test
    @DisplayName("Test user creation - username converted to lowercase")
    void testUsernameConvertedToLowercase() {
        User upperCaseUser = new User("TESTUSER");
        assertEquals("testuser", upperCaseUser.getUsername());
    }
    
    @Test
    @DisplayName("Test user creation - with email")
    void testCreateUserWithEmail() {
        User userWithEmail = new User("john.doe", "john@example.com");
        assertEquals("john.doe", userWithEmail.getUsername());
        assertEquals("john@example.com", userWithEmail.getEmail());
    }
    
    @Test
    @DisplayName("Test user creation - invalid username (empty string)")
    void testCreateUserWithEmptyUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("");
        });
    }
    
    @Test
    @DisplayName("Test user creation - invalid username (null)")
    void testCreateUserWithNullUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User(null);
        });
    }
    
    @Test
    @DisplayName("Test user creation - invalid username (special characters)")
    void testCreateUserWithSpecialCharacters() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("user@#$");
        });
    }
    
    @Test
    @DisplayName("Test username validation - valid usernames")
    void testValidUsernameValidation() {
        assertTrue(User.isValidUsername("john"));
        assertTrue(User.isValidUsername("john123"));
        assertTrue(User.isValidUsername("john.doe"));
        assertTrue(User.isValidUsername("john_doe"));
    }
    
    @Test
    @DisplayName("Test username validation - invalid usernames")
    void testInvalidUsernameValidation() {
        assertFalse(User.isValidUsername(null));
        assertFalse(User.isValidUsername(""));
        assertFalse(User.isValidUsername("   "));
        assertFalse(User.isValidUsername("user@domain"));
        assertFalse(User.isValidUsername("user-name"));
        assertFalse(User.isValidUsername("user name"));
    }
    
    @Test
    @DisplayName("Test get appointment count")
    void testGetAppointmentCount() {
        assertEquals(0, user.getAppointmentCount());
    }
    
    @Test
    @DisplayName("Test set email")
    void testSetEmail() {
        user.setEmail("test@example.com");
        assertEquals("test@example.com", user.getEmail());
    }
    
    @Test
    @DisplayName("Test user equals method")
    void testUserEquals() {
        User user1 = new User("john");
        User user2 = new User("john");
        User user3 = new User("jane");
        
        assertEquals(user1, user2);
        assertNotEquals(user1, user3);
        assertEquals(user1, user1);
        assertNotEquals(user1, null);
        assertNotEquals(user1, "john");
    }
    
    @Test
    @DisplayName("Test user hashCode method")
    void testUserHashCode() {
        User user1 = new User("john");
        User user2 = new User("john");
        
        assertEquals(user1.hashCode(), user2.hashCode());
    }
    
    @Test
    @DisplayName("Test user toString method")
    void testUserToString() {
        String result = user.toString();
        assertTrue(result.contains("testuser"));
        assertTrue(result.contains("0")); // 0 appointments
    }
}
