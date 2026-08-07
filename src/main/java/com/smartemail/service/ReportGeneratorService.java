package com.smartemail.service;

import com.smartemail.dao.EmailNotificationDao;
import com.smartemail.dao.StudySessionDao;
import com.smartemail.dao.TaskDao;
import com.smartemail.model.EmailNotification;
import com.smartemail.model.TaskItem;
import com.smartemail.utility.AppLogger;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportGeneratorService {

    private final EmailNotificationDao notificationDao = new EmailNotificationDao();
    private final TaskDao taskDao = new TaskDao();
    private final StudySessionDao studySessionDao = new StudySessionDao();

    public File generatePdfReport(int userId, String reportType, File targetFile) throws IOException {
        int totalNotifications = notificationDao.getTotalCount(userId);
        int todayNotifications = notificationDao.getTodayCount(userId);
        int pendingTasks = taskDao.getPendingTaskCount(userId);
        int completedTasks = taskDao.getCompletedTaskCount(userId);
        int totalStudyMins = studySessionDao.getTotalStudyMinutes(userId);
        int todayStudyMins = studySessionDao.getTodayStudyMinutes(userId);

        List<EmailNotification> notifications = notificationDao.getNotifications(userId, "", "All Categories", "All Status");
        List<TaskItem> tasks = taskDao.getTasksByUserId(userId);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Header Banner
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Smart Email & Message Notification System");
                contentStream.endText();

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 730);
                contentStream.showText(reportType.toUpperCase() + " SUMMARY REPORT - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
                contentStream.endText();

                // Separator Line
                contentStream.setLineWidth(1f);
                contentStream.moveTo(50, 715);
                contentStream.lineTo(550, 715);
                contentStream.stroke();

                int y = 680;

                // Executive Metrics
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, y);
                contentStream.showText("1. Productivity & Activity Overview");
                contentStream.endText();
                y -= 25;

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                String[] metrics = {
                    "• Total Important Email Notifications: " + totalNotifications + " (Today: " + todayNotifications + ")",
                    "• Pending Tasks: " + pendingTasks,
                    "• Completed Tasks: " + completedTasks,
                    "• Total Focus Study Time: " + (totalStudyMins / 60) + " hrs " + (totalStudyMins % 60) + " mins (Today: " + todayStudyMins + " mins)"
                };

                for (String m : metrics) {
                    contentStream.beginText();
                    contentStream.newLineAtOffset(65, y);
                    contentStream.showText(m);
                    contentStream.endText();
                    y -= 20;
                }

                y -= 15;
                // High Priority Email Alerts Section
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, y);
                contentStream.showText("2. Recent Important Email Notifications");
                contentStream.endText();
                y -= 25;

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                int count = 0;
                for (EmailNotification n : notifications) {
                    if (count >= 5) break;
                    String line = String.format("[%s] %s - %s (%s)", n.getCategory(), n.getSenderName(), sanitizeText(n.getSubject()), n.getPriority());
                    contentStream.beginText();
                    contentStream.newLineAtOffset(65, y);
                    contentStream.showText(truncate(line, 80));
                    contentStream.endText();
                    y -= 18;
                    count++;
                }

                y -= 15;
                // Tasks Summary Section
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 14);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, y);
                contentStream.showText("3. Actionable Tasks Status");
                contentStream.endText();
                y -= 25;

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                int taskCount = 0;
                for (TaskItem t : tasks) {
                    if (taskCount >= 5) break;
                    String line = String.format("[%s] %s (Priority: %s)", t.getStatus(), sanitizeText(t.getTitle()), t.getPriority());
                    contentStream.beginText();
                    contentStream.newLineAtOffset(65, y);
                    contentStream.showText(truncate(line, 80));
                    contentStream.endText();
                    y -= 18;
                    taskCount++;
                }

                // Footer
                contentStream.setLineWidth(0.5f);
                contentStream.moveTo(50, 60);
                contentStream.lineTo(550, 60);
                contentStream.stroke();

                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 9);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 45);
                contentStream.showText("Generated automatically by Smart Email & Message Notification System for Student Workspace.");
                contentStream.endText();
            }

            document.save(targetFile);
            AppLogger.info("PDF Report generated successfully: " + targetFile.getAbsolutePath());
            return targetFile;
        }
    }

    private String sanitizeText(String text) {
        if (text == null) return "";
        return text.replaceAll("[^\\x00-\\x7F]", ""); // strip non-ascii for PDFBox standard font
    }

    private String truncate(String str, int maxLen) {
        if (str.length() <= maxLen) return str;
        return str.substring(0, maxLen - 3) + "...";
    }
}
