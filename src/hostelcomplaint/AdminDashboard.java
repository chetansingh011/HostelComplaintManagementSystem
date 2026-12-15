package hostelcomplaint;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Hostel Warden / Admin Dashboard Window.
 * Features 7 metric cards, visual complaint analytics chart, student management,
 * multi-stage complaint dispatching, audit reports, feedback review, and password security.
 */
public class AdminDashboard extends JFrame {

    private Admin currentAdmin;

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    // Sub-modules
    private JPanel overviewPanel;
    private StudentManagement studentManagementPanel;
    private ComplaintManagement complaintManagementPanel;
    private ReportPanel reportPanel;
    private FeedbackPanel feedbackPanel;
    private NotificationPanel notificationPanel;

    // Top bar elements
    private JButton btnNotificationBadge;

    // Stat counts
    private int countStudents = 0;
    private int countTotal = 0;
    private int countPending = 0;
    private int countUnderReview = 0;
    private int countInProgress = 0;
    private int countResolved = 0;
    private int countRejected = 0;

    private ComplaintAnalyticsChart chartPanel;
    private JTable recentComplaintsTable;
    private DefaultTableModel recentTableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    public AdminDashboard(Admin admin) {
        this.currentAdmin = admin;
        setTitle("Hostel Complaint Management System - Warden Administration (" + admin.getFullName() + ")");
        setSize(1280, 820);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
        loadAdminStats();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // 1. Top Navigation Bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // 2. Left Sidebar Navigation
        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        // 3. Center Card Layout Panel
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Utility.BG_LIGHT);

        overviewPanel = createOverviewPanel();
        studentManagementPanel = new StudentManagement(currentAdmin);
        complaintManagementPanel = new ComplaintManagement(currentAdmin);
        reportPanel = new ReportPanel(currentAdmin);
        feedbackPanel = new FeedbackPanel(currentAdmin);
        notificationPanel = new NotificationPanel(currentAdmin, this::updateUnreadBadge);

        mainContentPanel.add(overviewPanel, "DASHBOARD");
        mainContentPanel.add(studentManagementPanel, "STUDENTS");
        mainContentPanel.add(complaintManagementPanel, "COMPLAINTS");
        mainContentPanel.add(reportPanel, "REPORTS");
        mainContentPanel.add(feedbackPanel, "FEEDBACK");
        mainContentPanel.add(notificationPanel, "NOTIFICATIONS");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Utility.PRIMARY_DARK);
        topBar.setPreferredSize(new Dimension(1280, 60));
        topBar.setBorder(new EmptyBorder(10, 25, 10, 25));

        JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftBrand.setOpaque(false);

        JLabel lblLogo = new JLabel("HCMS");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(Utility.ACCENT);

        JLabel lblTag = new JLabel("|  Warden Administration Console  —  \"Your Complaint, Our Responsibility\"");
        lblTag.setFont(Utility.FONT_SMALL);
        lblTag.setForeground(new Color(203, 213, 225));

        leftBrand.add(lblLogo);
        leftBrand.add(lblTag);
        topBar.add(leftBrand, BorderLayout.WEST);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightInfo.setOpaque(false);

        btnNotificationBadge = Utility.createCustomButton("🔔 Admin Alerts (0)", new Color(51, 65, 85), Color.WHITE, Utility.PRIMARY_LIGHT);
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
        sidebar.setBackground(Utility.PRIMARY);
        sidebar.setPreferredSize(new Dimension(240, 700));
        sidebar.setBorder(new EmptyBorder(20, 12, 20, 12));

        // Warden Profile Badge
        JPanel userBadge = new JPanel();
        userBadge.setLayout(new BoxLayout(userBadge, BoxLayout.Y_AXIS));
        userBadge.setOpaque(false);
        userBadge.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel lblName = new JLabel(currentAdmin.getFullName());
        lblName.setFont(Utility.FONT_SUBTITLE);
        lblName.setForeground(Color.WHITE);

        JLabel lblRole = new JLabel("Role: " + currentAdmin.getRole());
        lblRole.setFont(Utility.FONT_SMALL);
        lblRole.setForeground(Utility.ACCENT);

        JLabel lblEmail = new JLabel(currentAdmin.getEmail());
        lblEmail.setFont(Utility.FONT_SMALL);
        lblEmail.setForeground(new Color(148, 163, 184));

        userBadge.add(lblName);
        userBadge.add(Box.createVerticalStrut(3));
        userBadge.add(lblRole);
        userBadge.add(Box.createVerticalStrut(2));
        userBadge.add(lblEmail);

        sidebar.add(userBadge);
        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(15));

        // Navigation Items
        sidebar.add(createSidebarBtn("📊  Dashboard", "DASHBOARD", null));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("👥  Manage Students", "STUDENTS", null));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("📋  All Complaints", "COMPLAINTS", "All"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("⏳  Pending Complaints", "COMPLAINTS", "PENDING"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("⚙️  In Progress", "COMPLAINTS", "IN PROGRESS"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("✅  Resolved Complaints", "COMPLAINTS", "RESOLVED"));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("📈  Complaint Reports", "REPORTS", null));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("⭐  Student Feedback", "FEEDBACK", null));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createSidebarBtn("🔔  Admin Alerts", "NOTIFICATIONS", null));
        sidebar.add(Box.createVerticalStrut(6));

        JButton btnChangePwd = createSidebarBtn("🔑  Change Password", null, null);
        btnChangePwd.addActionListener(e -> showChangePasswordDialog());
        sidebar.add(btnChangePwd);

        sidebar.add(Box.createVerticalGlue());

        JButton btnLogout = createSidebarBtn("🚪  Logout", null, null);
        btnLogout.setForeground(new Color(248, 113, 113));
        btnLogout.addActionListener(e -> handleLogout());
        sidebar.add(btnLogout);

        return sidebar;
    }

    private JButton createSidebarBtn(String text, String cardName, String statusFilter) {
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
        btn.setMaximumSize(new Dimension(220, 38));
        btn.setPreferredSize(new Dimension(220, 38));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));

        if (cardName != null) {
            btn.addActionListener(e -> {
                showView(cardName);
                if (statusFilter != null && complaintManagementPanel != null) {
                    complaintManagementPanel.setStatusFilter(statusFilter);
                }
            });
        }
        return btn;
    }

    private void showView(String cardName) {
        cardLayout.show(mainContentPanel, cardName);
        if ("DASHBOARD".equals(cardName)) {
            loadAdminStats();
        } else if ("STUDENTS".equals(cardName)) {
            studentManagementPanel.loadStudents();
        } else if ("COMPLAINTS".equals(cardName)) {
            complaintManagementPanel.loadComplaints();
        } else if ("REPORTS".equals(cardName)) {
            reportPanel.generateReport();
        } else if ("FEEDBACK".equals(cardName)) {
            feedbackPanel.loadAdminFeedbackData();
        } else if ("NOTIFICATIONS".equals(cardName)) {
            notificationPanel.loadNotifications();
        }
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Utility.BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 1. Header Welcome Card
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout());
        headerCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 85));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblTitle = new JLabel("Hostel Maintenance Executive Dashboard");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Logged in as Chief Warden: " + currentAdmin.getFullName() + " | Comprehensive system telemetry and workload status.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        titlePanel.add(lblTitle, BorderLayout.NORTH);
        titlePanel.add(lblSub, BorderLayout.SOUTH);
        headerCard.add(titlePanel, BorderLayout.WEST);

        JButton btnManageComplaints = Utility.createPrimaryButton("Process Grievances");
        btnManageComplaints.addActionListener(e -> showView("COMPLAINTS"));
        headerCard.add(btnManageComplaints, BorderLayout.EAST);

        panel.add(headerCard);
        panel.add(Box.createVerticalStrut(20));

        // 2. 7 Statistics Cards (Top Row: 4 cards, Bottom Row: 3 cards)
        JPanel statsRow1 = new JPanel(new GridLayout(1, 4, 15, 0));
        statsRow1.setOpaque(false);
        statsRow1.setMaximumSize(new Dimension(Short.MAX_VALUE, 105));

        JPanel statsRow2 = new JPanel(new GridLayout(1, 3, 15, 0));
        statsRow2.setOpaque(false);
        statsRow2.setMaximumSize(new Dimension(Short.MAX_VALUE, 105));

        panel.add(statsRow1);
        panel.add(Box.createVerticalStrut(12));
        panel.add(statsRow2);
        panel.add(Box.createVerticalStrut(20));

        // 3. Analytics Chart + Recent Table Split Panel
        JPanel analyticsSplit = new JPanel(new GridLayout(1, 2, 20, 0));
        analyticsSplit.setOpaque(false);
        analyticsSplit.setMaximumSize(new Dimension(Short.MAX_VALUE, 340));

        // Chart Card
        JPanel chartCard = Utility.createCardPanel();
        chartCard.setLayout(new BorderLayout(0, 10));

        JLabel lblChartTitle = new JLabel("Grievances Distribution by Category");
        lblChartTitle.setFont(Utility.FONT_SUBTITLE);
        lblChartTitle.setForeground(Utility.PRIMARY);
        chartCard.add(lblChartTitle, BorderLayout.NORTH);

        chartPanel = new ComplaintAnalyticsChart();
        chartCard.add(chartPanel, BorderLayout.CENTER);
        analyticsSplit.add(chartCard);

        // Recent Complaints Card
        JPanel recentCard = Utility.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 10));

        JLabel lblRecentTitle = new JLabel("Recent Inflow of Grievances");
        lblRecentTitle.setFont(Utility.FONT_SUBTITLE);
        lblRecentTitle.setForeground(Utility.PRIMARY);
        recentCard.add(lblRecentTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Student", "Category", "Priority", "Status"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        recentComplaintsTable = new JTable(recentTableModel);
        Utility.styleTable(recentComplaintsTable);
        recentComplaintsTable.getColumnModel().getColumn(3).setCellRenderer(new Utility.BadgeCellRenderer());
        recentComplaintsTable.getColumnModel().getColumn(4).setCellRenderer(new Utility.BadgeCellRenderer());

        recentComplaintsTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        recentComplaintsTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        recentComplaintsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        recentComplaintsTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        recentComplaintsTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane recentScroll = new JScrollPane(recentComplaintsTable);
        recentScroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        recentCard.add(recentScroll, BorderLayout.CENTER);
        analyticsSplit.add(recentCard);

        panel.add(analyticsSplit);

        JScrollPane overallScroll = new JScrollPane(panel);
        overallScroll.setBorder(null);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);
        return panel;
    }

    public void loadAdminStats() {
        String studentCountSql = "SELECT COUNT(*) FROM students";
        String compStatsSql = "SELECT " +
                              "COUNT(*) as total, " +
                              "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending, " +
                              "SUM(CASE WHEN status = 'UNDER REVIEW' THEN 1 ELSE 0 END) as under_review, " +
                              "SUM(CASE WHEN status = 'IN PROGRESS' THEN 1 ELSE 0 END) as in_progress, " +
                              "SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved, " +
                              "SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) as rejected " +
                              "FROM complaints";

        String categoryBreakdownSql = "SELECT category, COUNT(*) as cnt FROM complaints GROUP BY category ORDER BY cnt DESC LIMIT 6";
        String recentSql = "SELECT c.complaint_id, s.full_name, c.category, c.priority, c.status " +
                           "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
                           "ORDER BY c.created_at DESC LIMIT 6";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stuStmt = conn.prepareStatement(studentCountSql);
             PreparedStatement compStmt = conn.prepareStatement(compStatsSql);
             PreparedStatement catStmt = conn.prepareStatement(categoryBreakdownSql);
             PreparedStatement recStmt = conn.prepareStatement(recentSql)) {

            try (ResultSet rs = stuStmt.executeQuery()) {
                if (rs.next()) countStudents = rs.getInt(1);
            }

            try (ResultSet rs = compStmt.executeQuery()) {
                if (rs.next()) {
                    countTotal = rs.getInt("total");
                    countPending = rs.getInt("pending");
                    countUnderReview = rs.getInt("under_review");
                    countInProgress = rs.getInt("in_progress");
                    countResolved = rs.getInt("resolved");
                    countRejected = rs.getInt("rejected");
                }
            }

            // Update 7 Cards
            updateStatRows();

            // Update Category Chart
            Map<String, Integer> catData = new HashMap<>();
            try (ResultSet rs = catStmt.executeQuery()) {
                while (rs.next()) {
                    catData.put(rs.getString("category"), rs.getInt("cnt"));
                }
            }
            if (chartPanel != null) {
                chartPanel.setData(catData);
            }

            // Update Recent Inflow Table
            recentTableModel.setRowCount(0);
            try (ResultSet rs = recStmt.executeQuery()) {
                while (rs.next()) {
                    recentTableModel.addRow(new Object[]{
                        rs.getString("complaint_id"),
                        rs.getString("full_name"),
                        rs.getString("category"),
                        rs.getString("priority"),
                        rs.getString("status")
                    });
                }
            }

            updateUnreadBadge();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateStatRows() {
        Component[] comps = overviewPanel.getComponents();
        for (Component c : comps) {
            if (c instanceof JPanel && ((JPanel) c).getLayout() instanceof GridLayout) {
                JPanel row = (JPanel) c;
                GridLayout gl = (GridLayout) row.getLayout();
                if (gl.getColumns() == 4) {
                    row.removeAll();
                    row.add(Utility.createStatCard(String.valueOf(countStudents), "Registered Residents", "Active student accounts", Utility.ACCENT));
                    row.add(Utility.createStatCard(String.valueOf(countTotal), "Total Complaints", "Cumulative lodged grievances", Utility.PRIMARY));
                    row.add(Utility.createStatCard(String.valueOf(countPending), "Pending Action", "Awaiting initial review", Utility.STATUS_PENDING));
                    row.add(Utility.createStatCard(String.valueOf(countUnderReview), "Under Review", "Investigating on-site", Utility.STATUS_UNDER_REVIEW));
                    row.revalidate();
                    row.repaint();
                } else if (gl.getColumns() == 3) {
                    row.removeAll();
                    row.add(Utility.createStatCard(String.valueOf(countInProgress), "In Progress", "Dispatched to repair teams", Utility.STATUS_IN_PROGRESS));
                    row.add(Utility.createStatCard(String.valueOf(countResolved), "Resolved", "Repaired & verified", Utility.STATUS_RESOLVED));
                    row.add(Utility.createStatCard(String.valueOf(countRejected), "Rejected", "Non-actionable / duplicates", Utility.STATUS_REJECTED));
                    row.revalidate();
                    row.repaint();
                }
            }
        }
    }

    private void updateUnreadBadge() {
        int count = NotificationPanel.getUnreadCount("ADMIN", null);
        btnNotificationBadge.setText("🔔 Admin Alerts (" + count + ")");
        if (count > 0) {
            btnNotificationBadge.setForeground(new Color(254, 240, 138)); // Amber/Yellow
        } else {
            btnNotificationBadge.setForeground(Color.WHITE);
        }
    }

    private void showChangePasswordDialog() {
        JDialog dlg = new JDialog(this, "Change Admin Password", true);
        dlg.setSize(420, 360);
        dlg.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Update Warden Password");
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
                Utility.showError(dlg, "Please fill in all fields.");
                return;
            }

            if (newPwd.length < 6) {
                Utility.showError(dlg, "New password must be at least 6 characters.");
                return;
            }

            if (!new String(newPwd).equals(new String(confirm))) {
                Utility.showError(dlg, "Passwords do not match.");
                return;
            }

            String checkSql = "SELECT password_hash, password_salt FROM admins WHERE admin_id = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

                checkStmt.setInt(1, currentAdmin.getAdminId());
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String hash = rs.getString("password_hash");
                        String salt = rs.getString("password_salt");

                        if (!PasswordUtil.verifyPassword(current, hash, salt)) {
                            Utility.showError(dlg, "Current password is incorrect.");
                            return;
                        }

                        String newSalt = PasswordUtil.generateSalt();
                        String newHash = PasswordUtil.hashPassword(newPwd, newSalt);

                        String updateSql = "UPDATE admins SET password_hash = ?, password_salt = ? WHERE admin_id = ?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                            updateStmt.setString(1, newHash);
                            updateStmt.setString(2, newSalt);
                            updateStmt.setInt(3, currentAdmin.getAdminId());
                            updateStmt.executeUpdate();

                            Utility.showSuccess(dlg, "Admin password updated successfully!");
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
        boolean confirm = Utility.showConfirm(this, "Are you sure you want to log out of the Warden Administration Console?", "Confirm Logout");
        if (confirm) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    /**
     * Custom Java 2D Graphics panel rendering a clean horizontal bar chart for category distribution.
     */
    public static class ComplaintAnalyticsChart extends JPanel {
        private Map<String, Integer> categoryData = new HashMap<>();
        private final Color[] barColors = {
            new Color(13, 148, 136),  // Teal
            new Color(2, 132, 199),   // Blue
            new Color(217, 119, 6),   // Amber
            new Color(124, 58, 237),  // Purple
            new Color(22, 163, 74),   // Green
            new Color(220, 38, 38)    // Red
        };

        public ComplaintAnalyticsChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 260));
        }

        public void setData(Map<String, Integer> data) {
            this.categoryData = data != null ? data : new HashMap<>();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (categoryData.isEmpty()) {
                g2.setFont(Utility.FONT_BODY);
                g2.setColor(Utility.TEXT_MUTED);
                g2.drawString("No complaint records currently available for charting.", 30, h / 2);
                g2.dispose();
                return;
            }

            int maxVal = 1;
            for (int val : categoryData.values()) {
                if (val > maxVal) maxVal = val;
            }

            int startY = 20;
            int barHeight = 22;
            int gap = 16;
            int labelWidth = 140;
            int maxBarWidth = w - labelWidth - 65;

            int colorIdx = 0;
            for (Map.Entry<String, Integer> entry : categoryData.entrySet()) {
                String catName = entry.getKey();
                int count = entry.getValue();

                // Draw Label
                g2.setFont(Utility.FONT_SMALL_BOLD);
                g2.setColor(Utility.TEXT_DARK);
                String displayLabel = catName.length() > 20 ? catName.substring(0, 18) + ".." : catName;
                g2.drawString(displayLabel, 10, startY + 16);

                // Calculate Bar Width
                int barWidth = Math.max(10, (int) (((double) count / maxVal) * maxBarWidth));

                // Draw Bar
                g2.setColor(barColors[colorIdx % barColors.length]);
                g2.fill(new RoundRectangle2D.Float(labelWidth, startY, barWidth, barHeight, 8, 8));

                // Draw Count Text
                g2.setColor(Utility.TEXT_DARK);
                g2.setFont(Utility.FONT_SMALL_BOLD);
                g2.drawString(String.valueOf(count), labelWidth + barWidth + 8, startY + 16);

                startY += (barHeight + gap);
                colorIdx++;
            }

            g2.dispose();
        }
    }
}

