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
    public boolean update(Mission mission) {
        // Updating the main details of the mission.
        String updateSql = "UPDATE missions SET Type = ?, Mission_Date = ?, Duration = ? WHERE Mission_ID = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            
            stmt.setString(1, mission.getType());
            stmt.setDate(2, Date.valueOf(mission.getMissionDate()));
            stmt.setDouble(3, mission.getDurationHours());
            stmt.setInt(4, mission.getId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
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
        // Έλεγχος χωρητικότητας αποστολής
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
        // YOUR FIX: Change aircraft status to 'On Mission' right when assigned
        String updateAircraftSql = "UPDATE aircraft SET Status = 'On Mission' WHERE Serial_Number = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            
            // 1. Ξεκινάμε το Transaction
            conn.setAutoCommit(false); 

            try (PreparedStatement insertStmt = conn.prepareStatement(insertAssignmentSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateAircraftSql)) {

                // Διατρέχουμε όλα τα επιλεγμένα αεροσκάφη και εκτελούμε και τα δύο ερωτήματα
                for (String serialNumber : serialNumbers) {
                    insertStmt.setInt(1, missionId);
                    insertStmt.setString(2, serialNumber);
                    insertStmt.addBatch();

                    updateStmt.setString(1, serialNumber);
                    updateStmt.addBatch();
                }

                // 2. Εκτέλεση ερωτημάτων μαζικά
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
    // --- ΕΝΗΜΕΡΩΜΕΝΗ ΜΕΘΟΔΟΣ: Φόρτωση ΜΟΝΟ μελλοντικών/σημερινών Scheduled αποστολών ---
    public List<Mission> getScheduledMissions() {
        List<Mission> list = new java.util.ArrayList<>();
        
        // NEW SQL: Added LEFT JOIN for ModelName and a subquery for AssignedCount
        String sql = """
                SELECT m.Mission_ID, m.Type, m.Mission_Date, m.Duration, m.Status, 
                       mr.Required_Quantity, mr.Model_ID, am.Name AS ModelName,
                       (SELECT COUNT(*) FROM mission_assignments ma2 WHERE ma2.Mission_ID = m.Mission_ID) AS AssignedCount
                FROM missions m
                LEFT JOIN mission_requirements mr ON m.Mission_ID = mr.Mission_ID
                LEFT JOIN aircraft_models am ON mr.Model_ID = am.Model_ID
                WHERE m.Status = 'Scheduled'
                ORDER BY m.Mission_Date DESC
                """;
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Mission m = new Mission();
                m.setId(rs.getInt("Mission_ID")); 
                m.setType(rs.getString("Type"));
                m.setMissionDate(rs.getDate("Mission_Date").toLocalDate());
                m.setStatus(rs.getString("Status"));
                m.setDurationHours(rs.getInt("Duration")); 
                m.setQuantity(rs.getInt("Required_Quantity")); 
                m.setModelId(rs.getInt("Model_ID"));
                
                // --- THE FIXES TO MAKE THE COLUMNS APPEAR ---
                m.setModelName(rs.getString("ModelName")); 
                m.setAssignedCount(rs.getInt("AssignedCount")); 
                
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
    
    // --- ΕΝΗΜΕΡΩΜΕΝΗ ΜΕΘΟΔΟΣ: Fetch incomplete missions that are TODAY or in the FUTURE ---
    public List<Mission> getIncompleteMissions() {
        
        // ADDED: AND m.Mission_Date >= CURRENT_DATE
        // This prevents users from assigning aircraft to a mission that was supposed to happen yesterday.
        String sql = """
            SELECT m.Mission_ID, m.Type, m.Mission_Date, m.Status, mr.Required_Quantity, mr.Model_ID
            FROM missions m
            JOIN mission_requirements mr ON m.Mission_ID = mr.Mission_ID
            WHERE m.Status = 'Scheduled' 
            AND m.Mission_Date >= CURRENT_DATE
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
    
    // --- ΕΝΗΜΕΡΩΜΕΝΗ ΜΕΘΟΔΟΣ: Fetch missions that have assigned aircraft AND are strictly 'Scheduled' ---
    public List<Mission> getMissionsForDisengagement() {
        String sql = """
            SELECT m.Mission_ID, m.Type, m.Mission_Date, m.Status, mr.Required_Quantity, mr.Model_ID
            FROM missions m
            JOIN mission_requirements mr ON m.Mission_ID = mr.Mission_ID
            WHERE m.Status = 'Scheduled'
            AND (
                SELECT COUNT(*) 
                FROM mission_assignments ma 
                WHERE ma.Mission_ID = m.Mission_ID
            ) > 0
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

    // --- ΝΕΑ ΜΕΘΟΔΟΣ: Get assigned aircraft serials for a specific mission ---
    public List<String> getAssignedAircraft(int missionId) {
        String sql = "SELECT Serial_Number FROM mission_assignments WHERE Mission_ID = ?";
        List<String> list = new java.util.ArrayList<>();
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, missionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("Serial_Number"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // --- ΝΕΑ ΜΕΘΟΔΟΣ: Αποδέσμευση Αεροσκαφών (Transaction) ---
    public boolean disengageAircraftsFromMission(int missionId, List<String> serialNumbers) {
        String deleteAssignmentSql = "DELETE FROM mission_assignments WHERE Mission_ID = ? AND Serial_Number = ?";
        String updateAircraftSql = "UPDATE aircraft SET Status = 'Flight Ready' WHERE Serial_Number = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); 

            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteAssignmentSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateAircraftSql)) {

                for (String serialNumber : serialNumbers) {
                    deleteStmt.setInt(1, missionId);
                    deleteStmt.setString(2, serialNumber);
                    deleteStmt.addBatch();

                    updateStmt.setString(1, serialNumber);
                    updateStmt.addBatch();
                }

                deleteStmt.executeBatch();
                updateStmt.executeBatch();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { 
                    conn.setAutoCommit(true); 
                    conn.close(); 
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }
    
 // --- ΠΡΟΣΘΗΚΗ: Cancel Mission and release assigned aircraft ---
    public boolean cancelMission(int missionId) {
        String selectAssignedSql = "SELECT Serial_Number FROM mission_assignments WHERE Mission_ID = ?";
        String updateAircraftSql = "UPDATE aircraft SET Status = 'Flight Ready' WHERE Serial_Number = ?";
        String deleteAssignmentsSql = "DELETE FROM mission_assignments WHERE Mission_ID = ?";
        String cancelMissionSql = "UPDATE missions SET Status = 'Canceled' WHERE Mission_ID = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Get all assigned aircraft for this mission
            List<String> assignedSerials = new java.util.ArrayList<>();
            try (PreparedStatement selectStmt = conn.prepareStatement(selectAssignedSql)) {
                selectStmt.setInt(1, missionId);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    while (rs.next()) {
                        assignedSerials.add(rs.getString("Serial_Number"));
                    }
                }
            }

            // 2. Free up the aircraft
            if (!assignedSerials.isEmpty()) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateAircraftSql)) {
                    for (String serial : assignedSerials) {
                        updateStmt.setString(1, serial);
                        updateStmt.addBatch();
                    }
                    updateStmt.executeBatch();
                }
            }

            // 3. Remove records from mission_assignments
            try (PreparedStatement delAssignStmt = conn.prepareStatement(deleteAssignmentsSql)) {
                delAssignStmt.setInt(1, missionId);
                delAssignStmt.executeUpdate();
            }

            // 4. Update the mission status to 'Canceled'
            try (PreparedStatement cancelStmt = conn.prepareStatement(cancelMissionSql)) {
                cancelStmt.setInt(1, missionId);
                cancelStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }
    
 // --- ΠΡΟΣΘΗΚΕΣ ΓΙΑ ΠΡΟΒΟΛΗ & ΙΣΤΟΡΙΚΟ ---

    public List<String> getAircraftModelNames() {
        List<String> models = new java.util.ArrayList<>();
        String sql = "SELECT Name FROM aircraft_models ORDER BY Name ASC";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                models.add(rs.getString("Name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return models;
    }

    public boolean updateMissionStatus(int missionId, String newStatus) {
        String sql = "UPDATE missions SET Status = ? WHERE Mission_ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, missionId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Releases aircraft back to 'Flight Ready' but KEEPS the assignment records for history
    // --- UC-ΔΜ-1C and UC-DM-1A-1: Release Aircraft & Update Flight Hours ---
    public boolean releaseAircraftForConcludedMission(int missionId) {
        // We use an INNER JOIN to connect the aircraft, the assignment, and the mission.
        // This allows us to set them to 'Flight Ready' AND add the mission's Duration to their Flight_Hours simultaneously.
        // IFNULL is used just in case a mission was saved without a duration (null), treating it as 0.
        String sql = """
            UPDATE aircraft a
            INNER JOIN mission_assignments ma ON a.Serial_Number = ma.Serial_Number
            INNER JOIN missions m ON ma.Mission_ID = m.Mission_ID
            SET a.Status = 'Flight Ready',
                a.Flight_Hours = a.Flight_Hours + IFNULL(m.Duration, 0)
            WHERE m.Mission_ID = ?
            """;
            
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, missionId);
            stmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Dynamic Search with Full Filtering
    public List<Mission> searchMissions(String category, java.time.LocalDate fromDate, java.time.LocalDate toDate, 
                                        Integer missionId, String missionType, String serialNumber, 
                                        String modelName, Integer numAircraft) {
        List<Mission> list = new java.util.ArrayList<>();
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT DISTINCT m.Mission_ID, m.Type, m.Mission_Date, m.Duration, m.Status, ")
           .append("mr.Required_Quantity, mr.Model_ID, am.Name AS ModelName, ")
           .append("(SELECT COUNT(*) FROM mission_assignments ma2 WHERE ma2.Mission_ID = m.Mission_ID) AS AssignedCount ")
           .append("FROM missions m ")
           .append("LEFT JOIN mission_requirements mr ON m.Mission_ID = mr.Mission_ID ")
           .append("LEFT JOIN aircraft_models am ON mr.Model_ID = am.Model_ID ");

        if (serialNumber != null && !serialNumber.trim().isEmpty()) {
            sql.append("LEFT JOIN mission_assignments ma ON m.Mission_ID = ma.Mission_ID ");
        }

        sql.append("WHERE 1=1 ");

     // 1. CATEGORY & FILTER LOGIC (ONLY WHERE CLAUSES)
        if ("HISTORY".equals(category)) {
            sql.append("AND m.Status IN ('Concluded', 'Canceled') ");
        } else if ("ACTIVE".equals(category)) {
            sql.append("AND m.Status = 'Active' ");
        } else if ("TODAY".equals(category)) {
            sql.append("AND m.Status = 'Scheduled' AND m.Mission_Date = CURRENT_DATE ");
        } else if ("SCHEDULED".equals(category)) {
            sql.append("AND m.Status = 'Scheduled' ");
        }

        if (fromDate != null) sql.append("AND m.Mission_Date >= '").append(java.sql.Date.valueOf(fromDate)).append("' ");
        if (toDate != null) sql.append("AND m.Mission_Date <= '").append(java.sql.Date.valueOf(toDate)).append("' ");
        if (missionId != null) sql.append("AND m.Mission_ID = ").append(missionId).append(" ");
        
        // Changed LIKE to '=' since Mission Type is a ComboBox now
        if (missionType != null && !missionType.trim().isEmpty()) sql.append("AND m.Type = '").append(missionType).append("' ");
        
        if (modelName != null && !modelName.trim().isEmpty()) sql.append("AND am.Name = '").append(modelName).append("' ");
        if (serialNumber != null && !serialNumber.trim().isEmpty()) sql.append("AND ma.Serial_Number = '").append(serialNumber).append("' ");

        // 2. HAVING LOGIC (COLLECTED AND APPENDED AT THE VERY END)
        java.util.List<String> havingConditions = new java.util.ArrayList<>();

        if ("TODAY".equals(category) || "SCHEDULED".equals(category)) {
            havingConditions.add("AssignedCount = mr.Required_Quantity");
        }
        if (numAircraft != null) {
            havingConditions.add("AssignedCount = " + numAircraft);
        }
        
        if (!havingConditions.isEmpty()) {
            sql.append("HAVING ").append(String.join(" AND ", havingConditions)).append(" ");
        }
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString());
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Mission m = new Mission();
                m.setId(rs.getInt("Mission_ID"));
                m.setType(rs.getString("Type"));
                m.setMissionDate(rs.getDate("Mission_Date").toLocalDate());
                m.setDurationHours(rs.getInt("Duration"));
                m.setStatus(rs.getString("Status"));
                m.setQuantity(rs.getInt("Required_Quantity"));
                m.setModelId(rs.getInt("Model_ID"));
                m.setModelName(rs.getString("ModelName"));
                m.setAssignedCount(rs.getInt("AssignedCount"));
                list.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // --- NEW VERSION FOR YOUR CUSTOM WORKFLOW ---
    public boolean removeNonReadyAircraftFromMission(int missionId) {
        // 1. Safely count if there are any assigned planes that dropped into 'Maintenance'
        String checkSql = """
            SELECT COUNT(*) FROM mission_assignments ma
            JOIN aircraft a ON ma.Serial_Number = a.Serial_Number
            WHERE ma.Mission_ID = ? AND a.Status = 'Maintenance'
            """;
            
        // 2. Delete ONLY the aircraft in Maintenance from this mission
        String deleteSql = """
            DELETE FROM mission_assignments 
            WHERE Mission_ID = ? AND Serial_Number IN (
                SELECT Serial_Number FROM aircraft WHERE Status = 'Maintenance'
            )
            """;

        try (Connection conn = getConnection()) {
            
            // Run the check
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, missionId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next() && rs.getInt(1) > 0) {
                    // MAINTENANCE PLANES FOUND! Unassign them now.
                    try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
                        delStmt.setInt(1, missionId);
                        delStmt.executeUpdate();
                    }
                    // Return TRUE to tell the controller that broken planes were removed and a spot opened up!
                    return true; 
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return true; 
        }
        
        // Return FALSE if all assigned aircraft are safe ('On Mission')
        return false;
    }
    
}