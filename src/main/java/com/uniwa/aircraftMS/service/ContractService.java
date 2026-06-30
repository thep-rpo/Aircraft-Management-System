package com.uniwa.aircraftMS.service;

import java.sql.*;
import com.uniwa.aircraftMS.dao.ContractDAO;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

public class ContractService {
    private final ContractDAO contractDAO = new ContractDAO();
    private final BudgetService budgetService = new BudgetService(); // Προσθήκη για τον έλεγχο κονδυλίου

    
    /**
     * Δημιουργία Σύμβασης με έλεγχο προϋπολογισμού.
     * Επιστρέφει String για να ξέρει ο Controller ακριβώς τι πήγε στραβά (π.χ. UI Alert).
     */
    public String createNewContract(
            Contract c,
            List<DeliveryScheduleDTO> deliveries,
            int currentUserId) {

        if (c.getQuantity() <= 0)
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι θετική.");

        if (c.getTotalCost() <= 0)
            throw new IllegalArgumentException("Το συνολικό κόστος πρέπει να είναι θετικό.");

	     // Το σύνολο των προγραμματισμένων παραδόσεων πρέπει να ισούται
	     // με την ποσότητα της σύμβασης.
	     int totalScheduled = deliveries.stream()
	             .mapToInt(DeliveryScheduleDTO::getQuantity)
	             .sum();
	
	     if (totalScheduled != c.getQuantity()) {
	         return "INVALID_DELIVERY_QUANTITY";
	     }
	     
	    Connection conn = null;
        
        try {

            conn = contractDAO.openConnection();

            conn.setAutoCommit(false);

            Budget currentBudget = budgetService.getLatestBudget(conn);

            if (currentBudget == null) {
                conn.rollback();
                return "DB_ERROR";
            }

            long oldAmount = currentBudget.getRemainingBalance();
            
            boolean hasFunds =
                    budgetService.deductFromBudget(
                            conn,
                            c.getTotalCost());

            if (!hasFunds) {

                conn.rollback();

                return "INSUFFICIENT_FUNDS";
            }
            
            long newAmount = oldAmount - c.getTotalCost();

            c.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ");

            int contractId =
                    contractDAO.insertAndReturnId(conn, c);

            if (contractId <= 0) {

                conn.rollback();

                return "DB_ERROR";
            }

            contractDAO.insertDeliverySchedule(
                    conn,
                    contractId,
                    deliveries);
            
            budgetService.insertBudgetLog(
                    conn,
                    currentBudget.getBudgetId(),
                    currentUserId,
                    oldAmount,
                    newAmount);

            conn.commit();

            return "SUCCESS";

        }
        catch (SQLException ex) {

            try {

                if (conn != null) {
                    conn.rollback();
                }

            } catch (SQLException e) {

                e.printStackTrace();

            }

            ex.printStackTrace();

            return "DB_ERROR";
        }
        finally {

        	try
        	{
        		if (conn != null) {
                    conn.close();
                }
        	}
        	catch(Exception e)
        	{
        		e.printStackTrace();
        	}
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
     * Επιστρέφει όλους τους διαθέσιμους κατασκευαστές.
     */
    public List<String> getAllManufacturers() {

        try {
            return contractDAO.getAllManufacturers();
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
    }
    
    /**
     * Επιστρέφει όλα τα μοντέλα του επιλεγμένου κατασκευαστή.
     */
    public List<AircraftModelDTO> getModelsByManufacturer(String manufacturer) {

        try {
            return contractDAO.getModelsByManufacturer(manufacturer);
        } catch (SQLException e) {
            e.printStackTrace();
            return List.of();
        }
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
    
    public BigDecimal getModelUnitCost(int modelId) {

        try {

            return contractDAO.getModelUnitCost(modelId);

        } catch (SQLException e) {

            e.printStackTrace();

            return BigDecimal.ZERO;

        }

    }
}