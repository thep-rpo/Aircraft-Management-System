package com.uniwa.aircraftMS.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import java.math.BigDecimal;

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
    
    
    public int insertAndReturnId(Connection conn, Contract c)
            throws SQLException {

        String sql =
                "INSERT INTO contracts " +
                "(Model_ID, Quantity, Total_Cost, Status) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, c.getModelId());
            stmt.setInt(2, c.getQuantity());
            stmt.setLong(3, c.getTotalCost());
            stmt.setString(4, c.getStatus());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {

                    return rs.getInt(1);

                }

            }

        }

        return -1;

    }
    
    public void insertDeliverySchedule(
            Connection conn,
            int contractId,
            List<DeliveryScheduleDTO> deliveries)
            throws SQLException {

        String sql =
                "INSERT INTO contract_deliveries " +
                "(Contract_ID, Delivery_Date, Quantity_Expected, Quantity_Delivered) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            for (DeliveryScheduleDTO d : deliveries) {

                stmt.setInt(1, contractId);

                stmt.setDate(
                        2,
                        Date.valueOf(
                                d.getDeliveryDate()));

                stmt.setInt(
                        3,
                        d.getQuantity());

                stmt.setInt(
                        4,
                        0);

                stmt.addBatch();

            }

            stmt.executeBatch();

        }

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
    
    public boolean checkIfContractHasDeliveries(int contractId) throws SQLException {
        String sql = "SELECT 1 FROM contract_deliveries WHERE Contract_ID = ? AND Quantity_Delivered > 0 LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractId);
            try (ResultSet rs = stmt.executeQuery()) { return rs.next(); }
        }
    }
    
    public List<ContractTableDTO> getAllContractsForTable() throws SQLException {
        List<ContractTableDTO> list = new ArrayList<>();
        String sql = "SELECT c.Contract_ID, m.Name AS Model_Name, c.Quantity, c.Total_Cost, c.Status " +
                     "FROM contracts c JOIN aircraft_models m ON c.Model_ID = m.Model_ID";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ContractTableDTO(
                    rs.getInt("Contract_ID"), rs.getString("Model_Name"),
                    rs.getInt("Quantity"), rs.getLong("Total_Cost"), rs.getString("Status")
                ));
            }
        }
        return list;
    }
    
    /**
     * Επιστρέφει όλους τους κατασκευαστές.
     */
    public List<String> getAllManufacturers() throws SQLException {

        List<String> manufacturers = new ArrayList<>();

        String sql =
                "SELECT DISTINCT Manufacturer " +
                "FROM aircraft_models " +
                "ORDER BY Manufacturer";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                manufacturers.add(rs.getString("Manufacturer"));
            }
        }

        return manufacturers;
    }
    
    /**
     * Επιστρέφει όλα τα μοντέλα ενός συγκεκριμένου κατασκευαστή.
     */
    public List<AircraftModelDTO> getModelsByManufacturer(String manufacturer)
            throws SQLException {

        List<AircraftModelDTO> models = new ArrayList<>();

        String sql =
                "SELECT Model_ID, Manufacturer, Name " +
                "FROM aircraft_models " +
                "WHERE Manufacturer = ? " +
                "ORDER BY Name";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, manufacturer);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    models.add(

                            new AircraftModelDTO(
                                    rs.getInt("Model_ID"),
                                    rs.getString("Manufacturer"),
                                    rs.getString("Name")
                            )

                    );

                }

            }

        }

        return models;
    }
    
    public BigDecimal getModelUnitCost(int modelId) throws SQLException {

        String sql =
                "SELECT Cost " +
                "FROM aircraft_models " +
                "WHERE Model_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, modelId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("Cost");
                }

            }

        }

        return BigDecimal.ZERO;
    }
    
    public Connection openConnection() throws SQLException {
        return getConnection();
    }
}