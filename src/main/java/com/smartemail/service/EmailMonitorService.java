package com.smartemail.service;

import com.smartemail.dao.EmailNotificationDao;
import com.smartemail.dao.ImportantSenderDao;
import com.smartemail.model.EmailNotification;
import com.smartemail.model.ImportantSender;
import com.smartemail.utility.AppLogger;

import jakarta.mail.*;
import jakarta.mail.search.FlagTerm;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class EmailMonitorService {

    private final ImportantSenderDao senderDao = new ImportantSenderDao();
    private final EmailNotificationDao notificationDao = new EmailNotificationDao();

    private ScheduledExecutorService scheduler;
    private boolean isMonitoring = false;
    private Runnable onNewNotificationCallback;

    // Configurable IMAP details
    private String mailHost = "imap.gmail.com";
    private int mailPort = 993;
    private String emailAddress = "";
    private String appPassword = "";
    private boolean useLiveImap = false;

    public void startMonitoring(int userId, Runnable callback) {
        this.onNewNotificationCallback = callback;
        if (isMonitoring) return;

        isMonitoring = true;
        scheduler = Executors.newSingleThreadScheduledExecutor();

        AppLogger.info("Email Monitoring Service started (Interval: 1 Minute)...");

        scheduler.scheduleAtFixedRate(() -> {
            try {
                if (useLiveImap && !emailAddress.isEmpty() && !appPassword.isEmpty()) {
                    pollLiveInbox(userId);
                } else {
                    AppLogger.info("Email Monitor polling tick... (Live IMAP disabled or missing credentials; running background check)");
                }
            } catch (Exception e) {
                AppLogger.error("Error during email polling execution: " + e.getMessage(), e);
            }
        }, 0, 1, TimeUnit.MINUTES);
    }

    public void stopMonitoring() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        isMonitoring = false;
        AppLogger.info("Email Monitoring Service stopped.");
    }

    public void configureImap(String host, int port, String email, String password, boolean enableLive) {
        this.mailHost = host;
        this.mailPort = port;
        this.emailAddress = email;
        this.appPassword = password;
        this.useLiveImap = enableLive;
    }

    private void pollLiveInbox(int userId) {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        properties.put("mail.imaps.host", mailHost);
        properties.put("mail.imaps.port", String.valueOf(mailPort));
        properties.put("mail.imaps.ssl.enable", "true");

        try {
            Session emailSession = Session.getDefaultInstance(properties);
            Store store = emailSession.getStore("imaps");
            store.connect(mailHost, emailAddress, appPassword);

            Folder emailFolder = store.getFolder("INBOX");
            emailFolder.open(Folder.READ_ONLY);

            // Fetch unread messages
            Message[] messages = emailFolder.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
            List<ImportantSender> importantSenders = senderDao.getSendersByUserId(userId);

            for (Message message : messages) {
                Address[] fromAddresses = message.getFrom();
                if (fromAddresses == null || fromAddresses.length == 0) continue;

                String rawSender = fromAddresses[0].toString();
                String senderEmail = extractEmailAddress(rawSender);
                String senderName = extractSenderName(rawSender);

                // Match with Important Senders table
                ImportantSender matchedSender = findMatchingSender(importantSenders, senderEmail);

                if (matchedSender != null) {
                    String subject = message.getSubject() != null ? message.getSubject() : "No Subject";
                    Date receivedDate = message.getReceivedDate() != null ? message.getReceivedDate() : new Date();
                    String preview = getMessagePreview(message);
                    String priority = determinePriority(matchedSender.getCategory(), subject);

                    EmailNotification notification = new EmailNotification(
                            0, userId, senderEmail, matchedSender.getSenderName(),
                            subject, new Timestamp(receivedDate.getTime()), priority, "UNREAD",
                            matchedSender.getCategory(), preview
                    );

                    boolean saved = notificationDao.addNotification(notification);
                    if (saved) {
                        triggerAlert(notification);
                    }
                }
            }

            emailFolder.close(false);
            store.close();
        } catch (Exception e) {
            AppLogger.error("IMAP Email Sync Error: " + e.getMessage());
        }
    }

    /**
     * Simulation method for instant offline testing and demoing
     */
    public void simulateIncomingImportantEmail(int userId) {
        List<ImportantSender> senders = senderDao.getSendersByUserId(userId);
        if (senders.isEmpty()) {
            AppLogger.warn("No important senders found in database for user #" + userId);
            return;
        }

        Random rand = new Random();
        ImportantSender sender = senders.get(rand.nextInt(senders.size()));

        String[] sampleSubjects = {
            "Urgent: Campus Placement Drive Registration",
            "Mid-Term Examination Datesheet Updated",
            "Project Review & Viva Schedule Notice",
            "Hackathon & Workshop Registration Invitation",
            "Important Notice regarding Fees & Scholarship"
        };
        String subject = sampleSubjects[rand.nextInt(sampleSubjects.length)];
        String preview = "Dear Student, please be informed that important actions are required regarding " + subject + ". Kindly check portal.";
        String priority = determinePriority(sender.getCategory(), subject);

        EmailNotification notification = new EmailNotification(
                0, userId, sender.getSenderEmail(), sender.getSenderName(),
                subject, new Timestamp(System.currentTimeMillis()), priority, "UNREAD",
                sender.getCategory(), preview
        );

        boolean saved = notificationDao.addNotification(notification);
        if (saved) {
            triggerAlert(notification);
        }
    }

    private void triggerAlert(EmailNotification notification) {
        AppLogger.info("IMPORTANT EMAIL DETECTED! Sender: " + notification.getSenderName() + " (" + notification.getSenderEmail() + ")");

        SystemTrayManager.displayNotification(
                "Important Email: " + notification.getSenderName(),
                "Subject: " + notification.getSubject(),
                notification.getCategory(),
                notification.getPriority(),
                () -> {
                    if (onNewNotificationCallback != null) {
                        onNewNotificationCallback.run();
                    }
                }
        );

        if (onNewNotificationCallback != null) {
            onNewNotificationCallback.run();
        }
    }

    private ImportantSender findMatchingSender(List<ImportantSender> list, String email) {
        for (ImportantSender s : list) {
            if (s.getSenderEmail().equalsIgnoreCase(email.trim())) {
                return s;
            }
        }
        return null;
    }

    private String determinePriority(String category, String subject) {
        String sub = subject.toLowerCase();
        if (sub.contains("urgent") || sub.contains("placement") || sub.contains("exam") || "Placement Cell".equalsIgnoreCase(category) || "Examination Branch".equalsIgnoreCase(category)) {
            return "HIGH";
        } else if ("Faculty".equalsIgnoreCase(category) || "Training Department".equalsIgnoreCase(category)) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String extractEmailAddress(String raw) {
        if (raw.contains("<") && raw.contains(">")) {
            return raw.substring(raw.indexOf("<") + 1, raw.indexOf(">")).trim();
        }
        return raw.trim();
    }

    private String extractSenderName(String raw) {
        if (raw.contains("<")) {
            return raw.substring(0, raw.indexOf("<")).replace("\"", "").trim();
        }
        return raw;
    }

    private String getMessagePreview(Message message) {
        try {
            if (message.isMimeType("text/plain")) {
                String content = message.getContent().toString();
                return content.length() > 120 ? content.substring(0, 120) + "..." : content;
            }
        } catch (Exception e) {
            // ignore preview parse error
        }
        return "New email message received.";
    }

    public boolean isMonitoring() {
        return isMonitoring;
    }
}
