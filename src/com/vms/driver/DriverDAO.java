package com.vms.driver;

import com.vms.db.DatabaseConnection;
import com.vms.model.*;
import java.sql.*;
import java.util.*;

/**
 * DriverDAO - Driver-specific database operations
 * Covers: JDBC PreparedStatement, ResultSet (Unit 4)
 */
public class DriverDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    /**
     * Get assigned vehicle for a driver
     */
    public Vehicle getAssignedVehicle(int driverId) throws SQLException {
        String sql = "SELECT * FROM vehicles WHERE assigned_driver_id = ? AND status != 'Inactive'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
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
            return v;
        }
        return null;
    }

    /**
     * Get all bookings assigned to this driver
     */
    public List<Booking> getDriverBookings(int driverId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as passenger_name, " +
                     "CONCAT(v.brand, ' ', v.model, ' (', v.vehicle_number, ')') as vehicle_info " +
                     "FROM bookings b " +
                     "JOIN users u ON b.passenger_id = u.id " +
                     "JOIN vehicles v ON b.vehicle_id = v.id " +
                     "WHERE b.driver_id = ? " +
                     "ORDER BY b.booking_date DESC, b.created_at DESC";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Booking b = new Booking();
            b.setId(rs.getInt("id"));
            b.setPassengerName(rs.getString("passenger_name"));
            b.setVehicleInfo(rs.getString("vehicle_info"));
            b.setPickupLocation(rs.getString("pickup_location"));
            b.setDropoffLocation(rs.getString("dropoff_location"));
            b.setBookingDate(rs.getDate("booking_date"));
            b.setBookingTime(rs.getTime("booking_time"));
            b.setEstimatedDistance(rs.getDouble("estimated_distance"));
            b.setTotalFare(rs.getDouble("total_fare"));
            b.setStatus(rs.getString("status"));
            b.setCreatedAt(rs.getTimestamp("created_at"));
            list.add(b);
        }
        return list;
    }

    /**
     * Get pending bookings (not yet assigned to any driver, for the driver's vehicle)
     */
    public List<Booking> getPendingBookingsForVehicle(int driverId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as passenger_name " +
                     "FROM bookings b JOIN users u ON b.passenger_id = u.id " +
                     "JOIN vehicles v ON b.vehicle_id = v.id " + 
                     "WHERE v.assigned_driver_id = ? AND b.status = 'Pending'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Booking b = new Booking();
            b.setId(rs.getInt("id"));
            b.setPassengerName(rs.getString("passenger_name"));
            b.setPickupLocation(rs.getString("pickup_location"));
            b.setDropoffLocation(rs.getString("dropoff_location"));
            b.setBookingDate(rs.getDate("booking_date"));
            b.setBookingTime(rs.getTime("booking_time"));
            b.setTotalFare(rs.getDouble("total_fare"));
            b.setStatus(rs.getString("status"));
            list.add(b);
        }
        return list;
    }

    /**
     * Accept a booking request
     */
    public boolean acceptBooking(int bookingId, int driverId) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();
            String sql = "UPDATE bookings SET status='Confirmed', driver_id=? WHERE id=? AND status='Pending'";
            PreparedStatement ps = getConn().prepareStatement(sql);
            ps.setInt(1, driverId);
            ps.setInt(2, bookingId);
            int rows = ps.executeUpdate();
            db.commitTransaction();
            if (rows > 0) {
                DatabaseConnection.logActivity(driverId, "ACCEPT_BOOKING", "Accepted booking #" + bookingId);
            }
            return rows > 0;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    /**
     * Reject a booking request
     */
    public boolean rejectBooking(int bookingId, int driverId) throws SQLException {
        String sql = "UPDATE bookings SET status='Rejected' WHERE id=? AND driver_id=?";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, bookingId);
        ps.setInt(2, driverId);
        boolean ok = ps.executeUpdate() > 0;
        if (ok) DatabaseConnection.logActivity(driverId, "REJECT_BOOKING", "Rejected booking #" + bookingId);
        return ok;
    }

    /**
     * Start a trip
     */
    public boolean startTrip(int bookingId, int driverId) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();
            // Update booking status
            String sql1 = "UPDATE bookings SET status='Started' WHERE id=? AND driver_id=? AND status='Confirmed'";
            PreparedStatement ps1 = getConn().prepareStatement(sql1);
            ps1.setInt(1, bookingId);
            ps1.setInt(2, driverId);
            int rows = ps1.executeUpdate();

            // Mark vehicle as Booked
            String sql2 = "UPDATE vehicles SET status='Booked' WHERE assigned_driver_id=?";
            PreparedStatement ps2 = getConn().prepareStatement(sql2);
            ps2.setInt(1, driverId);
            ps2.executeUpdate();

            db.commitTransaction();
            if (rows > 0) DatabaseConnection.logActivity(driverId, "TRIP_START", "Trip started for booking #" + bookingId);
            return rows > 0;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    /**
     * Complete a trip
     */
    public boolean completeTrip(int bookingId, int driverId) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();
            // Update booking status
            String sql1 = "UPDATE bookings SET status='Completed' WHERE id=? AND driver_id=? AND status='Started'";
            PreparedStatement ps1 = getConn().prepareStatement(sql1);
            ps1.setInt(1, bookingId);
            ps1.setInt(2, driverId);
            int rows = ps1.executeUpdate();

            // Mark vehicle as Available again
            String sql2 = "UPDATE vehicles SET status='Available' WHERE assigned_driver_id=?";
            PreparedStatement ps2 = getConn().prepareStatement(sql2);
            ps2.setInt(1, driverId);
            ps2.executeUpdate();

            db.commitTransaction();
            if (rows > 0) DatabaseConnection.logActivity(driverId, "TRIP_COMPLETE", "Trip completed for booking #" + bookingId);
            return rows > 0;
        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }

    /**
     * Get driver earnings summary
     */
    public double getTotalEarnings(int driverId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_fare), 0) FROM bookings WHERE driver_id=? AND status='Completed'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getDouble(1) : 0.0;
    }

    public int getCompletedTrips(int driverId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE driver_id=? AND status='Completed'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, driverId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getInt(1) : 0;
    }
}
