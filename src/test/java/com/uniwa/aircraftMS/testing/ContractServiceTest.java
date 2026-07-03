package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.service.ContractService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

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
}