package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.service.AircraftService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

public class AircraftServiceTest {

    @Test
    public void testAddAircraft_ThrowsExceptionWhenSerialIsNull() {
        // Ανοίγουμε την "παγίδα" για το new AircraftDAO()
        try (MockedConstruction<AircraftDAO> mockedDao = Mockito.mockConstruction(AircraftDAO.class)) {
            
            // ΜΟΛΙΣ τώρα φτιάχνουμε το Service. Το Mockito θα του πασάρει το ψεύτικο DAO!
            AircraftService aircraftService = new AircraftService();
            
            Aircraft a = new Aircraft();
            a.setSerialNumber(null); // Δεν βάζουμε Serial Number

            Exception exception = assertThrows(IllegalArgumentException.class, () -> {
                aircraftService.addAircraft(a);
            });

            assertEquals("Το Serial Number είναι υποχρεωτικό.", exception.getMessage());
        }
    }

    @Test
    public void testAddAircraft_Success() {
        try (MockedConstruction<AircraftDAO> mockedDao = Mockito.mockConstruction(AircraftDAO.class)) {
            
            AircraftService aircraftService = new AircraftService();
            
            // Παίρνουμε το ψεύτικο DAO που μόλις δημιουργήθηκε για να του δώσουμε οδηγίες
            AircraftDAO mock = mockedDao.constructed().get(0);
            
            Aircraft a = new Aircraft();
            a.setSerialNumber("F16-SN-999");
            
            // Λέμε στο Mock: "Αν σε καλέσουν, απάντα true"
            Mockito.when(mock.insert(a)).thenReturn(true);

            boolean result = aircraftService.addAircraft(a);
            assertTrue(result, "Το addAircraft πρέπει να επιστρέψει true.");
        }
    }
}