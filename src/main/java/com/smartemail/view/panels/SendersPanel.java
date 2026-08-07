package com.smartemail.view.panels;

import com.smartemail.controller.SenderController;
import com.smartemail.model.ImportantSender;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SendersPanel extends JPanel {

    private final SenderController senderController;
    private JTable sendersTable;
    private DefaultTableModel tableModel;

    private JTextField emailField;
    private JTextField nameField;
    private JComboBox<String> categoryCombo;
    private int selectedSenderId = -1;

    private static final String[] CATEGORIES = {
        "Faculty", "College", "Placement Cell", "Examination Branch", "Training Department", "Personal"
    };

    public SendersPanel(SenderController senderController) {
        this.senderController = senderController;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Header
        JLabel titleLbl = new JLabel("Important Sender Management");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // Left Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setPreferredSize(new Dimension(320, 0));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add / Edit Important Sender"));

        emailField = new JTextField(20);
        nameField = new JTextField(20);
        categoryCombo = new JComboBox<>(CATEGORIES);

        JPanel fieldGrid = new JPanel(new GridLayout(6, 1, 5, 5));
        fieldGrid.add(new JLabel("Sender Email Address:"));
        fieldGrid.add(emailField);
        fieldGrid.add(new JLabel("Sender Name / Title:"));
        fieldGrid.add(nameField);
        fieldGrid.add(new JLabel("Category:"));
        fieldGrid.add(categoryCombo);

        JButton saveBtn = new JButton("Save Sender");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setBackground(new Color(0, 122, 255));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> saveSender());

        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSender());

        JPanel btnRow1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnRow1.add(saveBtn);
        btnRow1.add(clearBtn);

        JPanel btnRow2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnRow2.add(deleteBtn);

        formPanel.add(fieldGrid);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(btnRow1);
        formPanel.add(btnRow2);

        // Right Table Panel
        String[] cols = {"ID", "Sender Name", "Email Address", "Category"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        sendersTable = new JTable(tableModel);
        sendersTable.setRowHeight(28);
        sendersTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sendersTable.getSelectionModel().addListSelectionListener(e -> onRowSelect());

        JScrollPane scrollPane = new JScrollPane(sendersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Configured Important Senders"));

        add(titleLbl, BorderLayout.NORTH);
        add(formPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<ImportantSender> list = senderController.getAllSenders();
        for (ImportantSender s : list) {
            tableModel.addRow(new Object[]{
                s.getSenderId(), s.getSenderName(), s.getSenderEmail(), s.getCategory()
            });
        }
        clearForm();
    }

    private void saveSender() {
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();

        if (email.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Email and Sender Name.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.contains("@")) {
            JOptionPane.showMessageDialog(this, "Invalid email address format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok;
        if (selectedSenderId == -1) {
            ok = senderController.addSender(email, name, category);
        } else {
            ok = senderController.updateSender(selectedSenderId, email, name, category);
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Important Sender saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save sender. Email might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSender() {
        if (selectedSenderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a sender from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this important sender?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = senderController.deleteSender(selectedSenderId);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Sender deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete sender.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onRowSelect() {
        int row = sendersTable.getSelectedRow();
        if (row != -1) {
            selectedSenderId = (int) tableModel.getValueAt(row, 0);
            nameField.setText((String) tableModel.getValueAt(row, 1));
            emailField.setText((String) tableModel.getValueAt(row, 2));
            categoryCombo.setSelectedItem(tableModel.getValueAt(row, 3));
        }
    }

    private void clearForm() {
        selectedSenderId = -1;
        nameField.setText("");
        emailField.setText("");
        categoryCombo.setSelectedIndex(0);
        sendersTable.clearSelection();
    }
}
