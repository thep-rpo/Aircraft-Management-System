package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.dao.MissionDAO;
import com.uniwa.aircraftMS.model.Mission;
import com.uniwa.aircraftMS.service.MissionService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MissionServiceTest {

    @Test
    public void testScheduleMission_InvalidDurationThrowsException() {
        // Παρακολουθούμε το new MissionDAO() που υπάρχει μέσα στο MissionService
        try (MockedConstruction<MissionDAO> mockedDao = Mockito.mockConstruction(MissionDAO.class)) {
            
            MissionService missionService = new MissionService();

            // Περιμένουμε exception γιατί η διάρκεια (durationHours) είναι 0
            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                missionService.scheduleMission("Εκπαίδευση", LocalDate.now(), 0, 1, 5); 
            });
            
            assertEquals("Invalid Data Format", exception.getMessage());
        }
    }

    @Test
    public void testReserveAircraftForMission_ThrowsExceptionIfListIsEmpty() {
        try (MockedConstruction<MissionDAO> mockedDao = Mockito.mockConstruction(MissionDAO.class)) {
            
            MissionService missionService = new MissionService();
            
            // Φτιάχνουμε μια άδεια λίστα αεροσκαφών
            List<String> emptyList = Arrays.asList();
            
            // Περιμένουμε exception αν η λίστα είναι άδεια
            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                missionService.reserveAircraftForMission(10, emptyList);
            });
            
            assertEquals("Invalid Data Format", exception.getMessage());
        }
    }

    @Test
    public void testModifyMission_Success() throws Exception {
        try (MockedConstruction<MissionDAO> mockedDao = Mockito.mockConstruction(MissionDAO.class)) {
            
            MissionService missionService = new MissionService();
            
            // Παίρνουμε το "ψεύτικο" DAO που δημιουργήθηκε
            MissionDAO mock = mockedDao.constructed().get(0);
            
            Mission m = new Mission();
            m.setId(5);
            m.setType("Περιπολία");
            m.setMissionDate(LocalDate.now());
            m.setDurationHours(3);

            // Λέμε στο Mock: "Αν το Service καλέσει την update, απάντα true"
            Mockito.when(mock.update(m)).thenReturn(true);

            // Βεβαιωνόμαστε ότι ΔΕΝ πετάει κάποιο Exception όταν όλα πάνε καλά
            assertDoesNotThrow(() -> {
                missionService.modifyMission(m);
            });
        }
    }
    
    @Test
    public void testDisengageAircraftFromMission_EmptyListThrowsException() {
    	//Ελέγχει ότι δεν μπορείς να αποδεσμεύσεις αεροσκάφη αν δεν επιλέξεις κανένα από τη λίστα.
        try (MockedConstruction<MissionDAO> mockedDao = Mockito.mockConstruction(MissionDAO.class)) {
            
            MissionService missionService = new MissionService();
            
            // Δημιουργούμε μια άδεια λίστα επιλογών
            List<String> emptyList = Arrays.asList();
            
            // Περιμένουμε exception αν η λίστα είναι άδεια κατά την αποδέσμευση
            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                missionService.disengageAircraftFromMission(10, emptyList);
            });
            
            assertEquals("Invalid Data Format", exception.getMessage(), "Πρέπει να πετάει exception αν η λίστα αεροσκαφών είναι άδεια.");
        }
    }
}