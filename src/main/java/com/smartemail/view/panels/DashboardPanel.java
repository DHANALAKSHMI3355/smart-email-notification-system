package com.smartemail.view.panels;

import com.smartemail.controller.FocusController;
import com.smartemail.controller.NotificationController;
import com.smartemail.controller.TaskController;
import com.smartemail.service.EmailMonitorService;
import com.smartemail.service.AuthService;
import com.smartemail.view.components.MetricCard;
import com.smartemail.view.components.ProductivityChartPanel;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private final NotificationController notificationController;
    private final TaskController taskController;
    private final FocusController focusController;
    private final EmailMonitorService emailMonitorService;

    private MetricCard cardTotalEmails;
    private MetricCard cardTodayNotifications;
    private MetricCard cardPendingTasks;
    private MetricCard cardCompletedTasks;
    private MetricCard cardTotalStudyTime;

    private ProductivityChartPanel productivityChart;
    private JLabel welcomeLabel;

    public DashboardPanel(NotificationController nc, TaskController tc, FocusController fc, EmailMonitorService ems) {
        this.notificationController = nc;
        this.taskController = tc;
        this.focusController = fc;
        this.emailMonitorService = ems;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        welcomeLabel = new JLabel("Welcome to Student Dashboard");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JButton simulateEmailBtn = new JButton("⚡ Simulate Incoming Email Alert");
        simulateEmailBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        simulateEmailBtn.setBackground(new Color(255, 153, 0));
        simulateEmailBtn.setForeground(Color.BLACK);
        simulateEmailBtn.setFocusPainted(false);
        simulateEmailBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        simulateEmailBtn.addActionListener(e -> {
            if (AuthService.getCurrentUser() != null) {
                emailMonitorService.simulateIncomingImportantEmail(AuthService.getCurrentUser().getUserId());
                refreshData();
            }
        });

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(simulateEmailBtn, BorderLayout.EAST);

        // Metric Cards Grid
        JPanel cardsGrid = new JPanel(new GridLayout(1, 5, 15, 15));
        cardsGrid.setOpaque(false);

        cardTotalEmails = new MetricCard("Total Notifications", "0", new Color(0, 122, 255));
        cardTodayNotifications = new MetricCard("Today's Alerts", "0", new Color(255, 153, 0));
        cardPendingTasks = new MetricCard("Pending Tasks", "0", new Color(220, 53, 69));
        cardCompletedTasks = new MetricCard("Completed Tasks", "0", new Color(40, 167, 69));
        cardTotalStudyTime = new MetricCard("Total Focus Time", "0m", new Color(153, 102, 255));

        cardsGrid.add(cardTotalEmails);
        cardsGrid.add(cardTodayNotifications);
        cardsGrid.add(cardPendingTasks);
        cardsGrid.add(cardCompletedTasks);
        cardsGrid.add(cardTotalStudyTime);

        // Center Content - Chart & Quick Actions
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);

        productivityChart = new ProductivityChartPanel();

        centerPanel.add(cardsGrid, BorderLayout.NORTH);
        centerPanel.add(productivityChart, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void refreshData() {
        if (AuthService.getCurrentUser() != null) {
            welcomeLabel.setText("Welcome, " + AuthService.getCurrentUser().getFullName() + "!");
        }

        int totalEmails = notificationController.getTotalCount();
        int todayEmails = notificationController.getTodayCount();
        int pendingTasks = taskController.getPendingCount();
        int completedTasks = taskController.getCompletedCount();
        int totalStudyMins = focusController.getTotalStudyMinutes();

        cardTotalEmails.setValue(String.valueOf(totalEmails));
        cardTodayNotifications.setValue(String.valueOf(todayEmails));
        cardPendingTasks.setValue(String.valueOf(pendingTasks));
        cardCompletedTasks.setValue(String.valueOf(completedTasks));
        cardTotalStudyTime.setValue((totalStudyMins / 60) + "h " + (totalStudyMins % 60) + "m");

        Map<String, Integer> chartData = focusController.getLast7DaysStudyMinutes();
        productivityChart.setData(chartData);
    }
}
