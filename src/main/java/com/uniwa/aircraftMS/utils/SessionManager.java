// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.utils;

public class SessionManager {
    private static SessionManager instance;
    
    private int userId;
    private String username;
    private String role;
    private boolean isRoleAdmin;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void startSession(int userId, String username, String role, boolean isRoleAdmin) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.isRoleAdmin = isRoleAdmin;
    }

    public void cleanSession() {
        this.userId = 0;
        this.username = null;
        this.role = null;
        this.isRoleAdmin = false;
    }

    public boolean isLoggedIn() {
        return username != null;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isRoleAdmin() { return isRoleAdmin; }
}