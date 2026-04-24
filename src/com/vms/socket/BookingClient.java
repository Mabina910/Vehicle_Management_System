package com.vms.socket;

import java.io.*;
import java.net.*;

/**
 * BookingClient - TCP Socket Client
 * Covers: Socket Programming using TCP (Unit 5.2)
 * Used by passengers to send booking requests to driver server
 */
public class BookingClient {

    private static final String HOST = "localhost";
    private static final int PORT = BookingServer.PORT;

    /**
     * Send a booking request notification to the server
     * Server then forwards it to the assigned driver
     */
    public static void sendBookingRequest(int bookingId, int vehicleId,
                                          String pickup, String dropoff) {
        try (Socket socket = new Socket(HOST, PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String message = "NEW_BOOKING:" + bookingId + ":" + vehicleId + ":" + pickup + " -> " + dropoff;
            out.println(message);

            String response = in.readLine();
            System.out.println("[CLIENT] Server response: " + response);

        } catch (ConnectException e) {
            System.out.println("[CLIENT] Server not running, booking still saved to DB.");
        } catch (IOException e) {
            System.err.println("[CLIENT] Socket error: " + e.getMessage());
        }
    }

    /**
     * Driver connects to server and listens for incoming booking requests
     * This is used by DriverPanel to receive real-time notifications
     */
    public static class DriverSocketClient implements Runnable {
        private int driverId;
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private boolean connected = false;
        private BookingMessageListener listener;

        public interface BookingMessageListener {
            void onBookingReceived(String bookingInfo);
            void onConnectionStatus(boolean connected);
        }

        public DriverSocketClient(int driverId, BookingMessageListener listener) {
            this.driverId = driverId;
            this.listener = listener;
        }

        @Override
        public void run() {
            try {
                socket = new Socket(HOST, PORT);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                connected = true;
                listener.onConnectionStatus(true);

                // Register with server
                out.println("REGISTER:" + driverId);
                System.out.println("[DRIVER-CLIENT] Registered with server as driver " + driverId);

                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("[DRIVER-CLIENT] Received: " + line);
                    if (line.startsWith("BOOKING_REQUEST:") || line.startsWith("BROADCAST:")) {
                        final String msg = line;
                        listener.onBookingReceived(msg);
                    }
                }

            } catch (ConnectException e) {
                System.out.println("[DRIVER-CLIENT] Server not available.");
                listener.onConnectionStatus(false);
            } catch (IOException e) {
                System.err.println("[DRIVER-CLIENT] Error: " + e.getMessage());
                listener.onConnectionStatus(false);
            }
        }

        public void sendCommand(String command) {
            if (out != null && connected) {
                out.println(command);
            }
        }

        public void disconnect() {
            try {
                connected = false;
                if (socket != null) socket.close();
            } catch (IOException ignored) {}
        }
    }
}
