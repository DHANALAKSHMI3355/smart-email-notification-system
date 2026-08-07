package com.smartemail.view;

import com.smartemail.controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class ForgotPasswordDialog extends JDialog {

    private final AuthController authController;
    private JTextField emailField;
    private JTextField answerField;
    private JPasswordField newPasswordField;

    public ForgotPasswordDialog(Frame parent, AuthController authController) {
        super(parent, "Forgot Password - Recovery", true);
        this.authController = authController;

        setLayout(new BorderLayout());
        setSize(420, 320);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLbl = new JLabel("Reset Forgotten Password");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));

        emailField = new JTextField(20);
        answerField = new JTextField(20);
        newPasswordField = new JPasswordField(20);

        JPanel formPanel = new JPanel(new GridLayout(6, 1, 4, 4));
        formPanel.add(new JLabel("Your Account Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Security Answer (Default: CS2026 or 12345):"));
        formPanel.add(answerField);
        formPanel.add(new JLabel("New Password:"));
        formPanel.add(newPasswordField);

        JButton resetBtn = new JButton("Reset Password");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        resetBtn.setBackground(new Color(0, 122, 255));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.addActionListener(e -> performReset());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBox.add(cancelBtn);
        btnBox.add(resetBtn);

        mainPanel.add(titleLbl);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(btnBox);

        add(mainPanel);
    }

    private void performReset() {
        String email = emailField.getText().trim();
        String ans = answerField.getText().trim();
        String newPass = new String(newPasswordField.getPassword());

        if (email.isEmpty() || ans.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all required recovery information.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = authController.resetPassword(email, ans, newPass);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Password reset successfully! You may now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Reset failed. Email or security answer did not match.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
