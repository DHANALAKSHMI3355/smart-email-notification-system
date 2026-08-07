package com.smartemail.view.panels;

import com.smartemail.controller.FocusController;
import com.smartemail.service.AuthService;
import com.smartemail.service.FocusTimerService;
import com.smartemail.view.components.CircularProgress;

import javax.swing.*;
import java.awt.*;

public class FocusAssistantPanel extends JPanel implements FocusTimerService.TimerListener {

    private final FocusController focusController;
    private FocusTimerService timerService;

    private CircularProgress circularProgress;
    private JLabel statusLabel;
    private JLabel todayStatsLabel;
    private JLabel totalStatsLabel;
    private JProgressBar targetProgressBar;

    private JButton startWorkBtn;
    private JButton startBreakBtn;
    private JButton pauseBtn;
    private JButton stopBtn;

    private JSpinner workMinSpinner;
    private JSpinner breakMinSpinner;

    public FocusAssistantPanel(FocusController fc) {
        this.focusController = fc;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel("Focus Assistant & Pomodoro Timer");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // Center Panel: Circular Timer
        JPanel timerPanel = new JPanel(new BorderLayout(10, 10));
        timerPanel.setOpaque(false);

        circularProgress = new CircularProgress();
        statusLabel = new JLabel("READY TO FOCUS", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statusLabel.setForeground(new Color(0, 122, 255));

        // Control Buttons
        startWorkBtn = new JButton("▶ Start Study Session");
        startWorkBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        startWorkBtn.setBackground(new Color(0, 122, 255));
        startWorkBtn.setForeground(Color.WHITE);
        startWorkBtn.addActionListener(e -> startWork());

        startBreakBtn = new JButton("☕ Take Break");
        startBreakBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        startBreakBtn.setBackground(new Color(40, 167, 69));
        startBreakBtn.setForeground(Color.WHITE);
        startBreakBtn.addActionListener(e -> startBreak());

        pauseBtn = new JButton("⏸ Pause");
        pauseBtn.addActionListener(e -> pause());

        stopBtn = new JButton("⏹ Reset");
        stopBtn.addActionListener(e -> resetTimer());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnRow.setOpaque(false);
        btnRow.add(startWorkBtn);
        btnRow.add(startBreakBtn);
        btnRow.add(pauseBtn);
        btnRow.add(stopBtn);

        // Timer Duration Config Spinners
        workMinSpinner = new JSpinner(new SpinnerNumberModel(25, 5, 120, 5));
        breakMinSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 30, 1));
        JButton applyDurationBtn = new JButton("Apply Custom Durations");
        applyDurationBtn.addActionListener(e -> {
            int w = (int) workMinSpinner.getValue();
            int b = (int) breakMinSpinner.getValue();
            if (timerService != null) {
                timerService.setDurations(w, b);
                circularProgress.setProgress(0.0, String.format("%02d:00", w));
            }
        });

        JPanel durationBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        durationBox.setOpaque(false);
        durationBox.add(new JLabel("Work (Mins):"));
        durationBox.add(workMinSpinner);
        durationBox.add(new JLabel("Break (Mins):"));
        durationBox.add(breakMinSpinner);
        durationBox.add(applyDurationBtn);

        JPanel centerBox = new JPanel();
        centerBox.setLayout(new BoxLayout(centerBox, BoxLayout.Y_AXIS));
        centerBox.setOpaque(false);
        centerBox.add(statusLabel);
        centerBox.add(Box.createVerticalStrut(10));
        centerBox.add(circularProgress);
        centerBox.add(Box.createVerticalStrut(10));
        centerBox.add(btnRow);
        centerBox.add(durationBox);

        // Right Stats Panel
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setPreferredSize(new Dimension(280, 0));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Daily Target & Productivity"));

        todayStatsLabel = new JLabel("Today's Focus: 0 mins");
        todayStatsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        totalStatsLabel = new JLabel("All-Time Focus: 0 hrs");
        totalStatsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel targetLabel = new JLabel("Daily Goal Progress (Target: 120 mins):");
        targetProgressBar = new JProgressBar(0, 120);
        targetProgressBar.setStringPainted(true);
        targetProgressBar.setForeground(new Color(0, 198, 255));

        statsPanel.add(todayStatsLabel);
        statsPanel.add(Box.createVerticalStrut(10));
        statsPanel.add(totalStatsLabel);
        statsPanel.add(Box.createVerticalStrut(20));
        statsPanel.add(targetLabel);
        statsPanel.add(Box.createVerticalStrut(8));
        statsPanel.add(targetProgressBar);

        add(titleLbl, BorderLayout.NORTH);
        add(centerBox, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.EAST);
    }

    public void refreshData() {
        if (AuthService.getCurrentUser() != null && timerService == null) {
            timerService = new FocusTimerService(AuthService.getCurrentUser().getUserId(), this);
        }

        int todayMins = focusController.getTodayStudyMinutes();
        int totalMins = focusController.getTotalStudyMinutes();

        todayStatsLabel.setText("Today's Focus: " + todayMins + " mins");
        totalStatsLabel.setText("All-Time Focus: " + (totalMins / 60) + " hrs " + (totalMins % 60) + " mins");

        targetProgressBar.setValue(Math.min(120, todayMins));
        targetProgressBar.setString(todayMins + " / 120 Mins");
    }

    private void startWork() {
        if (timerService != null) {
            timerService.startWorkSession();
            statusLabel.setText("DEEP STUDY WORK SESSION");
            statusLabel.setForeground(new Color(0, 122, 255));
            circularProgress.setRingColor(new Color(0, 122, 255));
        }
    }

    private void startBreak() {
        if (timerService != null) {
            timerService.startBreakSession();
            statusLabel.setText("REST & BREAK TIME");
            statusLabel.setForeground(new Color(40, 167, 69));
            circularProgress.setRingColor(new Color(40, 167, 69));
        }
    }

    private void pause() {
        if (timerService != null) {
            if (timerService.getState() == FocusTimerService.TimerState.PAUSED) {
                timerService.resumeTimer();
                pauseBtn.setText("⏸ Pause");
            } else {
                timerService.pauseTimer();
                statusLabel.setText("TIMER PAUSED");
                pauseBtn.setText("▶ Resume");
            }
        }
    }

    private void resetTimer() {
        if (timerService != null) {
            timerService.stopTimer();
            statusLabel.setText("READY TO FOCUS");
            pauseBtn.setText("⏸ Pause");
        }
    }

    @Override
    public void onTick(int remainingSeconds, double progressPercent, FocusTimerService.TimerState currentState) {
        int mins = remainingSeconds / 60;
        int secs = remainingSeconds % 60;
        String formattedTime = String.format("%02d:%02d", mins, secs);
        circularProgress.setProgress(progressPercent, formattedTime);
    }

    @Override
    public void onTimerComplete(FocusTimerService.TimerState completedState) {
        statusLabel.setText("SESSION COMPLETE!");
        refreshData();
    }
}
