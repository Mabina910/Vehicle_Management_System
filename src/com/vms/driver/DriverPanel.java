package com.vms.driver;

import com.vms.auth.LoginFrame;
import com.vms.model.*;
import com.vms.socket.BookingClient;
import com.vms.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.List;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * DriverPanel - Driver interface for managing trips and bookings
 * Covers: Swing (Unit 2), Event Handling (Unit 3), Socket Client (Unit 5),
 *         Multithreading for background socket listener (Unit 1.4)
 */
public class DriverPanel extends JFrame {

    private DriverDAO driverDAO = new DriverDAO();
    private JTable bookingTable, pendingTable;
    private DefaultTableModel bookingModel, pendingModel;
    private JLabel vehicleLabel, statusLabel, earningsLabel, tripsLabel;
    private JLabel connectionStatusLabel;
    private BookingClient.DriverSocketClient socketClient;

    private static final Color PRIMARY = new Color(30, 60, 114);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(192, 57, 43);
    private static final Color WARNING = new Color(243, 156, 18);
    private static final Color ACCENT = new Color(52, 152, 219);
    private static final Color WHITE = Color.WHITE;
    private static final Color BG = new Color(245, 247, 250);

    private Vehicle assignedVehicle = null;

    public DriverPanel() {
        setTitle("Driver Panel - VMS");
        setSize(1000, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        loadAssignedVehicle();
        connectToSocket();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        User user = SessionManager.getInstance().getCurrentUser();
        JLabel welcome = new JLabel("🚗 Driver Panel - " + user.getFullName());
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 17));
        welcome.setForeground(WHITE);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setBackground(PRIMARY);

        connectionStatusLabel = new JLabel("🔴 Offline");
        connectionStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        connectionStatusLabel.setForeground(new Color(255, 150, 150));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(DANGER);
        logoutBtn.setForeground(WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.addActionListener(e -> logout());

        headerRight.add(connectionStatusLabel);
        headerRight.add(logoutBtn);
        header.add(welcome, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // Vehicle info strip
        JPanel vehicleStrip = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        vehicleStrip.setBackground(new Color(240, 248, 255));
        vehicleStrip.setBorder(new MatteBorder(0, 0, 1, 0, new Color(200, 220, 240)));

        vehicleLabel = new JLabel("Vehicle: Loading...");
        vehicleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel = new JLabel("Status: -");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        earningsLabel = new JLabel("Earnings: Rs. 0.00");
        earningsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        earningsLabel.setForeground(new Color(0, 120, 0));
        tripsLabel = new JLabel("Trips: 0");
        tripsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        vehicleStrip.add(vehicleLabel);
        vehicleStrip.add(new JSeparator(SwingConstants.VERTICAL));
        vehicleStrip.add(statusLabel);
        vehicleStrip.add(new JSeparator(SwingConstants.VERTICAL));
        vehicleStrip.add(earningsLabel);
        vehicleStrip.add(new JSeparator(SwingConstants.VERTICAL));
        vehicleStrip.add(tripsLabel);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("📡 Incoming Requests", buildPendingPanel());
        tabs.addTab("📋 My Bookings", buildBookingPanel());

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(vehicleStrip, BorderLayout.SOUTH);

        add(topSection, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildPendingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel info = new JLabel("📡 Incoming ride requests for your assigned vehicle:");
        info.setFont(new Font("Segoe UI", Font.BOLD, 13));
        info.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(BG);

        JButton acceptBtn = new JButton("✅ Accept");
        acceptBtn.setBackground(SUCCESS);
        acceptBtn.setForeground(WHITE);
        acceptBtn.setFocusPainted(false);
        acceptBtn.setBorderPainted(false);
        acceptBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        acceptBtn.addActionListener(e -> acceptSelectedBooking());

        JButton rejectBtn = new JButton("❌ Reject");
        rejectBtn.setBackground(DANGER);
        rejectBtn.setForeground(WHITE);
        rejectBtn.setFocusPainted(false);
        rejectBtn.setBorderPainted(false);
        rejectBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rejectBtn.addActionListener(e -> rejectSelectedBooking());

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> loadPendingBookings());

        toolbar.add(acceptBtn);
        toolbar.add(rejectBtn);
        toolbar.add(refreshBtn);

        String[] cols = {"Booking ID", "Passenger", "Pickup", "Dropoff", "Date", "Time", "Fare", "Status"};
        pendingModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        pendingTable = new JTable(pendingModel);
        styleTable(pendingTable);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);
        top.add(info, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(BG);

        JButton startBtn = new JButton("▶️ Start Trip");
        startBtn.setBackground(new Color(22, 160, 133));
        startBtn.setForeground(WHITE);
        startBtn.setFocusPainted(false);
        startBtn.setBorderPainted(false);
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        startBtn.addActionListener(e -> startSelectedTrip());

        JButton completeBtn = new JButton("🏁 Complete Trip");
        completeBtn.setBackground(SUCCESS);
        completeBtn.setForeground(WHITE);
        completeBtn.setFocusPainted(false);
        completeBtn.setBorderPainted(false);
        completeBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        completeBtn.addActionListener(e -> completeSelectedTrip());

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> loadMyBookings());

        toolbar.add(startBtn);
        toolbar.add(completeBtn);
        toolbar.add(refreshBtn);

        String[] cols = {"Booking ID", "Passenger", "Pickup", "Dropoff", "Date", "Distance", "Fare", "Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(bookingModel);
        styleTable(bookingTable);

        // Color rows by status
        bookingTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, foc, row, col);
                if (!sel) {
                    String status = (String) bookingModel.getValueAt(row, 7);
                    switch (status) {
                        case "Confirmed": c.setBackground(new Color(235, 245, 255)); break;
                        case "Started":   c.setBackground(new Color(255, 248, 220)); break;
                        case "Completed": c.setBackground(new Color(240, 255, 240)); break;
                        default: c.setBackground(WHITE);
                    }
                }
                return c;
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);
        return panel;
    }

    // ==================== DATA LOADING ====================

    private void loadAssignedVehicle() {
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            assignedVehicle = driverDAO.getAssignedVehicle(user.getId());

            if (assignedVehicle != null) {
                vehicleLabel.setText("Vehicle: " + assignedVehicle.getDisplayName());
                statusLabel.setText("Status: " + assignedVehicle.getStatus());
            } else {
                vehicleLabel.setText("Vehicle: Not assigned yet");
                statusLabel.setText("Status: -");
            }

            double earnings = driverDAO.getTotalEarnings(user.getId());
            int trips = driverDAO.getCompletedTrips(user.getId());
            earningsLabel.setText("Earnings: Rs. " + String.format("%.2f", earnings));
            tripsLabel.setText("Trips: " + trips);

            loadPendingBookings();
            loadMyBookings();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
    }

    private void loadPendingBookings() {
        pendingModel.setRowCount(0);
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            List<Booking> bookings = driverDAO.getPendingBookingsForVehicle(user.getId());
            System.out.println("Found pending bookings: " + bookings.size());
            for (Booking b : bookings) {
                pendingModel.addRow(new Object[]{
                    b.getId(), b.getPassengerName(),
                    b.getPickupLocation(), b.getDropoffLocation(),
                    b.getBookingDate(), b.getBookingTime(),
                    "Rs. " + b.getTotalFare(), b.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void loadMyBookings() {
        bookingModel.setRowCount(0);
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            List<Booking> bookings = driverDAO.getDriverBookings(user.getId());
            for (Booking b : bookings) {
                bookingModel.addRow(new Object[]{
                    b.getId(), b.getPassengerName(),
                    b.getPickupLocation(), b.getDropoffLocation(),
                    b.getBookingDate(),
                    b.getEstimatedDistance() + " km",
                    "Rs. " + b.getTotalFare(), b.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // ==================== BOOKING ACTIONS ====================

    private void acceptSelectedBooking() {
        int row = pendingTable.getSelectedRow();
        if (row < 0) { showMsg("Select a booking to accept."); return; }
        int bookingId = (int) pendingModel.getValueAt(row, 0);
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            boolean ok = driverDAO.acceptBooking(bookingId, user.getId());
            if (ok) {
                // Notify via socket
                if (socketClient != null) socketClient.sendCommand("ACCEPT:" + bookingId);
                loadPendingBookings();
                loadMyBookings();
                showMsg("✅ Booking #" + bookingId + " accepted successfully!");
            } else {
                showMsg("Could not accept - booking may already be taken.");
            }
        } catch (SQLException e) { showMsg("Error: " + e.getMessage()); }
    }

    private void rejectSelectedBooking() {
        int row = pendingTable.getSelectedRow();
        if (row < 0) { showMsg("Select a booking to reject."); return; }
        int bookingId = (int) pendingModel.getValueAt(row, 0);
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            driverDAO.rejectBooking(bookingId, user.getId());
            if (socketClient != null) socketClient.sendCommand("REJECT:" + bookingId);
            loadPendingBookings();
            loadMyBookings();
            showMsg("Booking #" + bookingId + " rejected.");
        } catch (SQLException e) { showMsg("Error: " + e.getMessage()); }
    }

    private void startSelectedTrip() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) { showMsg("Select a booking to start trip."); return; }
        int bookingId = (int) bookingModel.getValueAt(row, 0);
        String status = (String) bookingModel.getValueAt(row, 7);
        if (!"Confirmed".equals(status)) { showMsg("Only Confirmed bookings can be started."); return; }
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            boolean ok = driverDAO.startTrip(bookingId, user.getId());
            if (ok) {
                if (socketClient != null) socketClient.sendCommand("TRIP_START:" + bookingId);
                loadMyBookings();
                loadAssignedVehicle();
                showMsg("▶️ Trip started for booking #" + bookingId);
            }
        } catch (SQLException e) { showMsg("Error: " + e.getMessage()); }
    }

    private void completeSelectedTrip() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) { showMsg("Select a booking to complete."); return; }
        int bookingId = (int) bookingModel.getValueAt(row, 0);
        String status = (String) bookingModel.getValueAt(row, 7);
        if (!"Started".equals(status)) { showMsg("Only Started trips can be completed."); return; }
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            boolean ok = driverDAO.completeTrip(bookingId, user.getId());
            if (ok) {
                if (socketClient != null) socketClient.sendCommand("TRIP_COMPLETE:" + bookingId);
                loadMyBookings();
                loadAssignedVehicle();
                showMsg("🏁 Trip #" + bookingId + " completed! Earnings updated.");
            }
        } catch (SQLException e) { showMsg("Error: " + e.getMessage()); }
    }

    // ==================== SOCKET CONNECTION ====================

    /**
     * Connect to BookingServer for real-time notifications
     * Runs in background thread (Unit 1.4 - Multithreading)
     */
    private void connectToSocket() {
        User user = SessionManager.getInstance().getCurrentUser();
        socketClient = new BookingClient.DriverSocketClient(user.getId(),
            new BookingClient.DriverSocketClient.BookingMessageListener() {
                @Override
                public void onBookingReceived(String bookingInfo) {
                    // Update UI on Event Dispatch Thread
                    SwingUtilities.invokeLater(() -> {
                        loadPendingBookings();
                        // Show notification popup
                        JOptionPane.showMessageDialog(DriverPanel.this,
                            "📡 New booking request received!\n" + bookingInfo,
                            "New Request", JOptionPane.INFORMATION_MESSAGE);
                    });
                }

                @Override
                public void onConnectionStatus(boolean connected) {
                    SwingUtilities.invokeLater(() -> {
                        if (connected) {
                            connectionStatusLabel.setText("🟢 Online");
                            connectionStatusLabel.setForeground(new Color(100, 255, 100));
                        } else {
                            connectionStatusLabel.setText("🔴 Offline");
                            connectionStatusLabel.setForeground(new Color(255, 150, 150));
                        }
                    });
                }
            });

        Thread socketThread = new Thread(socketClient);
        socketThread.setDaemon(true);
        socketThread.setName("DriverSocket-Thread");
        socketThread.start();
    }

    // ==================== HELPERS ====================

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionBackground(new Color(30, 60, 114));
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(30, 60, 114));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(header.getWidth(), 32));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                lbl.setBackground(new Color(30, 60, 114));
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setOpaque(true);
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (sel) {
                    setForeground(Color.WHITE);
                    setBackground(new Color(30, 60, 114));
                } else {
                    setForeground(Color.BLACK);
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
                return this;
            }
        });
    }

    private void showMsg(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private void logout() {
        if (socketClient != null) socketClient.disconnect();
        SessionManager.getInstance().logout();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
