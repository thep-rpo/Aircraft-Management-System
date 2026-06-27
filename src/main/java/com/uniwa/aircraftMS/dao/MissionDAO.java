package com.uniwa.aircraftMS.dao;

import com.uniwa.aircraftMS.model.Mission;
import java.sql.*;
import java.util.List;

public class MissionDAO extends BaseDAO<Mission> {

    @Override
    public boolean insert(Mission mission) {
        // NOTE: The database schema is the master. 
        String insertMissionSql = "INSERT INTO missions (Type, Mission_Date, Duration, Status) VALUES (?, ?, ?, ?)";
        String insertRequirementsSql = "INSERT INTO mission_requirements (Mission_ID, Model_ID, Required_Quantity) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            
            // 1. Start transaction (Pause auto-saving so we can do both inserts safely)
            conn.setAutoCommit(false); 

            int generatedMissionId = -1;

            // 2. Insert into the main 'missions' table
            try (PreparedStatement stmt = conn.prepareStatement(insertMissionSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, mission.getType());
                stmt.setDate(2, Date.valueOf(mission.getMissionDate()));
                stmt.setDouble(3, mission.getDurationHours()); 
                stmt.setString(4, mission.getStatus()); // Will be exactly 'Scheduled'
                stmt.executeUpdate();

                // Retrieve the auto-incremented Mission_ID
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        generatedMissionId = rs.getInt(1);
                    } else {
                        throw new SQLException("Mission creation failed, no ID obtained.");
                    }
                }
            }

            // 3. Insert into the 'mission_requirements' table using the newly generated Mission_ID
            try (PreparedStatement stmtReq = conn.prepareStatement(insertRequirementsSql)) {
                stmtReq.setInt(1, generatedMissionId);
                stmtReq.setInt(2, mission.getModelId());
                stmtReq.setInt(3, mission.getQuantity());
                stmtReq.executeUpdate();
            }

            // 4. If both queries succeed, commit the transaction to the database
            conn.commit(); 
            return true;

        } catch (SQLException e) {
            // If anything goes wrong, rollback the transaction so no partial data is saved
            if (conn != null) {
                try { 
                    conn.rollback(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            // Clean up resources and restore auto-commit behavior
            if (conn != null) {
                try { 
                    conn.setAutoCommit(true); 
                    conn.close(); 
                } catch (SQLException ex) { 
                    ex.printStackTrace(); 
                }
            }
        }
    }

    // Unused BaseDAO methods for this specific Use Case, left empty/returning default values
    @Override 
    public boolean update(Mission t) { 
        return false; 
    }
    
    @Override 
    public boolean delete(Object id) { 
        return false; 
    }
    
    @Override 
    public List<Mission> findAll() { 
        return null; 
    }
    
    @Override 
    public Mission findById(Object id) { 
        return null; 
    }
    
    // --- ΝΕΑ ΜΕΘΟΔΟΣ ΓΙΑ ΤΗ ΔΕΣΜΕΥΣΗ ΑΕΡΟΣΚΑΦΩΝ (UC-AM-1A-2) ---
    public boolean assignAircraftsToMission(int missionId, List<String> serialNumbers) {
        // Τα δύο SQL ερωτήματα που πρέπει να τρέξουν ταυτόχρονα
    	int required = getRequiredQuantity(missionId);
    	int assigned = getAssignedAircraftCount(missionId);

    	if (assigned + serialNumbers.size() > required) {
    	    throw new IllegalArgumentException(
    	        "Mission requires only "
    	        + required
    	        + " aircraft. Already assigned: "
    	        + assigned
    	        + "."
    	    );
    	}
    	
    	String insertAssignmentSql = "INSERT INTO mission_assignments (Mission_ID, Serial_Number) VALUES (?, ?)";
        String updateAircraftSql = "UPDATE aircraft SET Status = 'On Mission' WHERE Serial_Number = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            
            // 1. Ξεκινάμε το Transaction
            conn.setAutoCommit(false); 

            try (PreparedStatement insertStmt = conn.prepareStatement(insertAssignmentSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateAircraftSql)) {

                // Διατρέχουμε όλα τα επιλεγμένα αεροσκάφη και τα βάζουμε στο "καλάθι" (Batch)
                for (String serialNumber : serialNumbers) {
                    // Ετοιμασία για το mission_assignments
                    insertStmt.setInt(1, missionId);
                    insertStmt.setString(2, serialNumber);
                    insertStmt.addBatch();

                    // Ετοιμασία για το aircraft (αλλαγή status)
                    updateStmt.setString(1, serialNumber);
                    updateStmt.addBatch();
                }

                // 2. Εκτέλεση όλων των ερωτημάτων μαζικά
                insertStmt.executeBatch();
                updateStmt.executeBatch();
            }

            // 3. Αν όλα πάνε καλά, αποθήκευση στη βάση
            conn.commit();
            return true;

        } catch (SQLException e) {
            // 4. Σε περίπτωση λάθους, ακυρώνουμε τα πάντα (Rollback)
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            // Επαναφορά της σύνδεσης στην κανονική της λειτουργία
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
    
    // --- ΝΕΑ ΜΕΘΟΔΟΣ ΓΙΑ ΤΗ ΦΟΡΤΩΣΗ SCHEDULED ΑΠΟΣΤΟΛΩΝ ---
    public List<Mission> getScheduledMissions() {
        List<Mission> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM missions WHERE Status = 'Scheduled'";
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Mission m = new Mission();
                // Διορθώθηκε για να ταιριάζει με το Mission.java σου (setId)
                m.setId(rs.getInt("Mission_ID")); 
                m.setType(rs.getString("Type"));
                m.setMissionDate(rs.getDate("Mission_Date").toLocalDate());
                m.setStatus(rs.getString("Status"));
                list.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public int getRequiredQuantity(int missionId) {
        String sql = """
            SELECT Required_Quantity
            FROM mission_requirements
            WHERE Mission_ID = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, missionId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("Required_Quantity");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    
    public int getAssignedAircraftCount(int missionId) {

        String sql = """
            SELECT COUNT(*)
            FROM mission_assignments
            WHERE Mission_ID = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, missionId);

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
    
    public List<Mission> getIncompleteMissions() {
        
        String sql = """
            SELECT m.Mission_ID, m.Type, m.Mission_Date, m.Status, mr.Required_Quantity, mr.Model_ID
            FROM missions m
            JOIN mission_requirements mr ON m.Mission_ID = mr.Mission_ID
            WHERE m.Status = 'Scheduled'
            AND (
                SELECT COUNT(ma.Serial_Number) 
                FROM mission_assignments ma 
                WHERE ma.Mission_ID = m.Mission_ID
            ) < mr.Required_Quantity
            """;

        List<Mission> list = new java.util.ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Mission m = new Mission();
                m.setId(rs.getInt("Mission_ID"));
                m.setType(rs.getString("Type"));
                m.setMissionDate(rs.getDate("Mission_Date").toLocalDate());
                m.setStatus(rs.getString("Status"));
                m.setQuantity(rs.getInt("Required_Quantity"));
                
                m.setModelId(rs.getInt("Model_ID")); 
                
                list.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
}