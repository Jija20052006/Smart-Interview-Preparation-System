package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;
import com.smartinterviewprep.storage.DataStore;

/**
 * Login screen.
 *
 * Frame hierarchy:
 *   JFrame  (BorderLayout)
 *     +-- mainPanel  (GridBagLayout)  <- dark outer background
 *           +-- cardPanel  (BoxLayout Y_AXIS)  <- lighter card
 */
public class LoginPage extends JFrame {

    // ── Colours ───────────────────────────────────────────────────────────
    private static final Color BG_OUTER   = new Color(11,  18,  32);   // #0B1220
    private static final Color BG_CARD    = new Color(17,  24,  39);   // #111827
    private static final Color ACCENT     = new Color(91, 125, 255);   // blue
    private static final Color ACCENT_DIM = new Color(122,150, 255);
    private static final Color TEXT_WHITE = new Color(236, 240, 255);
    private static final Color TEXT_MUTED = new Color(160, 174, 208);
    private static final Color INPUT_BG   = new Color(23,  31,  50);
    private static final Color INPUT_FG   = new Color(236, 240, 255);
    private static final Color BORDER_COL = new Color(56,  68,  98);
    private static final Color ERR_COLOR  = new Color(255, 100,  90);

    // ── Components kept as fields for action handlers ─────────────────────
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JCheckBox      showPasswordBox;
    private JLabel         statusLabel;

    // ─────────────────────────────────────────────────────────────────────
    public LoginPage() {
        setTitle(UserSession.windowTitle("Login", null));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        AppTheme.applyWindowIcon(this);

        // ── 1. JFrame uses BorderLayout (its default) ─────────────────────
        setLayout(new BorderLayout());

        // ── 2. mainPanel fills the frame; GridBagLayout centres the card ──
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_OUTER);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // ── 3. cardPanel contains all form components ──────────────────────
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(BG_CARD);
        cardPanel.setOpaque(true);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT),
                        new LineBorder(BORDER_COL, 1, true)),
                new EmptyBorder(32, 36, 32, 36)));
        cardPanel.setPreferredSize(new Dimension(400, 520));  // explicit, non-zero

        // ── Title ─────────────────────────────────────────────────────────
        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_WHITE);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Sign in to continue your preparation");
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLabel.setForeground(TEXT_MUTED);
        subLabel.setAlignmentX(CENTER_ALIGNMENT);

        // ── Username ──────────────────────────────────────────────────────
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        userLabel.setForeground(TEXT_MUTED);
        userLabel.setAlignmentX(LEFT_ALIGNMENT);

        usernameField = new JTextField();
        styleField(usernameField);

        // ── Password ──────────────────────────────────────────────────────
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        passLabel.setForeground(TEXT_MUTED);
        passLabel.setAlignmentX(LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        styleField(passwordField);

        // ── Show password checkbox ─────────────────────────────────────────
        showPasswordBox = new JCheckBox("Show password");
        showPasswordBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        showPasswordBox.setForeground(TEXT_MUTED);
        showPasswordBox.setBackground(BG_CARD);
        showPasswordBox.setOpaque(true);
        showPasswordBox.setFocusPainted(false);
        showPasswordBox.setAlignmentX(LEFT_ALIGNMENT);
        showPasswordBox.addActionListener(e -> {
            boolean show = showPasswordBox.isSelected();
            passwordField.setEchoChar(show ? (char) 0 : '\u2022');
        });

        // ── Error / status label ───────────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(ERR_COLOR);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        // ── Sign In button ────────────────────────────────────────────────
        JButton signInBtn = createButton("Sign In", ACCENT, TEXT_WHITE,
                new Color(122, 150, 255));
        signInBtn.addActionListener(e -> openDashboard());

        // ── Register button ───────────────────────────────────────────────
        JButton registerBtn = createButton("Create an Account",
                new Color(34, 44, 68), new Color(181, 200, 255),
                new Color(72, 90, 130));
        registerBtn.addActionListener(e -> openRegisterPage());

        // ── "Don't have an account?" text link ───────────────────────────
        JLabel registerLink = new JLabel(
                "<html><center>Don't have an account?&nbsp;"
                + "<font color='#7A96FF'><u>Register here</u></font></center></html>");
        registerLink.setFont(new Font("SansSerif", Font.PLAIN, 12));
        registerLink.setForeground(TEXT_MUTED);
        registerLink.setAlignmentX(CENTER_ALIGNMENT);
        registerLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                openRegisterPage();
            }
        });

        // ── Clear status on typing ─────────────────────────────────────────
        AuthUi.clearStatusOnChange(statusLabel, usernameField, passwordField);

        // ── Assemble cardPanel (ALL components added here) ─────────────────
        cardPanel.add(titleLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        cardPanel.add(subLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 28)));

        cardPanel.add(userLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        cardPanel.add(usernameField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        cardPanel.add(passLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        cardPanel.add(passwordField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        cardPanel.add(showPasswordBox);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        cardPanel.add(statusLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        cardPanel.add(signInBtn);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        cardPanel.add(registerBtn);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        cardPanel.add(registerLink);

        // ── Add cardPanel to mainPanel (centred via GridBagLayout) ─────────
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx   = 0;
        gbc.gridy   = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor  = GridBagConstraints.CENTER;
        gbc.fill    = GridBagConstraints.NONE;
        mainPanel.add(cardPanel, gbc);

        // ── Add mainPanel to JFrame CENTER ─────────────────────────────────
        add(mainPanel, BorderLayout.CENTER);

        // ── Frame sizing and display ───────────────────────────────────────
        setSize(600, 600);
        setMinimumSize(new Dimension(500, 560));
        setLocationRelativeTo(null);
        setVisible(true);              // called AFTER all components are added
    }

    // ── Style helper for text/password fields ─────────────────────────────
    private void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBackground(INPUT_BG);
        field.setForeground(INPUT_FG);
        field.setCaretColor(INPUT_FG);
        field.setOpaque(true);
        field.setSelectionColor(ACCENT);
        field.setSelectedTextColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setPreferredSize(new Dimension(320, 44));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    // ── Button factory ────────────────────────────────────────────────────
    private JButton createButton(String text, Color bg, Color fg, Color border) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(border, 1, true),
                new EmptyBorder(11, 20, 11, 20)));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setPreferredSize(new Dimension(320, 46));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        // hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            final Color base   = bg;
            final Color bright = bg.brighter();
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(bright); }
            @Override public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(base); }
        });
        return btn;
    }

    // ── Actions ───────────────────────────────────────────────────────────
    private void openDashboard() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() && password.isEmpty()) {
            statusLabel.setText("Enter your username and password.");
            return;
        }
        if (username.isEmpty()) {
            statusLabel.setText("Username is required.");
            return;
        }
        if (password.isEmpty()) {
            statusLabel.setText("Password is required.");
            return;
        }
        try {
            if (DataStore.authenticate(username, password)) {
                statusLabel.setText(" ");
                UserSession.setCurrentUsername(username);
                AppNavigator.open(this, new Dashboard(username));
            } else {
                statusLabel.setText("Invalid username or password. Please try again.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to read user data. " + ex.getMessage(),
                    "Data Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterPage() {
        AppNavigator.open(this, new RegisterPage());
    }
}
