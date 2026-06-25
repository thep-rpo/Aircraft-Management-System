package com.uniwa.aircraftMS.utils;

public class SessionManager {
	private static SessionManager instance;
	private Integer userId;
	private String username;
	private String role;
	
	private SessionManager() {}
	
	public static synchronized SessionManager getInstance() {
		if (instance == null) {
			instance = new SessionManager();
		}
		return instance;
	}
	
	public void startSession(Integer userId, String username, String role) {
		this.userId = userId;
		this.username = username;
		this.role = role;
	}
	
	public void cleanSession() {
		this.userId = null;
		this.username = null;
		this.role = null;
	}
	
	public Integer getUserId() { 
		return userId;
	}
    
	public String getUsername() {
		return username;
	}
	
    public String getRole() {
    	return role;
    }
    
    public boolean isLoggedIn() {
    	return userId != null;
    }
    
}
