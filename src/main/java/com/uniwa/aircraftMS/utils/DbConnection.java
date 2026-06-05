package com.uniwa.aircraftMS.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
	private static final String URL = "jdbc:mariadb://localhost:3306/airforce_fleet_management";
	private static final String USER = "root";
	private static final String PASSWORD = "your_password";
	
	private static Connection connection;
	
	private DbConnection() {}
	
	public static synchronized Connection getConnection() throws SQLException {
		if (connection == null || connection.isClosed()) {
			try {
				Class.forName("org.mariadb.jdbc.Driver");
				connection = DriverManager.getConnection(URL, USER, PASSWORD);
			} catch (ClassNotFoundException e) {
				throw new SQLException("MariaDB Driver not found.");
			}
		}
		return connection;
	}
}
