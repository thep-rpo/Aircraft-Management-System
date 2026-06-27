package com.uniwa.aircraftMS.dao;

import java.sql.Connection;


import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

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
    
    public List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.User_ID, u.Username, a.Role_Name FROM users u LEFT JOIN actors a ON u.Role_ID = a.Role_ID";
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getInt("User_ID"));
                u.setUsername(rs.getString("Username"));
                u.setRoleName(rs.getString("Role_Name"));
                list.add(u);
            }
        }
        return list;
    }
    
    public List<User> findByRoleName(String roleName) throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.User_ID, u.Username, a.Role_Name FROM users u " +
                     "LEFT JOIN actors a ON u.Role_ID = a.Role_ID WHERE a.Role_Name = ?";
        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, roleName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("User_ID"));
                    u.setUsername(rs.getString("Username"));
                    u.setRoleName(rs.getString("Role_Name"));
                    list.add(u);
                }
            }
        }
        return list;
    }
    
    public boolean update(User user) throws SQLException {
        String sql;
        if (user.getPasswordHash() != null && !user.getPasswordHash().isEmpty()) {
            sql = "UPDATE users SET Username = ?, Password_Hash = ?, Role_ID = (SELECT Role_ID FROM actors WHERE Role_Name = ?), Is_Role_Admin = ? WHERE User_ID = ?";
        } else {
            sql = "UPDATE users SET Username = ?, Role_ID = (SELECT Role_ID FROM actors WHERE Role_Name = ?), Is_Role_Admin = ? WHERE User_ID = ?";
        }

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            int paramIndex = 1;
            stmt.setString(paramIndex++, user.getUsername());
            
            if (user.getPasswordHash() != null && !user.getPasswordHash().isEmpty()) {
                stmt.setString(paramIndex++, user.getPasswordHash());
            }
            
            stmt.setString(paramIndex++, user.getRoleName());
            stmt.setBoolean(paramIndex++, user.isRoleAdmin());
            stmt.setInt(paramIndex++, user.getUserId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE User_ID = ?";
        try (Connection conn = DbConnection.getConnection(); 
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean insertScopedUser(User user, String roleName) throws SQLException {
        String sql = "INSERT INTO users (Username, Password_Hash, Role_ID, Is_Role_Admin) " +
                     "VALUES (?, ?, (SELECT Role_ID FROM actors WHERE Role_Name = ?), ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, roleName);
            stmt.setBoolean(4, user.isRoleAdmin());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean insert(User user) throws SQLException {
        String sql = "INSERT INTO users (Username, Password_Hash, Role_ID, Is_Role_Admin) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setInt(3, user.getRoleId());
            stmt.setBoolean(4, user.isRoleAdmin());
            return stmt.executeUpdate() > 0;
        }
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