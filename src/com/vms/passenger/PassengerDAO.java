package com.vms.passenger;

import com.vms.db.DatabaseConnection;
import com.vms.model.*;
import java.sql.*;
import java.util.*;

/**
 * PassengerDAO - Booking and vehicle browsing operations for passengers
 * Covers: JDBC, PreparedStatements, Transactions (Unit 4)
 */
public class PassengerDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConnection();
    }

    public int createBooking(Booking booking) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        try {
            db.beginTransaction();

            // Check availability for Reserve and Charter
            if (!"Public".equals(booking.getBookingType())) {
                String checkSql = "SELECT COUNT(*) FROM bookings WHERE vehicle_id=? AND booking_date=? " +
                                "AND status NOT IN ('Cancelled','Rejected','Completed') " +
                                "AND booking_type != 'Public'";
                PreparedStatement checkPs = getConn().prepareStatement(checkSql);
                checkPs.setInt(1, booking.getVehicleId());
                checkPs.setDate(2, booking.getBookingDate());
                ResultSet checkRs = checkPs.executeQuery();
                if (checkRs.next() && checkRs.getInt(1) > 0) {
                    db.rollbackTransaction();
                    throw new SQLException("Vehicle already reserved for this date.");
                }
            }

            // For public transport check seat availability
            if ("Public".equals(booking.getBookingType())) {
                String seatSql = "SELECT v.capacity, COALESCE(SUM(b.seats),0) as booked_seats " +
                                "FROM vehicles v LEFT JOIN bookings b ON v.id = b.vehicle_id " +
                                "AND b.booking_date=? AND b.booking_type='Public' " +
                                "AND b.status NOT IN ('Cancelled','Rejected') " +
                                "WHERE v.id=? GROUP BY v.capacity";
                PreparedStatement seatPs = getConn().prepareStatement(seatSql);
                seatPs.setDate(1, booking.getBookingDate());
                seatPs.setInt(2, booking.getVehicleId());
                ResultSet seatRs = seatPs.executeQuery();
                if (seatRs.next()) {
                    int capacity = seatRs.getInt("capacity");
                    int bookedSeats = seatRs.getInt("booked_seats");
                    if (bookedSeats + booking.getSeats() > capacity) {
                        db.rollbackTransaction();
                        throw new SQLException("Not enough seats available. Only " +
                            (capacity - bookedSeats) + " seats left.");
                    }
                }
            }

            String sql = "INSERT INTO bookings (passenger_id, vehicle_id, pickup_location, " +
                        "dropoff_location, booking_date, booking_time, estimated_distance, " +
                        "total_fare, notes, status, booking_type, seats, charter_hours, hourly_rate) " +
                        "VALUES (?,?,?,?,?,?,?,?,?,'Pending',?,?,?,?)";
            PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, booking.getPassengerId());
            ps.setInt(2, booking.getVehicleId());
            ps.setString(3, booking.getPickupLocation());
            ps.setString(4, booking.getDropoffLocation());
            ps.setDate(5, booking.getBookingDate());
            ps.setTime(6, booking.getBookingTime());
            ps.setDouble(7, booking.getEstimatedDistance());
            ps.setDouble(8, booking.getTotalFare());
            ps.setString(9, booking.getNotes());       
            ps.setString(10, booking.getBookingType());
            ps.setInt(11, booking.getSeats());
            ps.setInt(12, booking.getCharterHours());
            ps.setDouble(13, booking.getHourlyRate());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int bookingId = -1;
            if (keys.next()) bookingId = keys.getInt(1);

            db.commitTransaction();
            DatabaseConnection.logActivity(booking.getPassengerId(), "BOOKING",
                booking.getBookingType() + " booking #" + bookingId + " created");
            return bookingId;

        } catch (SQLException e) {
            db.rollbackTransaction();
            throw e;
        }
    }
    public List<Vehicle> getAvailableVehicles(String typeFilter) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE status='Available'" +
                    (typeFilter != null && !typeFilter.equals("All") ? " AND type=?" : "") +
                    " ORDER BY price_per_km ASC";
        PreparedStatement ps = getConn().prepareStatement(sql);
        if (typeFilter != null && !typeFilter.equals("All")) ps.setString(1, typeFilter);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Vehicle v = new Vehicle();
            v.setId(rs.getInt("id"));
            v.setVehicleNumber(rs.getString("vehicle_number"));
            v.setType(rs.getString("type"));
            v.setBrand(rs.getString("brand"));
            v.setModel(rs.getString("model"));
            v.setYear(rs.getInt("year"));
            v.setCapacity(rs.getInt("capacity"));
            v.setPricePerKm(rs.getDouble("price_per_km"));
            v.setHourlyRate(rs.getDouble("hourly_rate"));
            v.setStatus(rs.getString("status"));
            v.setDescription(rs.getString("description"));
            list.add(v);
        }
        return list;
    }
    public List<Booking> getPassengerBookings(int passengerId) throws SQLException {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT(v.brand, ' ', v.model, ' (', v.vehicle_number, ')') as vehicle_info, " +
                     "u.full_name as driver_name FROM bookings b " +
                     "JOIN vehicles v ON b.vehicle_id = v.id " +
                     "LEFT JOIN users u ON b.driver_id = u.id " +
                     "WHERE b.passenger_id=? ORDER BY b.created_at DESC";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, passengerId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            Booking b = new Booking();
            b.setId(rs.getInt("id"));
            b.setVehicleInfo(rs.getString("vehicle_info"));
            b.setDriverName(rs.getString("driver_name"));
            b.setPickupLocation(rs.getString("pickup_location"));
            b.setDropoffLocation(rs.getString("dropoff_location"));
            b.setBookingDate(rs.getDate("booking_date"));
            b.setTotalFare(rs.getDouble("total_fare"));
            b.setStatus(rs.getString("status"));
            b.setCreatedAt(rs.getTimestamp("created_at"));
            list.add(b);
        }
        return list;
    }

    public boolean cancelBooking(int bookingId, int passengerId) throws SQLException {
        String sql = "UPDATE bookings SET status='Cancelled' WHERE id=? AND passenger_id=? AND status='Pending'";
        PreparedStatement ps = getConn().prepareStatement(sql);
        ps.setInt(1, bookingId);
        ps.setInt(2, passengerId);
        return ps.executeUpdate() > 0;
    }
}
