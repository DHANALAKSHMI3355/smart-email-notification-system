package com.smartemail.model;

import java.sql.Timestamp;

public class EmailNotification {
    private int notificationId;
    private int userId;
    private String senderEmail;
    private String senderName;
    private String subject;
    private Timestamp receivedTime;
    private String priority; // HIGH, MEDIUM, LOW
    private String status;   // UNREAD, READ
    private String category; // Faculty, College, Placement Cell, Examination Branch, Training Department, Personal
    private String messagePreview;

    public EmailNotification() {}

    public EmailNotification(int notificationId, int userId, String senderEmail, String senderName, String subject, Timestamp receivedTime, String priority, String status, String category, String messagePreview) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.subject = subject;
        this.receivedTime = receivedTime;
        this.priority = priority;
        this.status = status;
        this.category = category;
        this.messagePreview = messagePreview;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public Timestamp getReceivedTime() { return receivedTime; }
    public void setReceivedTime(Timestamp receivedTime) { this.receivedTime = receivedTime; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMessagePreview() { return messagePreview; }
    public void setMessagePreview(String messagePreview) { this.messagePreview = messagePreview; }
}
