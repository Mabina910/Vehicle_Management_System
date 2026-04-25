package com.vms.model;

import java.sql.Timestamp;

/**
 * Vehicle Model
 */
public class Vehicle {
    private int id;
    private String vehicleNumber;
    private String type;     // Car, Bus, Van, Truck, Motorcycle
    private String brand;
    private String model;
    private int year;
    private int capacity;
    private double pricePerKm;
    private String status;   // Available, Booked, Under Maintenance, Inactive
    private int assignedDriverId;
    private String assignedDriverName;
    private String imagePath;
    private String description;
    private Timestamp createdAt;

    public Vehicle() {}

    public Vehicle(String vehicleNumber, String type, String brand, String model,
                   int year, int capacity, double pricePerKm) {
        this.vehicleNumber = vehicleNumber;
        this.type = type;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.capacity = capacity;
        this.pricePerKm = pricePerKm;
        this.status = "Available";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPricePerKm() { return pricePerKm; }
    public void setPricePerKm(double pricePerKm) { this.pricePerKm = pricePerKm; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getAssignedDriverId() { return assignedDriverId; }
    public void setAssignedDriverId(int assignedDriverId) { this.assignedDriverId = assignedDriverId; }

    public String getAssignedDriverName() { return assignedDriverName; }
    public void setAssignedDriverName(String assignedDriverName) { this.assignedDriverName = assignedDriverName; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getDisplayName() {
        return brand + " " + model + " (" + vehicleNumber + ")";
    }

    @Override
    public String toString() {
        return getDisplayName() + " - " + type + " | Rs." + pricePerKm + "/km | " + status;
    }
    private double hourlyRate;

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
}
