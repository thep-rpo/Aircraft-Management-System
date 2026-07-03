package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.dao.AircraftModelDAO;
import com.uniwa.aircraftMS.model.AircraftModel;
import com.uniwa.aircraftMS.service.AircraftModelService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AircraftModelServiceTest {

    @Test
    public void testGetAllModels() {
        try (MockedConstruction<AircraftModelDAO> mocked = Mockito.mockConstruction(AircraftModelDAO.class)) {
            AircraftModelService service = new AircraftModelService();
            AircraftModelDAO mockDao = mocked.constructed().get(0);

            // Φτιάχνουμε ένα ψεύτικο μοντέλο αεροσκάφους
            AircraftModel model = new AircraftModel();
            model.setName("F-16 Viper"); // Διορθώθηκε σε setName()
            
            // Λέμε στο Mockito να επιστρέψει μια λίστα που περιέχει αυτό το μοντέλο
            Mockito.when(mockDao.findAll()).thenReturn(Arrays.asList(model));

            List<AircraftModel> result = service.getAllModels();

            // Ελέγχουμε αν το Service μας έφερε σωστά τη λίστα
            assertEquals(1, result.size());
            assertEquals("F-16 Viper", result.get(0).getName()); // Διορθώθηκε σε getName()
        }
    }

    @Test
    public void testSaveModel_Success() {
        try (MockedConstruction<AircraftModelDAO> mocked = Mockito.mockConstruction(AircraftModelDAO.class)) {
            AircraftModelService service = new AircraftModelService();
            AircraftModelDAO mockDao = mocked.constructed().get(0);

            AircraftModel model = new AircraftModel();
            model.setName("Rafale"); // Διορθώθηκε σε setName()

            Mockito.when(mockDao.insert(model)).thenReturn(true);

            boolean result = service.saveModel(model);
            
            assertTrue(result, "Πρέπει να επιστρέψει true όταν η αποθήκευση του μοντέλου πετύχει.");
        }
    }
}