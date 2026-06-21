package com.finance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import com.finance.database.DatabaseConnection;
import com.finance.model.Transaction;
import com.finance.model.TransactionCategory;
import com.finance.model.TransactionType;

public class TransactionDao implements ITransactionDao {

    @Override
    public List<Transaction> getTransactionsByUser(String username) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT id, username, type, category, description, amount, date " +
                "FROM transactions WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(new Transaction(
                            rs.getInt("id"),
                            rs.getString("username"),
                            TransactionType.valueOf(rs.getString("type")),
                            TransactionCategory.valueOf(rs.getString("category")),
                            rs.getString("description"),
                            rs.getDouble("amount"),
                            rs.getDate("date")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public boolean addTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (username, type, category, description, amount) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, transaction.getUsername());
            ps.setString(2, transaction.getType().name());
            ps.setString(3, transaction.getCategory().name());
            ps.setString(4, transaction.getDescription());
            ps.setDouble(5, transaction.getAmount());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateTransaction(Transaction transaction) {
        // Scoped to username too, so one user can't edit another user's row
        String sql = "UPDATE transactions SET type = ?, category = ?, description = ?, amount = ? " +
                "WHERE id = ? AND username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transaction.getType().name());
            ps.setString(2, transaction.getCategory().name());
            ps.setString(3, transaction.getDescription());
            ps.setDouble(4, transaction.getAmount());
            ps.setInt(5, transaction.getId());
            ps.setString(6, transaction.getUsername());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteTransaction(int id, String username) {
        String sql = "DELETE FROM transactions WHERE id = ? AND username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Transaction> getAllTransactions() {
        // Admin/debug only — returns everyone's data. Don't call this from per-user UI.
        String sql = "SELECT * FROM transactions ORDER BY id DESC";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transactions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByCategory(String username, TransactionCategory category) {
        String sql = "SELECT * FROM transactions WHERE username = ? AND category = ?";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, category.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByType(String username, TransactionType type) {
        String sql = "SELECT * FROM transactions WHERE username = ? AND type = ?";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByDateRange(String username, Date from, Date to) {
        String sql = "SELECT * FROM transactions WHERE username = ? AND date BETWEEN ? AND ?";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setDate(2, new java.sql.Date(from.getTime()));
            ps.setDate(3, new java.sql.Date(to.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    @Override
    public HashMap<TransactionCategory, Double> getCategoryTotals(String username) {
        String sql = "SELECT category, SUM(amount) as total FROM transactions " +
                "WHERE username = ? GROUP BY category ORDER BY total DESC";
        HashMap<TransactionCategory, Double> totals = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.put(
                            TransactionCategory.valueOf(rs.getString("category")),
                            rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return totals;
    }

    // Shared row-mapping helper to avoid repeating the same 7 lines in every method
    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getInt("id"));
        t.setUsername(rs.getString("username"));
        t.setType(TransactionType.valueOf(rs.getString("type")));
        t.setCategory(TransactionCategory.valueOf(rs.getString("category")));
        t.setDescription(rs.getString("description"));
        t.setAmount(rs.getDouble("amount"));
        t.setDate(rs.getDate("date"));
        return t;
    }
}