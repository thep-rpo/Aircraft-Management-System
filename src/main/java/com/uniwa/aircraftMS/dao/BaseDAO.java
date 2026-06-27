// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.uniwa.aircraftMS.utils.DbConnection;

public abstract class BaseDAO<T> {
	
	protected Connection getConnection() throws SQLException {
		return DbConnection.getConnection();
	}
	
	public abstract boolean insert(T entity);
    public abstract boolean update(T entity);
    public abstract boolean delete(Object id);
    public abstract T findById(Object id);
    public abstract List<T> findAll();
}
