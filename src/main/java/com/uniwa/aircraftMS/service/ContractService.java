package com.uniwa.aircraftMS.service;

import java.sql.*;
import com.uniwa.aircraftMS.model.Aircraft;
import com.uniwa.aircraftMS.dao.AircraftDAO;
import com.uniwa.aircraftMS.dao.ContractDAO;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.model.Budget;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.dto.ContractDetailsDTO;
import com.uniwa.aircraftMS.dto.ContractEditDTO;
import com.uniwa.aircraftMS.dto.ContractUpdateDTO;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.UUID;

public class ContractService {
    private final ContractDAO contractDAO = new ContractDAO();
    private final BudgetService budgetService = new BudgetService(); // Προσθήκη για τον έλεγχο κονδυλίου
    private final AircraftDAO aircraftDAO = new AircraftDAO();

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

        try (Connection conn = contractDAO.openConnection()) {

            // UC-ΑΠ-1B (Other §3β)
            boolean hasDeliveries =
                    contractDAO.checkIfContractHasDeliveries(
                            conn,
                            c.getContractId());

            if (hasDeliveries) {
                return "UPDATE_BLOCKED_BY_DELIVERY";
            }

            boolean isUpdated =
                    contractDAO.update(conn, c);

            return isUpdated ? "SUCCESS" : "DB_ERROR";

        }
        catch (SQLException e) {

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
    
    public ContractDetailsDTO getContractDetails(int contractId)
            throws SQLException {

        return contractDAO.findDetailsById(contractId);
    }
    
    public ContractEditDTO getContractForEdit(int contractId)
            throws SQLException {

        return contractDAO.findContractForEdit(contractId);
    }
    
    public String updateContract(
            ContractUpdateDTO dto) {

        try {

            boolean success =
                    contractDAO.updateContract(dto);

            return success
                    ? "SUCCESS"
                    : "UPDATE_FAILED";

        }
        catch (Exception ex) {

            ex.printStackTrace();

            return "DB_ERROR";
        }
    }
    
    public boolean contractHasDeliveries(int contractId) {

        try(Connection conn = contractDAO.openConnection())
        {

            return contractDAO.checkIfContractHasDeliveries(conn,contractId);

        }
        catch (Exception ex) {

            ex.printStackTrace();

            return true;
        }
    }
    
    public boolean hasDeliveredAircrafts(int contractId) {

        try(Connection conn = contractDAO.openConnection()) 
        {

            return contractDAO
                    .checkIfContractHasDeliveries(conn,contractId);

        }
        catch (Exception ex) {

            ex.printStackTrace();

            return true;
        }
    }
    
    public List<DeliveryScheduleDTO>
    getContractDeliveries(int contractId) {

        try {

            return contractDAO
                    .getContractDeliveries(contractId);

        }
        catch (Exception ex) {

            ex.printStackTrace();

            return new ArrayList<>();

        }
    }
    
    public List<DeliveryScheduleDTO> getDeliveriesForContract(
            int contractId) {

        try {

            return contractDAO
                    .getDeliveriesForContract(contractId);

        }
        catch (SQLException ex) {

            ex.printStackTrace();

            return new ArrayList<>();

        }

    }
    
    public String modifyContract(
            Contract contract,
            List<DeliveryScheduleDTO> deliveries) {

        Connection conn = null;

        try {

            // 1. Έλεγχος ότι οι ποσότητες των παραδόσεων
            //    ισούνται με την ποσότητα της σύμβασης.

            int totalQuantity =
                    deliveries.stream()
                              .mapToInt(
                                      DeliveryScheduleDTO::getQuantity)
                              .sum();

            if (totalQuantity != contract.getQuantity()) {

                return "INVALID_DELIVERY_QUANTITY";

            }

            conn = contractDAO.openConnection();

            conn.setAutoCommit(false);

            // 2. Ενημέρωση σύμβασης

            if (!contractDAO.update(conn, contract)) {

                conn.rollback();

                return "UPDATE_FAILED";

            }

            // 3. Διαγραφή μελλοντικών παραδόσεων

            contractDAO.deleteFutureDeliveries(
                    conn,
                    contract.getContractId());

            // 4. Εισαγωγή νέων παραδόσεων

            contractDAO.insertDeliverySchedule(
                    conn,
                    contract.getContractId(),
                    deliveries);

            conn.commit();

            return "SUCCESS";

        }
        catch (Exception ex) {

            ex.printStackTrace();

            try {

                if (conn != null) {

                    conn.rollback();

                }

            }
            catch (Exception ignored) {
            }

            return "DB_ERROR";

        }
        finally {

            try {

                if (conn != null) {

                    conn.setAutoCommit(true);

                    conn.close();

                }

            }
            catch (Exception ignored) {
            }

        }

    }
    
    public String updateContract(
            ContractUpdateDTO dto,
            List<DeliveryScheduleDTO> deliveries) {

        Connection conn = null;

        try {

            conn = contractDAO.openConnection();

            conn.setAutoCommit(false);

            if (contractDAO.checkIfContractHasDeliveries(conn,dto.getContractId())) {
                return "HAS_DELIVERIES";
            }

            int total = deliveries.stream()
                    .mapToInt(DeliveryScheduleDTO::getQuantity)
                    .sum();

            if (total != dto.getQuantity()) {
                return "INVALID_DELIVERY_QUANTITY";
            }

            Contract contract = new Contract();

            contract.setContractId(dto.getContractId());
            contract.setModelId(dto.getModelId());
            contract.setQuantity(dto.getQuantity());
            contract.setTotalCost(dto.getTotalCost());
            contract.setStatus("ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ");

            boolean ok = contractDAO.update(conn, contract);

            if (!ok) {

                conn.rollback();

                return "UPDATE_ERROR";
            }

            contractDAO.deleteFutureDeliveries(
                    conn,
                    dto.getContractId());

            for (DeliveryScheduleDTO delivery : deliveries) {

                contractDAO.insertDelivery(
                        conn,
                        dto.getContractId(),
                        delivery);
            }

            conn.commit();

            return "SUCCESS";
        }
        catch (Exception ex) {

            try {

                if (conn != null) {
                    conn.rollback();
                }

            } catch (Exception e) {

                e.printStackTrace();
            }

            ex.printStackTrace();

            return "DB_ERROR";
        }
        finally {

            if (conn != null) {

                try {

                    conn.close();

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }

    public String registerDelivery(
            int contractId,
            int deliveryId,
            int deliveredNow) {

        if (deliveredNow <= 0) {
            return "INVALID_DELIVERY_QUANTITY";
        }

        Connection conn = null;

        try {
            conn = contractDAO.openConnection();
            conn.setAutoCommit(false);

            Contract contract = contractDAO.findById(conn,contractId);

            if (contract == null) {
                conn.rollback();
                return "CONTRACT_NOT_FOUND";
            }

            if ("ΑΚΥΡΩΜΕΝΗ".equals(contract.getStatus())) {
                conn.rollback();
                return "CONTRACT_CANCELED";
            }

            if ("ΠΑΡΑΔΟΘΗΚΕ".equals(contract.getStatus())) {
                conn.rollback();
                return "CONTRACT_ALREADY_DELIVERED";
            }

            boolean deliveryUpdated =
                    contractDAO.registerDelivery(
                            conn,
                            deliveryId,
                            deliveredNow);

            if (!deliveryUpdated) {
                conn.rollback();
                return "INVALID_DELIVERY_QUANTITY";
            }

            // Δημιουργία των νέων αεροσκαφών που μόλις παραδόθηκαν,
            // μέσα στην ίδια συναλλαγή (transaction).
            for (int i = 0; i < deliveredNow; i++) {

                Aircraft aircraft = new Aircraft();

                aircraft.setModelId(contract.getModelId());

                aircraft.setStatus("Flight Ready");

                aircraft.setFlightHours(BigDecimal.ZERO);

                aircraft.setNextServiceThreshold(200);

                aircraft.setSerialNumber(
                        "TMP-" +
                        UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                );

                boolean aircraftInserted =
                        aircraftDAO.insert(conn, aircraft);

                if (!aircraftInserted) {
                    conn.rollback();
                    return "DB_ERROR";
                }
            }

            boolean fullyDelivered =
                    contractDAO.isContractFullyDelivered(
                            conn,
                            contractId);

            if (fullyDelivered) {
                boolean statusUpdated =
                        contractDAO.updateContractStatus(
                                conn,
                                contractId,
                                "ΠΑΡΑΔΟΘΗΚΕ");

                if (!statusUpdated) {
                    conn.rollback();
                    return "DB_ERROR";
                }
            }

            conn.commit();

            return fullyDelivered
                    ? "SUCCESS_FULLY_DELIVERED"
                    : "SUCCESS_PARTIALLY_DELIVERED";

        } catch (SQLException ex) {

            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }

            ex.printStackTrace();

            return "DB_ERROR";

        } finally {

            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

    public List<DeliveryScheduleDTO> getDeliveriesByContract(int contractId) {

        try {

            return contractDAO.getDeliveriesByContract(contractId);

        } catch (SQLException e) {

            e.printStackTrace();

            return new ArrayList<>();

        }

    }
    
    /**
     * ΦΑΣΗ 1: Έναρξη διαδικασίας ακύρωσης (Αλλαγή Status)
     */
    public String startContractCancellation(int contractId) {
        try (Connection conn = contractDAO.openConnection()) {
            
            Contract contract = contractDAO.findById(conn, contractId);
            if (contract == null) return "NOT_FOUND";
            
            if (!"ΕΝΕΡΓΗ - ΠΡΟΣ ΠΑΡΑΔΟΣΗ".equals(contract.getStatus())) {
                return "INVALID_STATUS";
            }

            boolean updated = contractDAO.updateContractStatus(
                    conn, contractId, "ΥΠΟ ΔΙΑΠΡΑΓΜΑΤΕΥΣΗ (ΑΚΥΡΩΣΗ)");
            
            return updated ? "SUCCESS" : "DB_ERROR";

        } catch (SQLException e) {
            e.printStackTrace();
            return "DB_ERROR";
        }
    }

    /**
     * ΦΑΣΗ 2: Οριστική ακύρωση, καταχώρηση ποσού διευθέτησης και επιστροφή χρημάτων στο κονδύλι
     */
    public String finalizeContractCancellation(
            int contractId, 
            long settlementAmount, 
            int currentUserId) {
        
        Connection conn = null;
        try {
            conn = contractDAO.openConnection();
            conn.setAutoCommit(false);

            Contract contract = contractDAO.findById(conn, contractId);
            if (contract == null) {
                conn.rollback();
                return "NOT_FOUND";
            }
            
            if (!"ΥΠΟ ΔΙΑΠΡΑΓΜΑΤΕΥΣΗ (ΑΚΥΡΩΣΗ)".equals(contract.getStatus())) {
                conn.rollback();
                return "INVALID_STATUS";
            }

            // 1. Ενημέρωση της σύμβασης (status = ΑΚΥΡΩΜΕΝΗ, ποσό διευθέτησης)
            boolean updated = contractDAO.updateContractForCancellation(
                    conn, contractId, settlementAmount, "ΑΚΥΡΩΜΕΝΗ");
            
            if (!updated) {
                conn.rollback();
                return "DB_ERROR";
            }

            // 2. Ενημέρωση Κονδυλίου (επιστροφή χρημάτων)
            Budget currentBudget = budgetService.getLatestBudget(conn);
            if (currentBudget != null) {
                long oldAmount = currentBudget.getRemainingBalance();
                long newAmount = oldAmount + settlementAmount; // Τα λεφτά επιστρέφουν στο ταμείο

                /* 
                 * ΠΡΟΣΟΧΗ: Υποθέτω ότι στο BudgetService έχεις μια μέθοδο για προσθήκη χρημάτων.
                 * Αν η μέθοδος σου λέγεται αλλιώς (π.χ. addFundsToBudget), άλλαξε το όνομα παρακάτω.
                 * Αν δεν την έχεις φτιάξει, πρέπει να φτιαχτεί στο BudgetDAO: 
                 * UPDATE budgets SET Remaining_Balance = Remaining_Balance + ? WHERE Budget_ID = ?
                 */
                boolean budgetUpdated = budgetService.addFundsToBudget(conn, currentBudget.getBudgetId(), settlementAmount);
                
                if (!budgetUpdated) {
                    conn.rollback();
                    return "BUDGET_ERROR";
                }

                // Ενημέρωση του audit log του κονδυλίου
                budgetService.insertBudgetLog(
                        conn, currentBudget.getBudgetId(), currentUserId, oldAmount, newAmount);
            }

            conn.commit();
            return "SUCCESS";

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return "DB_ERROR";
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }
}