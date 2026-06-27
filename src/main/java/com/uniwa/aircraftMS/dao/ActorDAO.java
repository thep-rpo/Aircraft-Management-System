// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.dao;

import java.sql.Connection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.Actor;

public class ActorDAO extends BaseDAO<Actor>{
	
	@Override
    public List<Actor> findAll() {
        List<Actor> list = new ArrayList<>();
        String sql = "SELECT * FROM actors";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Actor(rs.getInt("Role_ID"), rs.getString("Role_Name")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Actor findById(Object id) {
        String sql = "SELECT * FROM actors WHERE Role_ID = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Actor(rs.getInt("Role_ID"), rs.getString("Role_Name"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
    
    @Override public boolean insert(Actor entity) { return false; }
    @Override public boolean update(Actor entity) { return false; }
    @Override public boolean delete(Object id) { return false; }
}
