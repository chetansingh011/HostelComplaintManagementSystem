package hostelcomplaint;

import java.awt.*;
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
 * In-Application Notification System Panel.
 * Handles student status alerts and admin new-complaint alerts.
 */
public class NotificationPanel extends JPanel {

    private boolean isAdmin;
    private Student currentStudent;
    private Admin currentAdmin;
    private Runnable onNotificationsChanged;

    private JTable notifTable;
    private DefaultTableModel tableModel;
    private JButton btnMarkRead;
    private JButton btnMarkAllRead;
    private JButton btnRefresh;
    private JLabel lblUnreadCount;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    public NotificationPanel(Student student, Runnable onChangeCallback) {
        this.isAdmin = false;
        this.currentStudent = student;
        this.onNotificationsChanged = onChangeCallback;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initComponents();
        loadNotifications();
    }

    public NotificationPanel(Admin admin, Runnable onChangeCallback) {
        this.isAdmin = true;
        this.currentAdmin = admin;
        this.onNotificationsChanged = onChangeCallback;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);
        initComponents();
        loadNotifications();
    }

    private void initComponents() {
        JPanel container = new JPanel(new BorderLayout(0, 20));
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Card
        JPanel headerCard = Utility.createCardPanel();
        headerCard.setLayout(new BorderLayout(15, 10));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel(isAdmin ? "Hostel Administration Notifications" : "My Notifications & Activity Updates");
        lblTitle.setFont(Utility.FONT_HEADER);
        lblTitle.setForeground(Utility.PRIMARY);

        lblUnreadCount = new JLabel("Checking notifications...");
        lblUnreadCount.setFont(Utility.FONT_SMALL_BOLD);
        lblUnreadCount.setForeground(Utility.ACCENT_BLUE);

        titlePanel.add(lblTitle, BorderLayout.NORTH);
        titlePanel.add(lblUnreadCount, BorderLayout.SOUTH);
        headerCard.add(titlePanel, BorderLayout.CENTER);

        // Action Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        btnMarkRead = Utility.createSecondaryButton("Mark Selected as Read");
        btnMarkAllRead = Utility.createPrimaryButton("Mark All as Read");
        btnRefresh = Utility.createSecondaryButton("Refresh");

        btnPanel.add(btnMarkRead);
        btnPanel.add(btnMarkAllRead);
        btnPanel.add(btnRefresh);
        headerCard.add(btnPanel, BorderLayout.EAST);

        container.add(headerCard, BorderLayout.NORTH);

        // Notifications Table Card
        JPanel tableCard = Utility.createCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID", "Complaint Ref", "Notification Title", "Details / Message", "Received On", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        notifTable = new JTable(tableModel);
        Utility.styleTable(notifTable);

        // Custom renderer for unread styling
        notifTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getValueAt(row, 5);
                boolean isUnread = "UNREAD".equalsIgnoreCase(status);

                if (!isSelected) {
                    if (isUnread) {
                        c.setBackground(new Color(240, 249, 255)); // Subtle light blue
                        c.setFont(Utility.FONT_BODY_BOLD);
                        c.setForeground(Utility.PRIMARY_DARK);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setFont(Utility.FONT_BODY);
                        c.setForeground(Utility.TEXT_DARK);
                    }
                }
                return c;
            }
        });

        // Set column widths
        notifTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        notifTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        notifTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        notifTable.getColumnModel().getColumn(3).setPreferredWidth(350);
        notifTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        notifTable.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(notifTable);
        scroll.setBorder(BorderFactory.createLineBorder(Utility.BORDER_COLOR));
        tableCard.add(scroll, BorderLayout.CENTER);

        container.add(tableCard, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);

        // Listeners
        btnRefresh.addActionListener(e -> loadNotifications());
        btnMarkRead.addActionListener(e -> markSelectedAsRead());
        btnMarkAllRead.addActionListener(e -> markAllAsRead());
    }

    public void loadNotifications() {
        tableModel.setRowCount(0);
        int unreadCount = 0;

        String sql;
        if (isAdmin) {
            sql = "SELECT notification_id, complaint_id, title, message, is_read, created_at " +
                  "FROM notifications WHERE recipient_type = 'ADMIN' ORDER BY created_at DESC";
        } else {
            sql = "SELECT notification_id, complaint_id, title, message, is_read, created_at " +
                  "FROM notifications WHERE recipient_type = 'STUDENT' AND recipient_id = ? ORDER BY created_at DESC";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!isAdmin) {
                stmt.setString(1, currentStudent.getStudentId());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("notification_id");
                    String compId = rs.getString("complaint_id");
                    String title = rs.getString("title");
                    String message = rs.getString("message");
                    boolean isRead = rs.getBoolean("is_read");
                    String date = dateFormat.format(rs.getTimestamp("created_at"));

                    if (!isRead) {
                        unreadCount++;
                    }

                    tableModel.addRow(new Object[]{
                        id,
                        compId == null ? "General" : compId,
                        title,
                        message,
                        date,
                        isRead ? "READ" : "UNREAD"
                    });
                }
            }

            lblUnreadCount.setText("You have " + unreadCount + " unread notification" + (unreadCount == 1 ? "" : "s") + ".");
            if (onNotificationsChanged != null) {
                onNotificationsChanged.run();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error loading notifications: " + e.getMessage());
        }
    }

    private void markSelectedAsRead() {
        int selectedRow = notifTable.getSelectedRow();
        if (selectedRow == -1) {
            Utility.showWarning(this, "Please select a notification from the table.");
            return;
        }

        int notifId = (int) tableModel.getValueAt(selectedRow, 0);
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notifId);
            stmt.executeUpdate();
            loadNotifications();

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error marking notification as read: " + e.getMessage());
        }
    }

    private void markAllAsRead() {
        String sql;
        if (isAdmin) {
            sql = "UPDATE notifications SET is_read = TRUE WHERE recipient_type = 'ADMIN'";
        } else {
            sql = "UPDATE notifications SET is_read = TRUE WHERE recipient_type = 'STUDENT' AND recipient_id = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!isAdmin) {
                stmt.setString(1, currentStudent.getStudentId());
            }

            int rows = stmt.executeUpdate();
            Utility.showSuccess(this, "Marked " + rows + " notification" + (rows == 1 ? "" : "s") + " as read.");
            loadNotifications();

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Error updating notifications: " + e.getMessage());
        }
    }

    public static int getUnreadCount(String recipientType, String recipientId) {
        String sql;
        if ("ADMIN".equalsIgnoreCase(recipientType)) {
            sql = "SELECT COUNT(*) FROM notifications WHERE recipient_type = 'ADMIN' AND is_read = FALSE";
        } else {
            sql = "SELECT COUNT(*) FROM notifications WHERE recipient_type = 'STUDENT' AND recipient_id = ? AND is_read = FALSE";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (!"ADMIN".equalsIgnoreCase(recipientType)) {
                stmt.setString(1, recipientId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            // Ignore silently
        }
        return 0;
    }
}

