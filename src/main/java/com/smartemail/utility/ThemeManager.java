package com.smartemail.utility;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Frame;

public class ThemeManager {

    private static boolean isDarkMode = true;

    public static void setupTheme() {
        try {
            if (isDarkMode) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
        } catch (Exception e) {
            AppLogger.warn("Failed to set FlatLaf theme, using default system LaF.");
        }
    }

    public static boolean isDarkMode() {
        return isDarkMode;
    }

    public static void toggleTheme(Frame mainFrame) {
        isDarkMode = !isDarkMode;
        setupTheme();
        if (mainFrame != null) {
            SwingUtilities.updateComponentTreeUI(mainFrame);
        }
    }
}
