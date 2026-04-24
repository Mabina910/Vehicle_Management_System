package com.vms.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * VehicleService - RMI Remote Interface
 * Covers: Introduction of RMI, Architecture of RMI (Unit 8.1)
 * 
 * This interface defines the remote methods that can be called
 * from a client on a different JVM/machine.
 */
public interface VehicleService extends Remote {

    /**
     * Book a vehicle remotely
     * @return booking ID if successful, -1 if failed
     */
    int bookVehicle(int passengerId, int vehicleId, String pickup,
                    String dropoff, String date, double distance) throws RemoteException;

    /**
     * Get available vehicles remotely
     */
    List<String> getAvailableVehicles() throws RemoteException;

    /**
     * Check if a vehicle is available on a given date
     */
    boolean isVehicleAvailable(int vehicleId, String date) throws RemoteException;

    /**
     * Get booking status
     */
    String getBookingStatus(int bookingId) throws RemoteException;

    /**
     * Cancel a booking remotely
     */
    boolean cancelBooking(int bookingId, int passengerId) throws RemoteException;
}
