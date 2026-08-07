package com.smartemail.view;

import com.smartemail.controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {

    private final AuthController authController;
    private JTextField emailField;
    private JPasswordField passwordField;
    private boolean loggedIn = false;

    public LoginDialog(Frame parent, AuthController authController) {
        super(parent, "Login - Smart Email & Notification System", true);
        this.authController = authController;

        setLayout(new BorderLayout());
        setSize(420, 360);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titleLbl = new JLabel("Welcome Back!");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Sign in to monitor your important notifications");
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(Color.GRAY);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        emailField.setText("student@college.edu");
        passwordField.setText("password123");

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(new JLabel("Email Address:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(new Color(0, 122, 255));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.addActionListener(e -> performLogin());

        JButton registerBtn = new JButton("Register New Account");
        registerBtn.setContentAreaFilled(false);
        registerBtn.setForeground(new Color(0, 122, 255));
        registerBtn.setBorderPainted(false);
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> {
            RegisterDialog reg = new RegisterDialog(parent, authController);
            reg.setVisible(true);
        });

        JButton forgotBtn = new JButton("Forgot Password?");
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setForeground(Color.GRAY);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotBtn.addActionListener(e -> {
            ForgotPasswordDialog forgot = new ForgotPasswordDialog(parent, authController);
            forgot.setVisible(true);
        });

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnBox.setOpaque(false);
        btnBox.add(loginBtn);

        JPanel linkBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        linkBox.setOpaque(false);
        linkBox.add(registerBtn);
        linkBox.add(forgotBtn);

        contentPanel.add(titleLbl);
        contentPanel.add(subLbl);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(formPanel);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(btnBox);
        contentPanel.add(linkBox);

        add(contentPanel);
    }

    private void performLogin() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Email and Password.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = authController.login(email, pass);
        if (success) {
            loggedIn = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Email or Password. Please try again.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
