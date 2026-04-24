package com.vms;

import com.vms.auth.LoginFrame;
import com.vms.rmi.RMIServer;
import com.vms.socket.BookingServer;

import javax.swing.*;
import java.io.File;


public class Main {

    public static void main(String[] args) {
        // Create required directories for file handling
        new File("logs").mkdirs();
        new File("uploads/licenses").mkdirs();

        System.out.println("Vehicle Management System");
        System.out.println("Starting services... ");

        // Start Socket Server for real-time notifications (Unit 5.2)
        BookingServer.startInBackground();
        System.out.println("Socket Server : port 9090");

        // Start RMI Server for distributed features (Unit 8.1)
        RMIServer.startInBackground();
        System.out.println("RMI Server : port 1099");

        System.out.println("Swing GUI : launching...");

        // Launch Swing GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
