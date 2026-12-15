package hostelcomplaint;

import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Admin Complaint Report Module.
 * Provides custom date range filtering, category and status breakdowns,
 * and comprehensive CSV export capabilities.
 */
public class ReportPanel extends JPanel {

    private Admin currentAdmin;

    private JComboBox<String> cmbDatePreset;
    private JTextField txtFromDate;
    private JTextField txtToDate;
    private JComboBox<String> cmbCategory;
    private JComboBox<String> cmbStatus;
    private JButton btnGenerate;
    private JButton btnExportCSV;
    private JButton btnPrintReport;

    private JLabel lblTotalCount;
    private JLabel lblResolvedCount;
    private JLabel lblPendingCount;
    private JLabel lblInProgressCount;

    private JTable reportTable;
    private DefaultTableModel tableModel;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
    private SimpleDateFormat ymdFormat = new SimpleDateFormat("yyyy-MM-dd");

    public ReportPanel(Admin admin) {
        this.currentAdmin = admin;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);

        initComponents();
        generateReport();
    }

    private void initComponents() {
        JPanel container = new JPanel(new BorderLayout(0, 18));
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Card
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("Hostel Complaint Reports & Analytical Summaries");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Filter complaints across timeframes, categories, and resolution stages, and export reports for official records.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        headerCard.add(lblTitle, BorderLayout.NORTH);
        headerCard.add(lblSub, BorderLayout.SOUTH);
        container.add(headerCard, BorderLayout.NORTH);

        // Center Content Card
        JPanel centerCard = Utility.createCardPanel();
        centerCard.setLayout(new BorderLayout(0, 15));

        // Filter Bar (2 rows)
        JPanel filterContainer = new JPanel(new GridLayout(2, 1, 0, 10));
        filterContainer.setOpaque(false);

        // Row 1: Date filters
        JPanel dateFilterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dateFilterRow.setOpaque(false);

        JLabel lblTime = new JLabel("Timeframe:");
        lblTime.setFont(Utility.FONT_BODY_BOLD);

        String[] presets = {"All Time", "Today", "Last 7 Days", "Last 30 Days", "Custom Range"};
        cmbDatePreset = Utility.createComboBox(presets);

        JLabel lblFrom = new JLabel("From (YYYY-MM-DD):");
        lblFrom.setFont(Utility.FONT_BODY_BOLD);
        txtFromDate = Utility.createTextField(10);
        txtFromDate.setEnabled(false);

        JLabel lblTo = new JLabel("To (YYYY-MM-DD):");
        lblTo.setFont(Utility.FONT_BODY_BOLD);
        txtToDate = Utility.createTextField(10);
        txtToDate.setEnabled(false);

        dateFilterRow.add(lblTime);
        dateFilterRow.add(cmbDatePreset);
        dateFilterRow.add(lblFrom);
        dateFilterRow.add(txtFromDate);
        dateFilterRow.add(lblTo);
        dateFilterRow.add(txtToDate);
        filterContainer.add(dateFilterRow);

        // Row 2: Category, Status & Action Buttons
        JPanel catStatusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        catStatusRow.setOpaque(false);

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(Utility.FONT_BODY_BOLD);
        String[] cats = new String[Utility.COMPLAINT_CATEGORIES.length + 1];
        cats[0] = "All Categories";
        System.arraycopy(Utility.COMPLAINT_CATEGORIES, 0, cats, 1, Utility.COMPLAINT_CATEGORIES.length);
        cmbCategory = Utility.createComboBox(cats);

        JLabel lblStat = new JLabel("Status:");
        lblStat.setFont(Utility.FONT_BODY_BOLD);
        String[] stats = {"All Statuses", "PENDING", "UNDER REVIEW", "IN PROGRESS", "RESOLVED", "REJECTED"};
        cmbStatus = Utility.createComboBox(stats);

        btnGenerate = Utility.createPrimaryButton("Generate Report");
        btnExportCSV = Utility.createSuccessButton("Export to CSV");
        btnPrintReport = Utility.createSecondaryButton("Print Summary");

        catStatusRow.add(lblCat);
        catStatusRow.add(cmbCategory);
        catStatusRow.add(lblStat);
        catStatusRow.add(cmbStatus);
        catStatusRow.add(btnGenerate);
        catStatusRow.add(btnExportCSV);
        catStatusRow.add(btnPrintReport);
        filterContainer.add(catStatusRow);

        centerCard.add(filterContainer, BorderLayout.NORTH);

        // Summary Statistics Row
        JPanel summaryRow = new JPanel(new GridLayout(1, 4, 15, 0));
        summaryRow.setOpaque(false);
        summaryRow.setBorder(new EmptyBorder(10, 0, 10, 0));

        lblTotalCount = new JLabel("0");
        lblResolvedCount = new JLabel("0");
        lblPendingCount = new JLabel("0");
        lblInProgressCount = new JLabel("0");

        JPanel cardTotal = Utility.createStatCard("0", "Filtered Total", "Grievances matched", Utility.PRIMARY);
        JPanel cardResolved = Utility.createStatCard("0", "Resolved", "Completed repairs", Utility.STATUS_RESOLVED);
        JPanel cardPending = Utility.createStatCard("0", "Pending Action", "Awaiting review", Utility.STATUS_PENDING);
        JPanel cardInProg = Utility.createStatCard("0", "In Progress", "Work underway", Utility.STATUS_IN_PROGRESS);

        summaryRow.add(cardTotal);
        summaryRow.add(cardResolved);
        summaryRow.add(cardInProg);
        summaryRow.add(cardPending);

        // Wrap Table & Summary
        JPanel centerBody = new JPanel(new BorderLayout(0, 10));
        centerBody.setOpaque(false);
        centerBody.add(summaryRow, BorderLayout.NORTH);

        // Report Table
        String[] columns = {"Complaint ID", "Student Name", "Student ID", "Category", "Title", "Block", "Room", "Priority", "Status", "Lodged Date", "Remarks", "Resolution"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);
        Utility.styleTable(reportTable);
        reportTable.getColumnModel().getColumn(7).setCellRenderer(new Utility.BadgeCellRenderer());
        reportTable.getColumnModel().getColumn(8).setCellRenderer(new Utility.BadgeCellRenderer());

        JScrollPane tableScroll = new JScrollPane(reportTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        centerBody.add(tableScroll, BorderLayout.CENTER);

        centerCard.add(centerBody, BorderLayout.CENTER);
        container.add(centerCard, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);

        // Listeners
        cmbDatePreset.addActionListener(e -> {
            boolean isCustom = "Custom Range".equals(cmbDatePreset.getSelectedItem());
            txtFromDate.setEnabled(isCustom);
            txtToDate.setEnabled(isCustom);
            if (!isCustom) {
                generateReport();
            }
        });

        btnGenerate.addActionListener(e -> generateReport());
        btnExportCSV.addActionListener(e -> exportCSV());
        btnPrintReport.addActionListener(e -> showPrintSummary());
    }

    public void generateReport() {
        tableModel.setRowCount(0);

        String preset = (String) cmbDatePreset.getSelectedItem();
        String cat = (String) cmbCategory.getSelectedItem();
        String stat = (String) cmbStatus.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT c.complaint_id, s.full_name, c.student_id, c.category, c.title, " +
            "c.hostel_block, c.room_number, c.priority, c.status, c.created_at, " +
            "c.admin_remarks, c.resolution_details " +
            "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
            "WHERE 1=1 "
        );

        // Date conditions
        if ("Today".equals(preset)) {
            sql.append("AND DATE(c.created_at) = CURDATE() ");
        } else if ("Last 7 Days".equals(preset)) {
            sql.append("AND c.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) ");
        } else if ("Last 30 Days".equals(preset)) {
            sql.append("AND c.created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) ");
        } else if ("Custom Range".equals(preset)) {
            String from = txtFromDate.getText().trim();
            String to = txtToDate.getText().trim();
            if (!from.isEmpty()) {
                sql.append("AND DATE(c.created_at) >= ? ");
            }
            if (!to.isEmpty()) {
                sql.append("AND DATE(c.created_at) <= ? ");
            }
        }

        if (cat != null && !cat.equals("All Categories")) {
            sql.append("AND c.category = ? ");
        }

        if (stat != null && !stat.equals("All Statuses")) {
            sql.append("AND c.status = ? ");
        }

        sql.append("ORDER BY c.created_at DESC");

        int total = 0;
        int resolved = 0;
        int inProgress = 0;
        int pending = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if ("Custom Range".equals(preset)) {
                String from = txtFromDate.getText().trim();
                String to = txtToDate.getText().trim();
                if (!from.isEmpty()) {
                    stmt.setString(idx++, from);
                }
                if (!to.isEmpty()) {
                    stmt.setString(idx++, to);
                }
            }

            if (cat != null && !cat.equals("All Categories")) {
                stmt.setString(idx++, cat);
            }

            if (stat != null && !stat.equals("All Statuses")) {
                stmt.setString(idx++, stat);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    total++;
                    String s = rs.getString("status");
                    if ("RESOLVED".equalsIgnoreCase(s)) resolved++;
                    else if ("IN PROGRESS".equalsIgnoreCase(s)) inProgress++;
                    else if ("PENDING".equalsIgnoreCase(s)) pending++;

                    tableModel.addRow(new Object[]{
                        rs.getString("complaint_id"),
                        rs.getString("full_name"),
                        rs.getString("student_id"),
                        rs.getString("category"),
                        rs.getString("title"),
                        rs.getString("hostel_block"),
                        rs.getString("room_number"),
                        rs.getString("priority"),
                        s,
                        dateFormat.format(rs.getTimestamp("created_at")),
                        rs.getString("admin_remarks") == null ? "-" : rs.getString("admin_remarks"),
                        rs.getString("resolution_details") == null ? "-" : rs.getString("resolution_details")
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error generating report: " + e.getMessage());
        }
    }

    private void exportCSV() {
        if (reportTable.getRowCount() == 0) {
            Utility.showWarning(this, "No complaint records to export. Please adjust your filters.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report as CSV");
        fileChooser.setSelectedFile(new File("Hostel_Complaints_Report_" + ymdFormat.format(new Date()) + ".csv"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Comma-Separated Values (*.csv)", "csv"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".csv")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".csv");
            }

            boolean success = Utility.exportTableToCSV(reportTable, fileToSave);
            if (success) {
                Utility.showSuccess(this, "Report exported successfully to CSV!\nFile: " + fileToSave.getAbsolutePath());
            } else {
                Utility.showError(this, "Failed to export report. Please check file write permissions.");
            }
        }
    }

    private void showPrintSummary() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Formal Grievance Summary Report", true);
        dlg.setSize(650, 580);
        dlg.setLocationRelativeTo(this);

        JEditorPane editorPane = new JEditorPane();
        editorPane.setContentType("text/html");
        editorPane.setEditable(false);

        int total = reportTable.getRowCount();
        int resolved = 0;
        int pending = 0;
        int inProgress = 0;
        int rejected = 0;

        for (int i = 0; i < total; i++) {
            String s = (String) reportTable.getValueAt(i, 8);
            if ("RESOLVED".equalsIgnoreCase(s)) resolved++;
            else if ("PENDING".equalsIgnoreCase(s)) pending++;
            else if ("IN PROGRESS".equalsIgnoreCase(s)) inProgress++;
            else if ("REJECTED".equalsIgnoreCase(s)) rejected++;
        }

        double resolveRate = total > 0 ? (resolved * 100.0 / total) : 0.0;

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: sans-serif; padding: 20px; color: #1e293b;'>");
        html.append("<h2 style='color: #0f172a; margin-bottom: 2px;'>Hostel Complaint Management System</h2>");
        html.append("<p style='font-size: 11px; color: #64748b; margin-top: 0;'>Generated On: ").append(dateFormat.format(new Date())).append(" | Authorized Warden: ").append(currentAdmin != null ? currentAdmin.getFullName() : "Administrator").append("</p>");
        html.append("<hr style='border: 1px solid #e2e8f0;'/>");

        html.append("<h3>Analytical Executive Summary</h3>");
        html.append("<table style='width: 100%; border-collapse: collapse; margin-bottom: 20px;'>");
        html.append("<tr style='background-color: #f1f5f9;'><th style='padding: 8px; border: 1px solid #cbd5e1; text-align: left;'>Metric</th><th style='padding: 8px; border: 1px solid #cbd5e1; text-align: right;'>Value</th></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>Total Complaints Lodged</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right;'><b>").append(total).append("</b></td></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>Successfully Resolved</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right; color: #16a34a;'><b>").append(resolved).append("</b></td></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>In Progress / Dispatched</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right; color: #2563eb;'><b>").append(inProgress).append("</b></td></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>Pending Initial Review</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right; color: #d97706;'><b>").append(pending).append("</b></td></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>Rejected / Non-actionable</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right; color: #dc2626;'><b>").append(rejected).append("</b></td></tr>");
        html.append("<tr><td style='padding: 8px; border: 1px solid #cbd5e1;'>Resolution Efficiency Rate</td><td style='padding: 8px; border: 1px solid #cbd5e1; text-align: right;'><b>").append(String.format("%.1f%%", resolveRate)).append("</b></td></tr>");
        html.append("</table>");

        html.append("<h4>Applied Criteria Filters:</h4>");
        html.append("<ul>");
        html.append("<li>Timeframe: ").append(cmbDatePreset.getSelectedItem()).append("</li>");
        html.append("<li>Category: ").append(cmbCategory.getSelectedItem()).append("</li>");
        html.append("<li>Status: ").append(cmbStatus.getSelectedItem()).append("</li>");
        html.append("</ul>");

        html.append("<p style='font-size: 11px; color: #94a3b8; margin-top: 30px;'>Report certified by Hostel Grievance & Maintenance Cell.</p>");
        html.append("</body></html>");

        editorPane.setText(html.toString());

        dlg.add(new JScrollPane(editorPane), BorderLayout.CENTER);

        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnPrint = Utility.createPrimaryButton("Print Document");
        btnPrint.addActionListener(e -> {
            try {
                editorPane.print();
            } catch (Exception ex) {
                Utility.showError(dlg, "Print error: " + ex.getMessage());
            }
        });
        JButton btnClose = Utility.createSecondaryButton("Close");
        btnClose.addActionListener(e -> dlg.dispose());

        pnl.add(btnPrint);
        pnl.add(btnClose);
        dlg.add(pnl, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }
}

