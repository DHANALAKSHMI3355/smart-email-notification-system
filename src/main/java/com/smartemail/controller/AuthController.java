package com.smartemail.controller;

import com.smartemail.model.User;
import com.smartemail.service.AuthService;

public class AuthController {
    private final AuthService authService = new AuthService();

    public boolean register(String fullName, String email, String password, String securityQuestion, String securityAnswer) {
        return authService.register(fullName, email, password, securityQuestion, securityAnswer);
    }

    public boolean login(String email, String password) {
        return authService.login(email, password);
    }

    public void logout() {
        authService.logout();
    }

    public User getCurrentUser() {
        return AuthService.getCurrentUser();
    }

    public boolean resetPassword(String email, String securityAnswer, String newPassword) {
        return authService.resetPassword(email, securityAnswer, newPassword);
    }

    public boolean changePassword(String currentPassword, String newPassword) {
        return authService.changePassword(currentPassword, newPassword);
    }
}
