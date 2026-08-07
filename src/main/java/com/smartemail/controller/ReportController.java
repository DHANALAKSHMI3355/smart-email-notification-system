package com.smartemail.controller;

import com.smartemail.service.AuthService;
import com.smartemail.service.ReportGeneratorService;

import java.io.File;
import java.io.IOException;

public class ReportController {
    private final ReportGeneratorService reportService = new ReportGeneratorService();

    public File exportPdfReport(String reportType, File destFile) throws IOException {
        if (AuthService.getCurrentUser() == null) {
            throw new IllegalStateException("No user logged in.");
        }
        return reportService.generatePdfReport(AuthService.getCurrentUser().getUserId(), reportType, destFile);
    }
}
