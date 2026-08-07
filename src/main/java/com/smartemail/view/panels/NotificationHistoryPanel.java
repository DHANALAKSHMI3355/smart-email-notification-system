package com.smartemail.view.panels;

import com.smartemail.controller.NotificationController;
import com.smartemail.model.EmailNotification;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class NotificationHistoryPanel extends JPanel {

    private final NotificationController notificationController;

    private JTable notificationsTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JComboBox<String> categoryFilterCombo;
    private JComboBox<String> statusFilterCombo;

    public NotificationHistoryPanel(NotificationController nc) {
        this.notificationController = nc;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JLabel titleLbl = new JLabel("Notification History & Alerts Log");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        // Search & Filter Toolbar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setOpaque(false);

        searchField = new JTextField(15);
        searchField.setToolTipText("Search by subject, sender name or email");

        String[] categories = {
            "All Categories", "Faculty", "College", "Placement Cell", "Examination Branch", "Training Department", "Personal"
        };
        categoryFilterCombo = new JComboBox<>(categories);

        String[] statuses = {"All Status", "UNREAD", "READ"};
        statusFilterCombo = new JComboBox<>(statuses);

        JButton filterBtn = new JButton("Apply Filters");
        filterBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterBtn.addActionListener(e -> refreshData());

        JButton markReadBtn = new JButton("Mark as Read");
        markReadBtn.setBackground(new Color(0, 122, 255));
        markReadBtn.setForeground(Color.WHITE);
        markReadBtn.addActionListener(e -> markSelectedAsRead());

        JButton deleteBtn = new JButton("Delete Notification");
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSelectedNotification());

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(categoryFilterCombo);
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilterCombo);
        filterPanel.add(filterBtn);
        filterPanel.add(Box.createHorizontalStrut(15));
        filterPanel.add(markReadBtn);
        filterPanel.add(deleteBtn);

        // Notifications Table
        String[] cols = {"ID", "Sender", "Subject", "Category", "Received Time", "Priority", "Status", "Preview"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        notificationsTable = new JTable(tableModel);
        notificationsTable.setRowHeight(30);
        notificationsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Custom Cell Renderer for Status and Priority
        notificationsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                String status = (String) table.getValueAt(row, 6);
                if ("UNREAD".equalsIgnoreCase(status)) {
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setForeground(new Color(0, 150, 255));
                } else {
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    c.setForeground(table.getForeground());
                }

                if (column == 5) { // Priority badge column
                    String priority = (String) value;
                    if ("HIGH".equalsIgnoreCase(priority)) {
                        c.setForeground(new Color(220, 53, 69));
                    } else if ("MEDIUM".equalsIgnoreCase(priority)) {
                        c.setForeground(new Color(255, 153, 0));
                    } else {
                        c.setForeground(new Color(40, 167, 69));
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(notificationsTable);

        JPanel topBox = new JPanel(new BorderLayout());
        topBox.add(titleLbl, BorderLayout.NORTH);
        topBox.add(filterPanel, BorderLayout.SOUTH);

        add(topBox, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        String search = searchField.getText().trim();
        String category = (String) categoryFilterCombo.getSelectedItem();
        String status = (String) statusFilterCombo.getSelectedItem();

        List<EmailNotification> list = notificationController.getNotifications(search, category, status);
        for (EmailNotification n : list) {
            tableModel.addRow(new Object[]{
                n.getNotificationId(),
                n.getSenderName() + " (" + n.getSenderEmail() + ")",
                n.getSubject(),
                n.getCategory(),
                n.getReceivedTime(),
                n.getPriority(),
                n.getStatus(),
                n.getMessagePreview()
            });
        }
    }

    private void markSelectedAsRead() {
        int row = notificationsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a notification to mark as read.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (notificationController.markAsRead(id)) {
            refreshData();
        }
    }

    private void deleteSelectedNotification() {
        int row = notificationsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a notification to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (notificationController.deleteNotification(id)) {
            refreshData();
        }
    }
}
