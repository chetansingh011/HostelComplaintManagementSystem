package hostelcomplaint;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Registration Window for new students to register into the Hostel Complaint System.
 */
public class RegisterFrame extends JFrame {

    private JTextField txtStudentId;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtMobile;
    private JComboBox<String> cmbBranch;
    private JComboBox<String> cmbYear;
    private JComboBox<String> cmbHostel;
    private JComboBox<String> cmbBlock;
    private JTextField txtRoom;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnRegister;
    private JButton btnBackToLogin;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public RegisterFrame() {
        setTitle("Hostel Complaint Management System - Student Registration");
        setSize(820, 720);
        setMinimumSize(new Dimension(750, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Utility.BG_LIGHT);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Utility.PRIMARY);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel lblTitle = new JLabel("Create New Student Account");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Join the Hostel Complaint Management Portal - \"Your Complaint, Our Responsibility\"");
        lblSubtitle.setFont(Utility.FONT_SMALL);
        lblSubtitle.setForeground(new Color(203, 213, 225));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Center Form Panel in ScrollPane
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Utility.BG_LIGHT);
        formContainer.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel formCard = Utility.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(new EmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        // Initialize form fields
        txtStudentId = Utility.createTextField(15);
        txtFullName = Utility.createTextField(15);
        txtEmail = Utility.createTextField(15);
        txtMobile = Utility.createTextField(15);

        String[] branches = {"Computer Science & Engineering", "Information Technology", "Electronics & Communication",
                             "Mechanical Engineering", "Civil Engineering", "Electrical Engineering", "AI & Data Science"};
        cmbBranch = Utility.createComboBox(branches);

        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year", "Postgraduate"};
        cmbYear = Utility.createComboBox(years);

        String[] hostels = {"Aryabhata Hostel", "Raman Hostel", "Tagore Hostel", "Sarojini Hostel", "Gargi Hostel", "Kalam Hostel"};
        cmbHostel = Utility.createComboBox(hostels);

        String[] blocks = {"Block-A", "Block-B", "Block-C", "Block-D", "Block-E"};
        cmbBlock = Utility.createComboBox(blocks);

        txtRoom = Utility.createTextField(10);
        txtPassword = Utility.createPasswordField(15);
        txtConfirmPassword = Utility.createPasswordField(15);

        // Row 0: Full Name & Student ID
        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(createFieldWrapper("Full Name *", txtFullName), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        formCard.add(createFieldWrapper("Student ID / Enrollment No *", txtStudentId), gbc);

        // Row 1: Email & Mobile
        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(createFieldWrapper("College Email *", txtEmail), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        formCard.add(createFieldWrapper("Mobile Number (10 digits) *", txtMobile), gbc);

        // Row 2: Branch & Year
        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(createFieldWrapper("Branch *", cmbBranch), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        formCard.add(createFieldWrapper("Academic Year *", cmbYear), gbc);

        // Row 3: Hostel Name & Block
        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(createFieldWrapper("Hostel Name *", cmbHostel), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        formCard.add(createFieldWrapper("Hostel Block *", cmbBlock), gbc);

        // Row 4: Room Number
        gbc.gridx = 0; gbc.gridy = 4;
        formCard.add(createFieldWrapper("Room Number *", txtRoom), gbc);

        // Row 5: Password & Confirm Password
        gbc.gridx = 0; gbc.gridy = 5;
        formCard.add(createFieldWrapper("Password (min 6 characters) *", txtPassword), gbc);
        gbc.gridx = 1; gbc.gridy = 5;
        formCard.add(createFieldWrapper("Confirm Password *", txtConfirmPassword), gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        btnPanel.setOpaque(false);

        btnBackToLogin = Utility.createSecondaryButton("Back to Login");
        btnRegister = Utility.createPrimaryButton("Register Account");

        btnPanel.add(btnBackToLogin);
        btnPanel.add(btnRegister);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(18, 10, 8, 10);
        formCard.add(btnPanel, gbc);

        formContainer.add(formCard);
        JScrollPane scrollPane = new JScrollPane(formContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Action Listeners
        btnRegister.addActionListener(e -> handleRegistration());
        btnBackToLogin.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }

    private JPanel createFieldWrapper(String labelText, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Utility.FONT_BODY_BOLD);
        lbl.setForeground(Utility.TEXT_DARK);
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void handleRegistration() {
        String studentId = txtStudentId.getText().trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String mobile = txtMobile.getText().trim();
        String branch = (String) cmbBranch.getSelectedItem();
        String year = (String) cmbYear.getSelectedItem();
        String hostel = (String) cmbHostel.getSelectedItem();
        String block = (String) cmbBlock.getSelectedItem();
        String room = txtRoom.getText().trim();
        char[] passwordChars = txtPassword.getPassword();
        char[] confirmPasswordChars = txtConfirmPassword.getPassword();

        // 1. Check all required fields
        if (studentId.isEmpty() || fullName.isEmpty() || email.isEmpty() || mobile.isEmpty() || room.isEmpty() ||
            passwordChars.length == 0 || confirmPasswordChars.length == 0) {
            Utility.showError(this, "Please fill in all required fields marked with *.");
            return;
        }

        // 2. Validate Email format
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            Utility.showError(this, "Please enter a valid email address (e.g., student@college.edu).");
            txtEmail.requestFocus();
            return;
        }

        // 3. Validate Mobile number (10 digits)
        if (!mobile.matches("^[0-9]{10}$")) {
            Utility.showError(this, "Mobile number must be exactly 10 digits.");
            txtMobile.requestFocus();
            return;
        }

        // 4. Validate Password length
        if (passwordChars.length < 6) {
            Utility.showError(this, "Password must be at least 6 characters long.");
            txtPassword.requestFocus();
            return;
        }

        // 5. Password & Confirm Password match
        String pwd = new String(passwordChars);
        String confirmPwd = new String(confirmPasswordChars);
        if (!pwd.equals(confirmPwd)) {
            Utility.showError(this, "Password and Confirm Password do not match.");
            txtConfirmPassword.requestFocus();
            return;
        }

        // 6. Database duplicate check & insertion
        String checkSql = "SELECT student_id, email FROM students WHERE student_id = ? OR email = ?";
        String insertSql = "INSERT INTO students (student_id, full_name, email, mobile, branch, year, hostel_name, hostel_block, room_number, password_hash, password_salt, status) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, studentId);
            checkStmt.setString(2, email);

            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    if (studentId.equalsIgnoreCase(rs.getString("student_id"))) {
                        Utility.showError(this, "Student ID / Enrollment Number '" + studentId + "' is already registered.");
                    } else {
                        Utility.showError(this, "Email address '" + email + "' is already registered.");
                    }
                    return;
                }
            }

            // Hash password with PBKDF2
            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hashPassword(passwordChars, salt);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, studentId);
                insertStmt.setString(2, fullName);
                insertStmt.setString(3, email);
                insertStmt.setString(4, mobile);
                insertStmt.setString(5, branch);
                insertStmt.setString(6, year);
                insertStmt.setString(7, hostel);
                insertStmt.setString(8, block);
                insertStmt.setString(9, room);
                insertStmt.setString(10, hash);
                insertStmt.setString(11, salt);

                int rowsAffected = insertStmt.executeUpdate();
                if (rowsAffected > 0) {
                    // Send welcome notification
                    createWelcomeNotification(conn, studentId, fullName);

                    Utility.showSuccess(this, "Registration Successful!\nWelcome, " + fullName + ".\nYou can now login with your Student ID or Email.");
                    new LoginFrame().setVisible(true);
                    dispose();
                } else {
                    Utility.showError(this, "Failed to register student. Please try again.");
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            Utility.showError(this, "Database error during registration: " + ex.getMessage());
        }
    }

    private void createWelcomeNotification(Connection conn, String studentId, String name) {
        String notifSql = "INSERT INTO notifications (recipient_type, recipient_id, title, message, is_read) VALUES ('STUDENT', ?, ?, ?, FALSE)";
        try (PreparedStatement stmt = conn.prepareStatement(notifSql)) {
            stmt.setString(1, studentId);
            stmt.setString(2, "Welcome to Hostel Complaint Portal");
            stmt.setString(3, "Hello " + name + ", your account has been registered successfully. You can now lodge and track complaints anytime.");
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to insert welcome notification: " + e.getMessage());
        }
    }
}

