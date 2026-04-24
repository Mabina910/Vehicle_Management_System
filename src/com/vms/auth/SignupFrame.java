package com.vms.auth;

import com.vms.model.User;
import com.vms.util.Validator;
import com.vms.util.EmailService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;

/**
 * SignupFrame - User registration with role selection
 * Covers: Swing GUI (Unit 2), File Handling for license upload (Unit 1.5), Validation
 */
public class SignupFrame extends JFrame {

    private JTextField nameField, emailField, phoneField, licenseField;
    private JPasswordField passwordField, confirmPassField;
    private JComboBox<String> roleCombo;
    private JSpinner experienceSpinner;
    private JLabel licenseFileLabel, statusLabel, passStrengthLabel;
    private JPanel driverPanel;
    private String selectedLicensePath = null;
    private JFrame parentFrame;

    private static final Color PRIMARY = new Color(30, 60, 114);
    private static final Color SUCCESS = new Color(39, 174, 96);
    private static final Color DANGER = new Color(192, 57, 43);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public SignupFrame(JFrame parent) {
        this.parentFrame = parent;
        setTitle("Create Account - VMS");
        setSize(520, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                parentFrame.setVisible(true);
            }
        });
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel();
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("Create Your Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        header.add(title);

        // Scrollable form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 35, 20, 35));

        // Role selector
        formPanel.add(createLabel("Select Role:"));
        String[] roles = {"Passenger", "Driver"};
        roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(LABEL_FONT);
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        roleCombo.addActionListener(e -> toggleDriverPanel());
        formPanel.add(roleCombo);
        formPanel.add(gap());

        // Name
        formPanel.add(createLabel("Full Name:"));
        nameField = createTextField();
        formPanel.add(nameField);
        formPanel.add(gap());

        // Email
        formPanel.add(createLabel("Email Address:"));
        emailField = createTextField();
        formPanel.add(emailField);
        formPanel.add(gap());

        // Phone
        formPanel.add(createLabel("Phone Number (98XXXXXXXX):"));
        phoneField = createTextField();
        formPanel.add(phoneField);
        formPanel.add(gap());

        // Password
        formPanel.add(createLabel("Password:"));
        passwordField = new JPasswordField();
        stylePasswordField(passwordField);
        formPanel.add(passwordField);

        passStrengthLabel = new JLabel(" ");
        passStrengthLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        passStrengthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String pass = new String(passwordField.getPassword());
                String strength = Validator.getPasswordStrength(pass);
                passStrengthLabel.setText("Strength: " + strength);
                passStrengthLabel.setForeground(
                    strength.equals("Strong") ? SUCCESS :
                    strength.equals("Medium") ? new Color(230, 126, 34) : DANGER
                );
            }
        });
        formPanel.add(passStrengthLabel);
        formPanel.add(gap());

        // Confirm Password
        formPanel.add(createLabel("Confirm Password:"));
        confirmPassField = new JPasswordField();
        stylePasswordField(confirmPassField);
        formPanel.add(confirmPassField);
        formPanel.add(gap());

        // Driver-specific panel
        driverPanel = new JPanel();
        driverPanel.setLayout(new BoxLayout(driverPanel, BoxLayout.Y_AXIS));
        driverPanel.setBackground(new Color(240, 248, 255));
        driverPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(100, 150, 220)), "Driver Information"),
            new EmptyBorder(10, 10, 10, 10)
        ));

        driverPanel.add(createLabel("License Number:"));
        licenseField = createTextField();
        driverPanel.add(licenseField);
        driverPanel.add(gap());

        driverPanel.add(createLabel("Years of Experience:"));
        experienceSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 50, 1));
        experienceSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        experienceSpinner.setFont(LABEL_FONT);
        driverPanel.add(experienceSpinner);
        driverPanel.add(gap());

        driverPanel.add(createLabel("Upload License File:"));
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filePanel.setBackground(new Color(240, 248, 255));
        JButton browseBtn = new JButton("Browse...");
        browseBtn.setFont(LABEL_FONT);
        browseBtn.addActionListener(e -> browseLicenseFile());
        licenseFileLabel = new JLabel("No file selected");
        licenseFileLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        licenseFileLabel.setForeground(Color.GRAY);
        licenseFileLabel.setBorder(new EmptyBorder(0, 10, 0, 0));
        filePanel.add(browseBtn);
        filePanel.add(licenseFileLabel);
        driverPanel.add(filePanel);
        driverPanel.setVisible(false);

        formPanel.add(driverPanel);
        formPanel.add(gap());

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(statusLabel);
        formPanel.add(gap());

        // Register Button
        JButton registerBtn = new JButton("Create Account");
        registerBtn.setFont(BUTTON_FONT);
        registerBtn.setBackground(SUCCESS);
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorderPainted(false);
        registerBtn.setOpaque(true);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.addActionListener(e -> performSignup());
        formPanel.add(registerBtn);
        formPanel.add(gap());

        JButton backBtn = new JButton("← Back to Login");
        backBtn.setFont(LABEL_FONT);
        backBtn.setBackground(new Color(220, 220, 220));
        backBtn.setFocusPainted(false);
        backBtn.setBorderPainted(false);
        backBtn.setOpaque(true);
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> { dispose(); });
        formPanel.add(backBtn);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void toggleDriverPanel() {
        boolean isDriver = "Driver".equals(roleCombo.getSelectedItem());
        driverPanel.setVisible(isDriver);
        pack();
        setSize(520, isDriver ? 750 : 650);
    }

    private void browseLicenseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select License File");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Images & PDFs (jpg, png, pdf)", "jpg", "jpeg", "png", "pdf"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            selectedLicensePath = selectedFile.getAbsolutePath();
            licenseFileLabel.setText(selectedFile.getName());
            licenseFileLabel.setForeground(new Color(30, 100, 30));
        }
    }

    private void performSignup() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        // Validate inputs
        if (!Validator.isNotEmpty(name)) { setStatus("Full name is required."); return; }
        if (!Validator.isValidEmail(email)) { setStatus("Enter a valid email address."); return; }
        if (!Validator.isValidPhone(phone)) { setStatus("Enter a valid Nepal phone number (98XXXXXXXX)."); return; }
        if (!Validator.isValidPassword(password)) {
            setStatus("Password: 8+ chars, uppercase, lowercase, digit, special char.");
            return;
        }
        if (!password.equals(confirmPass)) { setStatus("Passwords do not match."); return; }

        // Driver validation
        if ("Driver".equals(role)) {
            String license = licenseField.getText().trim();
            if (!Validator.isNotEmpty(license)) { setStatus("License number is required."); return; }
            if (selectedLicensePath == null) { setStatus("Please upload your license file."); return; }
        }

        try {
            AuthDAO authDAO = new AuthDAO();
            if (authDAO.emailExists(email)) {
                setStatus("This email is already registered.");
                return;
            }

            User user = new User(name, email, password, phone, role);
            boolean success = authDAO.registerUser(user);

            if (success) {
                // If driver, save license details and copy file
                if ("Driver".equals(role)) {
                    String license = licenseField.getText().trim();
                    int experience = (int) experienceSpinner.getValue();
                    String destPath = copyLicenseFile(selectedLicensePath, user.getId());
                    authDAO.registerDriverDetails(user.getId(), license, destPath, experience);
                }

                // Send welcome email in background thread
                new Thread(() -> EmailService.sendWelcomeEmail(email, name, role)).start();

                JOptionPane.showMessageDialog(this,
                    "Account created successfully!\n" +
                    (role.equals("Driver") ? "Your account is pending admin approval." : "You can now login."),
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } catch (SQLException e) {
            setStatus("Registration failed: " + e.getMessage());
        }
    }

    /**
     * Copy license file to uploads directory (File Handling - Unit 1.5)
     */
    private String copyLicenseFile(String sourcePath, int userId) {
        try {
            String uploadsDir = "uploads/licenses/";
            new File(uploadsDir).mkdirs();
            String ext = sourcePath.substring(sourcePath.lastIndexOf('.'));
            String destPath = uploadsDir + "license_user_" + userId + ext;
            Files.copy(Path.of(sourcePath), Path.of(destPath), StandardCopyOption.REPLACE_EXISTING);
            return destPath;
        } catch (IOException e) {
            System.err.println("[FILE] License copy failed: " + e.getMessage());
            return sourcePath;
        }
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(DANGER);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(new Color(60, 60, 60));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(LABEL_FONT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private void stylePasswordField(JPasswordField field) {
        field.setFont(LABEL_FONT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private Box.Filler gap() {
        return (Box.Filler) Box.createRigidArea(new Dimension(0, 10));
    }
}
