package com.vms.db;

import java.sql.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * DatabaseConnection - Singleton pattern for JDBC connection management
 * Covers: JDBC Architecture, Managing Connections, Transactions (Unit 4)
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/vehicle_management_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Change to your MySQL password

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DB] Connection established successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null || isConnectionClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private static boolean isConnectionClosed() {
        try {
            return instance.connection == null || instance.connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    public Connection getConnection() {
        return connection;
    }

    // Begin a transaction
    public void beginTransaction() throws SQLException {
        connection.setAutoCommit(false);
    }

    // Commit a transaction
    public void commitTransaction() throws SQLException {
        connection.commit();
        connection.setAutoCommit(true);
    }

    // Rollback a transaction
    public void rollbackTransaction() {
        try {
            connection.rollback();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("[DB] Rollback failed: " + e.getMessage());
        }
    }

    // Log activity to file (Unit 1.5 - File Handling)
    public static void logActivity(int userId, String action, String description) {
        String logEntry = String.format("[%s] UserID=%d | Action=%s | %s%n",
                LocalDateTime.now(), userId, action, description);
        try (FileWriter fw = new FileWriter("logs/system.log", true)) {
            fw.write(logEntry);
        } catch (IOException e) {
            System.err.println("[LOG] Failed to write log: " + e.getMessage());
        }

        // Also insert into DB
        try {
            DatabaseConnection db = DatabaseConnection.getInstance();
            String sql = "INSERT INTO system_logs (user_id, action, description) VALUES (?,?,?)";
            PreparedStatement ps = db.getConnection().prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[LOG] DB log failed: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
