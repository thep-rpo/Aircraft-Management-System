package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.utils.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SessionManagerTest {

    private SessionManager sessionManager;

    @BeforeEach
    public void setUp() {
        // Πριν από κάθε επιμέρους τεστ, παίρνουμε το instance και καθαρίζουμε τα δεδομένα
        sessionManager = SessionManager.getInstance();
        sessionManager.cleanSession();
    }

    @Test
    public void testSingletonInstance() {
        // Επιβεβαίωση ότι το Singleton μοτίβο λειτουργεί σωστά
        SessionManager instance1 = SessionManager.getInstance();
        SessionManager instance2 = SessionManager.getInstance();
        
        assertSame(instance1, instance2, "Και οι δύο μεταβλητές πρέπει να δείχνουν στο ίδιο ακριβώς αντικείμενο στη μνήμη.");
    }

    @Test
    public void testStartSession() {
        // Εκκίνηση μιας συνεδρίας (Login)
        sessionManager.startSession(101, "admin_user", "Administrator", true);
        
        assertTrue(sessionManager.isLoggedIn());
        assertEquals(101, sessionManager.getUserId());
        assertEquals("admin_user", sessionManager.getUsername());
        assertEquals("Administrator", sessionManager.getRole());
        assertTrue(sessionManager.isRoleAdmin());
    }

    @Test
    public void testCleanSession() {
        // 1. Ξεκινάμε μια συνεδρία
        sessionManager.startSession(5, "commander1", "Squadron Commander", false);
        
        // 2. Κάνουμε Logout (clean)
        sessionManager.cleanSession();
        
        // 3. Ελέγχουμε ότι διαγράφηκαν όλα τα δεδομένα
        assertFalse(sessionManager.isLoggedIn());
        assertEquals(0, sessionManager.getUserId());
        assertNull(sessionManager.getUsername());
        assertNull(sessionManager.getRole());
        assertFalse(sessionManager.isRoleAdmin());
    }
}