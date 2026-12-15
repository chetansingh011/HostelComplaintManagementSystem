package hostelcomplaint;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Student Management Module.
 * Provides searching, block filtering, viewing details, and activating/deactivating student accounts.
 */
public class StudentManagement extends JPanel {

    private Admin currentAdmin;

    private JTextField txtSearch;
    private JComboBox<String> cmbBlockFilter;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnViewDetails;
    private JButton btnToggleStatus;
    private JButton btnDeleteAccount;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    public StudentManagement(Admin admin) {
        this.currentAdmin = admin;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);

        initComponents();
        loadStudents();
    }

    private void initComponents() {
        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Card
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Hostel Resident Students Directory");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Search, inspect, and manage resident student accounts, verify room allocations, and manage account statuses.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        headerCard.add(lblTitle, BorderLayout.NORTH);
        headerCard.add(lblSub, BorderLayout.SOUTH);
        container.add(headerCard, BorderLayout.NORTH);

        // Center Content Card (Search/Filter Bar + Table)
        JPanel tableCard = Utility.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 15));

        // Filter and Search Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterBar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(Utility.FONT_BODY_BOLD);
        txtSearch = Utility.createTextField(15);
        txtSearch.setToolTipText("Search by Student ID or Full Name");

        JLabel lblBlock = new JLabel("Block:");
        lblBlock.setFont(Utility.FONT_BODY_BOLD);
        String[] blocks = {"All Blocks", "Block-A", "Block-B", "Block-C", "Block-D", "Block-E"};
        cmbBlockFilter = Utility.createComboBox(blocks);

        btnSearch = Utility.createPrimaryButton("Search");
        btnRefresh = Utility.createSecondaryButton("Reset");

        filterBar.add(lblSearch);
        filterBar.add(txtSearch);
        filterBar.add(lblBlock);
        filterBar.add(cmbBlockFilter);
        filterBar.add(btnSearch);
        filterBar.add(btnRefresh);

        tableCard.add(filterBar, BorderLayout.NORTH);

        // Table
        String[] columns = {"Student ID", "Full Name", "Email", "Mobile", "Branch", "Year", "Hostel", "Block", "Room", "Status", "Joined On"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        Utility.styleTable(studentTable);
        studentTable.getColumnModel().getColumn(9).setCellRenderer(new Utility.BadgeCellRenderer());

        studentTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        studentTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        studentTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        studentTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        studentTable.getColumnModel().getColumn(6).setPreferredWidth(120);
        studentTable.getColumnModel().getColumn(7).setPreferredWidth(80);
        studentTable.getColumnModel().getColumn(8).setPreferredWidth(60);
        studentTable.getColumnModel().getColumn(9).setPreferredWidth(90);
        studentTable.getColumnModel().getColumn(10).setPreferredWidth(140);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Bottom Action Toolbar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bottomBar.setOpaque(false);

        btnViewDetails = Utility.createSecondaryButton("View Full Profile & Grievances");
        btnToggleStatus = Utility.createPrimaryButton("Activate / Deactivate Account");
        btnDeleteAccount = Utility.createDangerButton("Delete Student");

        bottomBar.add(btnViewDetails);
        bottomBar.add(btnToggleStatus);
        bottomBar.add(btnDeleteAccount);

        tableCard.add(bottomBar, BorderLayout.SOUTH);
        container.add(tableCard, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);

        // Listeners
        btnSearch.addActionListener(e -> loadStudents());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbBlockFilter.setSelectedIndex(0);
            loadStudents();
        });
        cmbBlockFilter.addActionListener(e -> loadStudents());
        btnViewDetails.addActionListener(e -> showStudentDetails());
        btnToggleStatus.addActionListener(e -> toggleStudentStatus());
        btnDeleteAccount.addActionListener(e -> handleDeleteStudent());
    }

    public void loadStudents() {
        tableModel.setRowCount(0);

        String search = txtSearch.getText().trim();
        String block = (String) cmbBlockFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder("SELECT * FROM students WHERE 1=1 ");
        if (!search.isEmpty()) {
            sql.append("AND (student_id LIKE ? OR full_name LIKE ? OR email LIKE ?) ");
        }
        if (block != null && !block.equals("All Blocks")) {
            sql.append("AND hostel_block = ? ");
        }
        sql.append("ORDER BY full_name ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (!search.isEmpty()) {
                String term = "%" + search + "%";
                stmt.setString(paramIndex++, term);
                stmt.setString(paramIndex++, term);
                stmt.setString(paramIndex++, term);
            }
            if (block != null && !block.equals("All Blocks")) {
                stmt.setString(paramIndex++, block);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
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
                        dateFormat.format(rs.getTimestamp("created_at"))
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error querying students: " + e.getMessage());
        }
    }

    private void showStudentDetails() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            Utility.showWarning(this, "Please select a student from the table.");
            return;
        }

        String studentId = (String) tableModel.getValueAt(row, 0);

        // Fetch complaint count and statistics
        int totalComplaints = 0;
        int resolvedComplaints = 0;
        int pendingComplaints = 0;

        String statsSql = "SELECT " +
                          "COUNT(*) as total, " +
                          "SUM(CASE WHEN status = 'RESOLVED' THEN 1 ELSE 0 END) as resolved, " +
                          "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending " +
                          "FROM complaints WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(statsSql)) {

            stmt.setString(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    totalComplaints = rs.getInt("total");
                    resolvedComplaints = rs.getInt("resolved");
                    pendingComplaints = rs.getInt("pending");
                }
            }

            JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Student Profile & Complaint Summary", true);
            dlg.setSize(520, 500);
            dlg.setLocationRelativeTo(this);

            JPanel pnl = new JPanel();
            pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
            pnl.setBackground(Color.WHITE);
            pnl.setBorder(new EmptyBorder(25, 30, 25, 30));

            JLabel title = new JLabel((String) tableModel.getValueAt(row, 1));
            title.setFont(Utility.FONT_HEADER);
            title.setForeground(Utility.PRIMARY);

            JLabel sub = new JLabel("Enrollment: " + studentId + " | Status: " + tableModel.getValueAt(row, 9));
            sub.setFont(Utility.FONT_SMALL_BOLD);
            sub.setForeground(Utility.TEXT_MUTED);

            pnl.add(title);
            pnl.add(sub);
            pnl.add(Box.createVerticalStrut(15));

            pnl.add(new JSeparator());
            pnl.add(Box.createVerticalStrut(12));

            pnl.add(new JLabel("• Email: " + tableModel.getValueAt(row, 2)));
            pnl.add(Box.createVerticalStrut(6));
            pnl.add(new JLabel("• Mobile: " + tableModel.getValueAt(row, 3)));
            pnl.add(Box.createVerticalStrut(6));
            pnl.add(new JLabel("• Department: " + tableModel.getValueAt(row, 4) + " (" + tableModel.getValueAt(row, 5) + ")"));
            pnl.add(Box.createVerticalStrut(6));
            pnl.add(new JLabel("• Residence: " + tableModel.getValueAt(row, 6) + ", " + tableModel.getValueAt(row, 7) + ", Room " + tableModel.getValueAt(row, 8)));
            pnl.add(Box.createVerticalStrut(15));

            pnl.add(new JSeparator());
            pnl.add(Box.createVerticalStrut(12));

            JLabel lblGrievances = new JLabel("Grievance Record:");
            lblGrievances.setFont(Utility.FONT_SUBTITLE);
            pnl.add(lblGrievances);
            pnl.add(Box.createVerticalStrut(8));

            pnl.add(new JLabel("• Total Grievances Lodged: " + totalComplaints));
            pnl.add(Box.createVerticalStrut(4));
            pnl.add(new JLabel("• Resolved Grievances: " + resolvedComplaints));
            pnl.add(Box.createVerticalStrut(4));
            pnl.add(new JLabel("• Pending Grievances: " + pendingComplaints));
            pnl.add(Box.createVerticalStrut(20));

            JButton btnClose = Utility.createSecondaryButton("Close");
            btnClose.addActionListener(e -> dlg.dispose());
            pnl.add(btnClose);

            dlg.add(pnl);
            dlg.setVisible(true);

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error fetching student statistics: " + e.getMessage());
        }
    }

    private void toggleStudentStatus() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            Utility.showWarning(this, "Please select a student from the table.");
            return;
        }

        String studentId = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        String currentStatus = (String) tableModel.getValueAt(row, 9);
        String targetStatus = "ACTIVE".equalsIgnoreCase(currentStatus) ? "INACTIVE" : "ACTIVE";

        boolean confirm = Utility.showConfirm(this,
            "Are you sure you want to change " + name + "'s account status to " + targetStatus + "?\n" +
            (targetStatus.equals("INACTIVE") ? "The student will not be able to log in until reactivated." : "The student will be able to log in normally."),
            "Confirm Account Status Change");

        if (!confirm) return;

        String sql = "UPDATE students SET status = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, targetStatus);
            stmt.setString(2, studentId);
            stmt.executeUpdate();

            Utility.showSuccess(this, "Student " + name + "'s account status changed to " + targetStatus + ".");
            loadStudents();

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database error updating student status: " + e.getMessage());
        }
    }

    private void handleDeleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            Utility.showWarning(this, "Please select a student from the table.");
            return;
        }

        String studentId = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);

        // Strict Requirement: Do not permanently delete student records that have existing complaints!
        String checkComplaintsSql = "SELECT COUNT(*) FROM complaints WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkComplaintsSql)) {

            checkStmt.setString(1, studentId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    int count = rs.getInt(1);
                    Utility.showError(this,
                        "Cannot delete student '" + name + "' (ID: " + studentId + ")!\n" +
                        "This student has " + count + " existing complaint record(s) on file.\n\n" +
                        "To preserve grievance history and audit integrity, students with existing complaints cannot be deleted.\n" +
                        "Please use 'Activate / Deactivate Account' to suspend their login instead.");
                    return;
                }
            }

            boolean confirm = Utility.showConfirm(this,
                "Student " + name + " has zero complaints on file.\nAre you sure you want to permanently delete this student record?",
                "Confirm Permanent Deletion");

            if (!confirm) return;

            String deleteSql = "DELETE FROM students WHERE student_id = ?";
            try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
                delStmt.setString(1, studentId);
                delStmt.executeUpdate();
                Utility.showSuccess(this, "Student record deleted successfully.");
                loadStudents();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database error deleting student: " + e.getMessage());
        }
    }
}

