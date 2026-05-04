package com.smartinterviewprep;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Replaces the current top-level frame with the next one on the EDT.
 */
public final class AppNavigator {

    private AppNavigator() {
    }

    public static void open(JFrame current, JFrame next) {
        if (next == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            next.setLocationRelativeTo(current);
            next.setVisible(true);
            if (current != null) {
                current.dispose();
            }
        });
    }
}
