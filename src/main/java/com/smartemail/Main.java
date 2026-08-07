package com.smartemail;

import com.smartemail.database.DatabaseInitializer;
import com.smartemail.utility.AppLogger;
import com.smartemail.utility.ThemeManager;
import com.smartemail.view.LoginDialog;
import com.smartemail.view.MainFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        AppLogger.info("Starting Smart Email & Message Notification System...");

        // 1. Initialize Modern FlatLaf Theme
        ThemeManager.setupTheme();

        // 2. Initialize Database Connection & Auto Schema Setup (Supports H2 & MySQL)
        DatabaseInitializer.initialize();

        // 3. Launch Swing GUI
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();

            // Display Login Dialog first
            LoginDialog loginDialog = new LoginDialog(mainFrame, mainFrame.getAuthController());
            loginDialog.setVisible(true);

            if (loginDialog.isLoggedIn()) {
                mainFrame.setVisible(true);
                mainFrame.startBackgroundServices();
                AppLogger.info("Application started successfully.");
            } else {
                AppLogger.info("User cancelled login. Exiting application.");
                System.exit(0);
            }
        });
    }
}
