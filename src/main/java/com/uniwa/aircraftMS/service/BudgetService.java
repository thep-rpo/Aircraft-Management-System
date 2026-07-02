package com.uniwa.aircraftMS.service;

import java.sql.*;
import com.uniwa.aircraftMS.dao.BudgetDAO;
import com.uniwa.aircraftMS.model.Budget;
import java.util.List;
import java.time.LocalDate;

import com.uniwa.aircraftMS.utils.SessionManager;

public class BudgetService {
    private final BudgetDAO budgetDAO = new BudgetDAO();

    public List<Budget> getAllBudgets() {
        return budgetDAO.findAll();
    }

    public String saveBudget(Budget budget) {

        if (budget.getTotalAmount() <= 0)
            return "INVALID_AMOUNT";

        int currentYear = LocalDate.now().getYear();

        if (budget.getApprovalYear() < currentYear)
            return "INVALID_YEAR";

        Connection conn = null;
        
        try {
        
        	if (budgetDAO.existsForYear(budget.getApprovalYear()))
        		return "YEAR_ALREADY_EXISTS";

            conn = budgetDAO.openConnection();

            conn.setAutoCommit(false);

            budget.setRemainingBalance(
                    budget.getTotalAmount());

            budget.setApprovalDate(
                    LocalDate.now());

            int budgetId =
                    budgetDAO.insertAndReturnId(
                            conn,
                            budget);

            if (budgetId <= 0) {

                conn.rollback();

                return "DB_ERROR";

            }

            int changedBy =
                    SessionManager
                            .getInstance()
                            .getUserId();

            budgetDAO.insertBudgetLog(

                    conn,

                    budgetId,

                    changedBy,

                    null,

                    budget.getTotalAmount()

            );

            conn.commit();

            return "SUCCESS";

        }
        catch (SQLException ex) {

            try {

                if (conn != null)
                    conn.rollback();

            }
            catch (SQLException ignored) {}

            ex.printStackTrace();

            return "DB_ERROR";

        }
        finally {

            try {

                if (conn != null)
                    conn.close();

            }
            catch (SQLException ignored) {}

        }

    }
    
    public boolean deductFromBudget(long amount, int userId) throws SQLException {
        List<Budget> budgets = budgetDAO.findAll();
        if (budgets.isEmpty()) return false;
        Budget current = budgets.get(0); // προσωρινό κριτήριο — δες σχόλιο παρακάτω
        if (current.getRemainingBalance() < amount) return false;
        current.setRemainingBalance(current.getRemainingBalance() - amount);
        return budgetDAO.update(current);
    }
    
    public boolean deductFromBudget(Connection conn, long amount)
            throws SQLException {

        return budgetDAO.deductFromBudget(conn, amount);

    }
    
    /**
     * Προσθέτει (επιστρέφει) χρήματα στο διαθέσιμο υπόλοιπο του κονδυλίου.
     * Χρησιμοποιείται κυρίως κατά την ακύρωση συμβάσεων.
     */
    public boolean addFundsToBudget(Connection conn, int budgetId, long amount) throws SQLException {
        // Καλούμε το DAO για να εκτελέσει το SQL Update
        return budgetDAO.addFundsToBudget(conn, budgetId, amount);
    }
    
    public Budget getLatestBudget() {

        try {

            return budgetDAO.getLatestBudget();

        }
        catch (SQLException e) {

            e.printStackTrace();

            return null;

        }

    }
    
    public Budget getLatestBudget(Connection conn) throws SQLException {
        return budgetDAO.getLatestBudget(conn);
    }
        
    public void insertBudgetLog(Connection conn, int budgetId, int userId, long oldAmount, long newAmount) throws SQLException {
        budgetDAO.insertBudgetLog(conn, budgetId, userId, oldAmount, newAmount);
    }
}