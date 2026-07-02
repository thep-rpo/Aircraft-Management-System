package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.uniwa.aircraftMS.dto.DeliveryScheduleDTO;

public class DeliveryDAO extends BaseDAO<Object> {

    @Override
    public boolean insert(Object entity) {
        return false;
    }

    @Override
    public boolean update(Object entity) {
        return false;
    }

    @Override
    public boolean delete(Object id) {
        return false;
    }

    @Override
    public Object findById(Object id) {
        return null;
    }

    @Override
    public java.util.List<Object> findAll() {
        return null;
    }

    /**
     * Επιστρέφει την επόμενη προγραμματισμένη παράδοση
     * που δεν έχει ακόμη παραδοθεί.
     */
    public DeliveryScheduleDTO getNextPendingDelivery(Connection conn, int contractId) throws SQLException {
        String sql = "SELECT * FROM contract_deliveries WHERE Contract_ID = ? " +
                     "AND Quantity_Delivered = 0 ORDER BY Delivery_Date ASC LIMIT 1";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new DeliveryScheduleDTO(
                        rs.getInt("Delivery_ID"),
                        rs.getDate("Delivery_Date").toLocalDate(),
                        rs.getInt("Quantity"),
                        rs.getInt("Quantity_Delivered")
                    );
                }
            }
        }
        return null; // Αν δεν βρεθεί εκκρεμής παράδοση
    }

    /**
     * Ενημερώνει την ποσότητα που παραδόθηκε.
     */
    public boolean registerDelivery(
            Connection conn,
            int deliveryId,
            int deliveredQuantity)
            throws SQLException {

        String sql =
                "UPDATE contract_deliveries " +
                "SET Quantity_Delivered = ? " +
                "WHERE Delivery_ID = ?";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, deliveredQuantity);
            stmt.setInt(2, deliveryId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Πόσες προγραμματισμένες παραδόσεις
     * απομένουν χωρίς παράδοση.
     */
    public int countPendingDeliveries(
            Connection conn,
            int contractId)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) " +
                "FROM contract_deliveries " +
                "WHERE Contract_ID = ? " +
                "AND Quantity_Delivered = 0";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, contractId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

            return 0;
        }
    }
}