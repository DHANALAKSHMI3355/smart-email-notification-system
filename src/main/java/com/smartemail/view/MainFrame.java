package com.smartemail.view;

import com.smartemail.controller.*;
import com.smartemail.service.*;
import com.smartemail.utility.ThemeManager;
import com.smartemail.view.panels.*;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final AuthController authController = new AuthController();
    private final SenderController senderController = new SenderController();
    private final NotificationController notificationController = new NotificationController();
    private final TaskController taskController = new TaskController();
    private final FocusController focusController = new FocusController();
    private final ReportController reportController = new ReportController();

    private final EmailMonitorService emailMonitorService = new EmailMonitorService();
    private final TaskReminderService taskReminderService = new TaskReminderService();

    private CardLayout cardLayout;
    private JPanel contentCardsPanel;
    private JLabel userStatusLabel;

    private DashboardPanel dashboardPanel;
    private SendersPanel sendersPanel;
    private EmailMonitorPanel emailMonitorPanel;
    private NotificationHistoryPanel notificationHistoryPanel;
    private TaskManagerPanel taskManagerPanel;
    private FocusAssistantPanel focusAssistantPanel;
    private ReportsPanel reportsPanel;

    public MainFrame() {
        setTitle("Smart Email & Message Notification System");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        // System Tray Integration
        SystemTrayManager.initialize(this);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Left Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(new Color(28, 32, 38));

        JLabel brandLbl = new JLabel("<html><b style='color:#007AFF;'>SMART EMAIL</b><br><small style='color:#AAAAAA;'>Student Notification System</small></html>");
        brandLbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        brandLbl.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        sidebar.add(brandLbl);

        sidebar.add(createNavButton("📊 Dashboard", "DASHBOARD"));
        sidebar.add(createNavButton("⭐ Important Senders", "SENDERS"));
        sidebar.add(createNavButton("✉ Email Monitoring", "MONITOR"));
        sidebar.add(createNavButton("🔔 Notification History", "HISTORY"));
        sidebar.add(createNavButton("✅ Task Manager", "TASKS"));
        sidebar.add(createNavButton("⏱ Focus Assistant", "FOCUS"));
        sidebar.add(createNavButton("📈 Analytics Reports", "REPORTS"));

        sidebar.add(Box.createVerticalGlue());

        // Theme Toggle & Settings
        JButton themeBtn = new JButton("🌓 Toggle Dark / Light");
        themeBtn.setMaximumSize(new Dimension(200, 35));
        themeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        themeBtn.addActionListener(e -> ThemeManager.toggleTheme(this));

        JButton changePassBtn = new JButton("🔑 Change Password");
        changePassBtn.setMaximumSize(new Dimension(200, 35));
        changePassBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        changePassBtn.addActionListener(e -> {
            ChangePasswordDialog dlg = new ChangePasswordDialog(this, authController);
            dlg.setVisible(true);
        });

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setMaximumSize(new Dimension(200, 35));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> logout());

        sidebar.add(themeBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(changePassBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));

        // Center Content Panels with CardLayout
        cardLayout = new CardLayout();
        contentCardsPanel = new JPanel(cardLayout);

        dashboardPanel = new DashboardPanel(notificationController, taskController, focusController, emailMonitorService);
        sendersPanel = new SendersPanel(senderController);
        emailMonitorPanel = new EmailMonitorPanel(emailMonitorService);
        notificationHistoryPanel = new NotificationHistoryPanel(notificationController);
        taskManagerPanel = new TaskManagerPanel(taskController);
        focusAssistantPanel = new FocusAssistantPanel(focusController);
        reportsPanel = new ReportsPanel(reportController);

        contentCardsPanel.add(dashboardPanel, "DASHBOARD");
        contentCardsPanel.add(sendersPanel, "SENDERS");
        contentCardsPanel.add(emailMonitorPanel, "MONITOR");
        contentCardsPanel.add(notificationHistoryPanel, "HISTORY");
        contentCardsPanel.add(taskManagerPanel, "TASKS");
        contentCardsPanel.add(focusAssistantPanel, "FOCUS");
        contentCardsPanel.add(reportsPanel, "REPORTS");

        // Bottom Status Bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));
        statusBar.setBackground(new Color(22, 25, 30));

        userStatusLabel = new JLabel("Not Logged In");
        userStatusLabel.setForeground(Color.LIGHT_GRAY);
        userStatusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel versionLbl = new JLabel("v1.0.0 (MVC Architecture) | H2 & MySQL Supported");
        versionLbl.setForeground(Color.GRAY);
        versionLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        statusBar.add(userStatusLabel, BorderLayout.WEST);
        statusBar.add(versionLbl, BorderLayout.EAST);

        add(sidebar, BorderLayout.WEST);
        add(contentCardsPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(220, 42));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        btn.addActionListener(e -> showCard(cardName));
        return btn;
    }

    public void showCard(String cardName) {
        cardLayout.show(contentCardsPanel, cardName);
        refreshCurrentPanel(cardName);
    }

    private void refreshCurrentPanel(String cardName) {
        switch (cardName) {
            case "DASHBOARD" -> dashboardPanel.refreshData();
            case "SENDERS" -> sendersPanel.refreshData();
            case "MONITOR" -> emailMonitorPanel.refreshData();
            case "HISTORY" -> notificationHistoryPanel.refreshData();
            case "TASKS" -> taskManagerPanel.refreshData();
            case "FOCUS" -> focusAssistantPanel.refreshData();
            case "REPORTS" -> reportsPanel.refreshData();
        }
    }

    public void startBackgroundServices() {
        if (authController.getCurrentUser() != null) {
            userStatusLabel.setText("Logged in as: " + authController.getCurrentUser().getFullName() + " (" + authController.getCurrentUser().getEmail() + ")");

            // Start Email Monitoring & Task Reminder background pollers
            emailMonitorService.startMonitoring(authController.getCurrentUser().getUserId(), () -> {
                SwingUtilities.invokeLater(() -> dashboardPanel.refreshData());
            });

            taskReminderService.startScheduler(authController.getCurrentUser().getUserId(), () -> {
                SwingUtilities.invokeLater(() -> showCard("TASKS"));
            });

            showCard("DASHBOARD");
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            emailMonitorService.stopMonitoring();
            taskReminderService.stopScheduler();
            authController.logout();
            userStatusLabel.setText("Not Logged In");
            setVisible(false);

            LoginDialog login = new LoginDialog(this, authController);
            login.setVisible(true);
            if (login.isLoggedIn()) {
                setVisible(true);
                startBackgroundServices();
            } else {
                System.exit(0);
            }
        }
    }

    public AuthController getAuthController() {
        return authController;
    }
}
