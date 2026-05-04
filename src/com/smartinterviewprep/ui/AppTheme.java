package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Shared colors, typography, and Swing styling for the application shell.
 */
public final class AppTheme {

    public static final Color APP_BACKGROUND = new Color(13, 17, 28);
    public static final Color CARD_BACKGROUND = new Color(24, 30, 46);
    public static final Color CARD_BORDER = new Color(56, 68, 98);
    public static final Color PRIMARY_TEXT = new Color(236, 240, 255);
    public static final Color SECONDARY_TEXT = new Color(161, 176, 208);
    public static final Color INPUT_BACKGROUND = new Color(17, 23, 36);
    public static final Color INPUT_BORDER = new Color(72, 87, 124);
    public static final Color PRIMARY_BUTTON = new Color(91, 125, 255);
    public static final Color SECONDARY_BUTTON = new Color(44, 55, 82);
    public static final Color DANGER_BUTTON = new Color(76, 40, 50);
    public static final Color WARNING_TEXT = new Color(255, 133, 107);
    public static final Color BACKGROUND = new Color(12, 16, 28);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 28);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Image APP_ICON = createAppIcon();

    private AppTheme() {
    }

    /**
     * Sets UIManager global color/font defaults so every Swing widget
     * automatically inherits the dark theme without per-component overrides.
     * Must be called ONCE, before any window is created.
     */
    public static void applyGlobalDefaults() {
        // ── Panels / Windows ──────────────────────────────────────────────
        UIManager.put("Panel.background",          APP_BACKGROUND);
        UIManager.put("Panel.foreground",          PRIMARY_TEXT);
        UIManager.put("OptionPane.background",     CARD_BACKGROUND);
        UIManager.put("OptionPane.messageForeground", PRIMARY_TEXT);

        // ── Text fields ───────────────────────────────────────────────────
        UIManager.put("TextField.background",      INPUT_BACKGROUND);
        UIManager.put("TextField.foreground",      PRIMARY_TEXT);
        UIManager.put("TextField.caretForeground", PRIMARY_TEXT);
        UIManager.put("TextField.selectionBackground", new Color(91, 125, 255));
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextField.inactiveForeground",  SECONDARY_TEXT);
        UIManager.put("TextField.font",            BODY_FONT);

        UIManager.put("PasswordField.background",      INPUT_BACKGROUND);
        UIManager.put("PasswordField.foreground",      PRIMARY_TEXT);
        UIManager.put("PasswordField.caretForeground", PRIMARY_TEXT);
        UIManager.put("PasswordField.selectionBackground", new Color(91, 125, 255));
        UIManager.put("PasswordField.selectionForeground", Color.WHITE);
        UIManager.put("PasswordField.font",            BODY_FONT);

        UIManager.put("TextArea.background",       INPUT_BACKGROUND);
        UIManager.put("TextArea.foreground",       PRIMARY_TEXT);
        UIManager.put("TextArea.caretForeground",  PRIMARY_TEXT);
        UIManager.put("TextArea.selectionBackground", new Color(91, 125, 255));
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.font",             BODY_FONT);

        // ── Buttons ───────────────────────────────────────────────────────
        UIManager.put("Button.background",         SECONDARY_BUTTON);
        UIManager.put("Button.foreground",         PRIMARY_TEXT);
        UIManager.put("Button.select",             PRIMARY_BUTTON);
        UIManager.put("Button.font",               BUTTON_FONT);
        UIManager.put("Button.focus",              new Color(0, 0, 0, 0)); // hide dotted focus ring

        // ── Labels ────────────────────────────────────────────────────────
        UIManager.put("Label.foreground",          PRIMARY_TEXT);
        UIManager.put("Label.font",                BODY_FONT);

        // ── CheckBox ──────────────────────────────────────────────────────
        UIManager.put("CheckBox.background",       APP_BACKGROUND);
        UIManager.put("CheckBox.foreground",       SECONDARY_TEXT);
        UIManager.put("CheckBox.font",             BODY_FONT);
        UIManager.put("CheckBox.focus",            new Color(0, 0, 0, 0));

        // ── ComboBox ─────────────────────────────────────────────────────
        UIManager.put("ComboBox.background",       INPUT_BACKGROUND);
        UIManager.put("ComboBox.foreground",       PRIMARY_TEXT);
        UIManager.put("ComboBox.selectionBackground", PRIMARY_BUTTON);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);

        // ── ScrollBar ─────────────────────────────────────────────────────
        UIManager.put("ScrollBar.background",      new Color(20, 26, 40));
        UIManager.put("ScrollBar.thumb",           new Color(72, 87, 124));
        UIManager.put("ScrollBar.thumbHighlight",  new Color(91, 110, 155));
        UIManager.put("ScrollBar.thumbShadow",     new Color(50, 62, 90));
        UIManager.put("ScrollBar.track",           new Color(20, 26, 40));
        UIManager.put("ScrollBar.trackHighlight",  new Color(20, 26, 40));

        // ── Table ─────────────────────────────────────────────────────────
        UIManager.put("Table.background",          CARD_BACKGROUND);
        UIManager.put("Table.foreground",          PRIMARY_TEXT);
        UIManager.put("Table.gridColor",           CARD_BORDER);
        UIManager.put("Table.selectionBackground", PRIMARY_BUTTON);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background",    new Color(30, 38, 58));
        UIManager.put("TableHeader.foreground",    PRIMARY_TEXT);

        // ── List ──────────────────────────────────────────────────────────
        UIManager.put("List.background",           CARD_BACKGROUND);
        UIManager.put("List.foreground",           PRIMARY_TEXT);
        UIManager.put("List.selectionBackground",  PRIMARY_BUTTON);
        UIManager.put("List.selectionForeground",  Color.WHITE);

        // ── ToolTip ───────────────────────────────────────────────────────
        UIManager.put("ToolTip.background",        new Color(30, 38, 58));
        UIManager.put("ToolTip.foreground",        PRIMARY_TEXT);
    }

    public static JPanel createRootPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(true);
        root.setBackground(APP_BACKGROUND);
        root.setBorder(new EmptyBorder(26, 26, 26, 26));
        return root;
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(24, 26, 24, 26)));
        return card;
    }

    public static void applyWindowIcon(JFrame frame) {
        if (frame != null) {
            frame.setIconImage(APP_ICON);
        }
    }

    public static void styleInput(JTextField field) {
        field.setFont(BODY_FONT);
        field.setBackground(INPUT_BACKGROUND);
        field.setForeground(PRIMARY_TEXT);
        field.setCaretColor(PRIMARY_TEXT);
        field.setMargin(new Insets(8, 10, 8, 10));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(INPUT_BORDER, 1, true),
                new EmptyBorder(2, 4, 2, 4)));
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, PRIMARY_BUTTON, Color.WHITE, new Color(122, 150, 255));
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, SECONDARY_BUTTON, new Color(181, 200, 255), new Color(95, 110, 145));
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER_BUTTON, new Color(255, 188, 188), new Color(128, 72, 82));
    }

    private static JButton createButton(String text, Color bg, Color fg, Color borderColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setOpaque(true);              // Required so custom bg actually paints
        button.setContentAreaFilled(true);   // Needed for Metal L&F custom colors
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(10, 18, 10, 18)));
        addHoverEffect(button, bg);
        return button;
    }

    private static void addHoverEffect(JButton button, Color baseColor) {
        Color hoverColor = baseColor.brighter();
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
    }

    private static Image createAppIcon() {
        int size = 64;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(24, 30, 46));
        g2.fillRoundRect(0, 0, size, size, 18, 18);

        g2.setColor(new Color(91, 125, 255));
        g2.fillRoundRect(8, 8, size - 16, size - 16, 14, 14);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        g2.drawString("S", 22, 42);
        g2.dispose();
        return image;
    }
}
