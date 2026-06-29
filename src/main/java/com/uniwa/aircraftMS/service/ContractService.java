package com.uniwa.aircraftMS.service;

import com.uniwa.aircraftMS.dao.ContractDAO;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import java.sql.SQLException;
import java.util.List;

public class ContractService {
    private final ContractDAO contractDAO = new ContractDAO();
    private final BudgetService budgetService = new BudgetService(); // Προσθήκη για τον έλεγχο κονδυλίου

    /**
     * Δημιουργία Σύμβασης με έλεγχο προϋπολογισμού.
     * Επιστρέφει String για να ξέρει ο Controller ακριβώς τι πήγε στραβά (π.χ. UI Alert).
     */
    public String createNewContract(Contract c, int currentUserId) throws IllegalArgumentException {
        // 1. Βασικό Validation
        if (c.getQuantity() <= 0) {
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι θετική.");
        }
        if (c.getTotalCost() <= 0) {
            throw new IllegalArgumentException("Το συνολικό κόστος πρέπει να είναι θετικό.");
        }

        try {
            // 2. Έλεγχος Budget
            boolean hasFunds = budgetService.deductFromBudget(c.getTotalCost(), currentUserId);
            if (!hasFunds) {
                return "INSUFFICIENT_FUNDS"; // Το Controller θα δείξει το αντίστοιχο κόκκινο περίγραμμα
            }

            // 3. Αρχικοποίηση Status & Αποθήκευση
            c.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ");
            boolean isSaved = contractDAO.insert(c);
            
            return isSaved ? "SUCCESS" : "DB_ERROR";

        } catch (SQLException e) {
            e.printStackTrace();
            return "DB_ERROR";
        }
    }

    /**
     * Επιστρέφει τη λίστα για γέμισμα του TableView (χρησιμοποιώντας DTO για το JOIN).
     */
    public List<ContractTableDTO> getAllContractsForTable() {
        try {
            return contractDAO.getAllContractsForTable(); // Υποθέτοντας ότι έβαλες τη μέθοδο στο DAO σου
        } catch (SQLException e) {
            e.printStackTrace();
            return null; 
        }
    }
    
    /**
     * Επιστρέφει τα καθαρά Models (αν τα χρειάζεσαι για άλλη εσωτερική λογική).
     */
    public List<Contract> getAllContracts() {
        // Υποθέτουμε ότι το contractDAO.findAll() υπάρχει ήδη
        return contractDAO.findAll(); 
    }

    /**
     * Τροποποίηση Σύμβασης με έλεγχο παραδόσεων.
     */
    public String updateContract(Contract c) {
        try {
            // UC-ΑΠ-1B (Other §3β): Έλεγχος αν έχει παραδοθεί έστω ένα αεροσκάφος
            boolean hasDeliveries = contractDAO.checkIfContractHasDeliveries(c.getContractId());
            if (hasDeliveries) {
                return "UPDATE_BLOCKED_BY_DELIVERY"; // Απαγορεύεται η τροποποίηση
            }

            boolean isUpdated = contractDAO.update(c);
            return isUpdated ? "SUCCESS" : "DB_ERROR";

        } catch (SQLException e) {
            e.printStackTrace();
            return "DB_ERROR";
        }
    }
}