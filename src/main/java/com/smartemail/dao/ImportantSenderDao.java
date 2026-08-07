package com.smartemail.dao;

import com.smartemail.database.DatabaseConnection;
import com.smartemail.model.ImportantSender;
import com.smartemail.utility.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ImportantSenderDao {

    public boolean addSender(ImportantSender sender) {
        String sql = "INSERT INTO important_senders (user_id, sender_email, sender_name, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, sender.getUserId());
            pstmt.setString(2, sender.getSenderEmail().trim().toLowerCase());
            pstmt.setString(3, sender.getSenderName());
            pstmt.setString(4, sender.getCategory());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    sender.setSenderId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            AppLogger.error("Error adding important sender: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean updateSender(ImportantSender sender) {
        String sql = "UPDATE important_senders SET sender_email = ?, sender_name = ?, category = ? WHERE sender_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sender.getSenderEmail().trim().toLowerCase());
            pstmt.setString(2, sender.getSenderName());
            pstmt.setString(3, sender.getCategory());
            pstmt.setInt(4, sender.getSenderId());
            pstmt.setInt(5, sender.getUserId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error updating important sender: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean deleteSender(int senderId, int userId) {
        String sql = "DELETE FROM important_senders WHERE sender_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, senderId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error deleting important sender: " + e.getMessage(), e);
        }
        return false;
    }

    public List<ImportantSender> getSendersByUserId(int userId) {
        List<ImportantSender> senders = new ArrayList<>();
        String sql = "SELECT * FROM important_senders WHERE user_id = ? ORDER BY category, sender_name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                senders.add(mapResultSetToSender(rs));
            }
        } catch (SQLException e) {
            AppLogger.error("Error fetching senders: " + e.getMessage(), e);
        }
        return senders;
    }

    public ImportantSender findByEmail(int userId, String email) {
        String sql = "SELECT * FROM important_senders WHERE user_id = ? AND LOWER(sender_email) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, email.trim().toLowerCase());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToSender(rs);
            }
        } catch (SQLException e) {
            AppLogger.error("Error finding sender by email: " + e.getMessage(), e);
        }
        return null;
    }

    private ImportantSender mapResultSetToSender(ResultSet rs) throws SQLException {
        ImportantSender sender = new ImportantSender();
        sender.setSenderId(rs.getInt("sender_id"));
        sender.setUserId(rs.getInt("user_id"));
        sender.setSenderEmail(rs.getString("sender_email"));
        sender.setSenderName(rs.getString("sender_name"));
        sender.setCategory(rs.getString("category"));
        sender.setCreatedAt(rs.getTimestamp("created_at"));
        return sender;
    }
}
