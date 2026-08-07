package com.smartemail.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ToastNotification extends JWindow {

    public ToastNotification(String title, String message, String category, String priority, Runnable onClick) {
        setAlwaysOnTop(true);
        setLayout(new BorderLayout());

        Color headerBg = switch (priority.toUpperCase()) {
            case "HIGH" -> new Color(220, 53, 69);
            case "LOW" -> new Color(40, 167, 69);
            default -> new Color(255, 153, 0);
        };

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(33, 37, 41));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(headerBg);
                g2.fillRect(0, 0, 8, getHeight());
                g2.dispose();
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(Color.WHITE);

        JLabel categoryLbl = new JLabel("[" + category + " - Priority: " + priority + "]");
        categoryLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        categoryLbl.setForeground(new Color(200, 200, 200));

        JPanel topBox = new JPanel(new GridLayout(2, 1, 2, 2));
        topBox.setOpaque(false);
        topBox.add(titleLbl);
        topBox.add(categoryLbl);

        JLabel msgLbl = new JLabel("<html><body style='width: 240px; color: #E0E0E0;'>" + message + "</body></html>");
        msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        mainPanel.add(topBox, BorderLayout.NORTH);
        mainPanel.add(msgLbl, BorderLayout.CENTER);

        JButton closeBtn = new JButton("×");
        closeBtn.setFont(new Font("Arial", Font.BOLD, 16));
        closeBtn.setForeground(Color.LIGHT_GRAY);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dispose());
        mainPanel.add(closeBtn, BorderLayout.EAST);

        add(mainPanel);
        pack();
        setSize(340, 110);

        // Position at bottom-right of screen
        Dimension scrSize = Toolkit.getDefaultToolkit().getScreenSize();
        Insets toolInsets = Toolkit.getDefaultToolkit().getScreenInsets(getGraphicsConfiguration());
        int x = scrSize.width - toolInsets.right - 350;
        int y = scrSize.height - toolInsets.bottom - 120;
        setLocation(x, y);

        if (onClick != null) {
            mainPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            mainPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    onClick.run();
                    dispose();
                }
            });
        }

        // Auto dispose after 7 seconds
        new Timer(7000, e -> dispose()).start();
    }

    public static void showToast(String title, String message, String category, String priority, Runnable onClick) {
        SwingUtilities.invokeLater(() -> {
            ToastNotification toast = new ToastNotification(title, message, category, priority, onClick);
            toast.setVisible(true);
        });
    }
}
