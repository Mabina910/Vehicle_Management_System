package com.vms.auth;

import com.vms.db.DatabaseConnection;
import com.vms.model.User;
import java.sql.*;

/**
 * AuthDAO - Data Access Object for Authentication
 * Covers: JDBC - PreparedStatement, ResultSet, SQL Exceptions (Unit 4)
 */
public class AuthDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Register a new user (Passenger or Driver)
     * Uses transaction to ensure atomicity
     */
    public boolean registerUser(User user) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();

            String sql = "INSERT INTO users (full_name, email, password, phone, role, status) VALUES (?,?,?,?,?,?)";
            PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
            // Passengers are Active immediately; Drivers need verification
            ps.setString(6, user.getRole().equals("Passenger") ? "Active" : "Pending");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
                db.commitTransaction();
                DatabaseConnection.logActivity(user.getId(), "SIGNUP", "New " + user.getRole() + " registered: " + user.getEmail());
                return true;
            }
            db.rollbackTransaction();
            return false;

        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    /**
     * Register driver additional details (license)
     */
    public boolean registerDriverDetails(int userId, String licenseNumber, String licenseFilePath, int experienceYears) throws SQLException {
        String sql = "INSERT INTO driver_details (user_id, license_number, license_file_path, experience_years) VALUES (?,?,?,?)";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, userId);
        ps.setString(2, licenseNumber);
        ps.setString(3, licenseFilePath);
        ps.setInt(4, experienceYears);
        return ps.executeUpdate() > 0;
    }

    /**
     * Login - check credentials and return user if valid
     */
    public User login(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, email.trim());
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            User user = mapResultSetToUser(rs);
            DatabaseConnection.logActivity(user.getId(), "LOGIN", "User logged in: " + email);
            return user;
        }
        return null;
    }

    /**
     * Check if email already exists
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT id FROM users WHERE email = ?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, email.trim());
        ResultSet rs = ps.executeQuery();
        return rs.next();
    }

    /**
     * Map SQL ResultSet to User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }

    /**
     * Update user password
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, newPassword);
        ps.setInt(2, userId);
        return ps.executeUpdate() > 0;
    }
}
