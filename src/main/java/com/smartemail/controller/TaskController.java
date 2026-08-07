package com.smartemail.controller;

import com.smartemail.dao.TaskDao;
import com.smartemail.model.TaskItem;
import com.smartemail.service.AuthService;

import java.sql.Timestamp;
import java.util.List;

public class TaskController {
    private final TaskDao taskDao = new TaskDao();

    public boolean addTask(String title, String description, Timestamp dueDate, String priority) {
        if (AuthService.getCurrentUser() == null) return false;
        TaskItem item = new TaskItem(0, AuthService.getCurrentUser().getUserId(), title, description, dueDate, priority, "PENDING", null);
        return taskDao.addTask(item);
    }

    public boolean updateTask(int taskId, String title, String description, Timestamp dueDate, String priority, String status) {
        if (AuthService.getCurrentUser() == null) return false;
        TaskItem item = new TaskItem(taskId, AuthService.getCurrentUser().getUserId(), title, description, dueDate, priority, status, null);
        return taskDao.updateTask(item);
    }

    public boolean deleteTask(int taskId) {
        if (AuthService.getCurrentUser() == null) return false;
        return taskDao.deleteTask(taskId, AuthService.getCurrentUser().getUserId());
    }

    public List<TaskItem> getAllTasks() {
        if (AuthService.getCurrentUser() == null) return List.of();
        return taskDao.getTasksByUserId(AuthService.getCurrentUser().getUserId());
    }

    public int getPendingCount() {
        if (AuthService.getCurrentUser() == null) return 0;
        return taskDao.getPendingTaskCount(AuthService.getCurrentUser().getUserId());
    }

    public int getCompletedCount() {
        if (AuthService.getCurrentUser() == null) return 0;
        return taskDao.getCompletedTaskCount(AuthService.getCurrentUser().getUserId());
    }
}
