package com.uniwa.aircraftMS.dao;

import java.sql.Connection;
import java.sql.Types;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.uniwa.aircraftMS.model.Budget;

public class BudgetDAO extends BaseDAO<Budget> {
	
    @Override
    public boolean insert(Budget b) {
        String sql = "INSERT INTO budget (Total_Amount, Remaining_Balance, Approval_Year, Approval_Date) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, b.getTotalAmount());
            stmt.setLong(2, b.getRemainingBalance());
            stmt.setInt(3, b.getApprovalYear());
            stmt.setDate(4, b.getApprovalDate() != null ? Date.valueOf(b.getApprovalDate()) : null);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Budget b) {
        String sql = "UPDATE budget SET Total_Amount=?, Remaining_Balance=?, Approval_Year=?, Approval_Date=? WHERE Budget_ID=?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, b.getTotalAmount());
            stmt.setLong(2, b.getRemainingBalance());
            stmt.setInt(3, b.getApprovalYear());
            stmt.setDate(4, b.getApprovalDate() != null ? Date.valueOf(b.getApprovalDate()) : null);
            stmt.setInt(5, b.getBudgetId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Budget> findAll() {
        List<Budget> list = new ArrayList<>();
        String sql = "SELECT * FROM budget";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) { list.add(mapRow(rs)); }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public Budget findById(Object id) {
        String sql = "SELECT * FROM budget WHERE Budget_ID = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, (Integer) id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private Budget mapRow(ResultSet rs) throws SQLException {
        Budget b = new Budget();
        b.setBudgetId(rs.getInt("Budget_ID"));
        b.setTotalAmount(rs.getLong("Total_Amount"));
        b.setRemainingBalance(rs.getLong("Remaining_Balance"));
        b.setApprovalYear(rs.getInt("Approval_Year"));
        b.setApprovalDate(rs.getDate("Approval_Date") != null ? rs.getDate("Approval_Date").toLocalDate() : null);
        return b;
    }

    public boolean deductFromBudget(Connection conn, long amount)
            throws SQLException {

    	String sql =
                "UPDATE budget " +
                "SET Remaining_Balance = Remaining_Balance - ? " +
                "WHERE Remaining_Balance >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, amount);
            stmt.setLong(2, amount);

            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean existsForYear(int year) throws SQLException {

        String sql =
                "SELECT COUNT(*) " +
                "FROM budget " +
                "WHERE Approval_Year = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }

            }

        }

        return false;
    }
    
    public Budget getLatestBudget() throws SQLException {

        String sql =
                "SELECT * " +
                "FROM budget " +
                "ORDER BY Approval_Year DESC " +
                "LIMIT 1";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return mapRow(rs);
            }

        }

        return null;
    }
    
    public void insertBudgetLog(
            Connection conn,
            int budgetId,
            int changedBy,
            Long oldAmount,
            long newAmount)
            throws SQLException {

        String sql =
                "INSERT INTO budget_log " +
                "(Budget_ID, Changed_By, Old_Amount, New_Amount) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, budgetId);
            stmt.setInt(2, changedBy);

            if (oldAmount == null) {
                stmt.setNull(3, Types.BIGINT);
            } else {
                stmt.setLong(3, oldAmount);
            }

            stmt.setLong(4, newAmount);

            stmt.executeUpdate();
        }
    }
    
    public int insertAndReturnId(Connection conn, Budget b)
            throws SQLException {

        String sql =
                "INSERT INTO budget " +
                "(Total_Amount, Remaining_Balance, Approval_Year, Approval_Date) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt =
                     conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, b.getTotalAmount());
            stmt.setLong(2, b.getRemainingBalance());
            stmt.setInt(3, b.getApprovalYear());

            if (b.getApprovalDate() != null) {
                stmt.setDate(4, Date.valueOf(b.getApprovalDate()));
            } else {
                stmt.setNull(4, Types.DATE);
            }

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

            }

        }

        return -1;
    }
    
    public Budget getLatestBudget(Connection conn) throws SQLException {

        String sql =
                "SELECT * " +
                "FROM budget " +
                "ORDER BY Approval_Year DESC " +
                "LIMIT 1";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                Budget budget = new Budget();

                budget.setBudgetId(rs.getInt("Budget_ID"));
                budget.setApprovalYear(rs.getInt("Approval_Year"));
                budget.setApprovalDate(rs.getDate("Approval_Date").toLocalDate());
                budget.setTotalAmount(rs.getLong("Total_Amount"));
                budget.setRemainingBalance(rs.getLong("Remaining_Balance"));

                return budget;
            }

            return null;
        }
    }
    
    public Connection openConnection() throws SQLException {
        return getConnection();
    }
    
    /**
     * Ενημερώνει το κονδύλι προσθέτοντας το ποσό διευθέτησης στο Remaining_Balance.
     */
    public boolean addFundsToBudget(Connection conn, int budgetId, long amount) throws SQLException {
        
        String sql = 
                "UPDATE budget " +
                "SET Remaining_Balance = Remaining_Balance + ? " +
                "WHERE Budget_ID = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, amount);
            stmt.setInt(2, budgetId);
            
            return stmt.executeUpdate() == 1; // Επιστρέφει true αν ενημερώθηκε επιτυχώς 1 εγγραφή
        }
    }
    
    public void insertBudgetLog(Connection conn, int budgetId, int userId, long oldAmount, long newAmount) throws SQLException {
        String sql = "INSERT INTO budget_log (Budget_ID, Changed_By, Old_Amount, New_Amount) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, budgetId);
            stmt.setInt(2, userId);
            stmt.setLong(3, oldAmount);
            stmt.setLong(4, newAmount);
            stmt.executeUpdate();
        }
    }
    
    @Override public boolean delete(Object id) { return false; }
}