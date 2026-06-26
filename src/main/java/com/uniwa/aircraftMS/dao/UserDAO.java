package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.uniwa.aircraftMS.utils.DbConnection;
import com.uniwa.aircraftMS.utils.PasswordHasher;
import com.uniwa.aircraftMS.utils.SessionManager;

public class UserDAO {

    public boolean authenticate(String username, String password) throws SQLException, SecurityException {
        String fetchSql = "SELECT u.User_ID, u.Password_Hash, u.Failed_Login_Attempts, u.Locked_Until, a.Role_Name, u.Is_Role_Admin " +
                          "FROM users u " + 
                          "LEFT JOIN actors a ON u.Role_ID = a.Role_ID " +
                          "WHERE u.Username = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement fetchStmt = conn.prepareStatement(fetchSql)) {
            
            fetchStmt.setString(1, username);
            
            try (ResultSet rs = fetchStmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("User_ID");
                    String dbHash = rs.getString("Password_Hash");
                    int failedAttempts = rs.getInt("Failed_Login_Attempts");
                    java.sql.Timestamp lockedUntil = rs.getTimestamp("Locked_Until");
                    String roleName = rs.getString("Role_Name");
                    
                    if (lockedUntil != null && lockedUntil.toLocalDateTime().isAfter(java.time.LocalDateTime.now())) {
                        throw new SecurityException("Ο λογαριασμός είναι κλειδωμένος. Δοκιμάστε ξανά αργότερα.");
                    }

                    if (dbHash.equals(PasswordHasher.hashPassword(password))) {
                        resetLoginAttempts(conn, userId);
                        
                        boolean isRoleAdmin = rs.getBoolean("Is_Role_Admin");
                        
                        SessionManager.getInstance().startSession(userId, username, roleName, isRoleAdmin);
                        return true;
                    } else {
                        handleFailedLogin(conn, userId, failedAttempts);
                        return false;
                    }
                }
            }
        }
        return false;
    }

    private void resetLoginAttempts(Connection conn, int userId) throws SQLException {
        String sql = "UPDATE users SET Failed_Login_Attempts = 0, Locked_Until = NULL WHERE User_ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    private void handleFailedLogin(Connection conn, int userId, int currentAttempts) throws SQLException {
        int newAttempts = currentAttempts + 1;
        String sql;
        if (newAttempts >= 3) {
            sql = "UPDATE users SET Failed_Login_Attempts = ?, Locked_Until = DATE_ADD(NOW(), INTERVAL 15 MINUTE) WHERE User_ID = ?";
        } else {
            sql = "UPDATE users SET Failed_Login_Attempts = ? WHERE User_ID = ?";
        }
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newAttempts);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
}