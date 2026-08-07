package com.smartemail.controller;

import com.smartemail.dao.ImportantSenderDao;
import com.smartemail.model.ImportantSender;
import com.smartemail.service.AuthService;

import java.util.List;

public class SenderController {
    private final ImportantSenderDao senderDao = new ImportantSenderDao();

    public boolean addSender(String email, String name, String category) {
        if (AuthService.getCurrentUser() == null) return false;
        ImportantSender sender = new ImportantSender(0, AuthService.getCurrentUser().getUserId(), email, name, category, null);
        return senderDao.addSender(sender);
    }

    public boolean updateSender(int senderId, String email, String name, String category) {
        if (AuthService.getCurrentUser() == null) return false;
        ImportantSender sender = new ImportantSender(senderId, AuthService.getCurrentUser().getUserId(), email, name, category, null);
        return senderDao.updateSender(sender);
    }

    public boolean deleteSender(int senderId) {
        if (AuthService.getCurrentUser() == null) return false;
        return senderDao.deleteSender(senderId, AuthService.getCurrentUser().getUserId());
    }

    public List<ImportantSender> getAllSenders() {
        if (AuthService.getCurrentUser() == null) return List.of();
        return senderDao.getSendersByUserId(AuthService.getCurrentUser().getUserId());
    }
}
