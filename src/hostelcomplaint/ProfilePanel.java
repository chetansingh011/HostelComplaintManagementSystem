package hostelcomplaint;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Student Profile Management Panel.
 * Allows students to view and update their contact and hostel room information.
 */
public class ProfilePanel extends JPanel {

    private Student currentStudent;
    private Runnable onProfileUpdatedCallback;

    private JTextField txtStudentId;
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtMobile;
    private JComboBox<String> cmbBranch;
    private JComboBox<String> cmbYear;
    private JComboBox<String> cmbHostel;
    private JComboBox<String> cmbBlock;
    private JTextField txtRoom;
    private JButton btnSave;

    public ProfilePanel(Student student, Runnable onUpdated) {
        this.currentStudent = student;
        this.onProfileUpdatedCallback = onUpdated;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);

        initComponents();
    }

    private void initComponents() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel card = Utility.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(30, 35, 30, 35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.weightx = 1.0;

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblHeader = new JLabel("Student Profile Details");
        lblHeader.setFont(Utility.FONT_HEADER);
        lblHeader.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Keep your room number and contact information up-to-date for prompt maintenance visits.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        headerPanel.add(lblHeader, BorderLayout.NORTH);
        headerPanel.add(lblSub, BorderLayout.SOUTH);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(headerPanel, gbc);
        gbc.gridwidth = 1;

        // Form Fields
        txtFullName = Utility.createTextField(20);
        txtFullName.setText(currentStudent.getFullName());

        txtStudentId = Utility.createTextField(20);
        txtStudentId.setText(currentStudent.getStudentId());
        txtStudentId.setEditable(false);
        txtStudentId.setBackground(new Color(241, 245, 249));

        txtEmail = Utility.createTextField(20);
        txtEmail.setText(currentStudent.getEmail());
        txtEmail.setEditable(false);
        txtEmail.setBackground(new Color(241, 245, 249));

        txtMobile = Utility.createTextField(20);
        txtMobile.setText(currentStudent.getMobile());

        String[] branches = {"Computer Science & Engineering", "Information Technology", "Electronics & Communication",
                             "Mechanical Engineering", "Civil Engineering", "Electrical Engineering", "AI & Data Science"};
        cmbBranch = Utility.createComboBox(branches);
        cmbBranch.setSelectedItem(currentStudent.getBranch());

        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year", "Postgraduate"};
        cmbYear = Utility.createComboBox(years);
        cmbYear.setSelectedItem(currentStudent.getYear());

        String[] hostels = {"Aryabhata Hostel", "Raman Hostel", "Tagore Hostel", "Sarojini Hostel", "Gargi Hostel", "Kalam Hostel"};
        cmbHostel = Utility.createComboBox(hostels);
        cmbHostel.setSelectedItem(currentStudent.getHostelName());

        String[] blocks = {"Block-A", "Block-B", "Block-C", "Block-D", "Block-E"};
        cmbBlock = Utility.createComboBox(blocks);
        cmbBlock.setSelectedItem(currentStudent.getHostelBlock());

        txtRoom = Utility.createTextField(10);
        txtRoom.setText(currentStudent.getRoomNumber());

        // Layout rows
        gbc.gridx = 0; gbc.gridy = 1;
        card.add(createField("Full Name *", txtFullName), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        card.add(createField("Student ID (Read Only)", txtStudentId), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        card.add(createField("College Email (Read Only)", txtEmail), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        card.add(createField("Mobile Number *", txtMobile), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        card.add(createField("Branch *", cmbBranch), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        card.add(createField("Year *", cmbYear), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        card.add(createField("Hostel Name *", cmbHostel), gbc);
        gbc.gridx = 1; gbc.gridy = 4;
        card.add(createField("Hostel Block *", cmbBlock), gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        card.add(createField("Room Number *", txtRoom), gbc);

        // Save Button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);
        btnSave = Utility.createPrimaryButton("Save Profile Changes");
        btnPanel.add(btnSave);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        card.add(btnPanel, gbc);

        container.add(card);
        JScrollPane scroll = new JScrollPane(container);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        btnSave.addActionListener(e -> handleSaveProfile());
    }

    private JPanel createField(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Utility.FONT_BODY_BOLD);
        l.setForeground(Utility.TEXT_DARK);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void handleSaveProfile() {
        String name = txtFullName.getText().trim();
        String mobile = txtMobile.getText().trim();
        String branch = (String) cmbBranch.getSelectedItem();
        String year = (String) cmbYear.getSelectedItem();
        String hostel = (String) cmbHostel.getSelectedItem();
        String block = (String) cmbBlock.getSelectedItem();
        String room = txtRoom.getText().trim();

        if (name.isEmpty() || mobile.isEmpty() || room.isEmpty()) {
            Utility.showError(this, "Please fill in all required fields.");
            return;
        }

        if (!mobile.matches("^[0-9]{10}$")) {
            Utility.showError(this, "Mobile number must be exactly 10 digits.");
            txtMobile.requestFocus();
            return;
        }

        String sql = "UPDATE students SET full_name = ?, mobile = ?, branch = ?, year = ?, hostel_name = ?, hostel_block = ?, room_number = ? WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, mobile);
            stmt.setString(3, branch);
            stmt.setString(4, year);
            stmt.setString(5, hostel);
            stmt.setString(6, block);
            stmt.setString(7, room);
            stmt.setString(8, currentStudent.getStudentId());

            int updated = stmt.executeUpdate();
            if (updated > 0) {
                currentStudent.setFullName(name);
                currentStudent.setMobile(mobile);
                currentStudent.setBranch(branch);
                currentStudent.setYear(year);
                currentStudent.setHostelName(hostel);
                currentStudent.setHostelBlock(block);
                currentStudent.setRoomNumber(room);

                Utility.showSuccess(this, "Profile updated successfully!");

                if (onProfileUpdatedCallback != null) {
                    onProfileUpdatedCallback.run();
                }
            } else {
                Utility.showError(this, "Unable to update profile. Please try again.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Utility.showError(this, "Database error updating profile: " + e.getMessage());
        }
    }
}

