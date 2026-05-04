package com.smartinterviewprep.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.util.Arrays;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Typography and reusable form controls for login and registration screens.
 */
public final class AuthUi {

    private static final String[] UI_FONT_CANDIDATES = {"Segoe UI", "Inter"};

    private AuthUi() {
    }

    public static Font uiFont(int style, float sizePts) {
        int size = Math.max(8, Math.round(sizePts));
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String candidate : UI_FONT_CANDIDATES) {
            if (Arrays.stream(available).anyMatch(candidate::equalsIgnoreCase)) {
                return new Font(candidate, style, size);
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    public static Font titleFont() {
        return uiFont(Font.BOLD, 26f);
    }

    public static Font subtitleFont() {
        return uiFont(Font.PLAIN, 14f);
    }

    public static Font labelFont() {
        return uiFont(Font.BOLD, 12f);
    }

    public static Font fieldFont() {
        return uiFont(Font.PLAIN, 14f);
    }

    public static Font smallFont() {
        return uiFont(Font.PLAIN, 12f);
    }

    public static Font buttonFont() {
        return uiFont(Font.BOLD, 15f);
    }

    public static JLabel createStatusLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(smallFont());
        label.setForeground(new Color(255, 133, 107));
        label.setBorder(new EmptyBorder(4, 2, 0, 2));
        return label;
    }

    public static void showError(JLabel status, String message) {
        status.setForeground(new Color(255, 133, 107));
        status.setText(message);
    }

    public static void showSuccess(JLabel status, String message) {
        status.setForeground(new Color(120, 214, 186));
        status.setText(message);
    }

    public static void clearStatus(JLabel status) {
        status.setText(" ");
    }

    public static void styleFieldLabel(JLabel label) {
        label.setFont(labelFont());
        label.setForeground(new Color(178, 190, 220));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(fieldFont());
        field.setOpaque(true);                                      // Must be true to paint custom bg
        field.setBackground(AppTheme.INPUT_BACKGROUND);
        field.setForeground(AppTheme.PRIMARY_TEXT);
        field.setCaretColor(AppTheme.PRIMARY_TEXT);
        field.setSelectionColor(new Color(91, 125, 255));           // Visible selection highlight
        field.setSelectedTextColor(Color.WHITE);
        field.setDisabledTextColor(AppTheme.SECONDARY_TEXT);
        field.setMargin(new Insets(10, 12, 10, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(72, 87, 124), 1, true),
                new EmptyBorder(2, 4, 2, 4)));
    }

    public static void stylePasswordField(JPasswordField field) {
        styleTextField(field);
    }

    public static JCheckBox createShowPasswordCheckBox(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setFont(smallFont());
        box.setForeground(new Color(170, 186, 218));
        box.setBackground(AppTheme.CARD_BACKGROUND);  // Match card so it blends in
        box.setOpaque(false);                          // Let parent paint the bg
        box.setFocusPainted(false);
        return box;
    }

    public static void wireShowPassword(JCheckBox showBox, JPasswordField... fields) {
        showBox.addActionListener(e -> {
            boolean show = showBox.isSelected();
            for (JPasswordField field : fields) {
                field.setEchoChar(show ? (char) 0 : '\u2022');
            }
        });
    }

    public static void clearStatusOnChange(JLabel status, JTextField... fields) {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                clearStatus(status);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clearStatus(status);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clearStatus(status);
            }
        };
        for (JTextField field : fields) {
            field.getDocument().addDocumentListener(listener);
        }
    }
}
