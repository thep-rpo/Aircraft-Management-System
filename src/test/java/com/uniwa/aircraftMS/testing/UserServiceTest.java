package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.dao.UserDAO;
import com.uniwa.aircraftMS.model.User;
import com.uniwa.aircraftMS.service.UserService;
import com.uniwa.aircraftMS.utils.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserDAO mockUserDao;

    @InjectMocks
    private UserService userService; // Εδώ το Mockito περνάει αυτόματα το ψεύτικο DAO!

    @Test
    public void testAuthenticate_UserNotFoundReturnsFalse() throws Exception {
        // Λέμε στο Mock: "Αν ψάξουν τον unknown_user, επέστρεψε null"
        Mockito.when(mockUserDao.fetchUserForAuth("unknown_user")).thenReturn(null);
        
        boolean result = userService.authenticate("unknown_user", "password123");
        
        assertFalse(result, "Πρέπει να επιστρέφει false αν ο χρήστης δεν βρεθεί στη βάση.");
    }

    @Test
    public void testAuthenticate_LockedAccountThrowsException() throws Exception {
        User lockedUser = new User();
        lockedUser.setUsername("hacker");
        // Βάζουμε τον λογαριασμό να είναι κλειδωμένος μέχρι αύριο
        lockedUser.setLockedUntil(LocalDateTime.now().plusDays(1));

        Mockito.when(mockUserDao.fetchUserForAuth("hacker")).thenReturn(lockedUser);

        // Περιμένουμε το Service να πετάξει SecurityException
        Exception exception = assertThrows(SecurityException.class, () -> {
            userService.authenticate("hacker", "any_password");
        });
        
        assertTrue(exception.getMessage().contains("Ο λογαριασμός είναι κλειδωμένος"));
    }

    @Test
    public void testAuthenticate_WrongPasswordReturnsFalse() throws Exception {
        User validUser = new User();
        validUser.setUserId(10);
        validUser.setUsername("voug");
        // Αποθηκεύουμε το Hash για τον κωδικό "CorrectPass"
        validUser.setPasswordHash(PasswordHasher.hashPassword("CorrectPass"));
        validUser.setFailedLoginAttempts(0);

        Mockito.when(mockUserDao.fetchUserForAuth("voug")).thenReturn(validUser);

        // Προσπαθούμε να συνδεθούμε με λάθος κωδικό ("WrongPass")
        boolean result = userService.authenticate("voug", "WrongPass");
        
        assertFalse(result, "Πρέπει να επιστρέφει false για λανθασμένο κωδικό.");
        
        // BONUS: Ελέγχουμε αν το Service έδωσε όντως εντολή στο DAO να καταγράψει την αποτυχημένη προσπάθεια!
        Mockito.verify(mockUserDao, Mockito.times(1))
               .updateFailedLogin(Mockito.eq(10), Mockito.eq(1), Mockito.any());
    }
}