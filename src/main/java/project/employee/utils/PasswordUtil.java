package project.employee.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for password hashing and security operations.
 * Provides methods for hashing passwords using SHA-256 algorithm
 * to ensure secure password storage and validation.
 */
public class PasswordUtil {
    
    /**
     * Hashes a password using SHA-256 algorithm.
     * 
     * @param password the plain text password to hash
     * @return the hashed password as a hexadecimal string
     * @throws RuntimeException if SHA-256 algorithm is not available
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
} 