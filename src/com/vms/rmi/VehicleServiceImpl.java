package com.vms.rmi;

import com.vms.db.DatabaseConnection;
import com.vms.model.Vehicle;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * VehicleServiceImpl - RMI Remote Object Implementation
 * Covers: Creating and Executing RMI Applications (Unit 8.1)
 */
public class VehicleServiceImpl extends UnicastRemoteObject implements VehicleService {

    public VehicleServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public int bookVehicle(int passengerId, int vehicleId, String pickup,
                           String dropoff, String date, double distance) throws RemoteException {
        System.out.println("[RMI] bookVehicle called: passenger=" + passengerId + ", vehicle=" + vehicleId);
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            DatabaseConnection db = DatabaseConnection.getInstance();

            // Check availability
            String checkSql = "SELECT COUNT(*) FROM bookings WHERE vehicle_id=? AND booking_date=? " +
                              "AND status NOT IN ('Cancelled','Rejected','Completed')";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setInt(1, vehicleId);
            checkPs.setString(2, date);
            ResultSet checkRs = checkPs.executeQuery();
            if (checkRs.next() && checkRs.getInt(1) > 0) {
                throw new RemoteException("Vehicle already booked for date: " + date);
            }

            // Get price per km
            double pricePerKm = 20.0; // default
            String priceSql = "SELECT price_per_km FROM vehicles WHERE id=?";
            PreparedStatement pricePs = conn.prepareStatement(priceSql);
            pricePs.setInt(1, vehicleId);
            ResultSet priceRs = pricePs.executeQuery();
            if (priceRs.next()) pricePerKm = priceRs.getDouble(1);

            double totalFare = distance * pricePerKm;

            db.beginTransaction();
            String sql = "INSERT INTO bookings (passenger_id, vehicle_id, pickup_location, dropoff_location, " +
                         "booking_date, booking_time, estimated_distance, total_fare, status) VALUES (?,?,?,?,?,CURTIME(),?,?,'Pending')";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, passengerId);
            ps.setInt(2, vehicleId);
            ps.setString(3, pickup);
            ps.setString(4, dropoff);
            ps.setString(5, date);
            ps.setDouble(6, distance);
            ps.setDouble(7, totalFare);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int bookingId = -1;
            if (keys.next()) bookingId = keys.getInt(1);

            db.commitTransaction();
            DatabaseConnection.logActivity(passengerId, "RMI_BOOKING", "RMI booking #" + bookingId + " created");
            System.out.println("[RMI] Booking created with ID: " + bookingId);
            return bookingId;

        } catch (SQLException e) {
            DatabaseConnection.getInstance().rollbackTransaction();
            throw new RemoteException("Booking failed: " + e.getMessage());
        }
    }

    @Override
    public List<String> getAvailableVehicles() throws RemoteException {
        System.out.println("[RMI] getAvailableVehicles called");
        List<String> vehicles = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "SELECT vehicle_number, type, brand, model, price_per_km FROM vehicles WHERE status='Available'";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                vehicles.add(String.format("[%s] %s %s - %s | Rs.%.0f/km",
                    rs.getString("vehicle_number"),
                    rs.getString("brand"),
                    rs.getString("model"),
                    rs.getString("type"),
                    rs.getDouble("price_per_km")));
            }
        } catch (SQLException e) {
            throw new RemoteException("DB error: " + e.getMessage());
        }
        return vehicles;
    }

    @Override
    public boolean isVehicleAvailable(int vehicleId, String date) throws RemoteException {
        System.out.println("[RMI] isVehicleAvailable: vehicle=" + vehicleId + ", date=" + date);
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "SELECT COUNT(*) FROM bookings WHERE vehicle_id=? AND booking_date=? " +
                         "AND status NOT IN ('Cancelled','Rejected','Completed')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, vehicleId);
            ps.setString(2, date);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) == 0;
        } catch (SQLException e) {
            throw new RemoteException("Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String getBookingStatus(int bookingId) throws RemoteException {
        System.out.println("[RMI] getBookingStatus: bookingId=" + bookingId);
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "SELECT status FROM bookings WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("status");
            return "Not Found";
        } catch (SQLException e) {
            throw new RemoteException("Error: " + e.getMessage());
        }
    }

    @Override
    public boolean cancelBooking(int bookingId, int passengerId) throws RemoteException {
        System.out.println("[RMI] cancelBooking: bookingId=" + bookingId);
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "UPDATE bookings SET status='Cancelled' WHERE id=? AND passenger_id=? AND status='Pending'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bookingId);
            ps.setInt(2, passengerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RemoteException("Error: " + e.getMessage());
        }
    }
}
