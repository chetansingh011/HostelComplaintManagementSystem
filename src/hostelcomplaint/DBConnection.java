package hostelcomplaint;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connectivity for Hostel Complaint Management System.
 * Loads connection configuration from config/db.properties with robust fallbacks.
 */
public class DBConnection {

    private static String dbUrl = "jdbc:mysql://localhost:3306/hostel_complaint_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static String dbUser = "root";
    private static String dbPassword = "";
    private static String uploadsDir = "uploads";

    static {
        loadConfig();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Warning: MySQL JDBC Driver class not found on classpath: " + e.getMessage());
        }
    }

    private static void loadConfig() {
        Properties props = new Properties();
        File configFile = new File("config/db.properties");

        if (configFile.exists()) {
            try (InputStream in = new FileInputStream(configFile)) {
                props.load(in);
                applyProperties(props);
                return;
            } catch (IOException e) {
                System.err.println("Error reading config/db.properties: " + e.getMessage());
            }
        }

        // Fallback to classpath
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                applyProperties(props);
            }
        } catch (IOException e) {
            System.err.println("Error reading classpath db.properties: " + e.getMessage());
        }
    }

    private static void applyProperties(Properties props) {
        if (props.containsKey("db.url")) {
            dbUrl = props.getProperty("db.url").trim();
        }
        if (props.containsKey("db.user")) {
            dbUser = props.getProperty("db.user").trim();
        }
        if (props.containsKey("db.password")) {
            dbPassword = props.getProperty("db.password").trim();
        }
        if (props.containsKey("uploads.dir")) {
            uploadsDir = props.getProperty("uploads.dir").trim();
        }
    }

    /**
     * Obtains a new connection to the MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Tests if the database connection can be established.
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    public static String getUploadsDir() {
        File dir = new File(uploadsDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return uploadsDir;
    }

    /**
     * Safely closes resources without throwing exceptions.
     */
    public static void closeQuietly(AutoCloseable... closeables) {
        for (AutoCloseable c : closeables) {
            if (c != null) {
                try {
                    c.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}

