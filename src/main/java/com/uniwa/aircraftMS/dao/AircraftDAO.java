package com.uniwa.aircraftMS.dao;

import java.sql.*;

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
            while (rs.next()) {
                Aircraft a = new Aircraft();
                a.setSerialNumber(rs.getString("Serial_Number"));
                a.setModelId(rs.getInt("Model_ID")); // Έλειπε
                a.setStatus(rs.getString("Status")); // Έλειπε
                a.setFlightHours(rs.getBigDecimal("Flight_Hours"));
                a.setNextServiceThreshold(rs.getDouble("Next_Service_Threshold"));
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }


    @Override public Aircraft findById(Object id) { return null; }


    // FETCH ONLY FLIGHT READY (Database string: 'Flight Ready') -Giannis
    public List<Aircraft> getFlightReadyAircrafts() {
        List<Aircraft> list = new ArrayList<>();
        String sql = "SELECT * FROM aircraft WHERE Status = 'Flight Ready'";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Aircraft a = new Aircraft();
                a.setSerialNumber(rs.getString("Serial_Number"));
                a.setModelId(rs.getInt("Model_ID"));
                a.setStatus(rs.getString("Status"));
                a.setFlightHours(rs.getBigDecimal("Flight_Hours"));
                a.setNextServiceThreshold(rs.getDouble("Next_Service_Threshold"));
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    //METHOD: Filter by both Status AND Model USED IN MISSIONASSIGNMENT so we have the flight ready by model -Giannis

    public List<Aircraft> getAvailableAircraftByModel(int modelId) {
        List<Aircraft> list = new ArrayList<>();
        String sql = "SELECT * FROM aircraft WHERE Status = 'Flight Ready' AND Model_ID = ?";

        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, modelId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Aircraft a = new Aircraft();
                    a.setSerialNumber(rs.getString("Serial_Number"));
                    a.setModelId(rs.getInt("Model_ID"));
                    a.setStatus(rs.getString("Status"));
                    a.setFlightHours(rs.getBigDecimal("Flight_Hours"));
                    a.setNextServiceThreshold(rs.getDouble("Next_Service_Threshold"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // CHECK AVAILABILITY BY MODEL (Database Master string: 'Flight Ready') -GIANNIS
    public int getAvailableCountByModel(int modelId) {
        String sql = "SELECT COUNT(*) FROM aircraft WHERE Model_ID = ? AND Status = 'Flight Ready'";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, modelId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Νέα μέθοδος για να γεμίσει το ComboBox με τα Μοντέλα
    public java.util.Map<String, Integer> getAircraftModelsMap() {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        String sql = "SELECT Model_ID, Name, Manufacturer FROM aircraft_models";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                // Φτιάχνει το κείμενο π.χ. "F-16 Fighting Falcon (Lockheed Martin)"
                String displayName = rs.getString("Name") + " (" + rs.getString("Manufacturer") + ")";
                map.put(displayName, rs.getInt("Model_ID"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    // Ελέγχει αν το Serial Number υπάρχει ήδη στη βάση
    public boolean isSerialNumberTaken(String serialNumber) {
        String sql = "SELECT 1 FROM aircraft WHERE Serial_Number = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, serialNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Επιστρέφει true αν βρει έστω και μία εγγραφή
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean insert(
            Connection conn,
            Aircraft aircraft)
            throws SQLException {

        String sql =
                "INSERT INTO aircraft " +
                "(Serial_Number, Model_ID, Status, Flight_Hours, Next_Service_Threshold) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, aircraft.getSerialNumber());
            stmt.setInt(2, aircraft.getModelId());
            stmt.setString(3, aircraft.getStatus());
            stmt.setBigDecimal(4, aircraft.getFlightHours());
            stmt.setDouble(5, aircraft.getNextServiceThreshold());

            return stmt.executeUpdate() > 0;
        }
    }
}