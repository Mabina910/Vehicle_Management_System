package com.vms.passenger;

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
 * PassengerPanel - Passenger booking interface
 * Covers: Swing (Unit 2), Events (Unit 3), Socket Client (Unit 5)
 */
public class PassengerPanel extends JFrame {

    private PassengerDAO passengerDAO = new PassengerDAO();
    private JTable vehicleTable, historyTable;
    private DefaultTableModel vehicleModel, historyModel;
    private JComboBox<String> typeFilter;

    private static final Color PRIMARY = new Color(30, 60, 114);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(192, 57, 43);
    private static final Color WARNING = new Color(243, 156, 18);
    private static final Color ACCENT = new Color(52, 152, 219);
    private static final Color WHITE = Color.WHITE;
    private static final Color BG = new Color(245, 247, 250);

    public PassengerPanel() {
        setTitle("Passenger Portal - VMS");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        User user = SessionManager.getInstance().getCurrentUser();
        JLabel welcome = new JLabel("🚗 Welcome, " + user.getFullName() + "!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcome.setForeground(WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(DANGER);
        logoutBtn.setForeground(WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.addActionListener(e -> logout());

        header.add(welcome, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("🔍 Browse Vehicles", buildBrowsePanel());
        tabs.addTab("📜 Booking History", buildHistoryPanel());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.setBackground(BG);
        filterBar.add(new JLabel("Filter by Type: "));
        String[] types = {"All", "Car", "Bus", "Van", "Truck", "Motorcycle"};
        typeFilter = new JComboBox<>(types);
        typeFilter.addActionListener(e -> loadVehicles());
        JButton searchBtn = new JButton("🔍 Search");
        searchBtn.addActionListener(e -> loadVehicles());
        JButton bookBtn = new JButton("📅 Book Selected Vehicle");
        bookBtn.setBackground(SUCCESS);
        bookBtn.setForeground(WHITE);
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookBtn.addActionListener(e -> openBookingDialog());
        filterBar.add(typeFilter);
        filterBar.add(searchBtn);
        filterBar.add(bookBtn);

        // Vehicle table
        String[] cols = {"ID", "Vehicle No.", "Type", "Brand", "Model", "Year", "Capacity", "Price/Km","Hourly Rate", "Status"};
        vehicleModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        vehicleTable = new JTable(vehicleModel);
        styleTable(vehicleTable);

        // Color rows by status
        vehicleTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, foc, row, col);
                String status = (String) vehicleModel.getValueAt(row, 9);
                if (!sel) {
                    if ("Available".equals(status)) c.setBackground(new Color(240, 255, 240));
                    else c.setBackground(new Color(255, 240, 240));
                }
                return c;
            }
        });

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        loadVehicles();
        return panel;
    }

    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(BG);

        JButton cancelBtn = new JButton("❌ Cancel Booking");
        cancelBtn.setBackground(DANGER);
        cancelBtn.setForeground(WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorderPainted(false);
        cancelBtn.addActionListener(e -> cancelSelectedBooking());

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> loadHistory());

        toolbar.add(cancelBtn);
        toolbar.add(refreshBtn);

        String[] cols = {"ID", "Vehicle", "Driver", "Pickup", "Dropoff", "Date", "Fare", "Status"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyModel);
        styleTable(historyTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        loadHistory();
        return panel;
    }

    private void loadVehicles() {
        vehicleModel.setRowCount(0);
        try {
            String filter = (String) typeFilter.getSelectedItem();
            List<Vehicle> vehicles = passengerDAO.getAvailableVehicles(filter);
            for (Vehicle v : vehicles) {
                vehicleModel.addRow(new Object[]{
                    v.getId(), v.getVehicleNumber(), v.getType(), v.getBrand(),
                    v.getModel(), v.getYear(), v.getCapacity() + " seats",
                    "Rs. " + v.getPricePerKm() + "/km","Rs. " + v.getHourlyRate() + "/hr",
                     v.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void loadHistory() {
        historyModel.setRowCount(0);
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            List<Booking> bookings = passengerDAO.getPassengerBookings(user.getId());
            for (Booking b : bookings) {
                historyModel.addRow(new Object[]{
                    b.getId(), b.getVehicleInfo(),
                    b.getDriverName() != null ? b.getDriverName() : "Pending",
                    b.getPickupLocation(), b.getDropoffLocation(),
                    b.getBookingDate(), "Rs. " + b.getTotalFare(), b.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void openBookingDialog() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to book.");
            return;
        }

        int vehicleId       = (int) vehicleModel.getValueAt(row, 0);
        String vehicleType  = (String) vehicleModel.getValueAt(row, 2);
        String vehicleName  = vehicleModel.getValueAt(row, 3) + " " + vehicleModel.getValueAt(row, 4);
        int capacity        = Integer.parseInt(vehicleModel.getValueAt(row, 6).toString().replace(" seats",""));
        double pricePerKm   = Double.parseDouble(vehicleModel.getValueAt(row, 7).toString().replace("Rs. ","").replace("/km",""));
        double hourlyRate   = Double.parseDouble(vehicleModel.getValueAt(row, 8).toString().replace("Rs. ","").replace("/hr",""));

        // ── Booking Type Selection Dialog ──
        String[] bookingTypes;
        if ("Bus".equals(vehicleType)) {
            bookingTypes = new String[]{
                "🚌 Public Transport (Select Seats)",
                "🚗 Reserve (Point to Point)",
                "🏛️ Charter (Full Day with Waiting)"
            };
        } else {
            bookingTypes = new String[]{
                "🚗 Reserve (Point to Point)",
                "🏛️ Charter (Full Day with Waiting)"
            };
        }

        String selectedType = (String) JOptionPane.showInputDialog(
            this,
            "<html><b>Select Booking Type for " + vehicleName + "</b><br/><br/>" +
            "Price/km: Rs." + pricePerKm + " | Hourly Rate: Rs." + hourlyRate + "/hr<br/>" +
            "Capacity: " + capacity + " seats</html>",
            "Choose Booking Type",
            JOptionPane.PLAIN_MESSAGE,
            null,
            bookingTypes,
            bookingTypes[0]
        );

        if (selectedType == null) return;

        String bookingType;
        if (selectedType.contains("Public"))   bookingType = "Public";
        else if (selectedType.contains("Charter")) bookingType = "Charter";
        else bookingType = "Reserve";

        showBookingForm(vehicleId, vehicleName, vehicleType, capacity,
                        pricePerKm, hourlyRate, bookingType);
    }

    private void showBookingForm(int vehicleId, String vehicleName, String vehicleType,
                                int capacity, double pricePerKm, double hourlyRate,
                                String bookingType) {

        JDialog dialog = new JDialog(this, bookingType + " Booking: " + vehicleName, true);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Booking type badge
        JLabel typeLabel = new JLabel(
            bookingType.equals("Public")  ? "🚌 Public Transport" :
            bookingType.equals("Charter") ? "🏛️ Charter / Full Day" :
                                            "🚗 Reserve / Point to Point"
        );
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        typeLabel.setForeground(
            bookingType.equals("Public")  ? new Color(13, 110, 253) :
            bookingType.equals("Charter") ? new Color(111, 66, 193) :
                                            new Color(25, 135, 84)
        );

        JTextField pickupField  = new JTextField();
        JTextField dropoffField = new JTextField();
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        JSpinner timeSpinner = new JSpinner(new SpinnerDateModel());
        timeSpinner.setEditor(new JSpinner.DateEditor(timeSpinner, "HH:mm"));
        JTextField distanceField = new JTextField("10");
        JLabel fareLabel = new JLabel("Rs. 0.00");
        fareLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        fareLabel.setForeground(new Color(25, 135, 84));
        JTextArea notesField = new JTextArea(2, 20);

        // Seats spinner (Public only)
        JSpinner seatsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, capacity, 1));

        // Charter hours spinner
        JSpinner hoursSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 24, 1));

        // Fare calculator
        Runnable calcFare = () -> {
            try {
                double dist  = Double.parseDouble(distanceField.getText().trim());
                double fare  = 0;
                if ("Public".equals(bookingType)) {
                    int seats = (int) seatsSpinner.getValue();
                    fare = dist * pricePerKm * seats;
                    fareLabel.setText("Rs. " + String.format("%.2f", fare) +
                        " (" + seats + " seats × " + dist + "km × Rs." + pricePerKm + ")");
                } else if ("Charter".equals(bookingType)) {
                    int hours = (int) hoursSpinner.getValue();
                    double distCost  = dist * pricePerKm;
                    double waitCost  = hours * hourlyRate;
                    fare = distCost + waitCost;
                    fareLabel.setText("<html>Rs. " + String.format("%.2f", fare) +
                        "<br/><small>Travel: Rs." + String.format("%.0f", distCost) +
                        " + Waiting: Rs." + String.format("%.0f", waitCost) + "</small></html>");
                } else {
                    fare = dist * pricePerKm;
                    fareLabel.setText("Rs. " + String.format("%.2f", fare));
                }
            } catch (NumberFormatException ignored) {}
        };

        distanceField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { calcFare.run(); }
        });
        seatsSpinner.addChangeListener(e -> calcFare.run());
        hoursSpinner.addChangeListener(e -> calcFare.run());

        // Build form
        panel.add(new JLabel("Booking Type:")); panel.add(typeLabel);
        panel.add(new JLabel("Pickup Location:")); panel.add(pickupField);
        panel.add(new JLabel("Dropoff Location:")); panel.add(dropoffField);
        panel.add(new JLabel("Booking Date:")); panel.add(dateSpinner);
        panel.add(new JLabel("Pickup Time:")); panel.add(timeSpinner);
        panel.add(new JLabel("Distance (km):")); panel.add(distanceField);

        if ("Public".equals(bookingType)) {
            panel.add(new JLabel("Seats (max " + capacity + "):")); panel.add(seatsSpinner);
        }
        if ("Charter".equals(bookingType)) {
            panel.add(new JLabel("Waiting Hours:")); panel.add(hoursSpinner);
            JLabel rateNote = new JLabel("Rs." + hourlyRate + "/hr waiting charge");
            rateNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            rateNote.setForeground(Color.GRAY);
            panel.add(new JLabel("")); panel.add(rateNote);
        }

        panel.add(new JLabel("Estimated Fare:")); panel.add(fareLabel);
        panel.add(new JLabel("Notes:")); panel.add(new JScrollPane(notesField));

        calcFare.run();

        // Confirm button
        JButton confirmBtn = new JButton("✅ Confirm Booking");
        confirmBtn.setBackground(new Color(25, 135, 84));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        confirmBtn.setBorderPainted(false);
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        confirmBtn.addActionListener(e -> {
            String pickup  = pickupField.getText().trim();
            String dropoff = dropoffField.getText().trim();
            if (pickup.isEmpty() || dropoff.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Fill in pickup and dropoff locations.");
                return;
            }
            try {
                double distance = Double.parseDouble(distanceField.getText().trim());
                int seats       = "Public".equals(bookingType) ? (int) seatsSpinner.getValue() : 1;
                int hours       = "Charter".equals(bookingType) ? (int) hoursSpinner.getValue() : 0;
                double fare;
                if ("Public".equals(bookingType))        fare = distance * pricePerKm * seats;
                else if ("Charter".equals(bookingType))  fare = (distance * pricePerKm) + (hours * hourlyRate);
                else                                      fare = distance * pricePerKm;

                java.util.Date dateVal = (java.util.Date) dateSpinner.getValue();
                java.util.Date timeVal = (java.util.Date) timeSpinner.getValue();

                User user = SessionManager.getInstance().getCurrentUser();
                Booking booking = new Booking();
                booking.setPassengerId(user.getId());
                booking.setVehicleId(vehicleId);
                booking.setPickupLocation(pickup);
                booking.setDropoffLocation(dropoff);
                booking.setBookingDate(new java.sql.Date(dateVal.getTime()));
                booking.setBookingTime(new java.sql.Time(timeVal.getTime()));
                booking.setEstimatedDistance(distance);
                booking.setTotalFare(fare);
                booking.setNotes(notesField.getText().trim());
                booking.setBookingType(bookingType);
                booking.setSeats(seats);
                booking.setCharterHours(hours);
                booking.setHourlyRate(hourlyRate);

                int bookingId = passengerDAO.createBooking(booking);

                // Socket notification
                new Thread(() -> {
                    try { BookingClient.sendBookingRequest(bookingId, vehicleId, pickup, dropoff); }
                    catch (Exception ex) { System.err.println("[SOCKET] " + ex.getMessage()); }
                }).start();

                // Email confirmation
                new Thread(() -> EmailService.sendBookingConfirmation(
                    user.getEmail(), user.getFullName(), bookingId,
                    pickup, dropoff, dateVal.toString(), fare
                )).start();

                dialog.dispose();
                loadHistory();

                String summary =
                    "✅ Booking Created! ID: #" + bookingId + "\n" +
                    "Type: " + bookingType + "\n" +
                    (seats > 1 ? "Seats: " + seats + "\n" : "") +
                    (hours > 0 ? "Waiting Hours: " + hours + "hrs\n" : "") +
                    "Total Fare: Rs. " + String.format("%.2f", fare) + "\n" +
                    "Confirmation email sent!";
                JOptionPane.showMessageDialog(this, summary, "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter a valid distance.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Booking failed: " + ex.getMessage());
            }
        });

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(panel), BorderLayout.CENTER);
        dialog.add(confirmBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void cancelSelectedBooking() {
        int row = historyTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a booking to cancel."); return; }
        int bookingId = (int) historyModel.getValueAt(row, 0);
        String status = (String) historyModel.getValueAt(row, 7);
        if (!"Pending".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only Pending bookings can be cancelled.");
            return;
        }
        try {
            User user = SessionManager.getInstance().getCurrentUser();
            boolean ok = passengerDAO.cancelBooking(bookingId, user.getId());
            if (ok) { loadHistory(); JOptionPane.showMessageDialog(this, "Booking cancelled."); }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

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

    private void logout() {
        SessionManager.getInstance().logout();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
