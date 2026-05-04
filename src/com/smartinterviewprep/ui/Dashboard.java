package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;
import com.smartinterviewprep.storage.DataStore;

/**
 * Main hub after login: top nav bar, enhanced stats, and action tiles.
 *
 * Layout:
 * JFrame (BorderLayout)
 * NORTH -> topBar (app name | username + logout)
 * CENTER -> root panel (scrollable content area)
 * -> shell card
 * NORTH -> stats header
 * CENTER -> action tiles grid
 */
public class Dashboard extends JFrame {

    // ── Tile colours ──────────────────────────────────────────────────────
    private static final Color TILE_BG = new Color(17, 22, 36);
    private static final Color TILE_BG_HOVER = new Color(26, 34, 54);
    private static final Color TILE_LINE = new Color(52, 64, 94);
    private static final Color TILE_LINE_HOV = new Color(78, 94, 138);

    // ── Accent colours per tile ───────────────────────────────────────────
    private static final Color ACCENT_QUIZ = new Color(91, 125, 255);
    private static final Color ACCENT_HR = new Color(130, 175, 255);
    private static final Color ACCENT_REPORT = new Color(94, 214, 196);
    private static final Color ACCENT_LOGOUT = new Color(232, 120, 140);

    // ── Header bar ───────────────────────────────────────────────────────
    private static final Color BAR_BG = new Color(10, 14, 26);
    private static final Color BAR_BORDER = new Color(36, 46, 72);

    // ── Stat chip accent colours ──────────────────────────────────────────
    private static final Color GOLD = new Color(255, 196, 64);
    private static final Color GREEN_TREND = new Color(80, 220, 160);
    private static final Color RED_TREND = new Color(255, 100, 100);

    private final String currentUser;

    // ─────────────────────────────────────────────────────────────────────
    public Dashboard() {
        this(UserSession.effectiveUsername(null));
    }

    public Dashboard(String currentUser) {
        this.currentUser = currentUser;
        setTitle(UserSession.windowTitle("Dashboard", currentUser));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 640));
        setPreferredSize(new Dimension(1000, 700));
        AppTheme.applyWindowIcon(this);

        // Load data once
        List<DataStore.ScoreRecord> history = DataStore.readScoreHistory(currentUser);
        DataStore.ScoreSummary summary = DataStore.getScoreSummary(currentUser);

        // ── Top bar (NORTH) ───────────────────────────────────────────────
        JPanel topBar = buildTopBar();

        // ── Main content area ─────────────────────────────────────────────
        JPanel root = AppTheme.createRootPanel();
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel shell = AppTheme.createCardPanel();
        shell.setBorder(BorderFactory.createCompoundBorder(
                shell.getBorder(),
                new EmptyBorder(8, 8, 8, 8)));

        shell.add(buildHeader(summary, history), BorderLayout.NORTH);
        shell.add(buildActionTiles(), BorderLayout.CENTER);

        root.add(shell, BorderLayout.CENTER);

        // ── Assemble frame ────────────────────────────────────────────────
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(root, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // =========================================================================
    // TOP HEADER BAR
    // =========================================================================
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(true);
        bar.setBackground(BAR_BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BAR_BORDER),
                new EmptyBorder(10, 20, 10, 20)));

        // ---- Left: app name ------------------------------------------------
        JLabel appName = new JLabel("Smart Interview Prep");
        appName.setFont(new Font("SansSerif", Font.BOLD, 16));
        appName.setForeground(new Color(140, 170, 255));

        JLabel dot = new JLabel("  \u25CF  "); // bullet separator
        dot.setForeground(new Color(50, 65, 100));
        dot.setFont(new Font("SansSerif", Font.PLAIN, 10));

        JLabel tagline = new JLabel("Dashboard");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tagline.setForeground(new Color(120, 140, 180));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(appName);
        left.add(dot);
        left.add(tagline);

        // ---- Right: username badge + logout button -------------------------
        JLabel userBadge = new JLabel(currentUser);
        userBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
        userBadge.setForeground(AppTheme.PRIMARY_TEXT);
        userBadge.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(50, 65, 100), 1, true),
                new EmptyBorder(4, 12, 4, 12)));
        userBadge.setOpaque(true);
        userBadge.setBackground(new Color(22, 30, 50));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        logoutBtn.setForeground(new Color(255, 140, 155));
        logoutBtn.setBackground(new Color(60, 28, 36));
        logoutBtn.setOpaque(true);
        logoutBtn.setContentAreaFilled(true);
        logoutBtn.setBorderPainted(true);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(120, 55, 70), 1, true),
                new EmptyBorder(5, 14, 5, 14)));
        logoutBtn.addActionListener(e -> logout());
        logoutBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                logoutBtn.setBackground(new Color(90, 38, 50));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                logoutBtn.setBackground(new Color(60, 28, 36));
            }
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(userBadge);
        right.add(logoutBtn);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // =========================================================================
    // WELCOME HEADER + ENHANCED STATS
    // =========================================================================
    private JPanel buildHeader(DataStore.ScoreSummary summary,
            List<DataStore.ScoreRecord> history) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(4, 4, 24, 4));

        // ---- Eyebrow --------------------------------------------------------
        JLabel eyebrow = new JLabel("SMART INTERVIEW PREP  \u00B7  DASHBOARD");
        eyebrow.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        eyebrow.setForeground(new Color(100, 118, 160));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ---- Welcome row ----------------------------------------------------
        JPanel welcomeRow = new JPanel(new BorderLayout(16, 0));
        welcomeRow.setOpaque(false);
        welcomeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcomeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel greetLine = new JLabel("Welcome back,");
        greetLine.setFont(AppTheme.SUBTITLE_FONT.deriveFont(14f));
        greetLine.setForeground(AppTheme.SECONDARY_TEXT);
        greetLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLine = new JLabel(currentUser);
        userLine.setFont(AppTheme.TITLE_FONT.deriveFont(28f));
        userLine.setForeground(AppTheme.PRIMARY_TEXT);
        userLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        titles.add(greetLine);
        titles.add(Box.createVerticalStrut(4));
        titles.add(userLine);

        // ---- Motivational message -------------------------------------------
        String motiv = buildMotivMessage(summary);
        JLabel motivLabel = new JLabel(motiv);
        motivLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        motivLabel.setForeground(motivColor(summary));
        motivLabel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(motivColor(summary).darker(), 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        motivLabel.setOpaque(true);
        motivLabel.setBackground(motivColor(summary).darker().darker()
                .darker()); // very dark tint

        welcomeRow.add(titles, BorderLayout.CENTER);
        welcomeRow.add(motivLabel, BorderLayout.EAST);

        // ---- Stats row ------------------------------------------------------
        JPanel statsRow = buildStatsRow(summary, history);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrap.add(eyebrow);
        wrap.add(Box.createVerticalStrut(10));
        wrap.add(welcomeRow);
        wrap.add(Box.createVerticalStrut(18));
        wrap.add(statsRow);
        return wrap;
    }

    /** Computes motivational message string. */
    private String buildMotivMessage(DataStore.ScoreSummary s) {
        if (s.getAttempts() == 0)
            return "  Ready to start!  ";
        if (s.getAveragePercentage() >= 80)
            return "  \u2605  Great progress!  ";
        if (s.getAveragePercentage() >= 50)
            return "  \u25B6  Keep it up!  ";
        return "  \u25B6  Keep practicing!  ";
    }

    /** Colour for the motivational badge. */
    private Color motivColor(DataStore.ScoreSummary s) {
        if (s.getAttempts() == 0)
            return new Color(91, 125, 255);
        if (s.getAveragePercentage() >= 80)
            return GREEN_TREND;
        if (s.getAveragePercentage() >= 50)
            return new Color(130, 175, 255);
        return new Color(255, 160, 80);
    }

    /** Builds the 4-chip stats panel with trend arrow and last score. */
    private JPanel buildStatsRow(DataStore.ScoreSummary summary,
            List<DataStore.ScoreRecord> history) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        row.setOpaque(false);

        // Chip 1 -- Attempts
        row.add(buildStatChip("ATTEMPTS",
                String.valueOf(summary.getAttempts()),
                new Color(91, 125, 255), false));

        // Chip 2 -- Average
        row.add(buildStatChip("AVERAGE",
                summary.getAttempts() == 0 ? "--"
                        : String.format("%.1f%%", summary.getAveragePercentage()),
                new Color(130, 175, 255), false));

        // Chip 3 -- Best (highlighted gold)
        row.add(buildStatChip("BEST SCORE",
                summary.getAttempts() == 0 ? "--"
                        : String.format("%.1f%%", summary.getBestPercentage()),
                GOLD, true));

        // Chip 4 -- Last score + trend arrow
        if (!history.isEmpty()) {
            DataStore.ScoreRecord last = history.get(history.size() - 1);
            double lastPct = last.getTotalQuestions() == 0 ? 0.0
                    : (last.getScore() * 100.0) / last.getTotalQuestions();

            // Trend: compare last two attempts
            String trendArrow = "";
            Color trendColor = AppTheme.SECONDARY_TEXT;
            if (history.size() >= 2) {
                DataStore.ScoreRecord prev = history.get(history.size() - 2);
                double prevPct = prev.getTotalQuestions() == 0 ? 0.0
                        : (prev.getScore() * 100.0) / prev.getTotalQuestions();
                if (lastPct > prevPct) {
                    trendArrow = " \u2191"; // up arrow
                    trendColor = GREEN_TREND;
                } else if (lastPct < prevPct) {
                    trendArrow = " \u2193"; // down arrow
                    trendColor = RED_TREND;
                } else {
                    trendArrow = " \u2192"; // right arrow (unchanged)
                    trendColor = AppTheme.SECONDARY_TEXT;
                }
            }

            JPanel chip = buildStatChipWithTrend(
                    "LAST SCORE",
                    String.format("%.1f%%", lastPct),
                    trendArrow, trendColor,
                    new Color(94, 214, 196));
            row.add(chip);
        }

        return row;
    }

    // ---- Simple stat chip ---------------------------------------------------
    private JPanel buildStatChip(String label, String value,
            Color accent, boolean highlight) {
        JPanel chip = new JPanel(new BorderLayout(0, 6));
        chip.setOpaque(true);
        chip.setBackground(highlight
                ? new Color(36, 30, 12) // warm dark tint for best
                : new Color(20, 26, 42));
        chip.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(highlight ? GOLD.darker() : new Color(52, 66, 100),
                        highlight ? 2 : 1, true),
                new EmptyBorder(14, 18, 14, 18)));
        chip.setPreferredSize(new Dimension(130, 78));

        JLabel valLbl = new JLabel(value, SwingConstants.LEFT);
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        valLbl.setForeground(highlight ? GOLD : AppTheme.PRIMARY_TEXT);

        JLabel lblLbl = new JLabel(label);
        lblLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblLbl.setForeground(highlight
                ? GOLD.darker()
                : new Color(120, 140, 180));

        chip.add(valLbl, BorderLayout.CENTER);
        chip.add(lblLbl, BorderLayout.SOUTH);
        return chip;
    }

    // ---- Stat chip with trend arrow -----------------------------------------
    private JPanel buildStatChipWithTrend(String label, String value,
            String trend, Color trendColor,
            Color accent) {
        JPanel chip = new JPanel(new BorderLayout(0, 6));
        chip.setOpaque(true);
        chip.setBackground(new Color(14, 34, 30)); // subtle green tint
        chip.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(accent.darker(), 1, true),
                new EmptyBorder(14, 18, 14, 18)));
        chip.setPreferredSize(new Dimension(150, 78));

        // Value + trend on same line
        JPanel valueRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valueRow.setOpaque(false);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        valLbl.setForeground(accent);

        JLabel trendLbl = new JLabel(trend);
        trendLbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        trendLbl.setForeground(trendColor);

        valueRow.add(valLbl);
        valueRow.add(trendLbl);

        JLabel lblLbl = new JLabel(label);
        lblLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblLbl.setForeground(accent.darker());

        chip.add(valueRow, BorderLayout.CENTER);
        chip.add(lblLbl, BorderLayout.SOUTH);
        return chip;
    }

    // =========================================================================
    // ACTION TILES
    // =========================================================================
    private JPanel buildActionTiles() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 22, 22));
        grid.setOpaque(false);
        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryPanel.setOpaque(false);

        String[] categories = { "Java", "Python", "DSA", "Aptitude" };

        for (String cat : categories) {
            JButton btn = new JButton(cat);

            btn.addActionListener(e -> {
                selectedCategory = cat;
                openQuizPage();
            });

            categoryPanel.add(btn);
        }

        grid.add(createActionTile("Start Quiz",
                "Timed Java quiz with instant scoring. Build speed and accuracy.",
                ACCENT_QUIZ, this::openQuizPage));
        grid.add(createActionTile("HR Questions",
                "Common HR prompts with sample answers. Practice your story.",
                ACCENT_HR, this::openHrQuestions));
        grid.add(createActionTile("Progress Report",
                "Review attempts, averages, and history in one place.",
                ACCENT_REPORT, this::openProgressReport));
        grid.add(createActionTile("Logout",
                "Sign out and return to the login screen.",
                ACCENT_LOGOUT, this::logout));

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;

        center.add(grid, gbc);

        // 🔥 WRAPPER PANEL (THIS IS THE FIX)
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(categoryPanel, BorderLayout.NORTH); // 👈 TOP
        wrapper.add(center, BorderLayout.CENTER); // 👈 BELOW
        return wrapper;
    }

    private JPanel createActionTile(String title, String blurb,
            Color accent, Runnable onActivate) {
        JPanel tile = new JPanel(new BorderLayout(0, 10));
        tile.setOpaque(true);
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tile.setPreferredSize(new Dimension(360, 170));
        tile.setMinimumSize(new Dimension(280, 150));

        Border normalBorder = tileBorder(accent, TILE_LINE);
        Border hoverBorder = tileBorder(accent.brighter(), TILE_LINE_HOV);
        tile.setBackground(TILE_BG);
        tile.setBorder(normalBorder);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.BOLD, 18f));
        titleLabel.setForeground(AppTheme.PRIMARY_TEXT);
        titleLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel blurbLabel = new JLabel(
                "<html><div style='width:280px'>" + escapeHtml(blurb) + "</div></html>");
        blurbLabel.setFont(AppTheme.BODY_FONT.deriveFont(13f));
        blurbLabel.setForeground(AppTheme.SECONDARY_TEXT);
        blurbLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);
        textCol.add(titleLabel);
        textCol.add(Box.createVerticalStrut(6));
        textCol.add(blurbLabel);

        // Open button -- \u2192 is encoding-safe (avoids Cp1252 garbling)
        Color btnBg = new Color(Math.max(0, accent.getRed() / 6),
                Math.max(0, accent.getGreen() / 6),
                Math.max(0, accent.getBlue() / 6));
        Color btnBgHov = accent.darker();

        JButton openBtn = new JButton("Open");
        openBtn.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.BOLD, 12f));
        openBtn.setForeground(accent);
        openBtn.setBackground(btnBg);
        openBtn.setOpaque(true);
        openBtn.setContentAreaFilled(true);
        openBtn.setBorderPainted(true);
        openBtn.setFocusPainted(false);
        openBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        openBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent.darker(), 1, true),
                new EmptyBorder(5, 14, 5, 14)));
        openBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        openBtn.addActionListener(e -> onActivate.run());

        JPanel southRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        southRow.setOpaque(false);
        southRow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        southRow.add(openBtn);

        tile.add(textCol, BorderLayout.CENTER);
        tile.add(southRow, BorderLayout.SOUTH);

        // Shared hover/click handler -- propagated to all children
        MouseAdapter handler = new MouseAdapter() {
            private boolean inside = false;

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!inside) {
                    inside = true;
                    tile.setBackground(TILE_BG_HOVER);
                    tile.setBorder(hoverBorder);
                    openBtn.setForeground(Color.WHITE);
                    openBtn.setBackground(btnBgHov);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Component src = (Component) e.getSource();
                java.awt.Point p = javax.swing.SwingUtilities
                        .convertPoint(src, e.getPoint(), tile);
                if (!tile.contains(p)) {
                    inside = false;
                    tile.setBackground(TILE_BG);
                    tile.setBorder(normalBorder);
                    openBtn.setForeground(accent);
                    openBtn.setBackground(btnBg);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onActivate.run();
            }
        };

        propagateToTile(tile, handler);
        return tile;
    }

    /** Recursively attaches handler to comp and all descendants. */
    private static void propagateToTile(Component comp, MouseAdapter handler) {
        comp.addMouseListener(handler);
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                propagateToTile(child, handler);
            }
        }
    }

    private static Border tileBorder(Color accent, Color line) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        new LineBorder(line, 1, true),
                        new EmptyBorder(20, 22, 20, 22)));
    }

    private static String escapeHtml(String text) {
        if (text == null)
            return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    // =========================================================================
    // ACTIONS
    // =========================================================================
    private String selectedCategory = "Java"; // default

    private void openQuizPage() {
        AppNavigator.open(this, new QuizPage(selectedCategory, currentUser));
    }

    private void openHrQuestions() {
        AppNavigator.open(this, new HRQuestions(currentUser));
    }

    private void openProgressReport() {
        AppNavigator.open(this, new ProgressReport(currentUser));
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            UserSession.clear();
            AppNavigator.open(this, new LoginPage());
        }
    }
}
