package com.vms.socket;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * BookingServer - TCP Socket Server for real-time driver notifications
 * Covers: Socket Programming using TCP (Unit 5.2), Multithreading (Unit 1.4)
 * 
 * Runs in background thread. Drivers connect and receive booking requests live.
 */
public class BookingServer implements Runnable {

    public static final int PORT = 9090;
    private static BookingServer instance;
    private ServerSocket serverSocket;
    private boolean running = false;

    // Connected driver clients: driverId -> PrintWriter
    private static final Map<Integer, PrintWriter> connectedDrivers = new ConcurrentHashMap<>();

    // Thread pool for handling multiple driver connections
    private ExecutorService threadPool = Executors.newCachedThreadPool();

    private BookingServer() {}

    public static BookingServer getInstance() {
        if (instance == null) instance = new BookingServer();
        return instance;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("[SERVER] Booking Socket Server started on port " + PORT);

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    // Handle each driver in separate thread (Multithreading - Unit 1.4)
                    threadPool.submit(new DriverHandler(clientSocket));
                } catch (IOException e) {
                    if (running) System.err.println("[SERVER] Accept error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Server failed to start: " + e.getMessage());
        }
    }

    /**
     * Start the server in a background daemon thread
     */
    public static void startInBackground() {
        Thread serverThread = new Thread(BookingServer.getInstance());
        serverThread.setDaemon(true);
        serverThread.setName("BookingServer-Thread");
        serverThread.start();
        System.out.println("[SERVER] Booking server starting in background...");
    }

    /**
     * Broadcast a new booking notification to a specific driver
     */
    public static void notifyDriver(int driverId, String message) {
        PrintWriter writer = connectedDrivers.get(driverId);
        if (writer != null) {
            writer.println("BOOKING_REQUEST:" + message);
            writer.flush();
            System.out.println("[SERVER] Notified driver " + driverId + ": " + message);
        } else {
            System.out.println("[SERVER] Driver " + driverId + " is not connected.");
        }
    }

    /**
     * Broadcast to all connected drivers
     */
    public static void broadcastToAllDrivers(String message) {
        System.out.println("[SERVER] Broadcasting to " + connectedDrivers.size() + " drivers: " + message);
        for (Map.Entry<Integer, PrintWriter> entry : connectedDrivers.entrySet()) {
            try {
                entry.getValue().println("BROADCAST:" + message);
                entry.getValue().flush();
            } catch (Exception e) {
                System.err.println("[SERVER] Failed to notify driver " + entry.getKey());
            }
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            System.err.println("[SERVER] Error closing server: " + e.getMessage());
        }
        threadPool.shutdown();
    }

    /**
     * Inner class - handles each connected driver client
     * Demonstrates inner class concept (Unit 1.2)
     */
    private static class DriverHandler implements Runnable {
        private Socket socket;
        private int driverId = -1;
        private PrintWriter out;
        private BufferedReader in;

        public DriverHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                System.out.println("[SERVER] New client connected: " + socket.getInetAddress());

                String line;
                while ((line = in.readLine()) != null) {
                    handleMessage(line);
                }

            } catch (IOException e) {
                System.out.println("[SERVER] Driver " + driverId + " disconnected.");
            } finally {
                if (driverId != -1) connectedDrivers.remove(driverId);
                try { socket.close(); } catch (IOException ignored) {}
            }
        }

        private void handleMessage(String message) {
            System.out.println("[SERVER] Received: " + message);

            if (message.startsWith("REGISTER:")) {
                try {
                    driverId = Integer.parseInt(message.split(":")[1].trim());
                    connectedDrivers.put(driverId, out);
                    out.println("ACK:Registered as driver " + driverId);
                    System.out.println("[SERVER] Driver " + driverId + " registered.");
                } catch (NumberFormatException e) {
                    out.println("ERROR:Invalid driver ID");
                }

            } else if (message.startsWith("NEW_BOOKING:")) {
                try {
                    String[] parts = message.split(":", 4);
                    int bookingId = Integer.parseInt(parts[1].trim());
                    int vehicleId = Integer.parseInt(parts[2].trim());
                    String route = parts[3].trim();
                    System.out.println("[SERVER] New booking #" + bookingId + " for vehicle " + vehicleId + " | " + route);
                    for (Map.Entry<Integer, PrintWriter> entry : connectedDrivers.entrySet()) {
                        entry.getValue().println("BOOKING_REQUEST:" + bookingId + ":" + vehicleId + ":" + route);
                        entry.getValue().flush();
                    }
                    out.println("ACK:Booking broadcast sent");
                } catch (Exception e) {
                    out.println("ERROR:Invalid NEW_BOOKING format");
                }

            } else if (message.startsWith("ACCEPT:")) {
                String bookingId = message.split(":")[1];
                System.out.println("[SERVER] Driver " + driverId + " accepted booking " + bookingId);
                out.println("ACK:Booking " + bookingId + " accepted");

            } else if (message.startsWith("REJECT:")) {
                String bookingId = message.split(":")[1];
                System.out.println("[SERVER] Driver " + driverId + " rejected booking " + bookingId);
                out.println("ACK:Booking " + bookingId + " rejected");

            } else if (message.startsWith("TRIP_START:")) {
                String bookingId = message.split(":")[1];
                System.out.println("[SERVER] Trip started for booking " + bookingId);
                out.println("ACK:Trip started");

            } else if (message.startsWith("TRIP_COMPLETE:")) {
                String bookingId = message.split(":")[1];
                System.out.println("[SERVER] Trip completed for booking " + bookingId);
                out.println("ACK:Trip completed");

            } else {
                out.println("ERROR:Unknown command");
            }
        }
    }
}
