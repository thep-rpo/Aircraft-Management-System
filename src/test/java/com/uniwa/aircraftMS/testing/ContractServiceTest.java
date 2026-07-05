package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.service.ContractService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.uniwa.aircraftMS.dao.ContractDAO;
import com.uniwa.aircraftMS.service.BudgetService;
import com.uniwa.aircraftMS.dao.AircraftDAO;
import org.mockito.MockedConstruction;
import java.sql.Connection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ContractServiceTest {

    @Test
    public void testCreateNewContract_NegativeQuantityThrowsException() {
        ContractService service = new ContractService();
        
        Contract c = new Contract();
        c.setQuantity(-5); // Λάθος: Αρνητική ποσότητα
        c.setTotalCost(1000000);

        // Το σύστημα πρέπει να πετάξει IllegalArgumentException πριν καν ψάξει τη βάση
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.createNewContract(c, new ArrayList<>(), 1);
        });
        
        assertEquals("Η ποσότητα πρέπει να είναι θετική.", exception.getMessage());
    }

    @Test
    public void testCreateNewContract_NegativeCostThrowsException() {
        ContractService service = new ContractService();
        
        Contract c = new Contract();
        c.setQuantity(5);
        c.setTotalCost(-50000); // Λάθος: Αρνητικό συνολικό κόστος

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            service.createNewContract(c, new ArrayList<>(), 1);
        });
        
        assertEquals("Το συνολικό κόστος πρέπει να είναι θετικό.", exception.getMessage());
    }

    @Test
    public void testCreateNewContract_MismatchedDeliveriesReturnsError() {
        ContractService service = new ContractService();
        
        Contract c = new Contract();
        c.setQuantity(10); // Η σύμβαση λέει ότι αγοράζουμε 10 αεροσκάφη
        c.setTotalCost(5000000);
        
        // Φτιάχνουμε ένα ψεύτικο (mock) DTO παραδόσεων που λέει ότι θα παραδοθούν μόνο 8
        DeliveryScheduleDTO mockDelivery = Mockito.mock(DeliveryScheduleDTO.class);
        Mockito.when(mockDelivery.getQuantity()).thenReturn(8);
        
        List<DeliveryScheduleDTO> deliveries = Arrays.asList(mockDelivery);

        // Το Service πρέπει να εντοπίσει τη διαφορά (10 != 8) και να επιστρέψει τον κωδικό λάθους
        String result = service.createNewContract(c, deliveries, 1);
        
        assertEquals("INVALID_DELIVERY_QUANTITY", result, "Πρέπει να επιστρέφει σφάλμα όταν οι παραδόσεις δεν ισούνται με τη συνολική ποσότητα.");
    }
    
    @Test
    public void testRegisterDelivery_ZeroOrNegativeQuantityReturnsError() {
        ContractService service = new ContractService();
        
        // Προσπαθούμε να καταχωρήσουμε παραλαβή για 0 αεροσκάφη
        String resultZero = service.registerDelivery(1, 100, 0);
        // Προσπαθούμε να καταχωρήσουμε παραλαβή για αρνητικό αριθμό (-2)
        String resultNegative = service.registerDelivery(1, 100, -2);
        
        // Το σύστημα πρέπει να μας "κόψει" με το κατάλληλο μήνυμα λάθους
        assertEquals("INVALID_DELIVERY_QUANTITY", resultZero, "Η καταχώρηση 0 αεροσκαφών πρέπει να απορρίπτεται.");
        assertEquals("INVALID_DELIVERY_QUANTITY", resultNegative, "Η καταχώρηση αρνητικών αεροσκαφών πρέπει να απορρίπτεται.");
    }

    @Test
    public void testModifyContract_MismatchedDeliveriesReturnsError() {
        ContractService service = new ContractService();
        
        Contract c = new Contract();
        c.setContractId(1);
        c.setQuantity(5); // Η τροποποιημένη σύμβαση λέει 5 αεροσκάφη
        
        // Φτιάχνουμε ένα ψεύτικο DTO που λέει ότι θα παραδοθούν μόνο 3
        DeliveryScheduleDTO mockDelivery = Mockito.mock(DeliveryScheduleDTO.class);
        Mockito.when(mockDelivery.getQuantity()).thenReturn(3);
        
        List<DeliveryScheduleDTO> deliveries = Arrays.asList(mockDelivery);

        // Καλούμε την modifyContract (όχι την create)
        String result = service.modifyContract(c, deliveries);
        
        assertEquals("INVALID_DELIVERY_QUANTITY", result, "Η τροποποίηση πρέπει να ακυρώνεται αν οι ποσότητες δεν ταιριάζουν.");
    }
    
    @Test
    public void testStartContractCancellation_InvalidStatusReturnsError() throws Exception {
        try (MockedConstruction<ContractDAO> mockedContractDao = Mockito.mockConstruction(ContractDAO.class);
             MockedConstruction<BudgetService> mockedBudget = Mockito.mockConstruction(BudgetService.class);
             MockedConstruction<AircraftDAO> mockedAircraft = Mockito.mockConstruction(AircraftDAO.class)) {
            
            ContractService service = new ContractService();
            ContractDAO mockDao = mockedContractDao.constructed().get(0);
            
            // 1. Δημιουργούμε ένα "ψεύτικο" Connection για να μην παίρνουμε null
            Connection mockConn = Mockito.mock(Connection.class);
            Mockito.when(mockDao.openConnection()).thenReturn(mockConn);
            
            Contract c = new Contract();
            c.setContractId(3);
            c.setStatus("ΠΑΡΑΔΟΘΗΚΕ"); // Λάθος status για ακύρωση
            
            // 2. Ζητάμε το συγκεκριμένο mockConn
            Mockito.when(mockDao.findById(Mockito.eq(mockConn), Mockito.eq(3))).thenReturn(c);
            
            String result = service.startContractCancellation(3);
            
            assertEquals("INVALID_STATUS", result, "Πρέπει να επιστρέφει INVALID_STATUS αν η σύμβαση δεν είναι ΕΝΕΡΓΗ.");
        }
    }

    @Test
    public void testFinalizeContractCancellation_InvalidStatusReturnsError() throws Exception {
        try (MockedConstruction<ContractDAO> mockedContractDao = Mockito.mockConstruction(ContractDAO.class);
             MockedConstruction<BudgetService> mockedBudget = Mockito.mockConstruction(BudgetService.class);
             MockedConstruction<AircraftDAO> mockedAircraft = Mockito.mockConstruction(AircraftDAO.class)) {
            
            ContractService service = new ContractService();
            ContractDAO mockDao = mockedContractDao.constructed().get(0);
            
            // 1. Ψεύτικο Connection και εδώ
            Connection mockConn = Mockito.mock(Connection.class);
            Mockito.when(mockDao.openConnection()).thenReturn(mockConn);
            
            Contract c = new Contract();
            c.setContractId(5);
            c.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ"); // Λάθος status, δεν έχει μπει σε διαπραγμάτευση
            
            Mockito.when(mockDao.findById(Mockito.eq(mockConn), Mockito.eq(5))).thenReturn(c);
            
            String result = service.finalizeContractCancellation(5, 10000, 1);
            
            assertEquals("INVALID_STATUS", result, "Πρέπει να επιστρέφει INVALID_STATUS αν η σύμβαση δεν είναι σε κατάσταση ΥΠΟ ΔΙΑΠΡΑΓΜΑΤΕΥΣΗ.");
        }
    }
}