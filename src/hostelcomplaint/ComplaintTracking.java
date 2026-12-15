package hostelcomplaint;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Dedicated Complaint Tracking System with visual progress timeline,
 * status history, resolution details, and evidence preview.
 */
public class ComplaintTracking extends JPanel {

    private Student currentStudent;
    private JTextField txtSearchId;
    private JButton btnTrack;
    private JComboBox<String> cmbQuickSelect;

    private JPanel detailsContainer;
    private JLabel lblComplaintId;
    private JLabel lblTitle;
    private JLabel lblCategory;
    private JLabel lblDate;
    private JLabel lblPriority;
    private JLabel lblStatusBadge;
    private JLabel lblBlockRoom;
    private JTextArea txtRemarks;
    private JTextArea txtResolution;
    private JLabel lblEvidenceThumbnail;
    private JPanel evidenceWrapper;

    private TimelineProgressPanel timelinePanel;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    public ComplaintTracking(Student student) {
        this.currentStudent = student;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);

        initComponents();
        loadStudentComplaintList();
    }

    private void initComponents() {
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(Utility.BG_LIGHT);
        mainContent.setBorder(new EmptyBorder(20, 25, 20, 25));

        // 1. Search & Filter Card
        JPanel searchCard = Utility.createCardPanel();
        searchCard.setLayout(new BorderLayout(15, 10));
        searchCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 110));

        JPanel searchHeader = new JPanel(new BorderLayout());
        searchHeader.setOpaque(false);
        JLabel lblSearchTitle = new JLabel("Live Complaint Tracker & Progress Timeline");
        lblSearchTitle.setFont(Utility.FONT_HEADER);
        lblSearchTitle.setForeground(Utility.PRIMARY);
        JLabel lblSearchSub = new JLabel("Enter your Complaint ID or choose from your submitted complaints to inspect live progress and warden remarks.");
        lblSearchSub.setFont(Utility.FONT_SMALL);
        lblSearchSub.setForeground(Utility.TEXT_MUTED);
        searchHeader.add(lblSearchTitle, BorderLayout.NORTH);
        searchHeader.add(lblSearchSub, BorderLayout.SOUTH);
        searchCard.add(searchHeader, BorderLayout.NORTH);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchControls.setOpaque(false);

        JLabel lblEnter = new JLabel("Complaint ID:");
        lblEnter.setFont(Utility.FONT_BODY_BOLD);

        txtSearchId = Utility.createTextField(15);
        btnTrack = Utility.createPrimaryButton("Track Complaint");

        JLabel lblOr = new JLabel("  — or Select: ");
        lblOr.setFont(Utility.FONT_BODY);
        lblOr.setForeground(Utility.TEXT_MUTED);

        cmbQuickSelect = Utility.createComboBox(new String[]{"-- Select Complaint --"});
        cmbQuickSelect.setPreferredSize(new Dimension(280, 36));

        searchControls.add(lblEnter);
        searchControls.add(txtSearchId);
        searchControls.add(btnTrack);
        searchControls.add(lblOr);
        searchControls.add(cmbQuickSelect);

        searchCard.add(searchControls, BorderLayout.CENTER);
        mainContent.add(searchCard);
        mainContent.add(Box.createVerticalStrut(20));

        // 2. Timeline Card
        JPanel timelineCard = Utility.createCardPanel();
        timelineCard.setLayout(new BorderLayout(0, 10));
        timelineCard.setMaximumSize(new Dimension(Short.MAX_VALUE, 130));

        JLabel lblTlTitle = new JLabel("Workflow Progress Stage");
        lblTlTitle.setFont(Utility.FONT_SUBTITLE);
        lblTlTitle.setForeground(Utility.PRIMARY);
        timelineCard.add(lblTlTitle, BorderLayout.NORTH);

        timelinePanel = new TimelineProgressPanel();
        timelineCard.add(timelinePanel, BorderLayout.CENTER);

        mainContent.add(timelineCard);
        mainContent.add(Box.createVerticalStrut(20));

        // 3. Details Container
        detailsContainer = Utility.createCardPanel();
        detailsContainer.setLayout(new GridBagLayout());
        detailsContainer.setMaximumSize(new Dimension(Short.MAX_VALUE, 460));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.weightx = 1.0;

        lblComplaintId = new JLabel("—");
        lblTitle = new JLabel("—");
        lblCategory = new JLabel("—");
        lblDate = new JLabel("—");
        lblPriority = new JLabel("—");
        lblStatusBadge = new JLabel("—");
        lblBlockRoom = new JLabel("—");

        txtRemarks = Utility.createTextArea(3, 20);
        txtRemarks.setEditable(false);
        txtRemarks.setBackground(new Color(248, 250, 252));

        txtResolution = Utility.createTextArea(3, 20);
        txtResolution.setEditable(false);
        txtResolution.setBackground(new Color(248, 250, 252));

        // Row 0: ID & Status
        gbc.gridx = 0; gbc.gridy = 0;
        detailsContainer.add(createFieldDisplay("Complaint ID", lblComplaintId), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        detailsContainer.add(createFieldDisplay("Current Status", lblStatusBadge), gbc);

        // Row 1: Title & Category
        gbc.gridx = 0; gbc.gridy = 1;
        detailsContainer.add(createFieldDisplay("Title", lblTitle), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        detailsContainer.add(createFieldDisplay("Category", lblCategory), gbc);

        // Row 2: Location & Priority
        gbc.gridx = 0; gbc.gridy = 2;
        detailsContainer.add(createFieldDisplay("Block & Room", lblBlockRoom), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        detailsContainer.add(createFieldDisplay("Priority Level", lblPriority), gbc);

        // Row 3: Submitted Date
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        detailsContainer.add(createFieldDisplay("Date Submitted", lblDate), gbc);
        gbc.gridwidth = 1;

        // Row 4: Admin Remarks & Resolution Details
        gbc.gridx = 0; gbc.gridy = 4;
        detailsContainer.add(createFieldDisplay("Warden / Admin Remarks", new JScrollPane(txtRemarks)), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        detailsContainer.add(createFieldDisplay("Resolution Description", new JScrollPane(txtResolution)), gbc);

        // Row 5: Evidence Image Thumbnail
        evidenceWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        evidenceWrapper.setOpaque(false);
        lblEvidenceThumbnail = new JLabel("No evidence image attached");
        lblEvidenceThumbnail.setFont(Utility.FONT_SMALL);
        lblEvidenceThumbnail.setForeground(Utility.TEXT_MUTED);
        evidenceWrapper.add(lblEvidenceThumbnail);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        detailsContainer.add(createFieldDisplay("Photographic Evidence", evidenceWrapper), gbc);
        gbc.gridwidth = 1;

        mainContent.add(detailsContainer);
        mainContent.add(Box.createVerticalStrut(20));

        // 4. Status History Card
        JPanel historyCard = Utility.createCardPanel();
        historyCard.setLayout(new BorderLayout(0, 10));

        JLabel lblHistTitle = new JLabel("Audit Log & Status Change History");
        lblHistTitle.setFont(Utility.FONT_SUBTITLE);
        lblHistTitle.setForeground(Utility.PRIMARY);
        historyCard.add(lblHistTitle, BorderLayout.NORTH);

        String[] cols = {"Stage / New Status", "Previous Status", "Remarks / Activity", "Updated By", "Date & Time"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        historyTable = new JTable(historyTableModel);
        Utility.styleTable(historyTable);
        historyTable.getColumnModel().getColumn(0).setCellRenderer(new Utility.BadgeCellRenderer());
        historyTable.getColumnModel().getColumn(1).setCellRenderer(new Utility.BadgeCellRenderer());

        JScrollPane histScroll = new JScrollPane(historyTable);
        histScroll.setPreferredSize(new Dimension(800, 160));
        histScroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        historyCard.add(histScroll, BorderLayout.CENTER);

        mainContent.add(historyCard);

        JScrollPane overallScroll = new JScrollPane(mainContent);
        overallScroll.setBorder(null);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(overallScroll, BorderLayout.CENTER);

        // Listeners
        btnTrack.addActionListener(e -> trackComplaint(txtSearchId.getText().trim()));
        cmbQuickSelect.addActionListener(e -> {
            String selected = (String) cmbQuickSelect.getSelectedItem();
            if (selected != null && selected.contains(" - ")) {
                String id = selected.substring(0, selected.indexOf(" - ")).trim();
                txtSearchId.setText(id);
                trackComplaint(id);
            }
        });
    }

    private JPanel createFieldDisplay(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Utility.FONT_SMALL_BOLD);
        l.setForeground(Utility.TEXT_MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public void loadStudentComplaintList() {
        cmbQuickSelect.removeAllItems();
        cmbQuickSelect.addItem("-- Select Complaint --");

        if (currentStudent == null) return;

        String sql = "SELECT complaint_id, title, status FROM complaints WHERE student_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, currentStudent.getStudentId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("complaint_id");
                    String title = rs.getString("title");
                    String status = rs.getString("status");
                    cmbQuickSelect.addItem(id + " - " + title + " (" + status + ")");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void trackComplaint(String complaintId) {
        if (complaintId == null || complaintId.isEmpty()) {
            Utility.showError(this, "Please enter a valid Complaint ID.");
            return;
        }

        String sql = "SELECT c.*, s.full_name FROM complaints c " +
                     "JOIN students s ON c.student_id = s.student_id " +
                     "WHERE c.complaint_id = ? AND c.student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, complaintId);
            stmt.setString(2, currentStudent.getStudentId());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    lblComplaintId.setText(rs.getString("complaint_id"));
                    lblComplaintId.setFont(Utility.FONT_BODY_BOLD);

                    lblTitle.setText(rs.getString("title"));
                    lblTitle.setFont(Utility.FONT_BODY_BOLD);

                    lblCategory.setText(rs.getString("category"));
                    lblCategory.setFont(Utility.FONT_BODY);

                    lblBlockRoom.setText(rs.getString("hostel_block") + " - Room " + rs.getString("room_number"));
                    lblBlockRoom.setFont(Utility.FONT_BODY);

                    String priority = rs.getString("priority");
                    lblPriority.setText(priority);
                    lblPriority.setFont(Utility.FONT_BODY_BOLD);

                    String status = rs.getString("status");
                    lblStatusBadge.setText(status);
                    lblStatusBadge.setFont(Utility.FONT_TITLE);
                    lblStatusBadge.setForeground(getStatusColor(status));

                    lblDate.setText(dateFormat.format(rs.getTimestamp("created_at")));
                    lblDate.setFont(Utility.FONT_BODY);

                    String remarks = rs.getString("admin_remarks");
                    txtRemarks.setText(remarks == null || remarks.isEmpty() ? "No remarks added yet." : remarks);

                    String resolution = rs.getString("resolution_details");
                    txtResolution.setText(resolution == null || resolution.isEmpty() ? "Complaint has not been resolved yet." : resolution);

                    // Update Timeline
                    timelinePanel.setStatus(status);

                    // Evidence image
                    String imgFile = rs.getString("evidence_image");
                    updateEvidencePreview(imgFile);

                    // Load Status History
                    loadStatusHistory(conn, complaintId);

                } else {
                    Utility.showError(this, "No complaint found with ID '" + complaintId + "' for your student account.\n" +
                                            "Please verify the ID or check the dropdown list.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error fetching complaint details: " + e.getMessage());
        }
    }

    private Color getStatusColor(String status) {
        if ("PENDING".equalsIgnoreCase(status)) return Utility.STATUS_PENDING;
        if ("UNDER REVIEW".equalsIgnoreCase(status)) return Utility.STATUS_UNDER_REVIEW;
        if ("IN PROGRESS".equalsIgnoreCase(status)) return Utility.STATUS_IN_PROGRESS;
        if ("RESOLVED".equalsIgnoreCase(status)) return Utility.STATUS_RESOLVED;
        if ("REJECTED".equalsIgnoreCase(status)) return Utility.STATUS_REJECTED;
        return Utility.TEXT_DARK;
    }

    private void updateEvidencePreview(String filename) {
        evidenceWrapper.removeAll();
        if (filename == null || filename.isEmpty()) {
            lblEvidenceThumbnail.setText("No evidence photograph attached to this grievance.");
            lblEvidenceThumbnail.setIcon(null);
            evidenceWrapper.add(lblEvidenceThumbnail);
        } else {
            File f = new File(DBConnection.getUploadsDir(), filename);
            if (f.exists()) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                Image scaled = icon.getImage().getScaledInstance(120, 80, Image.SCALE_SMOOTH);
                JLabel thumbLabel = new JLabel(new ImageIcon(scaled));
                thumbLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                thumbLabel.setToolTipText("Click to view full image in high resolution");
                thumbLabel.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR, 1));

                thumbLabel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        showFullImageDialog(f);
                    }
                });

                JLabel lblClickToView = new JLabel(" Click preview to view full image (" + filename + ")");
                lblClickToView.setFont(Utility.FONT_SMALL);
                lblClickToView.setForeground(Utility.ACCENT_BLUE);

                evidenceWrapper.add(thumbLabel);
                evidenceWrapper.add(lblClickToView);
            } else {
                lblEvidenceThumbnail.setText("Attached file not found on server (" + filename + ")");
                evidenceWrapper.add(lblEvidenceThumbnail);
            }
        }
        evidenceWrapper.revalidate();
        evidenceWrapper.repaint();
    }

    private void showFullImageDialog(File file) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Evidence Image Preview", true);
        dlg.setSize(750, 600);
        dlg.setLocationRelativeTo(this);

        ImageIcon rawIcon = new ImageIcon(file.getAbsolutePath());
        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(JLabel.CENTER);

        // Scale preserving aspect ratio if too large
        int maxW = 700;
        int maxH = 500;
        int imgW = rawIcon.getIconWidth();
        int imgH = rawIcon.getIconHeight();
        if (imgW > maxW || imgH > maxH) {
            float ratio = Math.min((float) maxW / imgW, (float) maxH / imgH);
            Image scaled = rawIcon.getImage().getScaledInstance((int) (imgW * ratio), (int) (imgH * ratio), Image.SCALE_SMOOTH);
            imgLabel.setIcon(new ImageIcon(scaled));
        } else {
            imgLabel.setIcon(rawIcon);
        }

        dlg.add(new JScrollPane(imgLabel), BorderLayout.CENTER);
        JButton btnClose = Utility.createSecondaryButton("Close Window");
        btnClose.addActionListener(e -> dlg.dispose());
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnl.add(btnClose);
        dlg.add(pnl, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void loadStatusHistory(Connection conn, String complaintId) throws SQLException {
        historyTableModel.setRowCount(0);
        String sql = "SELECT new_status, old_status, remarks, updated_by, updated_at " +
                     "FROM complaint_status_history WHERE complaint_id = ? ORDER BY updated_at ASC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, complaintId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String newStatus = rs.getString("new_status");
                    String oldStatus = rs.getString("old_status") == null ? "None" : rs.getString("old_status");
                    String remarks = rs.getString("remarks") == null ? "-" : rs.getString("remarks");
                    String updatedBy = rs.getString("updated_by");
                    String dateStr = dateFormat.format(rs.getTimestamp("updated_at"));

                    historyTableModel.addRow(new Object[]{newStatus, oldStatus, remarks, updatedBy, dateStr});
                }
            }
        }
    }

    /**
     * Custom component rendering a modern step progress timeline:
     * Complaint Submitted -> Under Review -> In Progress -> Resolved (or Rejected)
     */
    public static class TimelineProgressPanel extends JPanel {
        private String currentStatus = "PENDING";

        private final String[] steps = {"Submitted", "Under Review", "In Progress", "Resolution"};

        public TimelineProgressPanel() {
            setPreferredSize(new Dimension(700, 70));
            setOpaque(false);
        }

        public void setStatus(String status) {
            this.currentStatus = status == null ? "PENDING" : status.toUpperCase();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int numSteps = steps.length;
            int margin = 60;
            int stepSpacing = (width - 2 * margin) / (numSteps - 1);
            int circleRadius = 14;
            int centerY = 24;

            int activeStage = 0; // 0: Submitted, 1: Under Review, 2: In Progress, 3: Resolved/Rejected
            boolean isRejected = currentStatus.equals("REJECTED");

            if (currentStatus.equals("UNDER REVIEW")) {
                activeStage = 1;
            } else if (currentStatus.equals("IN PROGRESS")) {
                activeStage = 2;
            } else if (currentStatus.equals("RESOLVED") || isRejected) {
                activeStage = 3;
            }

            // Draw connecting lines
            for (int i = 0; i < numSteps - 1; i++) {
                int x1 = margin + i * stepSpacing;
                int x2 = margin + (i + 1) * stepSpacing;

                if (i < activeStage) {
                    g2.setColor(isRejected && i == numSteps - 2 ? Utility.STATUS_REJECTED : Utility.STATUS_RESOLVED);
                    g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                } else {
                    g2.setColor(new Color(226, 232, 240));
                    g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                }
                g2.drawLine(x1, centerY, x2, centerY);
            }

            // Draw step circles and labels
            for (int i = 0; i < numSteps; i++) {
                int x = margin + i * stepSpacing;
                boolean isCompleted = i < activeStage;
                boolean isCurrent = i == activeStage;

                Color nodeColor;
                if (isCurrent) {
                    nodeColor = isRejected ? Utility.STATUS_REJECTED : (i == 3 ? Utility.STATUS_RESOLVED : Utility.ACCENT_BLUE);
                } else if (isCompleted) {
                    nodeColor = Utility.STATUS_RESOLVED;
                } else {
                    nodeColor = new Color(203, 213, 225);
                }

                // Circle fill
                g2.setColor(nodeColor);
                g2.fill(new Ellipse2D.Float(x - circleRadius, centerY - circleRadius, circleRadius * 2, circleRadius * 2));

                // Center icon / tick
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                String icon = isCompleted ? "✓" : String.valueOf(i + 1);
                if (isCurrent && isRejected && i == 3) {
                    icon = "✕";
                }
                int strW = fm.stringWidth(icon);
                g2.drawString(icon, x - (strW / 2), centerY + (fm.getAscent() / 2) - 2);

                // Label
                String stepText = steps[i];
                if (i == 3) {
                    stepText = isRejected ? "Rejected" : (activeStage == 3 ? "Resolved" : "Resolved");
                }
                g2.setFont(isCurrent ? Utility.FONT_BODY_BOLD : Utility.FONT_SMALL);
                g2.setColor(isCurrent ? Utility.TEXT_DARK : Utility.TEXT_MUTED);
                FontMetrics lfm = g2.getFontMetrics();
                int lWidth = lfm.stringWidth(stepText);
                g2.drawString(stepText, x - (lWidth / 2), centerY + circleRadius + 18);
            }

            g2.dispose();
        }
    }
}

