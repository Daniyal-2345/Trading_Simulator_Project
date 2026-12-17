package com.mycompany.tradingsim;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    @Test
    void testSupportTicketModelGetters() {
        DatabaseManager.SupportTicket ticket = new DatabaseManager.SupportTicket(
                10,
                "Daniyal",
                "daniyal@example.com",
                "Need help with chart",
                "2026-12-17 20:00:00"
        );

        assertEquals(10, ticket.getId());
        assertEquals("Daniyal", ticket.getName());
        assertEquals("daniyal@example.com", ticket.getEmail());
        assertEquals("Need help with chart", ticket.getMessage());
        assertEquals("2026-12-17 20:00:00", ticket.getCreatedAt());
    }

    @Test
    void testGetUserRoleDefaultFallback() {
        String role = DatabaseManager.getUserRole("non_existent_test_user_999");
        assertNotNull(role);
        assertEquals("user", role);
    }

    @Test
    void testGetUserBalanceFallback() {
        double balance = DatabaseManager.getUserBalance("non_existent_test_user_999");
        assertEquals(100000.0, balance, 0.001);
    }
}