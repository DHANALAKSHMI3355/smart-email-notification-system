package com.smartemail.view;

import com.smartemail.controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {

    private final AuthController authController;
    private JPasswordField currentPassField;
    private JPasswordField newPassField;

    public ChangePasswordDialog(Frame parent, AuthController authController) {
        super(parent, "Change Password", true);
        this.authController = authController;

        setLayout(new BorderLayout());
        setSize(380, 260);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLbl = new JLabel("Change Your Password");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));

        currentPassField = new JPasswordField(20);
        newPassField = new JPasswordField(20);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 4, 4));
        formPanel.add(new JLabel("Current Password:"));
        formPanel.add(currentPassField);
        formPanel.add(new JLabel("New Password:"));
        formPanel.add(newPassField);

        JButton saveBtn = new JButton("Update Password");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setBackground(new Color(40, 167, 69));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> performChange());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBox.add(cancelBtn);
        btnBox.add(saveBtn);

        mainPanel.add(titleLbl);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(btnBox);

        add(mainPanel);
    }

    private void performChange() {
        String curr = new String(currentPassField.getPassword());
        String next = new String(newPassField.getPassword());

        if (curr.isEmpty() || next.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both current and new password.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok = authController.changePassword(curr, next);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Password updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Current password is incorrect.", "Authentication Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
