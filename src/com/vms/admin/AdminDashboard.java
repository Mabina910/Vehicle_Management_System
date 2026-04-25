package com.vms.admin;

import com.vms.auth.LoginFrame;
import com.vms.model.*;
import com.vms.db.DatabaseConnection;
import com.vms.util.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.util.List;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
/**
 * AdminDashboard - Full admin control panel
 * Covers: Swing Tables, Dialogs, Menus, Layouts (Unit 2)
 * Event Handling (Unit 3)
 */
public class AdminDashboard extends JFrame {

    private AdminDAO adminDAO = new AdminDAO();
    private JLabel totalVehiclesLabel, activeDriversLabel, totalBookingsLabel, pendingBookingsLabel;
    private JTable vehicleTable, driverTable, bookingTable;
    private DefaultTableModel vehicleModel, driverModel, bookingModel;

    private static final Color PRIMARY = new Color(30, 60, 114);
    private static final Color SIDEBAR_BG = new Color(25, 50, 95);
    private static final Color CONTENT_BG = new Color(245, 247, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color ACCENT = new Color(52, 152, 219);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color WARNING = new Color(243, 156, 18);
    private static final Color DANGER = new Color(192, 57, 43);

    public AdminDashboard() {
        setTitle("Admin Dashboard - Vehicle Management System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = buildSidebar();

        // Main content with card
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("📊 Dashboard", buildDashboardPanel());
        tabs.addTab("🚘 Vehicles", buildVehiclePanel());
        tabs.addTab("👨‍✈️ Drivers", buildDriverPanel());
        tabs.addTab("📅 Bookings", buildBookingPanel());
        tabs.addTab("🔧 Maintenance", buildMaintenancePanel());

        add(sidebar, BorderLayout.WEST);
        add(tabs, BorderLayout.CENTER);

        buildMenuBar();
        refreshDashboardStats();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel logo = new JLabel("🚗 VMS Admin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        User user = SessionManager.getInstance().getCurrentUser();
        JLabel userLabel = new JLabel("👤 " + user.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(160, 190, 220));
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(userLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        String[] menuItems = {"📊 Dashboard", "🚘 Vehicles", "👨‍✈️ Drivers", "📅 Bookings", "🔧 Maintenance"};
        for (String item : menuItems) {
            JButton btn = new JButton(item);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setForeground(new Color(180, 210, 240));
            btn.setBackground(SIDEBAR_BG);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(40, 80, 140)); }
                @Override public void mouseExited(MouseEvent e) { btn.setBackground(SIDEBAR_BG); }
            });
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.setForeground(WHITE);
        logoutBtn.setBackground(DANGER);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(PRIMARY);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 0));
        statsPanel.setBackground(CONTENT_BG);
        statsPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        totalVehiclesLabel = new JLabel("0");
        activeDriversLabel = new JLabel("0");
        totalBookingsLabel = new JLabel("0");
        pendingBookingsLabel = new JLabel("0");

        statsPanel.add(createStatCard("🚗 Total Vehicles", totalVehiclesLabel, ACCENT));
        statsPanel.add(createStatCard("👨‍✈️ Active Drivers", activeDriversLabel, SUCCESS));
        statsPanel.add(createStatCard("📅 Total Bookings", totalBookingsLabel, WARNING));
        statsPanel.add(createStatCard("⏳ Pending", pendingBookingsLabel, DANGER));

        JButton refreshBtn = new JButton("🔄 Refresh Stats");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshBtn.setBackground(PRIMARY);
        refreshBtn.setForeground(WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.addActionListener(e -> refreshDashboardStats());

        panel.add(title, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel topLabel = new JLabel(label);
        topLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        topLabel.setForeground(new Color(80, 80, 80));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);

        card.add(topLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildVehiclePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(CONTENT_BG);

        JButton addBtn = createToolbarButton("➕ Add Vehicle", SUCCESS);
        JButton editBtn = createToolbarButton("✏️ Edit", ACCENT);
        JButton deleteBtn = createToolbarButton("🗑️ Delete", DANGER);
        JButton maintenanceBtn = createToolbarButton("🔧 Set Maintenance", WARNING);
        JButton completeMaintBtn = createToolbarButton("✅ Complete Maintenance", SUCCESS);
        JButton refreshBtn = createToolbarButton("🔄 Refresh", PRIMARY);

        addBtn.addActionListener(e -> showVehicleDialog(null));
        editBtn.addActionListener(e -> editSelectedVehicle());
        deleteBtn.addActionListener(e -> deleteSelectedVehicle());
        maintenanceBtn.addActionListener(e -> setSelectedVehicleMaintenance());
        completeMaintBtn.addActionListener(e -> completeSelectedMaintenance());
        refreshBtn.addActionListener(e -> loadVehicles());

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(deleteBtn);
        toolbar.add(maintenanceBtn); toolbar.add(completeMaintBtn); toolbar.add(refreshBtn);

        // Table
        String[] cols = {"ID", "Number", "Type", "Brand", "Model", "Year", "Capacity", "Price/Km", "Status", "Driver"};
        vehicleModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        vehicleTable = new JTable(vehicleModel);
        styleTable(vehicleTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        loadVehicles();
        return panel;
    }

    private JPanel buildDriverPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(CONTENT_BG);

        JButton approveBtn = createToolbarButton("✅ Approve", SUCCESS);
        JButton rejectBtn = createToolbarButton("❌ Reject", DANGER);
        JButton viewLicenseBtn = createToolbarButton("📄 View License", ACCENT);
        JButton refreshBtn = createToolbarButton("🔄 Refresh", PRIMARY);

        approveBtn.addActionListener(e -> verifyDriver("Active"));
        rejectBtn.addActionListener(e -> verifyDriver("Rejected"));
        viewLicenseBtn.addActionListener(e -> viewDriverLicense());
        refreshBtn.addActionListener(e -> loadDrivers());

        toolbar.add(approveBtn); toolbar.add(rejectBtn); toolbar.add(viewLicenseBtn); toolbar.add(refreshBtn);

        String[] cols = {"ID", "Name", "Email", "Phone", "Status"};
        driverModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        driverTable = new JTable(driverModel);
        styleTable(driverTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(driverTable), BorderLayout.CENTER);

        loadDrivers();
        return panel;
    }

    private JPanel buildBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(CONTENT_BG);

        JButton assignBtn = createToolbarButton("👨‍✈️ Assign Driver", ACCENT);
        JButton refreshBtn = createToolbarButton("🔄 Refresh", PRIMARY);

        assignBtn.addActionListener(e -> assignDriverToBooking());
        refreshBtn.addActionListener(e -> loadBookings());

        toolbar.add(assignBtn); toolbar.add(refreshBtn);

        String[] cols = {"ID", "Passenger", "Vehicle", "Driver", "Pickup", "Dropoff", "Date", "Fare", "Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = new JTable(bookingModel);
        styleTable(bookingTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        loadBookings();
        return panel;
    }

    private JPanel buildMaintenancePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel info = new JLabel("<html><h2>🔧 Maintenance Management</h2>" +
            "<p>Go to the Vehicles tab and select a vehicle, then click 'Set Maintenance' to mark it for maintenance.</p>" +
            "<p>This will automatically change the vehicle status to 'Under Maintenance' and prevent bookings.</p></html>");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panel.add(info, BorderLayout.CENTER);
        return panel;
    }

    // ==================== DATA LOADING ====================

    private void loadVehicles() {
        vehicleModel.setRowCount(0);
        try {
            List<Vehicle> vehicles = adminDAO.getAllVehicles();
            for (Vehicle v : vehicles) {
                vehicleModel.addRow(new Object[]{
                    v.getId(), v.getVehicleNumber(), v.getType(), v.getBrand(),
                    v.getModel(), v.getYear(), v.getCapacity(),
                    "Rs. " + v.getPricePerKm(), v.getStatus(),
                    v.getAssignedDriverName() != null ? v.getAssignedDriverName() : "Unassigned"
                });
            }
        } catch (SQLException e) {
            showError("Failed to load vehicles: " + e.getMessage());
        }
    }

    private void loadDrivers() {
        driverModel.setRowCount(0);
        try {
            List<User> drivers = adminDAO.getAllDrivers();
            for (User u : drivers) {
                driverModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getStatus()});
            }
        } catch (SQLException e) {
            showError("Failed to load drivers: " + e.getMessage());
        }
    }

    private void loadBookings() {
        bookingModel.setRowCount(0);
        try {
            List<Booking> bookings = adminDAO.getAllBookings();
            for (Booking b : bookings) {
                bookingModel.addRow(new Object[]{
                    b.getId(), b.getPassengerName(), b.getVehicleInfo(),
                    b.getDriverName() != null ? b.getDriverName() : "Unassigned",
                    b.getPickupLocation(), b.getDropoffLocation(),
                    b.getBookingDate(), "Rs. " + b.getTotalFare(), b.getStatus()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load bookings: " + e.getMessage());
        }
    }

    private void refreshDashboardStats() {
        try {
            totalVehiclesLabel.setText(String.valueOf(adminDAO.getTotalVehicles()));
            activeDriversLabel.setText(String.valueOf(adminDAO.getActiveDrivers()));
            totalBookingsLabel.setText(String.valueOf(adminDAO.getTotalBookings()));
            pendingBookingsLabel.setText(String.valueOf(adminDAO.getPendingBookings()));
        } catch (SQLException e) {
            showError("Failed to load stats: " + e.getMessage());
        }
    }

    // ==================== VEHICLE ACTIONS ====================

    private void showVehicleDialog(Vehicle existing) {
        JDialog dialog = new JDialog(this, existing == null ? "Add Vehicle" : "Edit Vehicle", true);
        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField numberField = new JTextField(existing != null ? existing.getVehicleNumber() : "");
        String[] types = {"Car", "Bus", "Van", "Truck", "Motorcycle"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        if (existing != null) typeCombo.setSelectedItem(existing.getType());
        JTextField brandField = new JTextField(existing != null ? existing.getBrand() : "");
        JTextField modelField = new JTextField(existing != null ? existing.getModel() : "");
        JTextField yearField = new JTextField(existing != null ? String.valueOf(existing.getYear()) : "2024");
        JTextField capacityField = new JTextField(existing != null ? String.valueOf(existing.getCapacity()) : "4");
        JTextField priceField = new JTextField(existing != null ? String.valueOf(existing.getPricePerKm()) : "");
        typeCombo.addActionListener(ev -> {
            if (existing == null) {
                String type = (String) typeCombo.getSelectedItem();
                switch (type) {
                    case "Motorcycle": priceField.setText("15"); break;
                    case "Car":        priceField.setText("25"); break;
                    case "Van":        priceField.setText("40"); break;
                    case "Bus":        priceField.setText("60"); break;
                    case "Truck":      priceField.setText("80"); break;
                }
            }
        });

        JTextArea descField = new JTextArea(existing != null ? existing.getDescription() : "", 2, 20);

        panel.add(new JLabel("Vehicle Number:")); panel.add(numberField);
        panel.add(new JLabel("Type:")); panel.add(typeCombo);
        panel.add(new JLabel("Brand:")); panel.add(brandField);
        panel.add(new JLabel("Model:")); panel.add(modelField);
        panel.add(new JLabel("Year:")); panel.add(yearField);
        panel.add(new JLabel("Capacity:")); panel.add(capacityField);
        panel.add(new JLabel("Price/Km (Rs):")); panel.add(priceField);
        // Driver assignment dropdown
        JComboBox<String> driverCombo = new JComboBox<>();
        driverCombo.addItem("Unassigned");
        try {
            List<User> drivers = adminDAO.getAllDrivers();
            for (User d : drivers) {
                driverCombo.addItem(d.getId() + " - " + d.getFullName());
            }
            // Pre-select current driver if editing
            if (existing != null && existing.getAssignedDriverId() > 0) {
                for (int i = 0; i < driverCombo.getItemCount(); i++) {
                    if (driverCombo.getItemAt(i).startsWith(existing.getAssignedDriverId() + " ")) {
                        driverCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (SQLException ex) {
            System.err.println("Could not load drivers: " + ex.getMessage());
        }

        panel.add(new JLabel("Assign Driver:")); panel.add(driverCombo);
        panel.add(new JLabel("Description:")); panel.add(new JScrollPane(descField));

        JButton saveBtn = new JButton(existing == null ? "Add Vehicle" : "Save Changes");
        saveBtn.setBackground(SUCCESS);
        saveBtn.setForeground(WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorderPainted(false);

        saveBtn.addActionListener(e -> {
            try {
                Vehicle v = existing != null ? existing : new Vehicle();
                v.setVehicleNumber(numberField.getText().trim());
                v.setType((String) typeCombo.getSelectedItem());
                v.setBrand(brandField.getText().trim());
                v.setModel(modelField.getText().trim());
                v.setYear(Integer.parseInt(yearField.getText().trim()));
                v.setCapacity(Integer.parseInt(capacityField.getText().trim()));
                v.setPricePerKm(Double.parseDouble(priceField.getText().trim()));
                v.setDescription(descField.getText().trim());

                if (existing == null) adminDAO.addVehicle(v);
                else adminDAO.updateVehicle(v);
                // Assign driver if selected
                String selectedDriver = (String) driverCombo.getSelectedItem();
                if (selectedDriver != null && !selectedDriver.equals("Unassigned")) {
                    int driverId = Integer.parseInt(selectedDriver.split(" - ")[0].trim());
                    adminDAO.assignDriverToVehicle(v.getId() != 0 ? v.getId() :
                        getLastInsertedVehicleId(), driverId);
                }
                loadVehicles();
                refreshDashboardStats();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Vehicle saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(saveBtn, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    private int getLastInsertedVehicleId() throws SQLException {
        String sql = "SELECT MAX(id) FROM vehicles";
        ResultSet rs = DatabaseConnection.getInstance().getConnection()
            .createStatement().executeQuery(sql);
        return rs.next() ? rs.getInt(1) : -1;
    }
    private void editSelectedVehicle() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) { showError("Select a vehicle to edit."); return; }
        int id = (int) vehicleModel.getValueAt(row, 0);
        try {
            List<Vehicle> all = adminDAO.getAllVehicles();
            Vehicle found = all.stream().filter(v -> v.getId() == id).findFirst().orElse(null);
            if (found != null) showVehicleDialog(found);
        } catch (SQLException e) { showError(e.getMessage()); }
    }

    private void deleteSelectedVehicle() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) { showError("Select a vehicle to delete."); return; }
        int id = (int) vehicleModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Mark this vehicle as Inactive?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                adminDAO.deleteVehicle(id);
                loadVehicles();
            } catch (SQLException e) { showError(e.getMessage()); }
        }
    }

    private void setSelectedVehicleMaintenance() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) { showError("Select a vehicle."); return; }
        int id = (int) vehicleModel.getValueAt(row, 0);
        String desc = JOptionPane.showInputDialog(this, "Enter maintenance description:");
        if (desc != null && !desc.isBlank()) {
            try {
                adminDAO.setVehicleMaintenance(id, desc, new java.sql.Date(System.currentTimeMillis()));
                loadVehicles();
                JOptionPane.showMessageDialog(this, "Vehicle set to Under Maintenance.");
            } catch (SQLException e) { showError(e.getMessage()); }
        }
    }
    private void completeSelectedMaintenance() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) { showError("Select a vehicle first."); return; }
        String status = (String) vehicleModel.getValueAt(row, 8);
        if (!"Under Maintenance".equals(status) && !"Under Mai...".equals(status)) {
            showError("This vehicle is not under maintenance.");
            return;
        }
        int id = (int) vehicleModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Mark maintenance as complete? Vehicle will become Available.",
            "Complete Maintenance", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                adminDAO.completeMaintenance(id);
                loadVehicles();
                JOptionPane.showMessageDialog(this, "✅ Maintenance completed! Vehicle is now Available.");
            } catch (SQLException e) { showError(e.getMessage()); }
        }
    }
    // ==================== DRIVER ACTIONS ====================

    private void verifyDriver(String status) {
        int row = driverTable.getSelectedRow();
        if (row < 0) { showError("Select a driver."); return; }
        int driverId = (int) driverModel.getValueAt(row, 0);
        String driverName = (String) driverModel.getValueAt(row, 1);
        String email = (String) driverModel.getValueAt(row, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Set driver '" + driverName + "' to: " + status + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                User admin = SessionManager.getInstance().getCurrentUser();
                adminDAO.updateDriverStatus(driverId, status, admin.getId());
                new Thread(() -> EmailService.sendDriverApprovalEmail(email, driverName, "Active".equals(status))).start();
                loadDrivers();
                JOptionPane.showMessageDialog(this, "Driver status updated to: " + status);
            } catch (SQLException e) { showError(e.getMessage()); }
        }
    }

    private void viewDriverLicense() {
        int row = driverTable.getSelectedRow();
        if (row < 0) { showError("Select a driver."); return; }
        int driverId = (int) driverModel.getValueAt(row, 0);
        try {
            String path = adminDAO.getDriverLicensePath(driverId);
            if (path == null) { JOptionPane.showMessageDialog(this, "No license file found."); return; }
            File f = new File(path);
            if (f.exists()) {
                Desktop.getDesktop().open(f);
            } else {
                JOptionPane.showMessageDialog(this, "License file not found at: " + path);
            }
        } catch (Exception e) { showError(e.getMessage()); }
    }

    private void assignDriverToBooking() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) { showError("Select a booking first."); return; }
        int bookingId = (int) bookingModel.getValueAt(row, 0);

        try {
            java.util.List<com.vms.model.User> drivers = adminDAO.getAllDrivers();
            if (drivers.isEmpty()) {
                showError("No active drivers found. Approve a driver first.");
                return;
            }

            String[] driverOptions = new String[drivers.size()];
            for (int i = 0; i < drivers.size(); i++) {
                driverOptions[i] = drivers.get(i).getId() + " - " + drivers.get(i).getFullName();
            }

            String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select a driver to assign:",
                "Assign Driver",
                JOptionPane.PLAIN_MESSAGE,
                null,
                driverOptions,
                driverOptions[0]
            );

            if (selected != null) {
                int driverId = Integer.parseInt(selected.split(" - ")[0].trim());
                String driverName = selected.split(" - ")[1].trim();

                adminDAO.assignDriverToBooking(bookingId, driverId);

                // Get driver email and booking details for notification
                try {
                    // Find driver email from list
                    String driverEmail = drivers.stream()
                        .filter(d -> d.getId() == driverId)
                        .findFirst()
                        .map(d -> d.getEmail())
                        .orElse(null);

                    // Get booking details
                    int selectedRow = bookingTable.getSelectedRow();
                    String passenger = (String) bookingModel.getValueAt(selectedRow, 1);
                    String pickup    = (String) bookingModel.getValueAt(selectedRow, 4);
                    String dropoff   = (String) bookingModel.getValueAt(selectedRow, 5);
                    String date      = bookingModel.getValueAt(selectedRow, 6).toString();
                    String fare      = (String) bookingModel.getValueAt(selectedRow, 7);

                    // Send email to driver in background thread
                    if (driverEmail != null) {
                        final String emailTo = driverEmail;
                        new Thread(() -> EmailService.sendDriverTripAssignmentEmail(
                            emailTo, driverName, bookingId, passenger, pickup, dropoff, date, fare
                        )).start();
                    }
                } catch (Exception ex) {
                    System.err.println("[EMAIL] Driver notification failed: " + ex.getMessage());
                }

                loadBookings();
                loadVehicles(); // refresh vehicle status too
                JOptionPane.showMessageDialog(this, "Driver assigned and notified via email!");
            }
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    // ==================== HELPERS ====================

    private void buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu helpMenu = new JMenu("Help");

        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        JMenuItem aboutItem = new JMenuItem("About");

        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> System.exit(0));
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Vehicle Management System v1.0\nAdvanced Java Project - TU BSc CSIT\nUnit 2 - Menus"));

        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JButton createToolbarButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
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

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void logout() {
        SessionManager.getInstance().logout();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
