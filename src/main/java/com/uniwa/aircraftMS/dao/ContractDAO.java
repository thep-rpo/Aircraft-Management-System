package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.Contract;

public class ContractDAO extends BaseDAO<Contract> {
	
    @Override
    public boolean insert(Contract c) {
        String sql = "INSERT INTO contracts (Model_ID, Quantity, Total_Cost, Status, Settlement_Amount, Cancellation_Date, Cancellation_Doc) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getModelId());
            stmt.setInt(2, c.getQuantity());
            stmt.setLong(3, c.getTotalCost());
            stmt.setString(4, c.getStatus());
            stmt.setLong(5, c.getSettlementAmount());
            stmt.setDate(6, c.getCancellationDate() != null ? Date.valueOf(c.getCancellationDate()) : null);
            stmt.setString(7, c.getCancellationDoc());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Contract c) {
        String sql = "UPDATE contracts SET Model_ID=?, Quantity=?, Total_Cost=?, Status=?, Settlement_Amount=?, Cancellation_Date=?, Cancellation_Doc=? WHERE Contract_ID=?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getModelId());
            stmt.setInt(2, c.getQuantity());
            stmt.setLong(3, c.getTotalCost());
            stmt.setString(4, c.getStatus());
            stmt.setLong(5, c.getSettlementAmount());
            stmt.setDate(6, c.getCancellationDate() != null ? Date.valueOf(c.getCancellationDate()) : null);
            stmt.setString(7, c.getCancellationDoc());
            stmt.setInt(8, c.getContractId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(Object id) {
        String sql = "DELETE FROM contracts WHERE Contract_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Contract> findAll() {
        List<Contract> list = new ArrayList<>();
        String sql = "SELECT * FROM contracts";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) { list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Contract findById(Object id) {
        String sql = "SELECT * FROM contracts WHERE Contract_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Contract mapRow(ResultSet rs) throws SQLException {
        Contract c = new Contract();
        c.setContractId(rs.getInt("Contract_ID"));
        c.setModelId(rs.getInt("Model_ID"));
        c.setQuantity(rs.getInt("Quantity"));
        c.setTotalCost(rs.getLong("Total_Cost"));
        c.setStatus(rs.getString("Status"));
        c.setSettlementAmount(rs.getLong("Settlement_Amount"));
        c.setCancellationDate(rs.getDate("Cancellation_Date") != null ? rs.getDate("Cancellation_Date").toLocalDate() : null);
        c.setCancellationDoc(rs.getString("Cancellation_Doc"));
        return c;
    }
}