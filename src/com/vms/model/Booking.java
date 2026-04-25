package com.vms.model;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;

/**
 * Booking Model
 */
public class Booking {
    private int id;
    private int passengerId;
    private String passengerName;
    private int vehicleId;
    private String vehicleInfo;
    private int driverId;
    private String driverName;
    private String pickupLocation;
    private String dropoffLocation;
    private Date bookingDate;
    private Time bookingTime;
    private double estimatedDistance;
    private double totalFare;
    private String status; // Pending, Confirmed, Started, Completed, Cancelled, Rejected
    private String notes;
    private Timestamp createdAt;

    public Booking() {}

    public Booking(int passengerId, int vehicleId, String pickupLocation,
                   String dropoffLocation, Date bookingDate, Time bookingTime,
                   double estimatedDistance, double totalFare) {
        this.passengerId = passengerId;
        this.vehicleId = vehicleId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.estimatedDistance = estimatedDistance;
        this.totalFare = totalFare;
        this.status = "Pending";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getVehicleInfo() { return vehicleInfo; }
    public void setVehicleInfo(String vehicleInfo) { this.vehicleInfo = vehicleInfo; }

    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }

    public String getDropoffLocation() { return dropoffLocation; }
    public void setDropoffLocation(String dropoffLocation) { this.dropoffLocation = dropoffLocation; }

    public Date getBookingDate() { return bookingDate; }
    public void setBookingDate(Date bookingDate) { this.bookingDate = bookingDate; }

    public Time getBookingTime() { return bookingTime; }
    public void setBookingTime(Time bookingTime) { this.bookingTime = bookingTime; }

    public double getEstimatedDistance() { return estimatedDistance; }
    public void setEstimatedDistance(double estimatedDistance) { this.estimatedDistance = estimatedDistance; }

    public double getTotalFare() { return totalFare; }
    public void setTotalFare(double totalFare) { this.totalFare = totalFare; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Booking#" + id + " | " + pickupLocation + " → " + dropoffLocation +
               " | Rs." + totalFare + " | " + status;
    }
    private String bookingType; // Public, Reserve, Charter
    private int seats;
    private int charterHours;
    private double hourlyRate;

    public String getBookingType() { return bookingType; }
    public void setBookingType(String bookingType) { this.bookingType = bookingType; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public int getCharterHours() { return charterHours; }
    public void setCharterHours(int charterHours) { this.charterHours = charterHours; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
}
