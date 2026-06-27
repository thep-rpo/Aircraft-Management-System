// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.model;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private String username;
    private String passwordHash;
    private int roleId;
    private String roleName;
    private boolean isRoleAdmin;
    private int failedLoginAttempts;
    private LocalDateTime lockedUntil;

    public User() {}

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public User(int userId, String username, String passwordHash, int roleId, String roleName, boolean isRoleAdmin,
                int failedLoginAttempts, LocalDateTime lockedUntil) {
        super();
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.roleId = roleId;
        this.roleName = roleName;
        this.isRoleAdmin = isRoleAdmin;
        this.failedLoginAttempts = failedLoginAttempts;
        this.lockedUntil = lockedUntil;
    }

	public boolean isRoleAdmin() {
		return isRoleAdmin;
	}

	public void setRoleAdmin(boolean isRoleAdmin) {
		this.isRoleAdmin = isRoleAdmin;
	}

	public int getFailedLoginAttempts() {
		return failedLoginAttempts;
	}

	public void setFailedLoginAttempts(int failedLoginAttempts) {
		this.failedLoginAttempts = failedLoginAttempts;
	}

	public java.time.LocalDateTime getLockedUntil() {
		return lockedUntil;
	}

	public void setLockedUntil(java.time.LocalDateTime lockedUntil) {
		this.lockedUntil = lockedUntil;
	}



	public int getUserId() {
		return userId;
	}



	public void setUserId(int userId) {
		this.userId = userId;
	}



	public String getUsername() {
		return username;
	}



	public void setUsername(String username) {
		this.username = username;
	}



	public String getPasswordHash() {
		return passwordHash;
	}



	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}



	public int getRoleId() {
		return roleId;
	}



	public void setRoleId(int roleId) {
		this.roleId = roleId;
	}

}
