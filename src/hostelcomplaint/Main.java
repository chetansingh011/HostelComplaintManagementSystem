package hostelcomplaint;

import java.io.File;
import javax.swing.*;

/**
 * Application Entry Point for the Hostel Complaint Management System.
 * Initializes desktop Look and Feel, verifies database connectivity,
 * ensures required assets directories exist, and launches the login window.
 */
public class Main {

    public static void main(String[] args) {
        // Enable high-DPI font rendering and anti-aliasing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Set modern System Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set System Look and Feel: " + e.getMessage());
        }

        // Ensure uploads directory exists
        File uploadsDir = new File(DBConnection.getUploadsDir());
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }

        // Test database connectivity in background
        boolean connected = DBConnection.testConnection();
        if (!connected) {
            System.err.println("Database connectivity check failed on startup!");
            System.err.println("Please ensure MySQL Server 8.0 is running and credentials in config/db.properties are correct.");
        } else {
            System.out.println("Database connection established successfully to hostel_complaint_db.");
        }

        // Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);

            if (!connected) {
                JOptionPane.showMessageDialog(loginFrame,
                    "Warning: Could not connect to MySQL database 'hostel_complaint_db'.\n\n" +
                    "Please make sure:\n" +
                    "1. MySQL Server 8.0 is running on localhost:3306.\n" +
                    "2. The database schema in database/database.sql has been executed.\n" +
                    "3. The credentials in config/db.properties are correct.\n\n" +
                    "The application interface will load, but database operations require an active MySQL connection.",
                    "Database Connection Notice",
                    JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}

