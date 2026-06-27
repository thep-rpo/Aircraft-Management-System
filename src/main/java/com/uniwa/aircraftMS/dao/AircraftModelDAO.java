// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.AircraftModel;

public class AircraftModelDAO extends BaseDAO<AircraftModel> {
	
	@Override
    public boolean insert(AircraftModel model) {
        String sql = "INSERT INTO aircraft_models (Name, Manufacturer, Cost, Type, Release_Year, Max_Speed, Seats, Flight_Range, Armament) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, model.getName());
            stmt.setString(2, model.getManufacturer());
            stmt.setLong(3, model.getCost());
            stmt.setString(4, model.getType());
            stmt.setInt(5, model.getReleaseYear());
            stmt.setInt(6, model.getMaxSpeed());
            stmt.setInt(7, model.getSeats());
            stmt.setInt(8, model.getFlightRange());
            stmt.setString(9, model.getArmament());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(AircraftModel model) {
        String sql = "UPDATE aircraft_models SET Name=?, Manufacturer=?, Cost=?, Type=?, Release_Year=?, Max_Speed=?, Seats=?, Flight_Range=?, Armament=? WHERE Model_ID=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, model.getName());
            stmt.setString(2, model.getManufacturer());
            stmt.setLong(3, model.getCost());
            stmt.setString(4, model.getType());
            stmt.setInt(5, model.getReleaseYear());
            stmt.setInt(6, model.getMaxSpeed());
            stmt.setInt(7, model.getSeats());
            stmt.setInt(8, model.getFlightRange());
            stmt.setString(9, model.getArmament());
            stmt.setInt(10, model.getModelId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(Object id) {
        String sql = "DELETE FROM aircraft_models WHERE Model_ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<AircraftModel> findAll() {
        List<AircraftModel> list = new ArrayList<>();
        String sql = "SELECT * FROM aircraft_models";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) { list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public AircraftModel findById(Object id) {
        String sql = "SELECT * FROM aircraft_models WHERE Model_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private AircraftModel mapRow(ResultSet rs) throws SQLException {
        AircraftModel m = new AircraftModel();
        m.setModelId(rs.getInt("Model_ID"));
        m.setName(rs.getString("Name"));
        m.setManufacturer(rs.getString("Manufacturer"));
        m.setCost(rs.getLong("Cost"));
        m.setType(rs.getString("Type"));
        m.setReleaseYear(rs.getInt("Release_Year"));
        m.setMaxSpeed(rs.getInt("Max_Speed"));
        m.setSeats(rs.getInt("Seats"));
        m.setFlightRange(rs.getInt("Flight_Range"));
        m.setArmament(rs.getString("Armament"));
        return m;
    }
}
