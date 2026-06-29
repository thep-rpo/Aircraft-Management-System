package com.uniwa.aircraftMS.service;

import java.sql.SQLException;
import com.uniwa.aircraftMS.dao.BudgetDAO;
import com.uniwa.aircraftMS.model.Budget;
import java.util.List;

public class BudgetService {
    private final BudgetDAO budgetDAO = new BudgetDAO();

    public List<Budget> getAllBudgets() {
        return budgetDAO.findAll();
    }

    public boolean saveBudget(Budget b) throws IllegalArgumentException {
        if (b.getTotalAmount() < 0) throw new IllegalArgumentException("Το ποσό δεν μπορεί να είναι αρνητικό.");
        return budgetDAO.insert(b);
    }
    
    public boolean deductFromBudget(long amount, int userId) throws SQLException {
        List<Budget> budgets = budgetDAO.findAll();
        if (budgets.isEmpty()) return false;
        Budget current = budgets.get(0); // προσωρινό κριτήριο — δες σχόλιο παρακάτω
        if (current.getRemainingBalance() < amount) return false;
        current.setRemainingBalance(current.getRemainingBalance() - amount);
        return budgetDAO.update(current);
    }
}