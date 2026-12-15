package hostelcomplaint;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility class for secure password hashing and verification using PBKDF2 with HMAC-SHA256.
 * Implements industry-standard cryptographic practices with salts and high iteration counts.
 */
public class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256; // 32 bytes
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Generates a cryptographically secure random salt in hexadecimal format.
     */
    public static String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return bytesToHex(salt);
    }

    /**
     * Hashes a password using PBKDF2 with the provided salt.
     *
     * @param password Char array of the password
     * @param saltHex Hex-encoded salt string
     * @return Hex-encoded password hash
     */
    public static String hashPassword(char[] password, String saltHex) {
        if (password == null || saltHex == null || saltHex.trim().isEmpty()) {
            throw new IllegalArgumentException("Password and salt must not be null or empty");
        }
        try {
            byte[] salt = hexToBytes(saltHex);
            PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error occurred while hashing password", e);
        }
    }

    /**
     * Verifies whether a raw password matches the stored hash and salt.
     * Uses constant-time comparison to prevent timing attacks.
     */
    public static boolean verifyPassword(char[] password, String storedHash, String storedSalt) {
        if (password == null || storedHash == null || storedSalt == null) {
            return false;
        }
        String calculatedHash = hashPassword(password, storedSalt);
        return slowEquals(hexToBytes(calculatedHash), hexToBytes(storedHash));
    }

    /**
     * Constant-time byte array comparison to prevent timing side-channel attacks.
     */
    private static boolean slowEquals(byte[] a, byte[] b) {
        if (a == null || b == null || a.length != b.length) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    public static byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    /**
     * Standalone main method to generate hashes for initial database population.
     */
    public static void main(String[] args) {
        String adminSalt = generateSalt();
        String adminHash = hashPassword("admin123".toCharArray(), adminSalt);
        System.out.println("--- DEFAULT ADMIN CREDENTIALS ---");
        System.out.println("Username: admin");
        System.out.println("Password: admin123");
        System.out.println("Salt: " + adminSalt);
        System.out.println("Hash: " + adminHash);

        String studentSalt = generateSalt();
        String studentHash = hashPassword("student123".toCharArray(), studentSalt);
        System.out.println("\n--- DEFAULT STUDENT CREDENTIALS ---");
        System.out.println("ID: STU2024001");
        System.out.println("Password: student123");
        System.out.println("Salt: " + studentSalt);
        System.out.println("Hash: " + studentHash);
    }
}

