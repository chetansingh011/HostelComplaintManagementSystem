package hostelcomplaint;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

/**
 * Design system, UI styling utilities, custom components, and helper functions
 * for the Hostel Complaint Management System.
 */
public class Utility {

    // --- COLOR PALETTE ---
    public static final Color PRIMARY = new Color(30, 41, 59);        // Dark Navy Blue #1E293B
    public static final Color PRIMARY_DARK = new Color(15, 23, 42);   // Darker Navy #0F172A
    public static final Color PRIMARY_LIGHT = new Color(51, 65, 85);  // #334155
    public static final Color SECONDARY = Color.WHITE;
    public static final Color ACCENT = new Color(13, 148, 136);       // Teal #0D9488
    public static final Color ACCENT_BLUE = new Color(2, 132, 199);   // Blue Accent #0284C7
    public static final Color BG_LIGHT = new Color(248, 250, 252);    // #F8FAFC
    public static final Color BG_CARD = Color.WHITE;
    public static final Color TEXT_DARK = new Color(15, 23, 42);      // #0F172A
    public static final Color TEXT_MUTED = new Color(100, 116, 139);  // #64748B
    public static final Color BORDER_COLOR = new Color(226, 232, 240);// #E2E8F0

    // Status Colors
    public static final Color STATUS_PENDING = new Color(217, 119, 6);        // Orange/Amber
    public static final Color STATUS_UNDER_REVIEW = new Color(124, 58, 237);  // Purple
    public static final Color STATUS_IN_PROGRESS = new Color(37, 99, 235);    // Blue
    public static final Color STATUS_RESOLVED = new Color(22, 163, 74);       // Green
    public static final Color STATUS_REJECTED = new Color(220, 38, 38);       // Red

    // Priority Colors
    public static final Color PRIORITY_LOW = new Color(100, 116, 139);
    public static final Color PRIORITY_MEDIUM = new Color(2, 132, 199);
    public static final Color PRIORITY_HIGH = new Color(217, 119, 6);
    public static final Color PRIORITY_URGENT = new Color(220, 38, 38);

    // --- FONTS ---
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);

    // Categories array
    public static final String[] COMPLAINT_CATEGORIES = {
        "Electricity Problem",
        "Water Supply Problem",
        "Bathroom / Washroom Problem",
        "Cleaning and Hygiene",
        "Food Quality",
        "Internet / Wi-Fi Problem",
        "Furniture Damage",
        "Security Issue",
        "Plumbing Problem",
        "Other"
    };

    // Priority options
    public static final String[] PRIORITY_OPTIONS = {
        "Low",
        "Medium",
        "High",
        "Urgent"
    };

    // Complaint status options
    public static final String[] STATUS_OPTIONS = {
        "PENDING",
        "UNDER REVIEW",
        "IN PROGRESS",
        "RESOLVED",
        "REJECTED"
    };

    // --- BUTTON CREATORS ---

    public static JButton createPrimaryButton(String text) {
        return createCustomButton(text, ACCENT, Color.WHITE, new Color(15, 118, 110));
    }

    public static JButton createDarkButton(String text) {
        return createCustomButton(text, PRIMARY, Color.WHITE, PRIMARY_DARK);
    }

    public static JButton createSecondaryButton(String text) {
        return createCustomButton(text, new Color(241, 245, 249), TEXT_DARK, new Color(226, 232, 240));
    }

    public static JButton createDangerButton(String text) {
        return createCustomButton(text, STATUS_REJECTED, Color.WHITE, new Color(185, 28, 28));
    }

    public static JButton createSuccessButton(String text) {
        return createCustomButton(text, STATUS_RESOLVED, Color.WHITE, new Color(21, 128, 61));
    }

    public static JButton createCustomButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color currentBg = getModel().isRollover() ? hoverBg : bg;
                if (getModel().isPressed()) {
                    currentBg = hoverBg.darker();
                }
                g2.setColor(currentBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    // --- FORM COMPONENT CREATORS ---

    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_DARK);
        tf.setCaretColor(PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return tf;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_BODY);
        pf.setForeground(TEXT_DARK);
        pf.setCaretColor(PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return pf;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        return combo;
    }

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea ta = new JTextArea(rows, cols);
        ta.setFont(FONT_BODY);
        ta.setForeground(TEXT_DARK);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return ta;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        return card;
    }

    public static JPanel createStatCard(String count, String title, String subtitle, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));

                // Left decorative colored indicator strip
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Float(0, 0, 8, getHeight(), 14, 14));

                // Subtle card border
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 22, 16, 16));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel lblCount = new JLabel(count);
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblCount.setForeground(color);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SUBTITLE);
        lblTitle.setForeground(TEXT_DARK);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(TEXT_MUTED);

        content.add(lblCount);
        content.add(Box.createVerticalStrut(4));
        content.add(lblTitle);
        content.add(Box.createVerticalStrut(2));
        content.add(lblSub);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // --- TABLE STYLING ---

    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_DARK);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(224, 242, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(PRIMARY);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(FONT_BODY_BOLD);
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        headerRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
    }

    /**
     * Custom TableCellRenderer to display status and priority as rounded pill badges.
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String text = value == null ? "" : value.toString();
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setOpaque(true);
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());

            Color badgeBg = new Color(241, 245, 249);
            Color badgeFg = TEXT_DARK;

            if (text.equalsIgnoreCase("PENDING")) {
                badgeBg = new Color(254, 243, 199);
                badgeFg = STATUS_PENDING;
            } else if (text.equalsIgnoreCase("UNDER REVIEW")) {
                badgeBg = new Color(243, 232, 255);
                badgeFg = STATUS_UNDER_REVIEW;
            } else if (text.equalsIgnoreCase("IN PROGRESS")) {
                badgeBg = new Color(219, 234, 254);
                badgeFg = STATUS_IN_PROGRESS;
            } else if (text.equalsIgnoreCase("RESOLVED")) {
                badgeBg = new Color(220, 252, 231);
                badgeFg = STATUS_RESOLVED;
            } else if (text.equalsIgnoreCase("REJECTED")) {
                badgeBg = new Color(254, 226, 226);
                badgeFg = STATUS_REJECTED;
            } else if (text.equalsIgnoreCase("Urgent")) {
                badgeBg = new Color(254, 226, 226);
                badgeFg = PRIORITY_URGENT;
            } else if (text.equalsIgnoreCase("High")) {
                badgeBg = new Color(254, 243, 199);
                badgeFg = PRIORITY_HIGH;
            } else if (text.equalsIgnoreCase("Medium")) {
                badgeBg = new Color(224, 242, 254);
                badgeFg = PRIORITY_MEDIUM;
            } else if (text.equalsIgnoreCase("Low")) {
                badgeBg = new Color(241, 245, 249);
                badgeFg = PRIORITY_LOW;
            } else if (text.equalsIgnoreCase("ACTIVE")) {
                badgeBg = new Color(220, 252, 231);
                badgeFg = STATUS_RESOLVED;
            } else if (text.equalsIgnoreCase("INACTIVE")) {
                badgeBg = new Color(254, 226, 226);
                badgeFg = STATUS_REJECTED;
            }

            final Color fBg = badgeBg;
            final Color fFg = badgeFg;
            final String fText = text;

            JLabel badge = new JLabel(fText) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(fBg);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setOpaque(false);
            badge.setForeground(fFg);
            badge.setFont(FONT_SMALL_BOLD);
            badge.setBorder(new EmptyBorder(4, 12, 4, 12));
            panel.add(badge);

            return panel;
        }
    }

    // --- DIALOG HELPERS ---

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String message, String title) {
        int choice = JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    // --- FILE AND COMPLAINT ID UTILITIES ---

    /**
     * Generates a unique, professional complaint ID: CMP-YYYYMMDD-XXXX
     */
    public static String generateComplaintId() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String datePart = sdf.format(new Date());
        Random random = new Random();
        int randomPart = 1000 + random.nextInt(9000);
        return "CMP-" + datePart + "-" + randomPart;
    }

    /**
     * Saves an uploaded file to the configured uploads directory.
     * Validates image extension and enforces maximum file size (5 MB).
     *
     * @param sourceFile File selected by the user
     * @return Saved relative file path or filename, or null if invalid
     */
    public static String saveUploadedEvidence(Component parent, File sourceFile) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }

        // Validate file size (max 5 MB)
        long maxBytes = 5 * 1024 * 1024;
        if (sourceFile.length() > maxBytes) {
            showError(parent, "The selected file exceeds 5MB size limit. Please upload a smaller image.");
            return null;
        }

        // Validate extension
        String name = sourceFile.getName().toLowerCase();
        if (!name.endsWith(".jpg") && !name.endsWith(".jpeg") && !name.endsWith(".png") && !name.endsWith(".gif")) {
            showError(parent, "Only JPG, JPEG, PNG, or GIF image files are allowed as evidence.");
            return null;
        }

        String uploadsDir = DBConnection.getUploadsDir();
        String extension = name.substring(name.lastIndexOf('.'));
        String uniqueFileName = "evidence_" + System.currentTimeMillis() + "_" + (new Random().nextInt(9000) + 1000) + extension;
        File targetFile = new File(uploadsDir, uniqueFileName);

        Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return uniqueFileName;
    }

    /**
     * Exports table data to a CSV file.
     */
    public static boolean exportTableToCSV(JTable table, File file) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            TableColumnModel colModel = table.getColumnModel();
            int colCount = colModel.getColumnCount();

            // Write Headers
            for (int i = 0; i < colCount; i++) {
                bw.write("\"" + table.getColumnName(i).replace("\"", "\"\"") + "\"");
                if (i < colCount - 1) {
                    bw.write(",");
                }
            }
            bw.newLine();

            // Write Rows
            for (int r = 0; r < table.getRowCount(); r++) {
                for (int c = 0; c < colCount; c++) {
                    Object val = table.getValueAt(r, c);
                    String str = val == null ? "" : val.toString();
                    bw.write("\"" + str.replace("\"", "\"\"") + "\"");
                    if (c < colCount - 1) {
                        bw.write(",");
                    }
                }
                bw.newLine();
            }
            bw.flush();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}

