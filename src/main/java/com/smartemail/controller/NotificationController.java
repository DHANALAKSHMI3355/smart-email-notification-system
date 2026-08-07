package com.smartemail.controller;

import com.smartemail.dao.EmailNotificationDao;
import com.smartemail.model.EmailNotification;
import com.smartemail.service.AuthService;

import java.util.List;

public class NotificationController {
    private final EmailNotificationDao notificationDao = new EmailNotificationDao();

    public List<EmailNotification> getNotifications(String search, String category, String status) {
        if (AuthService.getCurrentUser() == null) return List.of();
        return notificationDao.getNotifications(AuthService.getCurrentUser().getUserId(), search, category, status);
    }

    public boolean markAsRead(int notificationId) {
        if (AuthService.getCurrentUser() == null) return false;
        return notificationDao.markAsRead(notificationId, AuthService.getCurrentUser().getUserId());
    }

    public boolean deleteNotification(int notificationId) {
        if (AuthService.getCurrentUser() == null) return false;
        return notificationDao.deleteNotification(notificationId, AuthService.getCurrentUser().getUserId());
    }

    public int getUnreadCount() {
        if (AuthService.getCurrentUser() == null) return 0;
        return notificationDao.getUnreadCount(AuthService.getCurrentUser().getUserId());
    }

    public int getTotalCount() {
        if (AuthService.getCurrentUser() == null) return 0;
        return notificationDao.getTotalCount(AuthService.getCurrentUser().getUserId());
    }

    public int getTodayCount() {
        if (AuthService.getCurrentUser() == null) return 0;
        return notificationDao.getTodayCount(AuthService.getCurrentUser().getUserId());
    }
}
