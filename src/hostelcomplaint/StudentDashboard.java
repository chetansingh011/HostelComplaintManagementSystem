package hostelcomplaint;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Student Dashboard Window.
 * Features sidebar navigation, live statistics, recent complaints table,
 * integrated grievance filing, tracking, notifications, profile management, and password change.
 */
public class StudentDashboard extends JFrame {

    private Student currentStudent;

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    // View panels
    private JPanel overviewPanel;
    private SubmitComplaint submitComplaintPanel;
    private ComplaintManagement myComplaintsPanel;
    private ComplaintTracking trackingPanel;
    private NotificationPanel notificationPanel;
    private ProfilePanel profilePanel;
    private FeedbackPanel feedbackPanel;

    // Stat card labels
    private JLabel lblTotal;
    private JLabel lblPending;
    private JLabel lblInProgress;
    private JLabel lblResolved;

    private JLabel lblWelcome;
    private JLabel lblStudentInfo;
    private JButton btnNotificationBadge;

    private JTable recentTable;
    private DefaultTableModel recentTableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    public StudentDashboard(Student student) {
        this.currentStudent = student;
        setTitle("Hostel Complaint Management System - Student Portal (" + student.getFullName() + ")");
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
        loadDashboardStats();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 1. Top Navigation Bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // 2. Left Sidebar Navigation
        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        // 3. Center Main Card Content
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Utility.BG_LIGHT);

        // Initialize view panels
        overviewPanel = createOverviewPanel();
        submitComplaintPanel = new SubmitComplaint(currentStudent, () -> {
            loadDashboardStats();
            if (myComplaintsPanel != null) myComplaintsPanel.loadComplaints();
            if (trackingPanel != null) trackingPanel.loadStudentComplaintList();
        });
        myComplaintsPanel = new ComplaintManagement(currentStudent);
        trackingPanel = new ComplaintTracking(currentStudent);
        notificationPanel = new NotificationPanel(currentStudent, this::updateUnreadBadge);
        profilePanel = new ProfilePanel(currentStudent, this::onProfileUpdated);
        feedbackPanel = new FeedbackPanel(currentStudent);

        mainContentPanel.add(overviewPanel, "DASHBOARD");
        mainContentPanel.add(submitComplaintPanel, "SUBMIT");
        mainContentPanel.add(myComplaintsPanel, "MY_COMPLAINTS");
        mainContentPanel.add(trackingPanel, "TRACK");
        mainContentPanel.add(notificationPanel, "NOTIFICATIONS");
        mainContentPanel.add(profilePanel, "PROFILE");
        mainContentPanel.add(feedbackPanel, "FEEDBACK");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Utility.PRIMARY);
        topBar.setPreferredSize(new Dimension(1200, 60));
        topBar.setBorder(new EmptyBorder(10, 25, 10, 25));

        // Left Brand Title
        JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftBrand.setOpaque(false);

        JLabel lblLogo = new JLabel("HCMS");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(Utility.ACCENT);

        JLabel lblTag = new JLabel("|  Student Portal  —  \"Your Complaint, Our Responsibility\"");
        lblTag.setFont(Utility.FONT_SMALL);
        lblTag.setForeground(new Color(203, 213, 225));

        leftBrand.add(lblLogo);
        leftBrand.add(lblTag);
        topBar.add(leftBrand, BorderLayout.WEST);

        // Right User Info and Notification Bell
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightInfo.setOpaque(false);

        btnNotificationBadge = Utility.createCustomButton("🔔 Notifications (0)", new Color(51, 65, 85), Color.WHITE, Utility.PRIMARY_LIGHT);
        btnNotificationBadge.setFont(Utility.FONT_SMALL_BOLD);
        btnNotificationBadge.addActionListener(e -> showView("NOTIFICATIONS"));

        JButton btnLogout = Utility.createDangerButton("Logout");
        btnLogout.setFont(Utility.FONT_SMALL_BOLD);
        btnLogout.addActionListener(e -> handleLogout());

        rightInfo.add(btnNotificationBadge);
        rightInfo.add(btnLogout);
        topBar.add(rightInfo, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Utility.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBorder(new EmptyBorder(20, 12, 20, 12));

        // Profile Avatar Badge
        JPanel userBadge = new JPanel();
        userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));
        userBadge.setOpaque(false);
        userBadge.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel lblName = new JLabel(currentStudent.getFullName());
        lblName.setFont(Utility.FONT_SUBTITLE);
        lblName.setForeground(Color.WHITE);

        JLabel lblId = new JLabel("ID: " + currentStudent.getStudentId());
        lblId.setFont(Utility.FONT_SMALL);
        lblId.setForeground(new Color(148, 163, 184));

        JLabel lblLoc = new JLabel(currentStudent.getHostelBlock() + " - Room " + currentStudent.getRoomNumber());
        lblLoc.setFont(Utility.FONT_SMALL);
        lblLoc.setForeground(Utility.ACCENT);

        userBadge.add(lblName);
        userBadge.add(Box.createVerticalStrut(3));
        userBadge.add(lblId);
        userBadge.add(Box.createVerticalStrut(2));
        userBadge.add(lblLoc);

        sidebar.add(userBadge);
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(15));

        // Navigation Items
        sidebar.add(createSidebarBtn("📊  Dashboard", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("📝  Submit Complaint", "SUBMIT"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("📋  My Complaints", "MY_COMPLAINTS"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("🔍  Track Complaint", "TRACK"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("🔔  Notifications", "NOTIFICATIONS"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("⭐  Give Feedback", "FEEDBACK"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("👤  My Profile", "PROFILE"));
        sidebar.add(Box.createVerticalStrut(6));

        JButton btnChangePwd = createSidebarBtn("🔑  Change Password", null);
        btnChangePwd.addActionListener(e -> showChangePasswordDialog());
        sidebar.add(btnChangePwd);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createSidebarBtn("🚪  Logout", null);
        btnLogout.setForeground(new Color(248, 113, 113));
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton createSidebarBtn(String text, String cardName) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(51, 65, 85));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Utility.FONT_BODY);
        btn.setForeground(new Color(226, 232, 240));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(210, 40));
        btn.setPreferredSize(new Dimension(210, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));

        if (cardName != null) {
            btn.addActionListener(e -> showView(cardName));
        }
        return btn;
    }

    private void showView(String cardName) {
        cardLayout.show(mainContentPanel, cardName);
        if ("DASHBOARD".equals(cardName)) {
            loadDashboardStats();
        } else if ("MY_COMPLAINTS".equals(cardName)) {
            myComplaintsPanel.loadComplaints();
        } else if ("TRACK".equals(cardName)) {
            trackingPanel.loadStudentComplaintList();
        } else if ("NOTIFICATIONS".equals(cardName)) {
            notificationPanel.loadNotifications();
        } else if ("FEEDBACK".equals(cardName)) {
            feedbackPanel.loadEligibleComplaints();
        }
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Utility.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Welcome Banner Card
        JPanel bannerCard = Utility.createCardPanel();
        bannerCard.setLayout(new BorderLayout());
        bannerCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 90));

        JPanel welcomeText = new JPanel();
        welcomeText.setLayout(new BoxLayout(welcomeText, BoxLayout.Y_AXIS));
        welcomeText.setOpaque(false);

        lblWelcome = new JLabel("Welcome back, " + currentStudent.getFullName() + "!");
        lblWelcome.setFont(Utility.FONT_HEADER);
        lblWelcome.setForeground(Utility.PRIMARY);

        lblStudentInfo = new JLabel(currentStudent.getBranch() + " (" + currentStudent.getYear() + ") | " +
                                    currentStudent.getHostelName() + ", " + currentStudent.getHostelBlock() + ", Room " + currentStudent.getRoomNumber());
        lblStudentInfo.setFont(Utility.FONT_SMALL);
        lblStudentInfo.setForeground(Utility.TEXT_MUTED);

        welcomeText.add(lblWelcome);
        welcomeText.add(Box.createVerticalStrut(4));
        welcomeText.add(lblStudentInfo);
        bannerCard.add(welcomeText, BorderLayout.WEST);

        JButton btnQuickSubmit = Utility.createPrimaryButton("+ Lodge New Grievance");
        btnQuickSubmit.addActionListener(e -> showView("SUBMIT"));
        bannerCard.add(btnQuickSubmit, BorderLayout.EAST);

        panel.add(bannerCard);
        panel.add(Box.createVerticalStrut(20));

        // 4 Stat Cards
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Short.MAX_VALUE, 110));

        JPanel card1 = Utility.createStatCard("0", "Total Lodged", "All lifetime grievances", Utility.PRIMARY);
        JPanel card2 = Utility.createStatCard("0", "Pending Action", "Awaiting review", Utility.STATUS_PENDING);
        JPanel card3 = Utility.createStatCard("0", "In Progress", "Currently being serviced", Utility.STATUS_IN_PROGRESS);
        JPanel card4 = Utility.createStatCard("0", "Resolved", "Repaired and completed", Utility.STATUS_RESOLVED);

        statsRow.add(card1);
        statsRow.add(card2);
        statsRow.add(card3);
        statsRow.add(card4);

        panel.add(statsRow);
        panel.add(Box.createVerticalStrut(25));

        // Recent Complaints Table Card
        JPanel tableCard = Utility.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel lblRecentTitle = new JLabel("My Recent Grievances");
        lblRecentTitle.setFont(Utility.FONT_SUBTITLE);
        lblRecentTitle.setForeground(Utility.PRIMARY);

        JLabel lblHint = new JLabel("Double-click any complaint row to open live tracking progress");
        lblHint.setFont(Utility.FONT_SMALL);
        lblHint.setForeground(Utility.TEXT_MUTED);

        tableHeader.add(lblRecentTitle, BorderLayout.NORTH);
        tableHeader.add(lblHint, BorderLayout.SOUTH);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"Complaint ID", "Category", "Complaint Title", "Priority", "Status", "Date Lodged"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        recentTable = new JTable(recentTableModel);
        Utility.styleTable(recentTable);
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new Utility.BadgeCellRenderer());
        recentTable.getColumnModel().getColumn(4).setCellRenderer(new Utility.BadgeCellRenderer());

        recentTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(260);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(150);

        recentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = recentTable.getSelectedRow();
                    if (r != -1) {
                        String id = (String) recentTableModel.getValueAt(r, 0);
                        showView("TRACK");
                        trackingPanel.trackComplaint(id);
                    }
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(recentTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        panel.add(tableCard);

        JScrollPane overallScroll = new JScrollPane(panel);
        overallScroll.setBorder(null);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);
        return panel;
    }

    public void loadDashboardStats() {
        String statsSql = "SELECT " +
                          "COUNT(*) as total, " +
                          "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending, " +
                          "SUM(CASE WHEN status = 'IN PROGRESS' OR status = 'UNDER REVIEW' THEN 1 ELSE 0 END) as in_progress, " +
                          "SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved " +
                          "FROM complaints WHERE student_id = ?";

        String recentSql = "SELECT complaint_id, category, title, priority, status, created_at " +
                           "FROM complaints WHERE student_id = ? ORDER BY created_at DESC LIMIT 8";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement statsStmt = conn.prepareStatement(statsSql);
             PreparedStatement recentStmt = conn.prepareStatement(recentSql)) {

            statsStmt.setString(1, currentStudent.getStudentId());
            try (ResultSet rs = statsStmt.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int pending = rs.getInt("pending");
                    int inProg = rs.getInt("in_progress");
                    int resolved = rs.getInt("resolved");

                    // Rebuild stat cards
                    updateStatCards(total, pending, inProg, resolved);
                }
            }

            recentStmt.setString(1, currentStudent.getStudentId());
            recentTableModel.setRowCount(0);
            try (ResultSet rs = recentStmt.executeQuery()) {
                while (rs.next()) {
                    recentTableModel.addRow(new Object[]{
                        rs.getString("complaint_id"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        dateFormat.format(rs.getTimestamp("created_at"))
                    });
                }
            }

            updateUnreadBadge();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateStatCards(int total, int pending, int inProg, int resolved) {
        // Find stat cards in overviewPanel and update labels
        Component[] comps = overviewPanel.getComponents();
        for (Component c : comps) {
            if (c instanceof JPanel && ((JPanel) c).getLayout() instanceof GridLayout) {
                JPanel statsRow = (JPanel) c;
                if (statsRow.getComponentCount() == 4) {
                    statsRow.removeAll();
                    statsRow.add(Utility.createStatCard(String.valueOf(total), "Total Lodged", "All lifetime grievances", Utility.PRIMARY));
                    statsRow.add(Utility.createStatCard(String.valueOf(pending), "Pending Action", "Awaiting review", Utility.STATUS_PENDING));
                    statsRow.add(Utility.createStatCard(String.valueOf(inProg), "In Progress", "Currently being serviced", Utility.STATUS_IN_PROGRESS));
                    statsRow.add(Utility.createStatCard(String.valueOf(resolved), "Resolved", "Repaired and completed", Utility.STATUS_RESOLVED));
                    statsRow.revalidate();
                    statsRow.repaint();
                    break;
                }
            }
        }
    }

    private void updateUnreadBadge() {
        int count = NotificationPanel.getUnreadCount("STUDENT", currentStudent.getStudentId());
        btnNotificationBadge.setText("🔔 Notifications (" + count + ")");
        if (count > 0) {
            btnNotificationBadge.setForeground(new Color(254, 240, 138)); // Yellow highlight
        } else {
            btnNotificationBadge.setForeground(Color.WHITE);
        }
    }

    private void onProfileUpdated() {
        lblWelcome.setText("Welcome back, " + currentStudent.getFullName() + "!");
        lblStudentInfo.setText(currentStudent.getBranch() + " (" + currentStudent.getYear() + ") | " +
                               currentStudent.getHostelName() + ", " + currentStudent.getHostelBlock() + ", Room " + currentStudent.getRoomNumber());
        sidebarPanel.removeAll();
        sidebarPanel.add(createSidebar());
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private void showChangePasswordDialog() {
        JDialog dlg = new JDialog(this, "Change Account Password", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Update Your Password");
        title.setFont(Utility.FONT_TITLE);
        title.setForeground(Utility.PRIMARY);
        p.add(title);
        p.add(Box.createVerticalStrut(15));

        JLabel l1 = new JLabel("Current Password *");
        JPasswordField pfCurrent = Utility.createPasswordField(15);
        JLabel l2 = new JLabel("New Password (min 6 chars) *");
        JPasswordField pfNew = Utility.createPasswordField(15);
        JLabel l3 = new JLabel("Confirm New Password *");
        JPasswordField pfConfirm = Utility.createPasswordField(15);

        p.add(l1);
        p.add(Box.createVerticalStrut(4));
        p.add(pfCurrent);
        p.add(Box.createVerticalStrut(10));
        p.add(l2);
        p.add(Box.createVerticalStrut(4));
        p.add(pfNew);
        p.add(Box.createVerticalStrut(10));
        p.add(l3);
        p.add(Box.createVerticalStrut(4));
        p.add(pfConfirm);
        p.add(Box.createVerticalStrut(20));

        JPanel bp = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bp.setOpaque(false);
        JButton btnCancel = Utility.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dlg.dispose());
        JButton btnSubmit = Utility.createPrimaryButton("Update Password");

        btnSubmit.addActionListener(e -> {
            char[] current = pfCurrent.getPassword();
            char[] newPwd = pfNew.getPassword();
            char[] confirm = pfConfirm.getPassword();

            if (current.length == 0 || newPwd.length == 0 || confirm.length == 0) {
                Utility.showError(dlg, "Please fill in all password fields.");
                return;
            }

            if (newPwd.length < 6) {
                Utility.showError(dlg, "New password must be at least 6 characters.");
                return;
            }

            if (!new String(newPwd).equals(new String(confirm))) {
                Utility.showError(dlg, "New password and Confirm Password do not match.");
                return;
            }

            // Verify current password
            String checkSql = "SELECT password_hash, password_salt FROM students WHERE student_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

                checkStmt.setString(1, currentStudent.getStudentId());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String hash = rs.getString("password_hash");
                        String salt = rs.getString("password_salt");

                        if (!PasswordUtil.verifyPassword(current, hash, salt)) {
                            Utility.showError(dlg, "Current password is incorrect.");
                            return;
                        }

                        // Hash new password
                        String newSalt = PasswordUtil.generateSalt();
                        String newHash = PasswordUtil.hashPassword(newPwd, newSalt);

                        String updateSql = "UPDATE students SET password_hash = ?, password_salt = ? WHERE student_id = ?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setString(1, newHash);
                            updateStmt.setString(2, newSalt);
                            updateStmt.setString(3, currentStudent.getStudentId());
                            updateStmt.executeUpdate();

                            Utility.showSuccess(dlg, "Password updated successfully!");
                            dlg.dispose();
                        }
                    }
                }

            } catch (SQLException ex) {
                ex.printStackTrace();
                Utility.showError(dlg, "Database error updating password: " + ex.getMessage());
            }
        });

        bp.add(btnCancel);
        bp.add(btnSubmit);
        p.add(bp);

        dlg.add(p);
        dlg.setVisible(true);
    }

    private void handleLogout() {
        boolean confirm = Utility.showConfirm(this, "Are you sure you want to log out of your student session?", "Confirm Logout");
        if (confirm) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}

