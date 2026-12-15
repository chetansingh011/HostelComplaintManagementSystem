package hostelcomplaint;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Modern, professional login frame supporting Student and Admin/Warden authentication.
 */
public class LoginFrame extends JFrame {

    private boolean isStudentMode = true;

    private JTextField txtIdentifier;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;
    private JButton btnSwitchStudent;
    private JButton btnSwitchAdmin;
    private JButton btnRegister;
    private JLabel lblIdentifier;
    private JLabel lblSubText;

    public LoginFrame() {
        setTitle("Hostel Complaint Management System - Login");
        setSize(960, 620);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Left Branding Panel
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Utility.PRIMARY, getWidth(), getHeight(), Utility.PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative background circles
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(getWidth() - 140, -40, 200, 200);
                g2.fillOval(-60, getHeight() - 160, 220, 220);
                g2.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(420, 600));
        leftPanel.setLayout(new BorderLayout());
        leftPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel brandContent = new JPanel();
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        brandContent.setOpaque(false);

        // Icon Badge
        JPanel iconBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Utility.ACCENT);
                g2.fill(new RoundRectangle2D.Float(0, 0, 56, 56, 16, 16));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
                FontMetrics fm = g2.getFontMetrics();
                String icon = "H";
                int x = (56 - fm.stringWidth(icon)) / 2;
                int y = ((56 - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(icon, x, y);
                g2.dispose();
            }
        };
        iconBadge.setPreferredSize(new Dimension(56, 56));
        iconBadge.setMaximumSize(new Dimension(56, 56));
        iconBadge.setOpaque(false);

        JLabel lblAppName = new JLabel("Hostel Complaint");
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblAppName.setForeground(Color.WHITE);

        JLabel lblAppName2 = new JLabel("Management System");
        lblAppName2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblAppName2.setForeground(new Color(203, 213, 225));

        JLabel lblTagline = new JLabel("\"Your Complaint, Our Responsibility\"");
        lblTagline.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblTagline.setForeground(new Color(94, 234, 212)); // Mint accent

        brandContent.add(iconBadge);
        brandContent.add(Box.createVerticalStrut(24));
        brandContent.add(lblAppName);
        brandContent.add(Box.createVerticalStrut(4));
        brandContent.add(lblAppName2);
        brandContent.add(Box.createVerticalStrut(12));
        brandContent.add(lblTagline);
        brandContent.add(Box.createVerticalStrut(30));

        // Feature Highlights
        brandContent.add(createFeatureItem("✓  24/7 Online Grievance Submission"));
        brandContent.add(Box.createVerticalStrut(10));
        brandContent.add(createFeatureItem("✓  Real-Time Multi-Stage Status Tracking"));
        brandContent.add(Box.createVerticalStrut(10));
        brandContent.add(createFeatureItem("✓  Evidence Upload & Warden Resolution"));
        brandContent.add(Box.createVerticalStrut(10));
        brandContent.add(createFeatureItem("✓  Transparent Rating & Feedback System"));

        leftPanel.add(brandContent, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("© 2026 College Hostel Administration");
        lblFooter.setFont(Utility.FONT_SMALL);
        lblFooter.setForeground(new Color(148, 163, 184));
        leftPanel.add(lblFooter, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);

        // Right Login Form Panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Utility.BG_LIGHT);
        rightPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel formCard = Utility.createCardPanel();
        formCard.setPreferredSize(new Dimension(440, 480));
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Role Selector Tabs
        JPanel roleSwitchPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        roleSwitchPanel.setOpaque(false);
        roleSwitchPanel.setMaximumSize(new Dimension(400, 42));

        btnSwitchStudent = Utility.createCustomButton("Student Portal", Utility.PRIMARY, Color.WHITE, Utility.PRIMARY_DARK);
        btnSwitchAdmin = Utility.createCustomButton("Warden / Admin", new Color(241, 245, 249), Utility.TEXT_DARK, new Color(226, 232, 240));

        roleSwitchPanel.add(btnSwitchStudent);
        roleSwitchPanel.add(btnSwitchAdmin);
        formCard.add(roleSwitchPanel);
        formCard.add(Box.createVerticalStrut(25));

        // Form Title
        JLabel lblFormTitle = new JLabel("Sign In to Your Account");
        lblFormTitle.setFont(Utility.FONT_TITLE);
        lblFormTitle.setForeground(Utility.TEXT_DARK);
        formCard.add(lblFormTitle);
        formCard.add(Box.createVerticalStrut(4));

        lblSubText = new JLabel("Enter your Student ID or College Email to continue");
        lblSubText.setFont(Utility.FONT_SMALL);
        lblSubText.setForeground(Utility.TEXT_MUTED);
        formCard.add(lblSubText);
        formCard.add(Box.createVerticalStrut(20));

        // Identifier Field
        lblIdentifier = new JLabel("Student ID or College Email");
        lblIdentifier.setFont(Utility.FONT_BODY_BOLD);
        lblIdentifier.setForeground(Utility.TEXT_DARK);
        formCard.add(lblIdentifier);
        formCard.add(Box.createVerticalStrut(6));

        txtIdentifier = Utility.createTextField(20);
        txtIdentifier.setMaximumSize(new Dimension(400, 38));
        formCard.add(txtIdentifier);
        formCard.add(Box.createVerticalStrut(16));

        // Password Field
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(Utility.FONT_BODY_BOLD);
        lblPassword.setForeground(Utility.TEXT_DARK);
        formCard.add(lblPassword);
        formCard.add(Box.createVerticalStrut(6));

        txtPassword = Utility.createPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(400, 38));
        formCard.add(txtPassword);
        formCard.add(Box.createVerticalStrut(8));

        // Show Password Checkbox
        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setFont(Utility.FONT_SMALL);
        chkShowPassword.setForeground(Utility.TEXT_MUTED);
        chkShowPassword.setOpaque(false);
        chkShowPassword.setFocusPainted(false);
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });
        formCard.add(chkShowPassword);
        formCard.add(Box.createVerticalStrut(20));

        // Submit Button
        btnLogin = Utility.createPrimaryButton("Login");
        btnLogin.setMaximumSize(new Dimension(400, 42));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        formCard.add(btnLogin);
        formCard.add(Box.createVerticalStrut(18));

        // Register Link
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setOpaque(false);
        JLabel lblNoAcc = new JLabel("New student?");
        lblNoAcc.setFont(Utility.FONT_SMALL);
        lblNoAcc.setForeground(Utility.TEXT_MUTED);

        btnRegister = new JButton("Create an Account");
        btnRegister.setFont(Utility.FONT_SMALL_BOLD);
        btnRegister.setForeground(Utility.ACCENT_BLUE);
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.setFocusPainted(false);

        registerPanel.add(lblNoAcc);
        registerPanel.add(btnRegister);
        formCard.add(registerPanel);

        rightPanel.add(formCard);
        add(rightPanel, BorderLayout.CENTER);

        // Events
        btnSwitchStudent.addActionListener(e -> setMode(true));
        btnSwitchAdmin.addActionListener(e -> setMode(false));
        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        // Enter key triggers login
        KeyAdapter enterKeyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        txtIdentifier.addKeyListener(enterKeyAdapter);
        txtPassword.addKeyListener(enterKeyAdapter);
    }

    private JLabel createFeatureItem(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Utility.FONT_BODY);
        lbl.setForeground(new Color(226, 232, 240));
        return lbl;
    }

    private void setMode(boolean student) {
        this.isStudentMode = student;
        if (student) {
            btnSwitchStudent.setBackground(Utility.PRIMARY);
            btnSwitchStudent.setForeground(Color.WHITE);
            btnSwitchAdmin.setBackground(new Color(241, 245, 249));
            btnSwitchAdmin.setForeground(Utility.TEXT_DARK);

            lblIdentifier.setText("Student ID or College Email");
            lblSubText.setText("Enter your Student ID or College Email to continue");
            btnRegister.setVisible(true);
        } else {
            btnSwitchAdmin.setBackground(Utility.PRIMARY);
            btnSwitchAdmin.setForeground(Color.WHITE);
            btnSwitchStudent.setBackground(new Color(241, 245, 249));
            btnSwitchStudent.setForeground(Utility.TEXT_DARK);

            lblIdentifier.setText("Admin Username or Official Email");
            lblSubText.setText("Enter authorized administrative credentials");
            btnRegister.setVisible(false);
        }
        txtIdentifier.setText("");
        txtPassword.setText("");
        txtIdentifier.requestFocus();
    }

    private void handleLogin() {
        String identifier = txtIdentifier.getText().trim();
        char[] passwordChars = txtPassword.getPassword();

        if (identifier.isEmpty() || passwordChars.length == 0) {
            Utility.showError(this, "Please enter both identifier and password.");
            return;
        }

        if (isStudentMode) {
            handleStudentLogin(identifier, passwordChars);
        } else {
            handleAdminLogin(identifier, passwordChars);
        }
    }

    private void handleStudentLogin(String identifier, char[] passwordChars) {
        String sql = "SELECT student_id, full_name, email, mobile, branch, year, hostel_name, hostel_block, room_number, " +
                     "password_hash, password_salt, status, created_at FROM students " +
                     "WHERE student_id = ? OR email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, identifier);
            stmt.setString(2, identifier);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String storedSalt = rs.getString("password_salt");
                    String status = rs.getString("status");

                    if (PasswordUtil.verifyPassword(passwordChars, storedHash, storedSalt)) {
                        if ("INACTIVE".equalsIgnoreCase(status)) {
                            Utility.showError(this, "Your student account has been deactivated by the hostel warden.\nPlease contact the hostel office.");
                            return;
                        }

                        Student student = new Student(
                            rs.getString("student_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("mobile"),
                            rs.getString("branch"),
                            rs.getString("year"),
                            rs.getString("hostel_name"),
                            rs.getString("hostel_block"),
                            rs.getString("room_number"),
                            rs.getString("status"),
                            rs.getTimestamp("created_at")
                        );

                        new StudentDashboard(student).setVisible(true);
                        dispose();
                        return;
                    }
                }
            }

            Utility.showError(this, "Invalid credentials! Please check your Student ID/Email and password.");

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database connection error during login: " + e.getMessage());
        }
    }

    private void handleAdminLogin(String identifier, char[] passwordChars) {
        String sql = "SELECT admin_id, username, full_name, email, mobile, role, password_hash, password_salt, created_at " +
                     "FROM admins WHERE username = ? OR email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, identifier);
            stmt.setString(2, identifier);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String storedSalt = rs.getString("password_salt");

                    if (PasswordUtil.verifyPassword(passwordChars, storedHash, storedSalt)) {
                        Admin admin = new Admin(
                            rs.getInt("admin_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("mobile"),
                            rs.getString("role"),
                            rs.getTimestamp("created_at")
                        );

                        new AdminDashboard(admin).setVisible(true);
                        dispose();
                        return;
                    }
                }
            }

            Utility.showError(this, "Invalid admin credentials! Please check your username and password.");

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database connection error during admin login: " + e.getMessage());
        }
    }
}

