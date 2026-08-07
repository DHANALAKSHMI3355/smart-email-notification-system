package com.smartemail.view.panels;

import com.smartemail.controller.TaskController;
import com.smartemail.model.TaskItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class TaskManagerPanel extends JPanel {

    private final TaskController taskController;
    private JTable taskTable;
    private DefaultTableModel tableModel;

    private JTextField titleField;
    private JTextArea descArea;
    private JTextField dueDateField;
    private JComboBox<String> priorityCombo;
    private JComboBox<String> statusCombo;
    private int selectedTaskId = -1;

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public TaskManagerPanel(TaskController tc) {
        this.taskController = tc;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel("Task Manager & Deadline Reminders");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setPreferredSize(new Dimension(340, 0));
        formPanel.setBorder(BorderFactory.createTitledBorder("Task Details"));

        titleField = new JTextField(20);
        descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        dueDateField = new JTextField(dateFormat.format(new java.util.Date(System.currentTimeMillis() + 86400000L)));
        priorityCombo = new JComboBox<>(new String[]{"HIGH", "MEDIUM", "LOW"});
        statusCombo = new JComboBox<>(new String[]{"PENDING", "COMPLETED"});

        JPanel formGrid = new JPanel(new GridLayout(10, 1, 3, 3));
        formGrid.add(new JLabel("Task Title:"));
        formGrid.add(titleField);
        formGrid.add(new JLabel("Description:"));
        formGrid.add(new JScrollPane(descArea));
        formGrid.add(new JLabel("Due Date (yyyy-MM-dd HH:mm):"));
        formGrid.add(dueDateField);
        formGrid.add(new JLabel("Priority Level:"));
        formGrid.add(priorityCombo);
        formGrid.add(new JLabel("Status:"));
        formGrid.add(statusCombo);

        JButton saveBtn = new JButton("Save Task");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setBackground(new Color(0, 122, 255));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> saveTask());

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> clearForm());

        JButton deleteBtn = new JButton("Delete Task");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteTask());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnRow.add(saveBtn);
        btnRow.add(clearBtn);
        btnRow.add(deleteBtn);

        formPanel.add(formGrid);
        formPanel.add(Box.createVerticalStrut(15));
        formPanel.add(btnRow);

        // Table Panel
        String[] cols = {"ID", "Title", "Due Date", "Priority", "Status", "Description"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(28);
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        taskTable.getSelectionModel().addListSelectionListener(e -> onRowSelect());

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Active & Completed Tasks"));

        add(titleLbl, BorderLayout.NORTH);
        add(formPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        for (TaskItem t : taskController.getAllTasks()) {
            tableModel.addRow(new Object[]{
                t.getTaskId(),
                t.getTitle(),
                t.getDueDate(),
                t.getPriority(),
                t.getStatus(),
                t.getDescription()
            });
        }
        clearForm();
    }

    private void saveTask() {
        String title = titleField.getText().trim();
        String desc = descArea.getText().trim();
        String dueStr = dueDateField.getText().trim();
        String priority = (String) priorityCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        if (title.isEmpty() || dueStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide Task Title and Due Date.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Timestamp dueTs;
        try {
            java.util.Date parsed = dateFormat.parse(dueStr);
            dueTs = new Timestamp(parsed.getTime());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use 'yyyy-MM-dd HH:mm' (e.g. 2026-08-10 14:30).", "Date Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean ok;
        if (selectedTaskId == -1) {
            ok = taskController.addTask(title, desc, dueTs, priority);
        } else {
            ok = taskController.updateTask(selectedTaskId, title, desc, dueTs, priority, status);
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, "Task saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save task.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTask() {
        if (selectedTaskId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this task?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (taskController.deleteTask(selectedTaskId)) {
                refreshData();
            }
        }
    }

    private void onRowSelect() {
        int row = taskTable.getSelectedRow();
        if (row != -1) {
            selectedTaskId = (int) tableModel.getValueAt(row, 0);
            titleField.setText((String) tableModel.getValueAt(row, 1));
            Object due = tableModel.getValueAt(row, 2);
            dueDateField.setText(due != null ? due.toString() : "");
            priorityCombo.setSelectedItem(tableModel.getValueAt(row, 3));
            statusCombo.setSelectedItem(tableModel.getValueAt(row, 4));
            descArea.setText((String) tableModel.getValueAt(row, 5));
        }
    }

    private void clearForm() {
        selectedTaskId = -1;
        titleField.setText("");
        descArea.setText("");
        dueDateField.setText(dateFormat.format(new java.util.Date(System.currentTimeMillis() + 86400000L)));
        priorityCombo.setSelectedIndex(1);
        statusCombo.setSelectedIndex(0);
        taskTable.clearSelection();
    }
}
