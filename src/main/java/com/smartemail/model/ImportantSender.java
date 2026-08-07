package com.smartemail.model;

import java.sql.Timestamp;

public class ImportantSender {
    private int senderId;
    private int userId;
    private String senderEmail;
    private String senderName;
    private String category; // Faculty, College, Placement Cell, Examination Branch, Training Department, Personal
    private Timestamp createdAt;

    public ImportantSender() {}

    public ImportantSender(int senderId, int userId, String senderEmail, String senderName, String category, Timestamp createdAt) {
        this.senderId = senderId;
        this.userId = userId;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.category = category;
        this.createdAt = createdAt;
    }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
