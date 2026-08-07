package com.smartemail.view;

import com.smartemail.controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {

    private final AuthController authController;
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> questionCombo;
    private JTextField answerField;

    public RegisterDialog(Frame parent, AuthController authController) {
        super(parent, "Student Registration - Smart Email System", true);
        this.authController = authController;

        setLayout(new BorderLayout());
        setSize(460, 440);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLbl = new JLabel("Create New Account");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        nameField = new JTextField(20);
        emailField = new JTextField(20);
        passwordField = new JPasswordField(20);
        answerField = new JTextField(20);

        String[] questions = {
            "What is your college roll number?",
            "What is your high school name?",
            "What is your favorite subject?",
            "What city were you born in?"
        };
        questionCombo = new JComboBox<>(questions);

        JPanel formPanel = new JPanel(new GridLayout(10, 1, 3, 3));
        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("College Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        formPanel.add(new JLabel("Security Question (for recovery):"));
        formPanel.add(questionCombo);
        formPanel.add(new JLabel("Security Answer:"));
        formPanel.add(answerField);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerBtn.setBackground(new Color(40, 167, 69));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.addActionListener(e -> performRegister());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(cancelBtn);
        btnPanel.add(registerBtn);

        mainPanel.add(titleLbl);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(formPanel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(btnPanel);

        add(mainPanel);
    }

    private void performRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String question = (String) questionCombo.getSelectedItem();
        String answer = answerField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = authController.register(name, email, pass, question, answer);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
