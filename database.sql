-- Vehicle Management System - Database Schema

CREATE DATABASE IF NOT EXISTS vehicle_management_db;
USE vehicle_management_db;

-- Users Table (Admin, Driver, Passenger)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role ENUM('Admin', 'Driver', 'Passenger') NOT NULL,
    status ENUM('Active', 'Pending', 'Rejected', 'Suspended') DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Driver Details Table
CREATE TABLE IF NOT EXISTS driver_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_file_path VARCHAR(255),
    experience_years INT DEFAULT 0,
    verified_by INT,
    verified_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (verified_by) REFERENCES users(id)
);

-- Vehicles Table
CREATE TABLE IF NOT EXISTS vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_number VARCHAR(20) UNIQUE NOT NULL,
    type ENUM('Car', 'Bus', 'Van', 'Truck', 'Motorcycle') NOT NULL,
    brand VARCHAR(50),
    model VARCHAR(50),
    year INT,
    capacity INT DEFAULT 4,
    price_per_km DECIMAL(8,2) NOT NULL,
    status ENUM('Available', 'Booked', 'Under Maintenance', 'Inactive') DEFAULT 'Available',
    assigned_driver_id INT,
    image_path VARCHAR(255),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (assigned_driver_id) REFERENCES users(id)
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    passenger_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    driver_id INT,
    pickup_location VARCHAR(255) NOT NULL,
    dropoff_location VARCHAR(255) NOT NULL,
    booking_date DATE NOT NULL,
    booking_time TIME NOT NULL,
    estimated_distance DECIMAL(8,2),
    total_fare DECIMAL(10,2),
    status ENUM('Pending', 'Confirmed', 'Started', 'Completed', 'Cancelled', 'Rejected') DEFAULT 'Pending',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (passenger_id) REFERENCES users(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (driver_id) REFERENCES users(id)
);

-- Maintenance Table
CREATE TABLE IF NOT EXISTS maintenance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT NOT NULL,
    description TEXT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    cost DECIMAL(10,2),
    status ENUM('Scheduled', 'In Progress', 'Completed') DEFAULT 'Scheduled',
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);

-- System Logs Table
CREATE TABLE IF NOT EXISTS system_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(100) NOT NULL,
    description TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);


-- Default Admin User (password: Admin@123)
INSERT INTO users (full_name, email, password, phone, role, status) VALUES
('System Admin', 'admin@gmail.com', 'Admin@123', '9800000000', 'Admin', 'Active');

-- Sample Vehicles
INSERT INTO vehicles (vehicle_number, type, brand, model, year, capacity, price_per_km, status) VALUES
('BA 1 CHA 1234', 'Car', 'Toyota', 'Corolla', 2020, 4, 25.00, 'Available'),
('BA 2 JHA 5678', 'Bus', 'Tata', 'Ultra', 2019, 30, 12.00, 'Available'),
('BA 3 KA 9012', 'Van', 'Hyundai', 'Starex', 2021, 8, 20.00, 'Available');
