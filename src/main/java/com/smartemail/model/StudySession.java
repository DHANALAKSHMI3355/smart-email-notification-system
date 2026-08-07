package com.smartemail.model;

import java.sql.Date;

public class StudySession {
    private int sessionId;
    private int userId;
    private Date sessionDate;
    private int durationMinutes;
    private boolean completed;

    public StudySession() {}

    public StudySession(int sessionId, int userId, Date sessionDate, int durationMinutes, boolean completed) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.sessionDate = sessionDate;
        this.durationMinutes = durationMinutes;
        this.completed = completed;
    }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Date getSessionDate() { return sessionDate; }
    public void setSessionDate(Date sessionDate) { this.sessionDate = sessionDate; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
