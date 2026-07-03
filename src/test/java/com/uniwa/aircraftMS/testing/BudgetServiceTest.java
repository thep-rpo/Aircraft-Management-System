package com.uniwa.aircraftMS.testing;

import com.uniwa.aircraftMS.dao.BudgetDAO;
import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.service.BudgetService;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

public class BudgetServiceTest {

    @Test
    public void testSaveBudget_RejectsNegativeAmount() {
        // Πιάνουμε το new BudgetDAO() του BudgetService
        try (MockedConstruction<BudgetDAO> mocked = Mockito.mockConstruction(BudgetDAO.class)) {
            
            BudgetService budgetService = new BudgetService();
            
            Budget b = new Budget();
            b.setTotalAmount(-50000); // Αρνητικό ποσό

            String result = budgetService.saveBudget(b);
            assertEquals("INVALID_AMOUNT", result, "Πρέπει να επιστρέψει INVALID_AMOUNT για αρνητικά ποσά.");
        }
    }

    @Test
    public void testSaveBudget_RejectsPastYears() {
        try (MockedConstruction<BudgetDAO> mocked = Mockito.mockConstruction(BudgetDAO.class)) {
            
            BudgetService budgetService = new BudgetService();
            
            Budget b = new Budget();
            b.setTotalAmount(1000000);
            b.setApprovalYear(1995); // Πολύ παλιό έτος

            String result = budgetService.saveBudget(b);
            assertEquals("INVALID_YEAR", result, "Πρέπει να απορρίψει την αποθήκευση για παρελθοντικά έτη.");
        }
    }
}