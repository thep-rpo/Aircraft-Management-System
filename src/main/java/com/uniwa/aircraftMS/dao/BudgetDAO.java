// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.Budget;

public class BudgetDAO extends BaseDAO<Budget> {
	
    @Override
    public boolean insert(Budget b) {
        String sql = "INSERT INTO budget (Total_Amount, Remaining_Balance, Approval_Year, Approval_Date) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, b.getTotalAmount());
            stmt.setLong(2, b.getRemainingBalance());
            stmt.setInt(3, b.getApprovalYear());
            stmt.setDate(4, b.getApprovalDate() != null ? Date.valueOf(b.getApprovalDate()) : null);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Budget b) {
        String sql = "UPDATE budget SET Total_Amount=?, Remaining_Balance=?, Approval_Year=?, Approval_Date=? WHERE Budget_ID=?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, b.getTotalAmount());
            stmt.setLong(2, b.getRemainingBalance());
            stmt.setInt(3, b.getApprovalYear());
            stmt.setDate(4, b.getApprovalDate() != null ? Date.valueOf(b.getApprovalDate()) : null);
            stmt.setInt(5, b.getBudgetId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Budget> findAll() {
        List<Budget> list = new ArrayList<>();
        String sql = "SELECT * FROM budget";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) { list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Budget findById(Object id) {
        String sql = "SELECT * FROM budget WHERE Budget_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Budget mapRow(ResultSet rs) throws SQLException {
        Budget b = new Budget();
        b.setBudgetId(rs.getInt("Budget_ID"));
        b.setTotalAmount(rs.getLong("Total_Amount"));
        b.setRemainingBalance(rs.getLong("Remaining_Balance"));
        b.setApprovalYear(rs.getInt("Approval_Year"));
        b.setApprovalDate(rs.getDate("Approval_Date") != null ? rs.getDate("Approval_Date").toLocalDate() : null);
        return b;
    }

    @Override public boolean delete(Object id) { return false; }
}