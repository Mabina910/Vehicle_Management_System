package com.vms.admin;

import com.vms.db.DatabaseConnection;
import com.vms.model.*;
import java.sql.*;
import java.util.*;

/**
 * AdminDAO - All admin database operations
 * Covers: JDBC DDL/DML, PreparedStatement, Transactions, ScrollableResultSets (Unit 4)
 */
public class AdminDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    // ==================== VEHICLE OPERATIONS ====================

    public boolean addVehicle(Vehicle v) throws SQLException {
        String sql = "INSERT INTO vehicles (vehicle_number, type, brand, model, year, capacity, price_per_km, description, status) VALUES (?,?,?,?,?,?,?,?,'Available')";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, v.getVehicleNumber());
        ps.setString(2, v.getType());
        ps.setString(3, v.getBrand());
        ps.setString(4, v.getModel());
        ps.setInt(5, v.getYear());
        ps.setInt(6, v.getCapacity());
        ps.setDouble(7, v.getPricePerKm());
        ps.setString(8, v.getDescription());
        return ps.executeUpdate() > 0;
    }

    public boolean updateVehicle(Vehicle v) throws SQLException {
        String sql = "UPDATE vehicles SET vehicle_number=?, type=?, brand=?, model=?, year=?, capacity=?, price_per_km=?, status=?, description=? WHERE id=?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, v.getVehicleNumber());
        ps.setString(2, v.getType());
        ps.setString(3, v.getBrand());
        ps.setString(4, v.getModel());
        ps.setInt(5, v.getYear());
        ps.setInt(6, v.getCapacity());
        ps.setDouble(7, v.getPricePerKm());
        ps.setString(8, v.getStatus());
        ps.setString(9, v.getDescription());
        ps.setInt(10, v.getId());
        return ps.executeUpdate() > 0;
    }

    public boolean deleteVehicle(int vehicleId) throws SQLException {
        String sql = "UPDATE vehicles SET status='Inactive' WHERE id=?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, vehicleId);
        return ps.executeUpdate() > 0;
    }

    public List<Vehicle> getAllVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as driver_name FROM vehicles v " +
                     "LEFT JOIN users u ON v.assigned_driver_id = u.id ORDER BY v.created_at DESC";
        Statement stmt = getConn().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) list.add(mapVehicle(rs));
        return list;
    }

    public List<Vehicle> getAvailableVehicles() throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT v.*, u.full_name as driver_name FROM vehicles v " +
                     "LEFT JOIN users u ON v.assigned_driver_id = u.id WHERE v.status='Available'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapVehicle(rs));
        return list;
    }

    public boolean assignDriverToVehicle(int vehicleId, int driverId) throws SQLException {
        String sql = "UPDATE vehicles SET assigned_driver_id=? WHERE id=?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ps.setInt(2, vehicleId);
        return ps.executeUpdate() > 0;
    }

    public boolean setVehicleMaintenance(int vehicleId, String description, java.sql.Date startDate) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();
            String sql1 = "UPDATE vehicles SET status='Under Maintenance' WHERE id=?";
            PreparedStatement ps1 = getConn().prepareStatement(sql1);
            ps1.setInt(1, vehicleId);
            ps1.executeUpdate();

            String sql2 = "INSERT INTO maintenance (vehicle_id, description, start_date, status, created_by) VALUES (?,?,?,'In Progress',1)";
            PreparedStatement ps2 = getConn().prepareStatement(sql2);
            ps2.setInt(1, vehicleId);
            ps2.setString(2, description);
            ps2.setDate(3, startDate);
            ps2.executeUpdate();

            db.commitTransaction();
            return true;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    public boolean completeMaintenance(int vehicleId) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();
            String sql1 = "UPDATE vehicles SET status='Available' WHERE id=?";
            PreparedStatement ps1 = getConn().prepareStatement(sql1);
            ps1.setInt(1, vehicleId);
            ps1.executeUpdate();

            String sql2 = "UPDATE maintenance SET status='Completed', end_date=CURDATE() WHERE vehicle_id=? AND status='In Progress'";
            PreparedStatement ps2 = getConn().prepareStatement(sql2);
            ps2.setInt(1, vehicleId);
            ps2.executeUpdate();

            db.commitTransaction();
            return true;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    // ==================== DRIVER VERIFICATION ====================

    public List<User> getPendingDrivers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, dd.license_number, dd.license_file_path FROM users u " +
                     "JOIN driver_details dd ON u.id = dd.user_id " +
                     "WHERE u.role='Driver' AND u.status='Pending'";
        Statement stmt = getConn().createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) {
            User user = new User();
            user.setId(rs.getInt("id"));
            user.setFullName(rs.getString("full_name"));
            user.setEmail(rs.getString("email"));
            user.setPhone(rs.getString("phone"));
            user.setRole("Driver");
            user.setStatus(rs.getString("status"));
            list.add(user);
        }
        return list;
    }

    public List<User> getAllDrivers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role='Driver' AND status != 'Suspended'";
        Statement stmt = getConn().createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setFullName(rs.getString("full_name"));
            u.setEmail(rs.getString("email"));
            u.setStatus(rs.getString("status"));
            list.add(u);
        }
        return list;
    }

    public boolean updateDriverStatus(int userId, String status, int adminId) throws SQLException {
        String sql = "UPDATE users SET status=? WHERE id=? AND role='Driver'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setString(1, status);
        ps.setInt(2, userId);
        boolean ok = ps.executeUpdate() > 0;
        if (ok) {
            // Update verified_by in driver_details
            String sql2 = "UPDATE driver_details SET verified_by=?, verified_at=NOW() WHERE user_id=?";
            PreparedStatement ps2 = getConn().prepareStatement(sql2);
            ps2.setInt(1, adminId);
            ps2.setInt(2, userId);
            ps2.executeUpdate();
            DatabaseConnection.logActivity(adminId, "DRIVER_VERIFY", "Driver " + userId + " status set to: " + status);
        }
        return ok;
    }

    public String getDriverLicensePath(int userId) throws SQLException {
        String sql = "SELECT license_file_path FROM driver_details WHERE user_id=?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString("license_file_path") : null;
    }

    // ==================== BOOKING OPERATIONS ====================

    public List<Booking> getAllBookings() throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, u1.full_name as passenger_name, u2.full_name as driver_name, " +
                     "CONCAT(v.brand, ' ', v.model, ' (', v.vehicle_number, ')') as vehicle_info " +
                     "FROM bookings b " +
                     "JOIN users u1 ON b.passenger_id = u1.id " +
                     "LEFT JOIN users u2 ON b.driver_id = u2.id " +
                     "LEFT JOIN vehicles v ON b.vehicle_id = v.id " +
                     "ORDER BY b.created_at DESC";
        Statement stmt = getConn().createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        while (rs.next()) list.add(mapBooking(rs));
        return list;
    }

    public boolean assignDriverToBooking(int bookingId, int driverId) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();

            // Get vehicle ID from this booking
            String getVehicleSql = "SELECT vehicle_id FROM bookings WHERE id=?";
            PreparedStatement getPs = getConn().prepareStatement(getVehicleSql);
            getPs.setInt(1, bookingId);
            ResultSet rs = getPs.executeQuery();
            int vehicleId = -1;
            if (rs.next()) vehicleId = rs.getInt("vehicle_id");

            // Update booking status and assign driver
            String sql = "UPDATE bookings SET driver_id=?, status='Confirmed' WHERE id=?";
            PreparedStatement ps = getConn().prepareStatement(sql);
            ps.setInt(1, driverId);
            ps.setInt(2, bookingId);
            ps.executeUpdate();

            // Update vehicle status to Booked
            if (vehicleId != -1) {
                String vehicleSql = "UPDATE vehicles SET status='Booked' WHERE id=?";
                PreparedStatement vps = getConn().prepareStatement(vehicleSql);
                vps.setInt(1, vehicleId);
                vps.executeUpdate();
            }

            db.commitTransaction();
            return true;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    // ==================== DASHBOARD STATS ====================

    public int getTotalVehicles() throws SQLException {
        return getCount("SELECT COUNT(*) FROM vehicles WHERE status != 'Inactive'");
    }

    public int getActiveDrivers() throws SQLException {
        return getCount("SELECT COUNT(*) FROM users WHERE role='Driver' AND status='Active'");
    }

    public int getTotalBookings() throws SQLException {
        return getCount("SELECT COUNT(*) FROM bookings");
    }

    public int getPendingBookings() throws SQLException {
        return getCount("SELECT COUNT(*) FROM bookings WHERE status='Pending'");
    }

    public int getAvailableVehicleCount() throws SQLException {
        return getCount("SELECT COUNT(*) FROM vehicles WHERE status='Available'");
    }

    private int getCount(String sql) throws SQLException {
        Statement stmt = getConn().createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return rs.next() ? rs.getInt(1) : 0;
    }

    // ==================== MAPPERS ====================

    private Vehicle mapVehicle(ResultSet rs) throws SQLException {
        Vehicle v = new Vehicle();
        v.setId(rs.getInt("id"));
        v.setVehicleNumber(rs.getString("vehicle_number"));
        v.setType(rs.getString("type"));
        v.setBrand(rs.getString("brand"));
        v.setModel(rs.getString("model"));
        v.setYear(rs.getInt("year"));
        v.setCapacity(rs.getInt("capacity"));
        v.setPricePerKm(rs.getDouble("price_per_km"));
        v.setStatus(rs.getString("status"));
        v.setDescription(rs.getString("description"));
        try { v.setAssignedDriverName(rs.getString("driver_name")); } catch (Exception ignored) {}
        return v;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setId(rs.getInt("id"));
        b.setPassengerId(rs.getInt("passenger_id"));
        b.setPassengerName(rs.getString("passenger_name"));
        b.setVehicleId(rs.getInt("vehicle_id"));
        b.setVehicleInfo(rs.getString("vehicle_info"));
        b.setDriverId(rs.getInt("driver_id"));
        try { b.setDriverName(rs.getString("driver_name")); } catch (Exception ignored) {}
        b.setPickupLocation(rs.getString("pickup_location"));
        b.setDropoffLocation(rs.getString("dropoff_location"));
        b.setBookingDate(rs.getDate("booking_date"));
        b.setBookingTime(rs.getTime("booking_time"));
        b.setEstimatedDistance(rs.getDouble("estimated_distance"));
        b.setTotalFare(rs.getDouble("total_fare"));
        b.setStatus(rs.getString("status"));
        b.setCreatedAt(rs.getTimestamp("created_at"));
        return b;
    }
}
