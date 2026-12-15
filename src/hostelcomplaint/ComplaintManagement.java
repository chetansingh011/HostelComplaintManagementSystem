package hostelcomplaint;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
 * Complaint Management Module for Warden/Admin and Student Complaint Listing.
 * Handles searching, filtering, status transitions, resolution documentation,
 * and automatic student notification triggers.
 */
public class ComplaintManagement extends JPanel {

    private boolean isAdmin;
    private Admin currentAdmin;
    private Student currentStudent;
    private String presetStatusFilter = "All";

    private JTextField txtSearch;
    private JComboBox<String> cmbCategoryFilter;
    private JComboBox<String> cmbStatusFilter;
    private JButton btnSearch;
    private JButton btnReset;
    private JButton btnProcess;
    private JButton btnTrackOrFeedback;

    private JTable complaintsTable;
    private DefaultTableModel tableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    /**
     * Admin Constructor
     */
    public ComplaintManagement(Admin admin) {
        this.isAdmin = true;
        this.currentAdmin = admin;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initComponents();
        loadComplaints();
    }

    /**
     * Student Constructor (My Complaints)
     */
    public ComplaintManagement(Student student) {
        this.isAdmin = false;
        this.currentStudent = student;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initComponents();
        loadComplaints();
    }

    private void initComponents() {
        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Card
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel(isAdmin ? "All Hostel Complaints & Grievances" : "My Lodged Complaints");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel(isAdmin ?
            "Inspect student grievances, assign priorities, update investigation stages, and document resolutions." :
            "Review all grievances submitted by your account, check status updates, and provide feedback upon resolution.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        headerCard.add(lblTitle, BorderLayout.NORTH);
        headerCard.add(lblSub, BorderLayout.SOUTH);
        container.add(headerCard, BorderLayout.NORTH);

        // Center Content Card (Filter Bar + Table + Action Bar)
        JPanel tableCard = Utility.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 15));

        // Filters Toolbar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterBar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(Utility.FONT_BODY_BOLD);
        txtSearch = Utility.createTextField(14);
        txtSearch.setToolTipText("Search by Complaint ID, Title, or Student ID");

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(Utility.FONT_BODY_BOLD);
        String[] cats = new String[Utility.COMPLAINT_CATEGORIES.length + 1];
        cats[0] = "All Categories";
        System.arraycopy(Utility.COMPLAINT_CATEGORIES, 0, cats, 1, Utility.COMPLAINT_CATEGORIES.length);
        cmbCategoryFilter = Utility.createComboBox(cats);

        JLabel lblStat = new JLabel("Status:");
        lblStat.setFont(Utility.FONT_BODY_BOLD);
        String[] stats = {"All Statuses", "PENDING", "UNDER REVIEW", "IN PROGRESS", "RESOLVED", "REJECTED"};
        cmbStatusFilter = Utility.createComboBox(stats);

        btnSearch = Utility.createPrimaryButton("Search");
        btnReset = Utility.createSecondaryButton("Reset Filters");

        filterBar.add(lblSearch);
        filterBar.add(txtSearch);
        filterBar.add(lblCat);
        filterBar.add(cmbCategoryFilter);
        filterBar.add(lblStat);
        filterBar.add(cmbStatusFilter);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);

        tableCard.add(filterBar, BorderLayout.NORTH);

        // Complaints Table
        String[] columns = {"Complaint ID", "Student Name", "Student ID", "Category", "Title", "Block", "Room", "Priority", "Status", "Lodged On"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        complaintsTable = new JTable(tableModel);
        Utility.styleTable(complaintsTable);

        // Badge renderers for Priority and Status
        complaintsTable.getColumnModel().getColumn(7).setCellRenderer(new Utility.BadgeCellRenderer());
        complaintsTable.getColumnModel().getColumn(8).setCellRenderer(new Utility.BadgeCellRenderer());

        complaintsTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        complaintsTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        complaintsTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        complaintsTable.getColumnModel().getColumn(3).setPreferredWidth(150);
        complaintsTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        complaintsTable.getColumnModel().getColumn(5).setPreferredWidth(70);
        complaintsTable.getColumnModel().getColumn(6).setPreferredWidth(60);
        complaintsTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        complaintsTable.getColumnModel().getColumn(8).setPreferredWidth(110);
        complaintsTable.getColumnModel().getColumn(9).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottomBar.setOpaque(false);

        if (isAdmin) {
            btnProcess = Utility.createPrimaryButton("View & Process Complaint");
            bottomBar.add(btnProcess);
            btnProcess.addActionListener(e -> processSelectedComplaint());
        } else {
            btnTrackOrFeedback = Utility.createPrimaryButton("View Details & Evidence");
            bottomBar.add(btnTrackOrFeedback);
            btnTrackOrFeedback.addActionListener(e -> viewStudentComplaintDetails());
        }

        tableCard.add(bottomBar, BorderLayout.SOUTH);
        container.add(tableCard, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);

        // Double-click table row opens details dialog
        complaintsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (isAdmin) {
                        processSelectedComplaint();
                    } else {
                        viewStudentComplaintDetails();
                    }
                }
            }
        });

        // Filter events
        btnSearch.addActionListener(e -> loadComplaints());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbCategoryFilter.setSelectedIndex(0);
            cmbStatusFilter.setSelectedIndex(0);
            presetStatusFilter = "All";
            loadComplaints();
        });
        cmbCategoryFilter.addActionListener(e -> loadComplaints());
        cmbStatusFilter.addActionListener(e -> {
            presetStatusFilter = "All";
            loadComplaints();
        });
    }

    public void setStatusFilter(String status) {
        this.presetStatusFilter = status;
        if (cmbStatusFilter != null) {
            for (int i = 0; i < cmbStatusFilter.getItemCount(); i++) {
                if (cmbStatusFilter.getItemAt(i).equalsIgnoreCase(status)) {
                    cmbStatusFilter.setSelectedIndex(i);
                    return;
                }
            }
        }
        loadComplaints();
    }

    public void loadComplaints() {
        tableModel.setRowCount(0);

        String search = txtSearch.getText().trim();
        String cat = (String) cmbCategoryFilter.getSelectedItem();
        String stat = (String) cmbStatusFilter.getSelectedItem();

        if (presetStatusFilter != null && !presetStatusFilter.equalsIgnoreCase("All")) {
            stat = presetStatusFilter;
        }

        StringBuilder sql = new StringBuilder(
            "SELECT c.complaint_id, s.full_name, c.student_id, c.category, c.title, " +
            "c.hostel_block, c.room_number, c.priority, c.status, c.created_at " +
            "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
            "WHERE 1=1 "
        );

        if (!isAdmin && currentStudent != null) {
            sql.append("AND c.student_id = ? ");
        }

        if (!search.isEmpty()) {
            sql.append("AND (c.complaint_id LIKE ? OR c.title LIKE ? OR c.student_id LIKE ? OR s.full_name LIKE ?) ");
        }

        if (cat != null && !cat.equals("All Categories")) {
            sql.append("AND c.category = ? ");
        }

        if (stat != null && !stat.equals("All Statuses") && !stat.equalsIgnoreCase("All")) {
            sql.append("AND c.status = ? ");
        }

        sql.append("ORDER BY c.created_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (!isAdmin && currentStudent != null) {
                stmt.setString(idx++, currentStudent.getStudentId());
            }

            if (!search.isEmpty()) {
                String term = "%" + search + "%";
                stmt.setString(idx++, term);
                stmt.setString(idx++, term);
                stmt.setString(idx++, term);
                stmt.setString(idx++, term);
            }

            if (cat != null && !cat.equals("All Categories")) {
                stmt.setString(idx++, cat);
            }

            if (stat != null && !stat.equals("All Statuses") && !stat.equalsIgnoreCase("All")) {
                stmt.setString(idx++, stat);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getString("complaint_id"),
                        rs.getString("full_name"),
                        rs.getString("student_id"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getString("hostel_block"),
                        rs.getString("room_number"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        dateFormat.format(rs.getTimestamp("created_at"))
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database error loading complaints: " + e.getMessage());
        }
    }

    /**
     * Admin Action: View full complaint details, image preview, update status, remarks, and mandatory resolution.
     */
    private void processSelectedComplaint() {
        int row = complaintsTable.getSelectedRow();
        if (row == -1) {
            Utility.showWarning(this, "Please select a complaint to process.");
            return;
        }

        String complaintId = (String) tableModel.getValueAt(row, 0);

        String sql = "SELECT c.*, s.full_name, s.email, s.mobile, s.branch, s.year, s.hostel_name " +
                     "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
                     "WHERE c.complaint_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, complaintId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    openAdminProcessDialog(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error fetching complaint: " + e.getMessage());
        }
    }

    private void openAdminProcessDialog(ResultSet rs) throws SQLException {
        String complaintId = rs.getString("complaint_id");
        String studentName = rs.getString("full_name");
        String studentId = rs.getString("student_id");
        String email = rs.getString("email");
        String mobile = rs.getString("mobile");
        String hostel = rs.getString("hostel_name");
        String block = rs.getString("hostel_block");
        String room = rs.getString("room_number");
        String category = rs.getString("category");
        String title = rs.getString("title");
        String description = rs.getString("description");
        String currentPriority = rs.getString("priority");
        String currentStatus = rs.getString("status");
        String evidenceImage = rs.getString("evidence_image");
        String existingRemarks = rs.getString("admin_remarks");
        String existingResolution = rs.getString("resolution_details");

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Process Complaint - " + complaintId, true);
        dlg.setSize(800, 720);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header
        JLabel lblHeading = new JLabel(title);
        lblHeading.setFont(Utility.FONT_HEADER);
        lblHeading.setForeground(Utility.PRIMARY);

        JLabel lblMeta = new JLabel("ID: " + complaintId + " | Lodged by: " + studentName + " (" + studentId + ") | " + mobile);
        lblMeta.setFont(Utility.FONT_SMALL_BOLD);
        lblMeta.setForeground(Utility.TEXT_MUTED);

        content.add(lblHeading);
        content.add(lblMeta);
        content.add(Box.createVerticalStrut(15));
        content.add(new JSeparator());
        content.add(Box.createVerticalStrut(12));

        // Location & Category Info
        JPanel infoGrid = new JPanel(new GridLayout(2, 2, 10, 8));
        infoGrid.setOpaque(false);
        infoGrid.add(new JLabel("Category: " + category));
        infoGrid.add(new JLabel("Residence: " + hostel + " (" + block + ", Room " + room + ")"));
        infoGrid.add(new JLabel("Current Priority: " + currentPriority));
        infoGrid.add(new JLabel("Current Status: " + currentStatus));
        content.add(infoGrid);
        content.add(Box.createVerticalStrut(12));

        // Description
        JLabel lblDescTitle = new JLabel("Student's Problem Description:");
        lblDescTitle.setFont(Utility.FONT_BODY_BOLD);
        content.add(lblDescTitle);
        content.add(Box.createVerticalStrut(4));

        JTextArea taDesc = Utility.createTextArea(3, 20);
        taDesc.setText(description);
        taDesc.setEditable(false);
        taDesc.setBackground(new Color(248, 250, 252));
        content.add(new JScrollPane(taDesc));
        content.add(Box.createVerticalStrut(12));

        // Attached Evidence
        if (evidenceImage != null && !evidenceImage.isEmpty()) {
            File f = new File(DBConnection.getUploadsDir(), evidenceImage);
            if (f.exists()) {
                JPanel imgPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                imgPanel.setOpaque(false);

                ImageIcon raw = new ImageIcon(f.getAbsolutePath());
                Image scaled = raw.getImage().getScaledInstance(90, 60, Image.SCALE_SMOOTH);
                JLabel lblImg = new JLabel(new ImageIcon(scaled));
                lblImg.setCursor(new Cursor(Cursor.HAND_CURSOR));
                lblImg.setToolTipText("Click to view full high-res photo");

                JButton btnViewPhoto = Utility.createSecondaryButton("Inspect Evidence Photo");
                btnViewPhoto.addActionListener(e -> showPhotoPopup(f));
                lblImg.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        showPhotoPopup(f);
                    }
                });

                imgPanel.add(lblImg);
                imgPanel.add(btnViewPhoto);
                content.add(imgPanel);
                content.add(Box.createVerticalStrut(12));
            }
        }

        // Action Form: Status, Priority, Remarks, Resolution
        content.add(new JSeparator());
        content.add(Box.createVerticalStrut(12));

        JPanel formGrid = new JPanel(new GridLayout(1, 2, 15, 0));
        formGrid.setOpaque(false);

        // Status Combo
        JPanel pnlStatus = new JPanel(new BorderLayout(0, 4));
        pnlStatus.setOpaque(false);
        pnlStatus.add(new JLabel("Update Status *"), BorderLayout.NORTH);
        JComboBox<String> cmbNewStatus = Utility.createComboBox(Utility.STATUS_OPTIONS);
        cmbNewStatus.setSelectedItem(currentStatus);
        pnlStatus.add(cmbNewStatus, BorderLayout.CENTER);
        formGrid.add(pnlStatus);

        // Priority Combo
        JPanel pnlPriority = new JPanel(new BorderLayout(0, 4));
        pnlPriority.setOpaque(false);
        pnlPriority.add(new JLabel("Adjust Priority Level *"), BorderLayout.NORTH);
        JComboBox<String> cmbNewPriority = Utility.createComboBox(Utility.PRIORITY_OPTIONS);
        cmbNewPriority.setSelectedItem(currentPriority);
        pnlPriority.add(cmbNewPriority, BorderLayout.CENTER);
        formGrid.add(pnlPriority);

        content.add(formGrid);
        content.add(Box.createVerticalStrut(12));

        // Admin Remarks
        JLabel lblRem = new JLabel("Admin / Warden Remarks (Visible to Student):");
        lblRem.setFont(Utility.FONT_BODY_BOLD);
        content.add(lblRem);
        content.add(Box.createVerticalStrut(4));

        JTextArea taRemarks = Utility.createTextArea(3, 20);
        taRemarks.setText(existingRemarks != null ? existingRemarks : "");
        content.add(new JScrollPane(taRemarks));
        content.add(Box.createVerticalStrut(12));

        // Resolution Details
        JLabel lblRes = new JLabel("Resolution Description / Solution Provided (Required if RESOLVED):");
        lblRes.setFont(Utility.FONT_BODY_BOLD);
        content.add(lblRes);
        content.add(Box.createVerticalStrut(4));

        JTextArea taResolution = Utility.createTextArea(3, 20);
        taResolution.setText(existingResolution != null ? existingResolution : "");
        content.add(new JScrollPane(taResolution));
        content.add(Box.createVerticalStrut(15));

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btnPanel.setOpaque(false);

        JButton btnCancel = Utility.createSecondaryButton("Cancel");
        btnCancel.addActionListener(e -> dlg.dispose());

        JButton btnSave = Utility.createPrimaryButton("Save & Update Complaint");
        btnSave.addActionListener(e -> {
            String newStatus = (String) cmbNewStatus.getSelectedItem();
            String newPriority = (String) cmbNewPriority.getSelectedItem();
            String remarks = taRemarks.getText().trim();
            String resolution = taResolution.getText().trim();

            // Strict Validation: Cannot mark as RESOLVED without resolution details!
            if ("RESOLVED".equalsIgnoreCase(newStatus) && resolution.isEmpty()) {
                Utility.showError(dlg, "CRITICAL: You cannot resolve a complaint without entering Resolution Details.\n" +
                                       "Please explain what repair or action was taken.");
                taResolution.requestFocus();
                return;
            }

            // Strict Validation: Cannot REJECT without remarks/reason!
            if ("REJECTED".equalsIgnoreCase(newStatus) && remarks.isEmpty()) {
                Utility.showError(dlg, "Please provide an explanation in Admin Remarks explaining why this complaint is being rejected.");
                taRemarks.requestFocus();
                return;
            }

            // Update in Database
            boolean updated = executeAdminUpdate(complaintId, studentId, studentName, title,
                                                 currentStatus, newStatus, newPriority, remarks, resolution);
            if (updated) {
                dlg.dispose();
                loadComplaints();
            }
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        content.add(btnPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        dlg.add(scroll);
        dlg.setVisible(true);
    }

    private void showPhotoPopup(File photoFile) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Evidence Image", true);
        d.setSize(700, 550);
        d.setLocationRelativeTo(this);

        ImageIcon img = new ImageIcon(photoFile.getAbsolutePath());
        int maxW = 650;
        int maxH = 450;
        int w = img.getIconWidth();
        int h = img.getIconHeight();
        if (w > maxW || h > maxH) {
            float ratio = Math.min((float) maxW / w, (float) maxH / h);
            Image sc = img.getImage().getScaledInstance((int) (w * ratio), (int) (h * ratio), Image.SCALE_SMOOTH);
            d.add(new JScrollPane(new JLabel(new ImageIcon(sc))), BorderLayout.CENTER);
        } else {
            d.add(new JScrollPane(new JLabel(img)), BorderLayout.CENTER);
        }

        JButton close = Utility.createSecondaryButton("Close");
        close.addActionListener(e -> d.dispose());
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(close);
        d.add(p, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private boolean executeAdminUpdate(String complaintId, String studentId, String studentName, String complaintTitle,
                                       String oldStatus, String newStatus, String newPriority, String remarks, String resolution) {
        String updateComplaintSql = "UPDATE complaints SET status = ?, priority = ?, admin_remarks = ?, " +
                                    "resolution_details = ?, updated_at = CURRENT_TIMESTAMP WHERE complaint_id = ?";

        String historySql = "INSERT INTO complaint_status_history (complaint_id, old_status, new_status, remarks, updated_by) " +
                            "VALUES (?, ?, ?, ?, ?)";

        String studentNotifSql = "INSERT INTO notifications (recipient_type, recipient_id, complaint_id, title, message) " +
                                 "VALUES ('STUDENT', ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement compStmt = conn.prepareStatement(updateComplaintSql);
                 PreparedStatement histStmt = conn.prepareStatement(historySql);
                 PreparedStatement notifStmt = conn.prepareStatement(studentNotifSql)) {

                // 1. Update Complaint
                compStmt.setString(1, newStatus);
                compStmt.setString(2, newPriority);
                compStmt.setString(3, remarks.isEmpty() ? null : remarks);
                compStmt.setString(4, resolution.isEmpty() ? null : resolution);
                compStmt.setString(5, complaintId);
                compStmt.executeUpdate();

                // 2. Insert Status History
                String adminAuthor = (currentAdmin != null ? currentAdmin.getFullName() : "Hostel Warden");
                String historyRemarks = (remarks.isEmpty() ? "Status changed from " + oldStatus + " to " + newStatus : remarks);
                if ("RESOLVED".equalsIgnoreCase(newStatus) && !resolution.isEmpty()) {
                    historyRemarks += " [Resolution: " + resolution + "]";
                }

                histStmt.setString(1, complaintId);
                histStmt.setString(2, oldStatus);
                histStmt.setString(3, newStatus);
                histStmt.setString(4, historyRemarks);
                histStmt.setString(5, "Admin - " + adminAuthor);
                histStmt.executeUpdate();

                // 3. Notify Student
                String notifTitle;
                String notifMsg;

                if ("RESOLVED".equalsIgnoreCase(newStatus)) {
                    notifTitle = "Complaint Resolved: " + complaintId;
                    notifMsg = "Your complaint has been resolved by " + adminAuthor + ". Resolution: " + resolution + ". Please provide feedback.";
                } else if ("REJECTED".equalsIgnoreCase(newStatus)) {
                    notifTitle = "Complaint Rejected: " + complaintId;
                    notifMsg = "Your complaint was not approved. Remarks: " + remarks;
                } else {
                    notifTitle = "Status Update: " + newStatus;
                    notifMsg = "Your complaint #" + complaintId + " is now " + newStatus + ". " + (remarks.isEmpty() ? "" : "Remarks: " + remarks);
                }

                notifStmt.setString(1, studentId);
                notifStmt.setString(2, complaintId);
                notifStmt.setString(3, notifTitle);
                notifStmt.setString(4, notifMsg);
                notifStmt.executeUpdate();

                conn.commit();
                Utility.showSuccess(this, "Complaint #" + complaintId + " updated successfully to " + newStatus + ".");
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            Utility.showError(this, "Database error updating complaint: " + ex.getMessage());
            return false;
        }
    }

    /**
     * Student Action: View full complaint details, remarks, and evidence.
     */
    private void viewStudentComplaintDetails() {
        int row = complaintsTable.getSelectedRow();
        if (row == -1) {
            Utility.showWarning(this, "Please select a complaint to view details.");
            return;
        }

        String complaintId = (String) tableModel.getValueAt(row, 0);

        String sql = "SELECT * FROM complaints WHERE complaint_id = ? AND student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, complaintId);
            stmt.setString(2, currentStudent.getStudentId());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Complaint Details - " + complaintId, true);
                    dlg.setSize(620, 560);
                    dlg.setLocationRelativeTo(this);

                    JPanel pnl = new JPanel();
                    pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
                    pnl.setBackground(Color.WHITE);
                    pnl.setBorder(new EmptyBorder(25, 30, 25, 30));

                    JLabel title = new JLabel(rs.getString("title"));
                    title.setFont(Utility.FONT_HEADER);
                    title.setForeground(Utility.PRIMARY);

                    JLabel sub = new JLabel("ID: " + complaintId + " | Status: " + rs.getString("status") + " | Priority: " + rs.getString("priority"));
                    sub.setFont(Utility.FONT_SMALL_BOLD);
                    sub.setForeground(Utility.TEXT_MUTED);

                    pnl.add(title);
                    pnl.add(sub);
                    pnl.add(Box.createVerticalStrut(15));
                    pnl.add(new JSeparator());
                    pnl.add(Box.createVerticalStrut(12));

                    pnl.add(new JLabel("Category: " + rs.getString("category")));
                    pnl.add(Box.createVerticalStrut(6));
                    pnl.add(new JLabel("Location: Block " + rs.getString("hostel_block") + ", Room " + rs.getString("room_number")));
                    pnl.add(Box.createVerticalStrut(6));
                    pnl.add(new JLabel("Submitted On: " + dateFormat.format(rs.getTimestamp("created_at"))));
                    pnl.add(Box.createVerticalStrut(12));

                    pnl.add(new JLabel("Your Description:"));
                    pnl.add(Box.createVerticalStrut(4));
                    JTextArea taDesc = Utility.createTextArea(3, 20);
                    taDesc.setText(rs.getString("description"));
                    taDesc.setEditable(false);
                    pnl.add(new JScrollPane(taDesc));
                    pnl.add(Box.createVerticalStrut(12));

                    pnl.add(new JLabel("Admin Remarks:"));
                    pnl.add(Box.createVerticalStrut(4));
                    JTextArea taRem = Utility.createTextArea(2, 20);
                    String rem = rs.getString("admin_remarks");
                    taRem.setText(rem != null ? rem : "No remarks provided yet.");
                    taRem.setEditable(false);
                    pnl.add(new JScrollPane(taRem));
                    pnl.add(Box.createVerticalStrut(12));

                    if ("RESOLVED".equalsIgnoreCase(rs.getString("status"))) {
                        pnl.add(new JLabel("Resolution Details:"));
                        pnl.add(Box.createVerticalStrut(4));
                        JTextArea taRes = Utility.createTextArea(2, 20);
                        String res = rs.getString("resolution_details");
                        taRes.setText(res != null ? res : "Resolved.");
                        taRes.setEditable(false);
                        pnl.add(new JScrollPane(taRes));
                        pnl.add(Box.createVerticalStrut(12));
                    }

                    String img = rs.getString("evidence_image");
                    if (img != null && !img.isEmpty()) {
                        File imgFile = new File(DBConnection.getUploadsDir(), img);
                        if (imgFile.exists()) {
                            JButton btnViewImg = Utility.createSecondaryButton("Inspect Evidence Photo");
                            btnViewImg.addActionListener(e -> showPhotoPopup(imgFile));
                            pnl.add(btnViewImg);
                            pnl.add(Box.createVerticalStrut(12));
                        }
                    }

                    JButton btnClose = Utility.createSecondaryButton("Close");
                    btnClose.addActionListener(e -> dlg.dispose());
                    pnl.add(btnClose);

                    dlg.add(new JScrollPane(pnl));
                    dlg.setVisible(true);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error fetching complaint: " + e.getMessage());
        }
    }
}

