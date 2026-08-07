package com.smartemail.service;

import com.smartemail.utility.AppLogger;
import com.smartemail.view.ToastNotification;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.JFrame;

public class SystemTrayManager {

    private static SystemTray systemTray;
    private static TrayIcon trayIcon;

    public static void initialize(JFrame mainFrame) {
        if (!SystemTray.isSupported()) {
            AppLogger.warn("SystemTray is not supported on this platform.");
            return;
        }

        systemTray = SystemTray.getSystemTray();
        Image image = createDefaultTrayIconImage();

        PopupMenu popup = new PopupMenu();

        MenuItem openItem = new MenuItem("Open Smart Email System");
        openItem.addActionListener(e -> {
            mainFrame.setState(Frame.NORMAL);
            mainFrame.setVisible(true);
            mainFrame.toFront();
        });

        MenuItem exitItem = new MenuItem("Exit Application");
        exitItem.addActionListener(e -> {
            System.exit(0);
        });

        popup.add(openItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon = new TrayIcon(image, "Smart Email Notification System", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addActionListener(e -> {
            mainFrame.setState(Frame.NORMAL);
            mainFrame.setVisible(true);
            mainFrame.toFront();
        });

        try {
            systemTray.add(trayIcon);
            AppLogger.info("SystemTray icon initialized successfully.");
        } catch (AWTException e) {
            AppLogger.error("Unable to add SystemTray icon: " + e.getMessage(), e);
        }
    }

    public static void displayNotification(String title, String message, String category, String priority, Runnable onClick) {
        // Trigger Audio Sound
        NotificationSoundService.playNotificationSound();

        // Trigger System Tray Balloon if supported
        if (trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        }

        // Trigger Custom Modern Toast Window
        ToastNotification.showToast(title, message, category, priority, onClick);
    }

    private static Image createDefaultTrayIconImage() {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Circle badge
        g2.setColor(new Color(0, 122, 255));
        g2.fillOval(2, 2, 28, 28);

        // Mail envelope shape
        g2.setColor(Color.WHITE);
        g2.fillRect(7, 10, 18, 12);
        g2.setColor(new Color(0, 122, 255));
        g2.drawLine(7, 10, 16, 17);
        g2.drawLine(25, 10, 16, 17);

        g2.dispose();
        return image;
    }
}
