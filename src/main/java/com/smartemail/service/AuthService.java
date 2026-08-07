package com.smartemail.service;

import com.smartemail.dao.UserDao;
import com.smartemail.model.User;
import com.smartemail.utility.AppLogger;

public class AuthService {

    private static User currentUser = null;
    private final UserDao userDao = new UserDao();

    public boolean register(String fullName, String email, String password, String securityQuestion, String securityAnswer) {
        if (userDao.getUserByEmail(email) != null) {
            AppLogger.warn("Registration failed: Email already exists (" + email + ")");
            return false;
        }
        User user = new User(0, fullName, email, password, securityQuestion, securityAnswer, null);
        return userDao.registerUser(user);
    }

    public boolean login(String email, String password) {
        User user = userDao.authenticateUser(email, password);
        if (user != null) {
            currentUser = user;
            AppLogger.info("User logged in successfully: " + email);
            return true;
        }
        return false;
    }

    public void logout() {
        if (currentUser != null) {
            AppLogger.info("User logged out: " + currentUser.getEmail());
            currentUser = null;
        }
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public boolean resetPassword(String email, String securityAnswer, String newPassword) {
        return userDao.resetPasswordWithSecurityAnswer(email, securityAnswer, newPassword);
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        if (currentUser == null) return false;
        User authenticated = userDao.authenticateUser(currentUser.getEmail(), currentPassword);
        if (authenticated != null) {
            boolean updated = userDao.updatePassword(currentUser.getUserId(), newPassword);
            if (updated) {
                currentUser.setPassword(newPassword);
            }
            return updated;
        }
        return false;
    }
}
