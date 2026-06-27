package com.uniwa.aircraftMS.service;

import java.sql.SQLException;

import java.time.LocalDateTime;
import java.util.List;

import com.uniwa.aircraftMS.dao.UserDAO;
import com.uniwa.aircraftMS.model.User;
import com.uniwa.aircraftMS.utils.PasswordHasher;
import com.uniwa.aircraftMS.utils.SessionManager;

public class UserService {
    
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }
    
    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    public void addUser(User u) throws SQLException {
        userDAO.insert(u);
    }
    
    public List<User> getUsersByRoleName(String roleName) throws SQLException {
        return userDAO.findByRoleName(roleName);
    }

    public void addScopedUser(User u, String roleName) throws SQLException {
        userDAO.insertScopedUser(u, roleName);
    }
    
    public void updateUser(User u) throws SQLException {
        userDAO.update(u);
    }

    public void deleteUser(int userId) throws SQLException {
        userDAO.delete(userId);
    }

    public boolean authenticate(String username, String password) throws SQLException, SecurityException {
        User u = userDAO.fetchUserForAuth(username);
        
        if (u == null) {
            return false;
        }

        if (u.getLockedUntil() != null && u.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new SecurityException("Ο λογαριασμός είναι κλειδωμένος λόγω πολλαπλών αποτυχημένων προσπαθειών.");
        }

        if (u.getPasswordHash().equals(PasswordHasher.hashPassword(password))) {
            userDAO.resetFailedLogin(u.getUserId());
            SessionManager.getInstance().startSession(u.getUserId(), username, u.getRoleName(), u.isRoleAdmin());
            return true;
        } else {
            int newAttempts = u.getFailedLoginAttempts() + 1;
            LocalDateTime lockTime = null;
            
            if (newAttempts >= 3) {
                lockTime = LocalDateTime.now().plusMinutes(15);
            }
            
            userDAO.updateFailedLogin(u.getUserId(), newAttempts, lockTime);
            return false;
        }
    }
}