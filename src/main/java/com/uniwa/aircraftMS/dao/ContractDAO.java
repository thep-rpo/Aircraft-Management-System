// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.uniwa.aircraftMS.model.Contract;

public class ContractDAO extends BaseDAO<Contract> {
    @Override
    public boolean insert(Contract c) {
        String sql = "INSERT INTO contracts (Model_ID, Quantity, Total_Cost, Status) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getModelId());
            stmt.setInt(2, c.getQuantity());
            stmt.setLong(3, c.getTotalCost());
            stmt.setString(4, c.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Contract c) {
        String sql = "UPDATE contracts SET Status = ? WHERE Contract_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getStatus());
            stmt.setInt(2, c.getContractId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override public boolean delete(Object id) { return false; }
    @Override public Contract findById(Object id) { return null; }
    @Override public List<Contract> findAll() { return new ArrayList<>(); }
}