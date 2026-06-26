package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.Aircraft;

public class AircraftDAO extends BaseDAO<Aircraft> {
	
	@Override
    public boolean insert(Aircraft a) {
        String sql = "INSERT INTO aircraft (Serial_Number, Model_ID, Status, Flight_Hours, Next_Service_Threshold) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, a.getSerialNumber());
            stmt.setInt(2, a.getModelId());
            stmt.setString(3, a.getStatus());
            stmt.setBigDecimal(4, a.getFlightHours());
            stmt.setDouble(5, a.getNextServiceThreshold());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Aircraft a) {
        String sql = "UPDATE aircraft SET Model_ID=?, Status=?, Flight_Hours=?, Next_Service_Threshold=? WHERE Serial_Number=?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, a.getModelId());
            stmt.setString(2, a.getStatus());
            stmt.setBigDecimal(3, a.getFlightHours());
            stmt.setDouble(4, a.getNextServiceThreshold());
            stmt.setString(5, a.getSerialNumber());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(Object id) {
        String sql = "DELETE FROM aircraft WHERE Serial_Number = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, (String) id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Aircraft> findAll() {
        List<Aircraft> list = new ArrayList<>();
        String sql = "SELECT * FROM aircraft";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) { list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Aircraft findById(Object id) {
        String sql = "SELECT * FROM aircraft WHERE Serial_Number = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, (String) id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Aircraft mapRow(ResultSet rs) throws SQLException {
        Aircraft a = new Aircraft();
        a.setSerialNumber(rs.getString("Serial_Number"));
        a.setModelId(rs.getInt("Model_ID"));
        a.setStatus(rs.getString("Status"));
        a.setFlightHours(rs.getBigDecimal("Flight_Hours"));
        a.setNextServiceThreshold(rs.getDouble("Next_Service_Threshold"));
        return a;
    }
}