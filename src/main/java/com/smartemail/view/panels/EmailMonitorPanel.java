package com.smartemail.view.panels;

import com.smartemail.service.EmailMonitorService;
import com.smartemail.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class EmailMonitorPanel extends JPanel {

    private final EmailMonitorService emailMonitorService;

    private JTextField hostField;
    private JTextField portField;
    private JTextField emailField;
    private JPasswordField passField;
    private JCheckBox liveImapCheckBox;
    private JLabel statusLabel;

    public EmailMonitorPanel(EmailMonitorService ems) {
        this.emailMonitorService = ems;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel("Email Monitoring & IMAP Configuration");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JPanel configBox = new JPanel();
        configBox.setLayout(new BoxLayout(configBox, BoxLayout.Y_AXIS));
        configBox.setBorder(BorderFactory.createTitledBorder("JavaMail IMAP Connection Settings"));

        hostField = new JTextField("imap.gmail.com", 20);
        portField = new JTextField("993", 20);
        emailField = new JTextField(20);
        passField = new JPasswordField(20);
        liveImapCheckBox = new JCheckBox("Enable Live IMAP Polling (Requires Gmail App Password)");

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 8, 8));
        formGrid.add(new JLabel("IMAP Host:"));
        formGrid.add(hostField);
        formGrid.add(new JLabel("IMAP Port:"));
        formGrid.add(portField);
        formGrid.add(new JLabel("Gmail Address:"));
        formGrid.add(emailField);
        formGrid.add(new JLabel("App Password:"));
        formGrid.add(passField);
        formGrid.add(new JLabel("Live Sync:"));
        formGrid.add(liveImapCheckBox);

        JButton saveConfigBtn = new JButton("Save Configuration");
        saveConfigBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveConfigBtn.setBackground(new Color(0, 122, 255));
        saveConfigBtn.setForeground(Color.WHITE);
        saveConfigBtn.addActionListener(e -> saveConfig());

        JButton testSimBtn = new JButton("⚡ Trigger Test Email Notification Now");
        testSimBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        testSimBtn.setBackground(new Color(255, 153, 0));
        testSimBtn.setForeground(Color.BLACK);
        testSimBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        testSimBtn.addActionListener(e -> {
            if (AuthService.getCurrentUser() != null) {
                emailMonitorService.simulateIncomingImportantEmail(AuthService.getCurrentUser().getUserId());
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnRow.add(saveConfigBtn);
        btnRow.add(testSimBtn);

        configBox.add(formGrid);
        configBox.add(Box.createVerticalStrut(15));
        configBox.add(btnRow);

        // Status Card
        JPanel statusBox = new JPanel(new BorderLayout(10, 10));
        statusBox.setBorder(BorderFactory.createTitledBorder("Service Status"));
        statusLabel = new JLabel("● Background Poller: ACTIVE (Interval: 1 Minute)");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setForeground(new Color(40, 167, 69));
        statusBox.add(statusLabel, BorderLayout.CENTER);

        JTextArea infoText = new JTextArea("""
            How Email Monitoring Works:
            1. The background service polls the inbox every 1 minute.
            2. Extracted sender email is checked against your "Important Senders" table.
            3. If sender is matched (Faculty, Placement, Exams, etc.), a Desktop Toast Alert & Audio Tone trigger.
            4. The notification is saved permanently to your Notification History table.

            Note for Gmail Live IMAP:
            • Turn on 2-Factor Authentication in your Google Account.
            • Generate a 16-character "App Password" under Google Security settings.
            • If Live Sync is disabled, use the "Trigger Test Email" button above to test desktop alerts instantly!
            """);
        infoText.setEditable(false);
        infoText.setOpaque(false);
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoText.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.add(configBox, BorderLayout.NORTH);
        centerPanel.add(statusBox, BorderLayout.CENTER);
        centerPanel.add(infoText, BorderLayout.SOUTH);

        add(titleLbl, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void saveConfig() {
        String host = hostField.getText().trim();
        int port = 993;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Port must be a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String email = emailField.getText().trim();
        String pass = new String(passField.getPassword()).trim();
        boolean live = liveImapCheckBox.isSelected();

        emailMonitorService.configureImap(host, port, email, pass, live);
        JOptionPane.showMessageDialog(this, "Email Monitor Configuration Updated!", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        if (AuthService.getCurrentUser() != null && emailField.getText().isEmpty()) {
            emailField.setText(AuthService.getCurrentUser().getEmail());
        }
    }
}
