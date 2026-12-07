package com.mycompany.tradingsim;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserSessionTest {

    @BeforeEach
    void setUp() {
        UserSession.clearSession();
    }

    @AfterEach
    void tearDown() {
        UserSession.clearSession();
    }

    @Test
    void testDefaultGuestStateWhenLoggedOut() {
        assertFalse(UserSession.isLoggedIn());
        assertEquals("GuestUser", UserSession.getLoggedInUser());
    }

    @Test
    void testSetAndGetLoggedInUser() {
        UserSession.setLoggedInUser("daniyal01");

        assertTrue(UserSession.isLoggedIn());
        assertEquals("daniyal01", UserSession.getLoggedInUser());
    }

    @Test
    void testClearSessionResetsToGuest() {
        UserSession.setLoggedInUser("daniyal01");
        UserSession.clearSession();

        assertFalse(UserSession.isLoggedIn());
        assertEquals("GuestUser", UserSession.getLoggedInUser());
    }
}