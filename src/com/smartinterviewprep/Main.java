package com.smartinterviewprep;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.smartinterviewprep.ui.AppTheme;
import com.smartinterviewprep.ui.LoginPage;

/**
 * Desktop entry point for the Smart Interview Preparation System.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applySystemLookAndFeel();
            AppTheme.applyGlobalDefaults();   // Apply dark-theme UIManager defaults
            AppNavigator.open(null, new LoginPage());
        });
    }

    private static void applySystemLookAndFeel() {
        try {
            // Use cross-platform L&F so custom dark-theme colors are not
            // overridden by the Windows / OS native look-and-feel.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("Could not apply look and feel: " + ex.getMessage());
        }
    }
}
