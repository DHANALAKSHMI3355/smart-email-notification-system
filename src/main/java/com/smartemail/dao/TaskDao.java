package com.smartemail.dao;

import com.smartemail.database.DatabaseConnection;
import com.smartemail.model.TaskItem;
import com.smartemail.utility.AppLogger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {

    public boolean addTask(TaskItem task) {
        String sql = "INSERT INTO tasks (user_id, title, description, due_date, priority, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, task.getUserId());
            pstmt.setString(2, task.getTitle());
            pstmt.setString(3, task.getDescription());
            pstmt.setTimestamp(4, task.getDueDate());
            pstmt.setString(5, task.getPriority() != null ? task.getPriority() : "MEDIUM");
            pstmt.setString(6, task.getStatus() != null ? task.getStatus() : "PENDING");

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    task.setTaskId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            AppLogger.error("Error adding task: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean updateTask(TaskItem task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, due_date = ?, priority = ?, status = ? WHERE task_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setTimestamp(3, task.getDueDate());
            pstmt.setString(4, task.getPriority());
            pstmt.setString(5, task.getStatus());
            pstmt.setInt(6, task.getTaskId());
            pstmt.setInt(7, task.getUserId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error updating task: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean deleteTask(int taskId, int userId) {
        String sql = "DELETE FROM tasks WHERE task_id = ? AND user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, taskId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            AppLogger.error("Error deleting task: " + e.getMessage(), e);
        }
        return false;
    }

    public List<TaskItem> getTasksByUserId(int userId) {
        List<TaskItem> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY due_date ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            AppLogger.error("Error fetching tasks: " + e.getMessage(), e);
        }
        return list;
    }

    public int getPendingTaskCount(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting pending tasks count: " + e.getMessage(), e);
        }
        return 0;
    }

    public int getCompletedTaskCount(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND status = 'COMPLETED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            AppLogger.error("Error getting completed tasks count: " + e.getMessage(), e);
        }
        return 0;
    }

    private TaskItem mapResultSetToTask(ResultSet rs) throws SQLException {
        TaskItem item = new TaskItem();
        item.setTaskId(rs.getInt("task_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setDueDate(rs.getTimestamp("due_date"));
        item.setPriority(rs.getString("priority"));
        item.setStatus(rs.getString("status"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }
}
