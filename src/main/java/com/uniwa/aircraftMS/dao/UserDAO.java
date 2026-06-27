// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.Connection;


import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.uniwa.aircraftMS.utils.DbConnection;
import com.uniwa.aircraftMS.model.User;

public class UserDAO {

    public User fetchUserForAuth(String username) throws SQLException {
        String sql = "SELECT u.User_ID, u.Password_Hash, u.Failed_Login_Attempts, u.Locked_Until, a.Role_Name, u.Is_Role_Admin " +
                     "FROM users u LEFT JOIN actors a ON u.Role_ID = a.Role_ID WHERE u.Username = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("User_ID"));
                    u.setPasswordHash(rs.getString("Password_Hash"));
                    u.setFailedLoginAttempts(rs.getInt("Failed_Login_Attempts"));
                    java.sql.Timestamp locked = rs.getTimestamp("Locked_Until");
                    u.setLockedUntil(locked != null ? locked.toLocalDateTime() : null);
                    u.setRoleName(rs.getString("Role_Name"));
                    u.setRoleAdmin(rs.getBoolean("Is_Role_Admin"));
                    return u;
                }
            }
        }
        return null;
    }

    public void resetFailedLogin(int userId) throws SQLException {
        String sql = "UPDATE users SET Failed_Login_Attempts = 0, Locked_Until = NULL WHERE User_ID = ?";
        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    public void updateFailedLogin(int userId, int attempts, java.time.LocalDateTime lockedUntil) throws SQLException {
        String sql = "UPDATE users SET Failed_Login_Attempts = ?, Locked_Until = ? WHERE User_ID = ?";
        try (Connection conn = DbConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, attempts);
            stmt.setObject(2, lockedUntil);
            stmt.setInt(3, userId);
            stmt.executeUpdate();
        }
    }
}