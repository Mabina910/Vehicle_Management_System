package com.vms.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMIServer - Registers and starts the RMI service
 * Covers: Architecture of RMI, Creating and Executing RMI Applications (Unit 8.1)
 *
 * How to run:
 *   1. Start rmiregistry (or let this class create it)
 *   2. Run RMIServer.main()
 *   3. Run RMIClient.main() from another terminal/machine
 */
public class RMIServer {

    public static final int RMI_PORT = 1099;
    public static final String SERVICE_NAME = "VehicleService";

    public static void main(String[] args) {
        try {
            // Create and bind the remote object
            VehicleServiceImpl service = new VehicleServiceImpl();

            // Create RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVICE_NAME, service);

            System.out.println("╔══════════════════════════════════════╗");
            System.out.println("║      VMS RMI Server Started          ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  Port    : " + RMI_PORT + "                       ║");
            System.out.println("║  Service : " + SERVICE_NAME + "            ║");
            System.out.println("║  Status  : Ready for client calls    ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.println("\nAvailable remote methods:");
            System.out.println("  - bookVehicle(passengerId, vehicleId, pickup, dropoff, date, distance)");
            System.out.println("  - getAvailableVehicles()");
            System.out.println("  - isVehicleAvailable(vehicleId, date)");
            System.out.println("  - getBookingStatus(bookingId)");
            System.out.println("  - cancelBooking(bookingId, passengerId)");
            System.out.println("\nServer running... Press Ctrl+C to stop.");

        } catch (Exception e) {
            System.err.println("[RMI] Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Start RMI server as background daemon thread (used from main app)
     */
    public static void startInBackground() {
        Thread rmiThread = new Thread(() -> {
            try {
                VehicleServiceImpl service = new VehicleServiceImpl();
                Registry registry = LocateRegistry.createRegistry(RMI_PORT);
                registry.rebind(SERVICE_NAME, service);
                System.out.println("[RMI] Server started on port " + RMI_PORT);
            } catch (Exception e) {
                System.err.println("[RMI] Background start failed: " + e.getMessage());
            }
        });
        rmiThread.setDaemon(true);
        rmiThread.setName("RMI-Server-Thread");
        rmiThread.start();
    }
}
