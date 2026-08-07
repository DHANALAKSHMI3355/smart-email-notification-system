package com.smartemail.dao;

import com.smartemail.database.DatabaseConnection;
import com.smartemail.model.StudySession;
import com.smartemail.utility.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudySessionDao {

    public boolean logSession(StudySession session) {
        String sql = "INSERT INTO study_sessions (user_id, session_date, duration_minutes, completed) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, session.getUserId());
            pstmt.setDate(2, session.getSessionDate());
            pstmt.setInt(3, session.getDurationMinutes());
            pstmt.setBoolean(4, session.isCompleted());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    session.setSessionId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            AppLogger.error("Error logging study session: " + e.getMessage(), e);
        }
        return false;
    }

    public int getTotalStudyMinutes(int userId) {
        String sql = "SELECT SUM(duration_minutes) FROM study_sessions WHERE user_id = ? AND completed = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error calculating total study minutes: " + e.getMessage(), e);
        }
        return 0;
    }

    public int getTodayStudyMinutes(int userId) {
        String sql = "SELECT SUM(duration_minutes) FROM study_sessions WHERE user_id = ? AND session_date = CURRENT_DATE AND completed = TRUE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error calculating today study minutes: " + e.getMessage(), e);
        }
        return 0;
    }

    public Map<String, Integer> getLast7DaysStudyMinutes(int userId) {
        Map<String, Integer> map = new LinkedHashMap<>();
        // Query recent dates
        String sql = "SELECT session_date, SUM(duration_minutes) as total_mins FROM study_sessions WHERE user_id = ? AND completed = TRUE GROUP BY session_date ORDER BY session_date ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                map.put(rs.getDate("session_date").toString(), rs.getInt("total_mins"));
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting 7-day study minutes: " + e.getMessage(), e);
        }
        return map;
    }
}
