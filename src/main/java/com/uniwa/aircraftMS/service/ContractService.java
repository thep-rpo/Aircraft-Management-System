// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.service;

import com.uniwa.aircraftMS.dao.ContractDAO;
import com.uniwa.aircraftMS.model.Contract;
import java.util.List;

public class ContractService {
    private final ContractDAO contractDAO = new ContractDAO();

    public boolean createContract(Contract c) throws IllegalArgumentException {
        if (c.getQuantity() <= 0) throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι θετική.");
        return contractDAO.insert(c);
    }

    public List<Contract> getAllContracts() {
        return contractDAO.findAll();
    }
    
    public boolean updateContract(Contract c) {
        return contractDAO.update(c);
    }
}