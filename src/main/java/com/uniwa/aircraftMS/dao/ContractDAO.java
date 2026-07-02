package com.uniwa.aircraftMS.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.uniwa.aircraftMS.model.Contract;
import com.uniwa.aircraftMS.dto.AircraftModelDTO;
import com.uniwa.aircraftMS.dto.ContractTableDTO;
import com.uniwa.aircraftMS.dto.ContractDetailsDTO;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;
import com.uniwa.aircraftMS.dto.ContractUpdateDTO;
import com.uniwa.aircraftMS.dto.ContractEditDTO;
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
    
    public Connection openConnection() throws SQLException {
        return getConnection();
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

        String sql =
            "UPDATE contracts " +
            "SET Model_ID = ?, " +
            "    Quantity = ?, " +
            "    Total_Cost = ?, " +
            "    Status = ? " +
            "WHERE Contract_ID = ?";

        try (
            Connection conn = getConnection();
            PreparedStatement stmt =
                    conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    c.getModelId());

            stmt.setInt(
                    2,
                    c.getQuantity());

            stmt.setLong(
                    3,
                    c.getTotalCost());

            stmt.setString(
                    4,
                    c.getStatus());

            stmt.setInt(
                    5,
                    c.getContractId());

            return stmt.executeUpdate() > 0;

        }
        catch (SQLException ex) {

            ex.printStackTrace();

            return false;
        }
    }
    
    public boolean update(Connection conn, Contract c) {

        String sql =
            "UPDATE contracts " +
            "SET Model_ID = ?, " +
            "    Quantity = ?, " +
            "    Total_Cost = ?, " +
            "    Status = ? " +
            "WHERE Contract_ID = ?";

        try (
            PreparedStatement stmt =
                    conn.prepareStatement(sql)
        ) {

            stmt.setInt(
                    1,
                    c.getModelId());

            stmt.setInt(
                    2,
                    c.getQuantity());

            stmt.setLong(
                    3,
                    c.getTotalCost());

            stmt.setString(
                    4,
                    c.getStatus());

            stmt.setInt(
                    5,
                    c.getContractId());

            return stmt.executeUpdate() > 0;

        }
        catch (SQLException ex) {

            ex.printStackTrace();

            return false;
        }
    }
    
    /*public boolean checkIfContractHasDeliveries(int contractId) throws SQLException {
        String sql = "SELECT 1 FROM contract_deliveries WHERE Contract_ID = ? AND Quantity_Delivered > 0 LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractId);
            try (ResultSet rs = stmt.executeQuery()) { return rs.next(); }
        }
    }*/
    
    public boolean checkIfContractHasDeliveries(
            Connection conn,
            int contractId)
            throws SQLException {

        String sql =
                "SELECT 1 " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "AND Quantity_Delivered > 0 " +
                "LIMIT 1";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                return rs.next();

            }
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
    
    public ContractDetailsDTO findDetailsById(int contractId)
            throws SQLException {

        String sql =
                "SELECT c.Contract_ID, " +
                "       m.Manufacturer, " +
                "       m.Name AS Model_Name, " +
                "       c.Quantity, " +
                "       c.Total_Cost, " +
                "       c.Status " +
                "FROM contracts c " +
                "JOIN aircraft_models m " +
                "ON c.Model_ID = m.Model_ID " +
                "WHERE c.Contract_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new ContractDetailsDTO(
                            rs.getInt("Contract_ID"),
                            rs.getString("Manufacturer"),
                            rs.getString("Model_Name"),
                            rs.getInt("Quantity"),
                            rs.getLong("Total_Cost"),
                            rs.getString("Status")
                    );

                }

            }

        }

        return null;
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
    
    public ContractEditDTO findContractForEdit(int contractId)
            throws SQLException {

        String sql =
                "SELECT c.Contract_ID, " +
                "       c.Model_ID, " +
                "       m.Manufacturer, " +
                "       m.Name, " +
                "       c.Quantity, " +
                "       c.Total_Cost, " +
                "       c.Status " +
                "FROM contracts c " +
                "JOIN aircraft_models m " +
                "ON c.Model_ID = m.Model_ID " +
                "WHERE c.Contract_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new ContractEditDTO(
                            rs.getInt("Contract_ID"),
                            rs.getInt("Model_ID"),
                            rs.getString("Manufacturer"),
                            rs.getString("Name"),
                            rs.getInt("Quantity"),
                            rs.getLong("Total_Cost"),
                            rs.getString("Status")
                    );
                }
            }
        }

        return null;
    }
    
    @Override
    public boolean delete(Object id) {

        String sql =
                "DELETE FROM contracts " +
                "WHERE Contract_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, (Integer) id);

            return stmt.executeUpdate() > 0;
        }
        catch (SQLException ex) {

            ex.printStackTrace();

            return false;
        }
    }

    @Override
    public Contract findById(Object id) {

        String sql =
                "SELECT * " +
                "FROM contracts " +
                "WHERE Contract_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, (Integer) id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Contract contract =
                            new Contract();

                    contract.setContractId(
                            rs.getInt("Contract_ID"));

                    contract.setModelId(
                            rs.getInt("Model_ID"));

                    contract.setQuantity(
                            rs.getInt("Quantity"));

                    contract.setTotalCost(
                            rs.getLong("Total_Cost"));

                    contract.setStatus(
                            rs.getString("Status"));

                    contract.setSettlementAmount(
                            rs.getLong("Settlement_Amount"));

                    return contract;
                }
            }
        }
        catch (SQLException ex) {

            ex.printStackTrace();
        }

        return null;
    }
    
    // Νέα μέθοδος για χρήση αποκλειστικά μέσα σε συναλλαγές (Transactions)
    public Contract findById(Connection conn, int id) throws SQLException {
        
        String sql =
                "SELECT * " +
                "FROM contracts " +
                "WHERE Contract_ID = ?";

        // ΠΡΟΣΟΧΗ: Το conn ΔΕΝ μπαίνει μέσα στην παρένθεση του try()!
        // Θέλουμε να κλείσει μόνο το PreparedStatement και το ResultSet.
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Contract contract = new Contract();

                    contract.setContractId(rs.getInt("Contract_ID"));
                    contract.setModelId(rs.getInt("Model_ID"));
                    contract.setQuantity(rs.getInt("Quantity"));
                    contract.setTotalCost(rs.getLong("Total_Cost"));
                    contract.setStatus(rs.getString("Status"));
                    contract.setSettlementAmount(rs.getLong("Settlement_Amount"));

                    return contract;
                }
            }
        }
        // Δεν κάνουμε catch εδώ, αφήνουμε το Exception να πάει στο Service για rollback
        
        return null;
    }

    @Override
    public List<Contract> findAll() {

        List<Contract> contracts =
                new ArrayList<>();

        String sql =
                "SELECT * FROM contracts";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql);
             ResultSet rs =
                     stmt.executeQuery()) {

            while (rs.next()) {

                Contract contract =
                        new Contract();

                contract.setContractId(
                        rs.getInt("Contract_ID"));

                contract.setModelId(
                        rs.getInt("Model_ID"));

                contract.setQuantity(
                        rs.getInt("Quantity"));

                contract.setTotalCost(
                        rs.getLong("Total_Cost"));

                contract.setStatus(
                        rs.getString("Status"));

                contract.setSettlementAmount(
                        rs.getLong("Settlement_Amount"));

                contracts.add(contract);
            }
        }
        catch (SQLException ex) {

            ex.printStackTrace();
        }

        return contracts;
    }
    
    public boolean updateContract(
            ContractUpdateDTO dto)
            throws SQLException {

        String sql =
                "UPDATE contracts " +
                "SET Model_ID = ?, " +
                "    Quantity = ?, " +
                "    Total_Cost = ? " +
                "WHERE Contract_ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, dto.getModelId());

            stmt.setInt(2, dto.getQuantity());

            stmt.setLong(3, dto.getTotalCost());

            stmt.setInt(4, dto.getContractId());

            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<DeliveryScheduleDTO> getContractDeliveries(
            int contractId)
            throws SQLException {

        List<DeliveryScheduleDTO> deliveries =
                new ArrayList<>();

        String sql =
                "SELECT Delivery_Date, " +
                "       Quantity_Expected " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "ORDER BY Delivery_Date";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    deliveries.add(

                            new DeliveryScheduleDTO(

                                    rs.getDate(
                                            "Delivery_Date")
                                      .toLocalDate(),

                                    rs.getInt(
                                            "Quantity_Expected")

                            )

                    );

                }

            }

        }

        return deliveries;
    }
           
    
    public List<DeliveryScheduleDTO> getDeliveriesForContract(
            int contractId)
            throws SQLException {

        List<DeliveryScheduleDTO> deliveries =
                new ArrayList<>();

        String sql =
                "SELECT Delivery_ID, " +
                "       Delivery_Date, " +
                "       Quantity_Expected, " +
                "       Quantity_Delivered " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "ORDER BY Delivery_Date";

        try (Connection conn = getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    deliveries.add(

                            new DeliveryScheduleDTO(
                                    rs.getInt("Delivery_ID"),
                                    rs.getDate("Delivery_Date")
                                      .toLocalDate(),
                                    rs.getInt("Quantity_Expected"),
                                    rs.getInt("Quantity_Delivered")
                            )

                    );

                }

            }

        }

        return deliveries;
    }
    
    public void deleteFutureDeliveries(
            Connection conn,
            int contractId)
            throws SQLException {

        String sql =
                "DELETE FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "AND Quantity_Delivered = 0";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            stmt.executeUpdate();
        }
    }
    
    public void insertDelivery(
            Connection conn,
            int contractId,
            DeliveryScheduleDTO delivery)
            throws SQLException {

        String sql =
                "INSERT INTO contract_deliveries " +
                "(Contract_ID, Delivery_Date, Quantity_Expected, Quantity_Delivered) " +
                "VALUES (?, ?, ?, 0)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            stmt.setDate(
                    2,
                    Date.valueOf(
                            delivery.getDeliveryDate()));

            stmt.setInt(
                    3,
                    delivery.getQuantity());

            stmt.executeUpdate();
        }
    }
    
    public boolean registerDelivery(
            Connection conn,
            int deliveryId,
            int deliveredNow)
            throws SQLException {

        String sql =
                "UPDATE contract_deliveries " +
                "SET Quantity_Delivered = Quantity_Delivered + ? " +
                "WHERE Delivery_ID = ? " +
                "AND Quantity_Delivered + ? <= Quantity_Expected";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, deliveredNow);
            stmt.setInt(2, deliveryId);
            stmt.setInt(3, deliveredNow);

            return stmt.executeUpdate() == 1;
        }
    }

    public boolean isContractFullyDelivered(
            Connection conn,
            int contractId)
            throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(Quantity_Expected), 0) AS total_expected, " +
                "       COALESCE(SUM(Quantity_Delivered), 0) AS total_delivered " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ?";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (!rs.next()) {
                    return false;
                }

                return rs.getInt("total_expected")
                        == rs.getInt("total_delivered");
            }
        }
    }

    public boolean updateContractStatus(
            Connection conn,
            int contractId,
            String status)
            throws SQLException {

        String sql =
                "UPDATE contracts " +
                "SET Status = ? " +
                "WHERE Contract_ID = ?";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, contractId);

            return stmt.executeUpdate() == 1;
        }
    }
    
    public List<DeliveryScheduleDTO> getDeliveriesByContract(int contractId)
            throws SQLException {

        List<DeliveryScheduleDTO> deliveries = new ArrayList<>();

        String sql =
                "SELECT Delivery_ID, Delivery_Date, " +
                "Quantity_Expected, Quantity_Delivered " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "ORDER BY Delivery_Date";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    deliveries.add(

                            new DeliveryScheduleDTO(

                                    rs.getInt("Delivery_ID"),

                                    rs.getDate("Delivery_Date").toLocalDate(),

                                    rs.getInt("Quantity_Expected"),

                                    rs.getInt("Quantity_Delivered")

                            )

                    );

                }

            }

        }

        return deliveries;
    }
    
    // Μέθοδος αποκλειστικά για το 2ο στάδιο της ακύρωσης (οριστικοποίηση)
    public boolean updateContractForCancellation(
            Connection conn, 
            int contractId, 
            long settlementAmount, 
            String status) throws SQLException {

        String sql =
                "UPDATE contracts " +
                "SET Status = ?, " +
                "    Settlement_Amount = ? " +
                "WHERE Contract_ID = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setLong(2, settlementAmount);
            stmt.setInt(3, contractId);

            return stmt.executeUpdate() == 1;
        }
    }
}