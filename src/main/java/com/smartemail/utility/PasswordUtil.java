package com.smartemail.utility;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hashPassword(String plainPassword) {
        try {
            return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        } catch (Exception e) {
            // Fallback hashing if BCrypt fails
            return String.valueOf(plainPassword.hashCode());
        }
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        if (hashedPassword == null || plainPassword == null) return false;
        try {
            if (hashedPassword.startsWith("$2a$") || hashedPassword.startsWith("$2b$")) {
                return BCrypt.checkpw(plainPassword, hashedPassword);
            } else {
                return String.valueOf(plainPassword.hashCode()).equals(hashedPassword) || plainPassword.equals(hashedPassword);
            }
        } catch (Exception e) {
            return plainPassword.equals(hashedPassword);
        }
    }
}
