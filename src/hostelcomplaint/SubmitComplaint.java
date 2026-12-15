package hostelcomplaint;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Complaint Submission Module for Students.
 * Allows filing grievances with optional photographic evidence.
 */
public class SubmitComplaint extends JPanel {

    private Student currentStudent;
    private Runnable onComplaintSubmittedCallback;

    private JTextField txtTitle;
    private JComboBox<String> cmbCategory;
    private JTextArea txtDescription;
    private JComboBox<String> cmbBlock;
    private JTextField txtRoom;
    private JComboBox<String> cmbPriority;
    private JLabel lblSelectedFileName;
    private JButton btnChooseFile;
    private JButton btnRemoveFile;
    private JButton btnSubmit;
    private JButton btnClear;

    private File selectedEvidenceFile = null;

    public SubmitComplaint(Student student, Runnable onSubmitCallback) {
        this.currentStudent = student;
        this.onComplaintSubmittedCallback = onSubmitCallback;
        setLayout(new BorderLayout());
        setBackground(Utility.BG_LIGHT);

        initComponents();
    }

    private void initComponents() {
        // Container with scroll for responsiveness
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Utility.BG_LIGHT);
        container.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = Utility.createCardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(25, 30, 25, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.weightx = 1.0;

        // Header inside card
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        JLabel lblHeader = new JLabel("Lodge a New Hostel Grievance");
        lblHeader.setFont(Utility.FONT_HEADER);
        lblHeader.setForeground(Utility.PRIMARY);

        JLabel lblSub = new JLabel("Provide clear and concise details to help the hostel administration resolve the issue promptly.");
        lblSub.setFont(Utility.FONT_SMALL);
        lblSub.setForeground(Utility.TEXT_MUTED);

        titlePanel.add(lblHeader, BorderLayout.NORTH);
        titlePanel.add(lblSub, BorderLayout.SOUTH);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(titlePanel, gbc);
        gbc.gridwidth = 1;

        // Fields Initialization
        txtTitle = Utility.createTextField(20);
        cmbCategory = Utility.createComboBox(Utility.COMPLAINT_CATEGORIES);
        txtDescription = Utility.createTextArea(5, 20);

        String[] blocks = {"Block-A", "Block-B", "Block-C", "Block-D", "Block-E"};
        cmbBlock = Utility.createComboBox(blocks);
        if (currentStudent != null && currentStudent.getHostelBlock() != null) {
            cmbBlock.setSelectedItem(currentStudent.getHostelBlock());
        }

        txtRoom = Utility.createTextField(10);
        if (currentStudent != null && currentStudent.getRoomNumber() != null) {
            txtRoom.setText(currentStudent.getRoomNumber());
        }

        cmbPriority = Utility.createComboBox(Utility.PRIORITY_OPTIONS);
        cmbPriority.setSelectedItem("Medium");

        // Row 1: Title
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        card.add(createFieldWrapper("Complaint Title *", txtTitle, "Brief summary of the issue (e.g., Leaking water tap in Room 204)"), gbc);
        gbc.gridwidth = 1;

        // Row 2: Category & Priority
        gbc.gridx = 0; gbc.gridy = 2;
        card.add(createFieldWrapper("Category *", cmbCategory, "Select the type of grievance"), gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        card.add(createFieldWrapper("Priority Level *", cmbPriority, "Urgency level of the complaint"), gbc);

        // Row 3: Block & Room
        gbc.gridx = 0; gbc.gridy = 3;
        card.add(createFieldWrapper("Hostel Block *", cmbBlock, "Location block"), gbc);
        gbc.gridx = 1; gbc.gridy = 3;
        card.add(createFieldWrapper("Room / Area Number *", txtRoom, "Specific room or area number"), gbc);

        // Row 4: Description
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        JScrollPane descScroll = new JScrollPane(txtDescription);
        descScroll.setBorder(null);
        card.add(createFieldWrapper("Detailed Description *", descScroll, "Explain the problem clearly including when it started"), gbc);
        gbc.gridwidth = 1;

        // Row 5: Evidence Attachment
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        JPanel uploadPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        uploadPanel.setOpaque(false);

        btnChooseFile = Utility.createSecondaryButton("Choose Image Evidence (Optional)");
        btnRemoveFile = Utility.createDangerButton("Remove");
        btnRemoveFile.setVisible(false);

        lblSelectedFileName = new JLabel("No image selected (Max 5MB: JPG, PNG)");
        lblSelectedFileName.setFont(Utility.FONT_SMALL);
        lblSelectedFileName.setForeground(Utility.TEXT_MUTED);

        uploadPanel.add(btnChooseFile);
        uploadPanel.add(btnRemoveFile);
        uploadPanel.add(lblSelectedFileName);

        card.add(createFieldWrapper("Evidence Attachment", uploadPanel, "Upload a photograph of the fault or damage to accelerate resolution"), gbc);
        gbc.gridwidth = 1;

        // Row 6: Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionPanel.setOpaque(false);

        btnClear = Utility.createSecondaryButton("Clear Form");
        btnSubmit = Utility.createPrimaryButton("Submit Complaint");

        actionPanel.add(btnClear);
        actionPanel.add(btnSubmit);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 10, 8, 10);
        card.add(actionPanel, gbc);

        container.add(card);
        JScrollPane mainScroll = new JScrollPane(container);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        // Listeners
        btnChooseFile.addActionListener(e -> chooseFile());
        btnRemoveFile.addActionListener(e -> removeFile());
        btnClear.addActionListener(e -> resetForm());
        btnSubmit.addActionListener(e -> handleSubmit());
    }

    private JPanel createFieldWrapper(String labelText, JComponent component, String hint) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 4));
        wrapper.setOpaque(false);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        header.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Utility.FONT_BODY_BOLD);
        lbl.setForeground(Utility.TEXT_DARK);
        header.add(lbl);

        if (hint != null && !hint.isEmpty()) {
            JLabel lblHint = new JLabel("(" + hint + ")");
            lblHint.setFont(Utility.FONT_SMALL);
            lblHint.setForeground(Utility.TEXT_MUTED);
            header.add(lblHint);
        }

        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(component, BorderLayout.CENTER);
        return wrapper;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Complaint Evidence Image");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.png, *.jpeg, *.gif)", "jpg", "jpeg", "png", "gif"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (file.length() > 5 * 1024 * 1024) {
                Utility.showError(this, "The selected image is larger than 5MB. Please choose a smaller image.");
                return;
            }
            selectedEvidenceFile = file;
            lblSelectedFileName.setText(file.getName() + " (" + (file.length() / 1024) + " KB)");
            lblSelectedFileName.setForeground(Utility.ACCENT);
            btnRemoveFile.setVisible(true);
        }
    }

    private void removeFile() {
        selectedEvidenceFile = null;
        lblSelectedFileName.setText("No image selected (Max 5MB: JPG, PNG)");
        lblSelectedFileName.setForeground(Utility.TEXT_MUTED);
        btnRemoveFile.setVisible(false);
    }

    private void resetForm() {
        txtTitle.setText("");
        txtDescription.setText("");
        if (currentStudent != null) {
            cmbBlock.setSelectedItem(currentStudent.getHostelBlock());
            txtRoom.setText(currentStudent.getRoomNumber());
        }
        cmbCategory.setSelectedIndex(0);
        cmbPriority.setSelectedItem("Medium");
        removeFile();
    }

    private void handleSubmit() {
        String title = txtTitle.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        String priority = (String) cmbPriority.getSelectedItem();
        String block = (String) cmbBlock.getSelectedItem();
        String room = txtRoom.getText().trim();
        String description = txtDescription.getText().trim();

        // Validations
        if (title.isEmpty()) {
            Utility.showError(this, "Please enter a complaint title.");
            txtTitle.requestFocus();
            return;
        }

        if (title.length() < 5) {
            Utility.showError(this, "Complaint title must be at least 5 characters.");
            txtTitle.requestFocus();
            return;
        }

        if (room.isEmpty()) {
            Utility.showError(this, "Please specify the room or area number.");
            txtRoom.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            Utility.showError(this, "Please describe the complaint in detail.");
            txtDescription.requestFocus();
            return;
        }

        if (description.length() < 10) {
            Utility.showError(this, "Description must be at least 10 characters long.");
            txtDescription.requestFocus();
            return;
        }

        // Save evidence image if attached
        String savedFileName = null;
        if (selectedEvidenceFile != null) {
            try {
                savedFileName = Utility.saveUploadedEvidence(this, selectedEvidenceFile);
            } catch (IOException ex) {
                Utility.showError(this, "Failed to upload image file: " + ex.getMessage());
                return;
            }
        }

        String complaintId = Utility.generateComplaintId();

        String insertSql = "INSERT INTO complaints (complaint_id, student_id, title, category, description, " +
                           "hostel_block, room_number, priority, status, evidence_image, created_at, updated_at) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDING', ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        String historySql = "INSERT INTO complaint_status_history (complaint_id, old_status, new_status, remarks, updated_by) " +
                            "VALUES (?, NULL, 'PENDING', 'Complaint lodged by student', ?)";

        String adminNotifSql = "INSERT INTO notifications (recipient_type, recipient_id, complaint_id, title, message) " +
                               "VALUES ('ADMIN', NULL, ?, ?, ?)";

        String studentNotifSql = "INSERT INTO notifications (recipient_type, recipient_id, complaint_id, title, message) " +
                                 "VALUES ('STUDENT', ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement histStmt = conn.prepareStatement(historySql);
                 PreparedStatement adminNotifStmt = conn.prepareStatement(adminNotifSql);
                 PreparedStatement stuNotifStmt = conn.prepareStatement(studentNotifSql)) {

                // 1. Insert Complaint
                insertStmt.setString(1, complaintId);
                insertStmt.setString(2, currentStudent.getStudentId());
                insertStmt.setString(3, title);
                insertStmt.setString(4, category);
                insertStmt.setString(5, description);
                insertStmt.setString(6, block);
                insertStmt.setString(7, room);
                insertStmt.setString(8, priority);
                insertStmt.setString(9, savedFileName);
                insertStmt.executeUpdate();

                // 2. Insert Status History
                histStmt.setString(1, complaintId);
                histStmt.setString(2, currentStudent.getFullName() + " (" + currentStudent.getStudentId() + ")");
                histStmt.executeUpdate();

                // 3. Admin Notification
                adminNotifStmt.setString(1, complaintId);
                adminNotifStmt.setString(2, "New " + priority + " Priority Complaint Lodged");
                adminNotifStmt.setString(3, "Student " + currentStudent.getFullName() + " lodged complaint #" + complaintId + ": " + title + " in " + block + ", Room " + room);
                adminNotifStmt.executeUpdate();

                // 4. Student Notification
                stuNotifStmt.setString(1, currentStudent.getStudentId());
                stuNotifStmt.setString(2, complaintId);
                stuNotifStmt.setString(3, "Complaint Successfully Lodged");
                stuNotifStmt.setString(4, "Your complaint #" + complaintId + " has been received with PENDING status. You can track progress anytime.");
                stuNotifStmt.executeUpdate();

                conn.commit();

                Utility.showSuccess(this, "Complaint Lodged Successfully!\n\nComplaint ID: " + complaintId + "\nStatus: PENDING\nPriority: " + priority +
                                          "\n\nYou can track updates and admin remarks under 'Track Complaint'.");

                resetForm();

                if (onComplaintSubmittedCallback != null) {
                    onComplaintSubmittedCallback.run();
                }

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            Utility.showError(this, "Database error lodging complaint: " + ex.getMessage());
        }
    }
}

