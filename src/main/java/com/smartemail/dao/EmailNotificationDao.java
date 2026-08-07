package com.smartemail.dao;

import com.smartemail.database.DatabaseConnection;
import com.smartemail.model.EmailNotification;
import com.smartemail.utility.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmailNotificationDao {

    public boolean addNotification(EmailNotification notification) {
        String sql = "INSERT INTO email_notifications (user_id, sender_email, sender_name, subject, received_time, priority, status, category, message_preview) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, notification.getUserId());
            pstmt.setString(2, notification.getSenderEmail());
            pstmt.setString(3, notification.getSenderName());
            pstmt.setString(4, notification.getSubject());
            pstmt.setTimestamp(5, notification.getReceivedTime());
            pstmt.setString(6, notification.getPriority() != null ? notification.getPriority() : "MEDIUM");
            pstmt.setString(7, notification.getStatus() != null ? notification.getStatus() : "UNREAD");
            pstmt.setString(8, notification.getCategory() != null ? notification.getCategory() : "General");
            pstmt.setString(9, notification.getMessagePreview());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    notification.setNotificationId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            AppLogger.error("Error adding notification: " + e.getMessage(), e);
        }
        return false;
    }

    public List<EmailNotification> getNotifications(int userId, String search, String category, String statusFilter) {
        List<EmailNotification> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM email_notifications WHERE user_id = ?");

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(subject) LIKE ? OR LOWER(sender_name) LIKE ? OR LOWER(sender_email) LIKE ?)");
        }
        if (category != null && !category.equalsIgnoreCase("All Categories") && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
        }
        if (statusFilter != null && !statusFilter.equalsIgnoreCase("All Status") && !statusFilter.trim().isEmpty()) {
            sql.append(" AND status = ?");
        }

        sql.append(" ORDER BY received_time DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            pstmt.setInt(paramIndex++, userId);

            if (search != null && !search.trim().isEmpty()) {
                String term = "%" + search.trim().toLowerCase() + "%";
                pstmt.setString(paramIndex++, term);
                pstmt.setString(paramIndex++, term);
                pstmt.setString(paramIndex++, term);
            }
            if (category != null && !category.equalsIgnoreCase("All Categories") && !category.trim().isEmpty()) {
                pstmt.setString(paramIndex++, category);
            }
            if (statusFilter != null && !statusFilter.equalsIgnoreCase("All Status") && !statusFilter.trim().isEmpty()) {
                pstmt.setString(paramIndex++, statusFilter.toUpperCase());
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToNotification(rs));
            }
        } catch (SQLException e) {
            AppLogger.error("Error searching notifications: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean markAsRead(int notificationId, int userId) {
        String sql = "UPDATE email_notifications SET status = 'READ' WHERE notification_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error marking notification as read: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean deleteNotification(int notificationId, int userId) {
        String sql = "DELETE FROM email_notifications WHERE notification_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error deleting notification: " + e.getMessage(), e);
        }
        return false;
    }

    public int getUnreadCount(int userId) {
        String sql = "SELECT COUNT(*) FROM email_notifications WHERE user_id = ? AND status = 'UNREAD'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting unread count: " + e.getMessage(), e);
        }
        return 0;
    }

    public int getTotalCount(int userId) {
        String sql = "SELECT COUNT(*) FROM email_notifications WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting total count: " + e.getMessage(), e);
        }
        return 0;
    }

    public int getTodayCount(int userId) {
        String sql = "SELECT COUNT(*) FROM email_notifications WHERE user_id = ? AND CAST(received_time AS DATE) = CURRENT_DATE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting today's notification count: " + e.getMessage(), e);
        }
        return 0;
    }

    private EmailNotification mapResultSetToNotification(ResultSet rs) throws SQLException {
        EmailNotification n = new EmailNotification();
        n.setNotificationId(rs.getInt("notification_id"));
        n.setUserId(rs.getInt("user_id"));
        n.setSenderEmail(rs.getString("sender_email"));
        n.setSenderName(rs.getString("sender_name"));
        n.setSubject(rs.getString("subject"));
        n.setReceivedTime(rs.getTimestamp("received_time"));
        n.setPriority(rs.getString("priority"));
        n.setStatus(rs.getString("status"));
        n.setCategory(rs.getString("category"));
        n.setMessagePreview(rs.getString("message_preview"));
        return n;
    }
}
