package com.smartemail.controller;

import com.smartemail.dao.StudySessionDao;
import com.smartemail.service.AuthService;

import java.util.Map;

public class FocusController {
    private final StudySessionDao studySessionDao = new StudySessionDao();

    public int getTotalStudyMinutes() {
        if (AuthService.getCurrentUser() == null) return 0;
        return studySessionDao.getTotalStudyMinutes(AuthService.getCurrentUser().getUserId());
    }

    public int getTodayStudyMinutes() {
        if (AuthService.getCurrentUser() == null) return 0;
        return studySessionDao.getTodayStudyMinutes(AuthService.getCurrentUser().getUserId());
    }

    public Map<String, Integer> getLast7DaysStudyMinutes() {
        if (AuthService.getCurrentUser() == null) return Map.of();
        return studySessionDao.getLast7DaysStudyMinutes(AuthService.getCurrentUser().getUserId());
    }
}
