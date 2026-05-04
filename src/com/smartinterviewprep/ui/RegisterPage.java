package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;
import com.smartinterviewprep.storage.DataStore;

/**
 * Account registration with validation and optional password reveal.
 */
public class RegisterPage extends JFrame {

    private static final Color ACCENT = new Color(94, 214, 196);
    private static final Color CARD_EDGE = new Color(56, 68, 98);

    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JLabel statusLabel;
    private JCheckBox showPasswordBox;

    public RegisterPage() {
        setTitle(UserSession.windowTitle("Register", null));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(520, 620));
        setPreferredSize(new Dimension(560, 680));
        AppTheme.applyWindowIcon(this);

        JPanel root = AppTheme.createRootPanel();
        root.setLayout(new GridBagLayout());
        root.setBorder(new EmptyBorder(28, 40, 28, 40));

        JPanel card = buildCardShell();
        card.add(buildForm(), BorderLayout.CENTER);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.anchor = GridBagConstraints.CENTER;
        gc.fill = GridBagConstraints.NONE;
        root.add(card, gc);

        setContentPane(root);
        setSize(560, 680);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildCardShell() {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(AppTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT),
                BorderFactory.createCompoundBorder(
                        new LineBorder(CARD_EDGE, 1, true),
                        new EmptyBorder(28, 34, 32, 34))));
        card.setPreferredSize(new Dimension(440, 580));
        card.setMaximumSize(new Dimension(520, Integer.MAX_VALUE));
        return card;
    }

    private JPanel buildForm() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);

        JLabel eyebrow = new JLabel("JOIN THE PLATFORM", SwingConstants.CENTER);
        eyebrow.setFont(AuthUi.smallFont());
        eyebrow.setForeground(new Color(118, 136, 176));
        eyebrow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel heading = new JLabel("Create your account", SwingConstants.CENTER);
        heading.setFont(AuthUi.titleFont());
        heading.setForeground(AppTheme.PRIMARY_TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        heading.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel subHeading = new JLabel("A few details to personalize your prep journey", SwingConstants.CENTER);
        subHeading.setFont(AuthUi.subtitleFont());
        subHeading.setForeground(AppTheme.SECONDARY_TEXT);
        subHeading.setAlignmentX(Component.CENTER_ALIGNMENT);
        subHeading.setBorder(new EmptyBorder(8, 0, 22, 0));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 14, 0);
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        int row = 0;
        nameField = new JTextField();
        usernameField = new JTextField();
        row = addFieldRow(fields, gbc, row, "Full name", nameField);
        row = addFieldRow(fields, gbc, row, "Username", usernameField);

        JLabel passLabel = new JLabel("Password");
        AuthUi.styleFieldLabel(passLabel);
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(2, 0, 6, 0);
        fields.add(passLabel, gbc);

        passwordField = new JPasswordField();
        AuthUi.stylePasswordField(passwordField);
        passwordField.setPreferredSize(new Dimension(320, 42));

        JLabel confirmLabel = new JLabel("Confirm password");
        AuthUi.styleFieldLabel(confirmLabel);
        gbc.gridy = row++;
        gbc.insets = new Insets(8, 0, 6, 0);
        fields.add(confirmLabel, gbc);

        confirmPasswordField = new JPasswordField();
        AuthUi.stylePasswordField(confirmPasswordField);
        confirmPasswordField.setPreferredSize(new Dimension(320, 42));

        showPasswordBox = AuthUi.createShowPasswordCheckBox("Show passwords");
        AuthUi.wireShowPassword(showPasswordBox, passwordField, confirmPasswordField);

        JPanel passStack = new JPanel();
        passStack.setLayout(new BoxLayout(passStack, BoxLayout.Y_AXIS));
        passStack.setOpaque(false);
        passStack.add(passwordField);
        passStack.add(Box.createVerticalStrut(12));
        passStack.add(confirmPasswordField);
        passStack.add(Box.createVerticalStrut(6));
        JPanel showRow = new JPanel(new BorderLayout());
        showRow.setOpaque(false);
        showRow.add(showPasswordBox, BorderLayout.WEST);
        passStack.add(showRow);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        fields.add(passStack, gbc);

        statusLabel = AuthUi.createStatusLabel();
        gbc.gridy = row++;
        gbc.insets = new Insets(6, 0, 4, 0);
        fields.add(statusLabel, gbc);

        JTextField[] allFields = {nameField, usernameField, passwordField, confirmPasswordField};
        AuthUi.clearStatusOnChange(statusLabel, allFields);

        JButton registerButton = AppTheme.createPrimaryButton("Create account");
        registerButton.setFont(AuthUi.buttonFont());
        registerButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(122, 150, 255), 1, true),
                new EmptyBorder(12, 24, 12, 24)));

        JButton backButton = AppTheme.createSecondaryButton("Back to sign in");
        backButton.setFont(AuthUi.buttonFont());
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(95, 110, 145), 1, true),
                new EmptyBorder(12, 24, 12, 24)));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 12));
        buttons.setOpaque(false);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        buttons.add(registerButton);
        buttons.add(backButton);

        registerButton.addActionListener(e -> registerUser());
        backButton.addActionListener(e -> goToLoginPage());

        JLabel hint = new JLabel("<html><div style='width:320px;text-align:center'>Password must be at least 6 characters. Use a mix you can remember.</div></html>", SwingConstants.CENTER);
        hint.setFont(AuthUi.smallFont());
        hint.setForeground(new Color(130, 148, 182));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(eyebrow);
        wrap.add(heading);
        wrap.add(subHeading);
        wrap.add(fields);
        wrap.add(hint);
        wrap.add(Box.createVerticalStrut(12));
        wrap.add(buttons);

        return wrap;
    }

    private int addFieldRow(JPanel fields, GridBagConstraints gbc, int row, String label, JTextField field) {
        JLabel jLabel = new JLabel(label);
        AuthUi.styleFieldLabel(jLabel);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.insets = new Insets(row == 0 ? 0 : 2, 0, 6, 0);
        fields.add(jLabel, gbc);

        AuthUi.styleTextField(field);
        field.setPreferredSize(new Dimension(320, 42));
        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        fields.add(field, gbc);
        return row + 2;
    }

    private void registerUser() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            AuthUi.showError(statusLabel, "All fields are required.");
            return;
        }
        if (username.length() < 3) {
            AuthUi.showError(statusLabel, "Username should be at least 3 characters.");
            return;
        }
        if (password.length() < 6) {
            AuthUi.showError(statusLabel, "Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            AuthUi.showError(statusLabel, "Passwords do not match.");
            return;
        }

        try {
            boolean created = DataStore.registerUser(name, username, password);
            if (!created) {
                AuthUi.showError(statusLabel, "That username is already taken. Try another.");
                return;
            }
            AuthUi.clearStatus(statusLabel);
            JOptionPane.showMessageDialog(this, "Registration successful! You can now sign in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            AppNavigator.open(this, new LoginPage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save user data. " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        showPasswordBox.setSelected(false);
        passwordField.setEchoChar('\u2022');
        confirmPasswordField.setEchoChar('\u2022');
    }

    private void goToLoginPage() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Discard your entries and return to sign in?",
                "Confirm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            AppNavigator.open(this, new LoginPage());
        }
    }
}
