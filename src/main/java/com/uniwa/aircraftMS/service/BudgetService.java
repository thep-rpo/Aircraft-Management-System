// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.service;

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
}