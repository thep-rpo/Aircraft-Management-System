package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.uniwa.aircraftMS.utils.DbConnection;
import com.uniwa.aircraftMS.utils.PasswordHasher;
import com.uniwa.aircraftMS.utils.SessionManager;

public class UserDAO {

	public boolean authenticate(String username, String password) throws SQLException {
		String sql = "SELECT u.User_ID, u.Username, a.Role_Name " +
	             "FROM users u " + 
	             "JOIN actors a ON u.Role_ID = a.Role_ID " +
	             "WHERE u.Username = ? AND u.Password_Hash = ?";
		
		try (Connection conn = DbConnection.getConnection();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {
			
			stmt.setString(1, username);
			stmt.setString(2, PasswordHasher.hashPassword(password));
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					SessionManager.getInstance().startSession(
						rs.getInt("User_ID"),
						rs.getString("Username"),
						rs.getString("Role_Name")
					);
					return true;
				}
			}
		}
		return false;
	}
}
