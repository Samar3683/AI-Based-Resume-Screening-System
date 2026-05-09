package com.recruitment.utilities;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password Utility class for secure password operations
 * Uses BCrypt for password hashing and verification
 */
public final class PasswordUtil {
    
    private static final int BCRYPT_ROUNDS = 12;

    private PasswordUtil() {
        // Prevent instantiation
    }

    /**
     * Hash password using BCrypt
     * @param plainTextPassword Plain text password
     * @return Hashed password
     */
    public static String hashPassword(String plainTextPassword) {
        if (plainTextPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    /**
     * Verify password against hash
     * @param plainTextPassword Plain text password
     * @param hashedPassword Hashed password from database
     * @return true if password matches
     */
    public static boolean verifyPassword(String plainTextPassword, String hashedPassword) {
        if (plainTextPassword == null || hashedPassword == null) {
            return false;
        }
        
        try {
            return BCrypt.checkpw(plainTextPassword, hashedPassword);
        } catch (Exception e) {
            // Log error but don't expose details
            LoggerUtil.getLogger(PasswordUtil.class).error("Password verification error", e);
            return false;
        }
    }
}