package hostelcomplaint;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Feedback Module supporting both Student feedback submission (for resolved complaints)
 * and Admin feedback inspection with ratings breakdown.
 */
public class FeedbackPanel extends JPanel {

    private boolean isAdminView;
    private Student currentStudent;
    private Admin currentAdmin;

    // Student UI Components
    private JComboBox<String> cmbResolvedComplaints;
    private int selectedRating = 5;
    private JButton[] starButtons = new JButton[5];
    private JTextArea txtFeedbackMessage;
    private JButton btnSubmitFeedback;

    // Admin UI Components
    private JTable feedbackTable;
    private DefaultTableModel feedbackTableModel;
    private JLabel lblAvgRating;
    private JLabel lblTotalFeedbacks;
    private JComboBox<String> cmbRatingFilter;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    /**
     * Constructor for Student view
     */
    public FeedbackPanel(Student student) {
        this.isAdminView = false;
        this.currentStudent = student;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initStudentView();
        loadEligibleComplaints();
    }

    /**
     * Constructor for Admin view
     */
    public FeedbackPanel(Admin admin) {
        this.isAdminView = true;
        this.currentAdmin = admin;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initAdminView();
        loadAdminFeedbackData();
    }

    // ==========================================
    // STUDENT VIEW IMPLEMENTATION
    // ==========================================

    private void initStudentView() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel card = Utility.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(680, 540));
        card.setBorder(new EmptyBorder(30, 35, 30, 35));

        JLabel lblTitle = new JLabel("Share Your Resolution Feedback");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Your feedback helps us monitor hostel service quality and improve promptness.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(25));

        // Resolved Complaint Dropdown
        JLabel lblSelect = new JLabel("Select Resolved Complaint *");
        lblSelect.setFont(Utility.FONT_BODY_BOLD);
        lblSelect.setForeground(Utility.TEXT_DARK);
        card.add(lblSelect);
        card.add(Box.createVerticalStrut(6));

        cmbResolvedComplaints = Utility.createComboBox(new String[]{"-- Select a Resolved Complaint --"});
        cmbResolvedComplaints.setMaximumSize(new Dimension(Short.MAX_VALUE, 38));
        card.add(cmbResolvedComplaints);
        card.add(Box.createVerticalStrut(20));

        // Star Rating Selector
        JLabel lblRating = new JLabel("Rate Resolution Quality (1 to 5 Stars) *");
        lblRating.setFont(Utility.FONT_BODY_BOLD);
        lblRating.setForeground(Utility.TEXT_DARK);
        card.add(lblRating);
        card.add(Box.createVerticalStrut(8));

        JPanel starPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        starPanel.setOpaque(false);

        for (int i = 0; i < 5; i++) {
            final int starIndex = i + 1;
            JButton starBtn = new JButton("★");
            starBtn.setFont(new Font("Segoe UI", Font.BOLD, 26));
            starBtn.setForeground(new Color(245, 158, 11)); // Gold
            starBtn.setFocusPainted(false);
            starBtn.setBorderPainted(false);
            starBtn.setContentAreaFilled(false);
            starBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            starBtn.addActionListener(e -> setStarRating(starIndex));
            starButtons[i] = starBtn;
            starPanel.add(starBtn);
        }
        card.add(starPanel);
        card.add(Box.createVerticalStrut(20));

        // Feedback Message Area
        JLabel lblComments = new JLabel("Feedback & Experience Comments *");
        lblComments.setFont(Utility.FONT_BODY_BOLD);
        lblComments.setForeground(Utility.TEXT_DARK);
        card.add(lblComments);
        card.add(Box.createVerticalStrut(6));

        txtFeedbackMessage = Utility.createTextArea(5, 20);
        JScrollPane scroll = new JScrollPane(txtFeedbackMessage);
        scroll.setMaximumSize(new Dimension(Short.MAX_VALUE, 120));
        card.add(scroll);
        card.add(Box.createVerticalStrut(25));

        // Submit Button
        btnSubmitFeedback = Utility.createPrimaryButton("Submit Feedback");
        btnSubmitFeedback.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSubmitFeedback.addActionListener(e -> handleStudentFeedbackSubmit());
        card.add(btnSubmitFeedback);

        container.add(card);
        add(container, BorderLayout.CENTER);
    }

    private void setStarRating(int rating) {
        this.selectedRating = rating;
        for (int i = 0; i < 5; i++) {
            if (i < rating) {
                starButtons[i].setForeground(new Color(245, 158, 11)); // Active Gold
            } else {
                starButtons[i].setForeground(new Color(203, 213, 225)); // Inactive grey
            }
        }
    }

    public void loadEligibleComplaints() {
        if (currentStudent == null) return;

        cmbResolvedComplaints.removeAllItems();
        cmbResolvedComplaints.addItem("-- Select a Resolved Complaint --");

        // Find complaints that are RESOLVED and DO NOT already have a feedback entry
        String sql = "SELECT c.complaint_id, c.title, c.category FROM complaints c " +
                     "LEFT JOIN feedback f ON c.complaint_id = f.complaint_id " +
                     "WHERE c.student_id = ? AND c.status = 'RESOLVED' AND f.feedback_id IS NULL " +
                     "ORDER BY c.updated_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, currentStudent.getStudentId());
            try (ResultSet rs = stmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    count++;
                    String id = rs.getString("complaint_id");
                    String title = rs.getString("title");
                    cmbResolvedComplaints.addItem(id + " - " + title);
                }
                if (count == 0) {
                    cmbResolvedComplaints.addItem("No pending resolved complaints awaiting feedback");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void handleStudentFeedbackSubmit() {
        String selected = (String) cmbResolvedComplaints.getSelectedItem();
        if (selected == null || !selected.contains(" - ")) {
            Utility.showError(this, "Please select an eligible resolved complaint from the list.");
            return;
        }

        String complaintId = selected.substring(0, selected.indexOf(" - ")).trim();
        String message = txtFeedbackMessage.getText().trim();

        if (message.isEmpty()) {
            Utility.showError(this, "Please enter your feedback comments.");
            txtFeedbackMessage.requestFocus();
            return;
        }

        if (message.length() < 5) {
            Utility.showError(this, "Feedback message must be at least 5 characters long.");
            txtFeedbackMessage.requestFocus();
            return;
        }

        String checkSql = "SELECT feedback_id FROM feedback WHERE complaint_id = ?";
        String insertSql = "INSERT INTO feedback (complaint_id, student_id, rating, feedback_message) VALUES (?, ?, ?, ?)";
        String notifSql = "INSERT INTO notifications (recipient_type, recipient_id, complaint_id, title, message) " +
                          "VALUES ('ADMIN', NULL, ?, 'New Student Feedback Received', ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, complaintId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    Utility.showError(this, "Feedback has already been submitted for this complaint.");
                    loadEligibleComplaints();
                    return;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement notifStmt = conn.prepareStatement(notifSql)) {

                insertStmt.setString(1, complaintId);
                insertStmt.setString(2, currentStudent.getStudentId());
                insertStmt.setInt(3, selectedRating);
                insertStmt.setString(4, message);
                insertStmt.executeUpdate();

                notifStmt.setString(1, complaintId);
                notifStmt.setString(2, "Student " + currentStudent.getFullName() + " gave " + selectedRating + " stars for complaint #" + complaintId);
                notifStmt.executeUpdate();

                Utility.showSuccess(this, "Thank you! Your feedback has been recorded successfully.");
                txtFeedbackMessage.setText("");
                setStarRating(5);
                loadEligibleComplaints();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database error saving feedback: " + e.getMessage());
        }
    }

    // ==========================================
    // ADMIN VIEW IMPLEMENTATION
    // ==========================================

    private void initAdminView() {
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(Utility.BG_LIGHT);
        mainContent.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Panel
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout());
        headerCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 85));

        JLabel lblTitle = new JLabel("Student Feedback & Service Ratings");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Review student satisfaction ratings and remarks submitted after grievance resolution.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        headerCard.add(lblTitle, BorderLayout.NORTH);
        headerCard.add(lblSub, BorderLayout.SOUTH);
        mainContent.add(headerCard);
        mainContent.add(Box.createVerticalStrut(20));

        // Statistics Overview Cards
        JPanel statsRow = new JPanel(new GridLayout(1, 2, 20, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Short.MAX_VALUE, 110));

        lblAvgRating = new JLabel("0.0 / 5.0");
        lblTotalFeedbacks = new JLabel("0");

        JPanel cardAvg = Utility.createStatCard("—", "Average Service Rating", "Based on resolved complaints", new Color(245, 158, 11));
        JPanel cardTotal = Utility.createStatCard("0", "Total Reviews Submitted", "Student feedback responses", Utility.ACCENT_BLUE);

        statsRow.add(cardAvg);
        statsRow.add(cardTotal);
        mainContent.add(statsRow);
        mainContent.add(Box.createVerticalStrut(20));

        // Filter Bar & Table Card
        JPanel tableCard = Utility.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 15));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterBar.setOpaque(false);

        JLabel lblFilter = new JLabel("Filter by Rating:");
        lblFilter.setFont(Utility.FONT_BODY_BOLD);
        lblFilter.setForeground(Utility.TEXT_DARK);

        String[] ratingOptions = {"All Ratings", "5 Stars ★★★★★", "4 Stars ★★★★☆", "3 Stars ★★★☆☆", "2 Stars ★★☆☆☆", "1 Star ★☆☆☆☆"};
        cmbRatingFilter = Utility.createComboBox(ratingOptions);
        cmbRatingFilter.setPreferredSize(new Dimension(180, 36));

        JButton btnRefresh = Utility.createSecondaryButton("Refresh Data");

        filterBar.add(lblFilter);
        filterBar.add(cmbRatingFilter);
        filterBar.add(btnRefresh);

        tableCard.add(filterBar, BorderLayout.NORTH);

        // Feedback Table
        String[] columns = {"ID", "Complaint ID", "Student Name", "Student ID", "Rating", "Comments / Message", "Submitted Date"};
        feedbackTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        feedbackTable = new JTable(feedbackTableModel);
        Utility.styleTable(feedbackTable);

        // Star rating cell renderer
        feedbackTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lbl.setForeground(new Color(217, 119, 6)); // Amber
                lbl.setHorizontalAlignment(JLabel.CENTER);
                return lbl;
            }
        });

        // Set column widths
        feedbackTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        feedbackTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        feedbackTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        feedbackTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        feedbackTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        feedbackTable.getColumnModel().getColumn(5).setPreferredWidth(260);
        feedbackTable.getColumnModel().getColumn(6).setPreferredWidth(150);

        JScrollPane tableScroll = new JScrollPane(feedbackTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        tableScroll.setPreferredSize(new Dimension(800, 300));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        mainContent.add(tableCard);

        JScrollPane overallScroll = new JScrollPane(mainContent);
        overallScroll.setBorder(null);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(overallScroll, BorderLayout.CENTER);

        // Listeners
        cmbRatingFilter.addActionListener(e -> loadAdminFeedbackData());
        btnRefresh.addActionListener(e -> loadAdminFeedbackData());
    }

    public void loadAdminFeedbackData() {
        if (!isAdminView) return;

        feedbackTableModel.setRowCount(0);

        int filterRating = cmbRatingFilter != null ? cmbRatingFilter.getSelectedIndex() : 0;
        // 0: All, 1: 5 stars, 2: 4 stars, 3: 3 stars, 4: 2 stars, 5: 1 star

        String sql = "SELECT f.feedback_id, f.complaint_id, s.full_name, f.student_id, f.rating, f.feedback_message, f.created_at " +
                     "FROM feedback f JOIN students s ON f.student_id = s.student_id ";

        if (filterRating > 0) {
            sql += "WHERE f.rating = ? ";
        }
        sql += "ORDER BY f.created_at DESC";

        int totalCount = 0;
        int ratingSum = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (filterRating > 0) {
                stmt.setInt(1, 6 - filterRating);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    totalCount++;
                    int r = rs.getInt("rating");
                    ratingSum += r;

                    StringBuilder stars = new StringBuilder();
                    for (int i = 0; i < 5; i++) {
                        stars.append(i < r ? "★" : "☆");
                    }

                    feedbackTableModel.addRow(new Object[]{
                        rs.getInt("feedback_id"),
                        rs.getString("complaint_id"),
                        rs.getString("full_name"),
                        rs.getString("student_id"),
                        stars.toString() + " (" + r + "/5)",
                        rs.getString("feedback_message"),
                        dateFormat.format(rs.getTimestamp("created_at"))
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

