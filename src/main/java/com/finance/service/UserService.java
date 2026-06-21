package com.finance.service;

import java.sql.*;
import com.finance.database.DatabaseConnection;

public class UserService {

    public boolean register(String username, String email, String password) {

        String check = "SELECT id FROM users WHERE username = ?";
        String insert = "INSERT INTO users(username, email, password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement ps1 = conn.prepareStatement(check)) {
                ps1.setString(1, username);
                try (ResultSet rs = ps1.executeQuery()) {
                    if (rs.next()) {
                        return false; // username taken
                    }
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(insert)) {
                ps2.setString(1, username);
                ps2.setString(2, email);
                ps2.setString(3, password);
                ps2.executeUpdate();
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean login(String username, String password) {

        String sql = "SELECT id FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean userExists(String username) {

        String sql = "SELECT id FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}