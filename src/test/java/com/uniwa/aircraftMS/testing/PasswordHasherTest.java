package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.utils.PasswordHasher;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {

    @Test
    public void testHashIsDeterministic() {
        // Ο ίδιος κωδικός πρέπει να βγάζει ΠΑΝΤΑ το ίδιο Hash
        String pass = "Secret123!";
        String hash1 = PasswordHasher.hashPassword(pass);
        String hash2 = PasswordHasher.hashPassword(pass);
        
        assertEquals(hash1, hash2, "Τα hashes πρέπει να είναι ολόιδια για το ίδιο password.");
    }

    @Test
    public void testDifferentPasswordsProduceDifferentHashes() {
        // Διαφορετικοί κωδικοί πρέπει να παράγουν εντελώς διαφορετικά αποτελέσματα
        String hash1 = PasswordHasher.hashPassword("PasswordA");
        String hash2 = PasswordHasher.hashPassword("PasswordB");
        
        assertNotEquals(hash1, hash2, "Διαφορετικοί κωδικοί πρέπει να παράγουν διαφορετικά hashes.");
    }

    @Test
    public void testHashLengthIsCorrect() {
        // Το SHA-256 παράγει πάντα ένα hex string ακριβώς 64 χαρακτήρων
        String hash = PasswordHasher.hashPassword("TestPass");
        assertEquals(64, hash.length(), "Το SHA-256 hash πρέπει να αποτελείται από 64 χαρακτήρες.");
    }
}