package com.vms.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

/**
 * RMIClient - Demonstrates calling remote methods via RMI
 * Covers: Unit 8.1 - Creating and Executing RMI Applications
 *
 * Run this AFTER starting RMIServer.
 * Can be run from a completely different machine on the same network.
 */
public class RMIClient {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      VMS RMI Client Demo             ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("Connecting to RMI server at: " + host + ":" + RMIServer.RMI_PORT);

        try {
            // Look up the remote object
            Registry registry = LocateRegistry.getRegistry(host, RMIServer.RMI_PORT);
            VehicleService service = (VehicleService) registry.lookup(RMIServer.SERVICE_NAME);

            System.out.println("✅ Connected to RMI server!\n");

            // DEMO 1: Get available vehicles
            System.out.println("═══ Available Vehicles ═══");
            List<String> vehicles = service.getAvailableVehicles();
            if (vehicles.isEmpty()) {
                System.out.println("No vehicles available.");
            } else {
                vehicles.forEach(v -> System.out.println("  " + v));
            }

            // DEMO 2: Check availability
            System.out.println("\n═══ Check Vehicle Availability ═══");
            boolean available = service.isVehicleAvailable(1, "2025-12-25");
            System.out.println("Vehicle #1 on 2025-12-25: " + (available ? "✅ Available" : "❌ Not Available"));

            // DEMO 3: Book a vehicle
            System.out.println("\n═══ Book a Vehicle (RMI) ═══");
            int bookingId = service.bookVehicle(1, 1, "Kathmandu", "Pokhara", "2025-12-26", 200);
            System.out.println("Booking created! ID: #" + bookingId);

            // DEMO 4: Get booking status
            System.out.println("\n═══ Booking Status ═══");
            String status = service.getBookingStatus(bookingId);
            System.out.println("Booking #" + bookingId + " status: " + status);

            // DEMO 5: Cancel booking
            System.out.println("\n═══ Cancel Booking ═══");
            boolean cancelled = service.cancelBooking(bookingId, 1);
            System.out.println("Cancellation " + (cancelled ? "✅ successful" : "❌ failed"));

            System.out.println("\n✅ RMI Demo completed successfully!");

        } catch (Exception e) {
            System.err.println("❌ RMI Client error: " + e.getMessage());
            System.err.println("Make sure RMIServer is running first!");
            e.printStackTrace();
        }
    }

    /**
     * Programmatic method to use RMI service from within the application
     */
    public static VehicleService getRemoteService(String host) throws Exception {
        Registry registry = LocateRegistry.getRegistry(host, RMIServer.RMI_PORT);
        return (VehicleService) registry.lookup(RMIServer.SERVICE_NAME);
    }
}
