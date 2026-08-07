package com.smartemail.dao;

import com.smartemail.database.DatabaseConnection;
import com.smartemail.model.User;
import com.smartemail.utility.AppLogger;
import com.smartemail.utility.PasswordUtil;

import java.sql.*;

public class UserDao {

    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (full_name, email, password, security_question, security_answer) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, PasswordUtil.hashPassword(user.getPassword()));
            pstmt.setString(4, user.getSecurityQuestion() != null ? user.getSecurityQuestion() : "What is your college roll number?");
            pstmt.setString(5, user.getSecurityAnswer() != null ? user.getSecurityAnswer() : "12345");

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    user.setUserId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            AppLogger.error("Error registering user: " + e.getMessage(), e);
        }
        return false;
    }

    public User authenticateUser(String email, String plainPassword) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedHashedPassword = rs.getString("password");
                if (PasswordUtil.checkPassword(plainPassword, storedHashedPassword)) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setPassword(storedHashedPassword);
                    user.setSecurityQuestion(rs.getString("security_question"));
                    user.setSecurityAnswer(rs.getString("security_answer"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    return user;
                }
            }
        } catch (SQLException e) {
            AppLogger.error("Error authenticating user: " + e.getMessage(), e);
        }
        return null;
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setSecurityQuestion(rs.getString("security_question"));
                user.setSecurityAnswer(rs.getString("security_answer"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                return user;
            }
        } catch (SQLException e) {
            AppLogger.error("Error retrieving user by email: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean updatePassword(int userId, String newPlainPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, PasswordUtil.hashPassword(newPlainPassword));
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error updating password: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean resetPasswordWithSecurityAnswer(String email, String securityAnswer, String newPlainPassword) {
        User user = getUserByEmail(email);
        if (user != null && user.getSecurityAnswer() != null && user.getSecurityAnswer().equalsIgnoreCase(securityAnswer.trim())) {
            return updatePassword(user.getUserId(), newPlainPassword);
        }
        return false;
    }
}
