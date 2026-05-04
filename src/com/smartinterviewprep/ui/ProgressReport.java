package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.Border;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;
import com.smartinterviewprep.storage.DataStore;

/**
 * Per-user quiz statistics and attempt history (scores filtered by username in {@link DataStore}).
 */
public class ProgressReport extends JFrame {

    private static final Color STAT_CARD_BG = new Color(17, 22, 36);
    private static final Color STAT_CARD_BORDER = new Color(52, 64, 94);
    private static final Color STAT_ACCENT = new Color(91, 125, 255);
    private static final Color TABLE_ROW_EVEN = new Color(20, 26, 40);
    private static final Color TABLE_ROW_ODD = new Color(17, 23, 34);
    private static final Color TABLE_HEADER_BG = new Color(28, 36, 56);

    private final String currentUser;

    public ProgressReport() {
        this(UserSession.effectiveUsername(null));
    }

    public ProgressReport(String currentUser) {
        this.currentUser = currentUser;
        setTitle(UserSession.windowTitle("Progress Report", currentUser));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(920, 600));
        setPreferredSize(new Dimension(1040, 680));
        AppTheme.applyWindowIcon(this);

        List<DataStore.ScoreRecord> scoreHistory = DataStore.readScoreHistory(currentUser);
        DataStore.ScoreSummary summary = DataStore.getScoreSummary(currentUser);

        JPanel root = AppTheme.createRootPanel();
        root.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel shell = new JPanel(new BorderLayout(0, 0));
        shell.setOpaque(false);

        JPanel card = AppTheme.createCardPanel();
        card.setBorder(BorderFactory.createCompoundBorder(
                card.getBorder(),
                new EmptyBorder(8, 4, 8, 4)));

        JPanel headerPanel = buildHeaderPanel();
        JPanel statsMatrix = buildStatsMatrix(summary, scoreHistory);
        JPanel tableBlock = buildHistoryTable(scoreHistory);
        JPanel footerPanel = buildFooterPanel();

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 28, 0);
        body.add(statsMatrix, gbc);

        gbc.gridy = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 20, 0);
        body.add(tableBlock, gbc);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(footerPanel, BorderLayout.SOUTH);

        shell.add(card, BorderLayout.CENTER);
        root.add(shell, BorderLayout.CENTER);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeaderPanel() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 2, 8, 2));

        JLabel eyebrow = new JLabel("PERFORMANCE");
        eyebrow.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        eyebrow.setForeground(new Color(120, 138, 178));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel("Progress Report");
        titleLabel.setFont(AppTheme.TITLE_FONT.deriveFont(26f));
        titleLabel.setForeground(AppTheme.PRIMARY_TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        JLabel subtitleLabel = new JLabel("Track quiz history, averages, and personal bests in one place.");
        subtitleLabel.setFont(AppTheme.SUBTITLE_FONT);
        subtitleLabel.setForeground(AppTheme.SECONDARY_TEXT);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        wrap.add(eyebrow);
        wrap.add(titleLabel);
        wrap.add(subtitleLabel);
        return wrap;
    }

    private JPanel buildStatsMatrix(DataStore.ScoreSummary summary, List<DataStore.ScoreRecord> scoreHistory) {
        int attempts = summary.getAttempts();
        String attemptsStr = String.valueOf(attempts);
        String averageStr = attempts > 0 ? String.format("%.1f%%", summary.getAveragePercentage()) : "—";
        String highestStr = attempts > 0 ? String.format("%.1f%%", summary.getBestPercentage()) : "—";
        String lastAttemptStr = "—";
        if (!scoreHistory.isEmpty()) {
            lastAttemptStr = scoreHistory.get(scoreHistory.size() - 1).getDateTime();
        }

        JPanel matrix = new JPanel(new GridLayout(2, 3, 20, 20));
        matrix.setOpaque(false);

        matrix.add(createStatCard("Username", currentUser, false));
        matrix.add(createStatCard("Quizzes Attempted", attemptsStr, false));
        matrix.add(createStatCard("Average Score", averageStr, true));
        matrix.add(createStatCard("Highest Score", highestStr, true));
        matrix.add(createStatCard("Last Attempt Date", lastAttemptStr, false));

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        matrix.add(spacer);

        return matrix;
    }

    private JPanel createStatCard(String label, String value, boolean highlightValue) {
        JLabel labelText = new JLabel(label.toUpperCase());
        labelText.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        labelText.setForeground(new Color(140, 156, 190));
        labelText.setHorizontalAlignment(SwingConstants.LEFT);

        JLabel valueText = new JLabel(value);
        valueText.setHorizontalAlignment(SwingConstants.LEFT);
        float valueSize = highlightValue ? 28f : 24f;
        valueText.setFont(AppTheme.TITLE_FONT.deriveFont(valueSize));
        Color valueColor = highlightValue ? new Color(186, 204, 255) : AppTheme.PRIMARY_TEXT;
        valueText.setForeground(valueColor);
        valueText.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);
        textCol.add(labelText);
        textCol.add(valueText);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(STAT_CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, STAT_ACCENT),
                BorderFactory.createCompoundBorder(
                        new LineBorder(STAT_CARD_BORDER, 1, true),
                        new EmptyBorder(18, 20, 18, 20))));
        panel.add(textCol, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildHistoryTable(List<DataStore.ScoreRecord> scoreHistory) {
        JLabel sectionTitle = new JLabel("Attempt history");
        sectionTitle.setFont(AppTheme.BUTTON_FONT.deriveFont(13f));
        sectionTitle.setForeground(AppTheme.PRIMARY_TEXT);

        JLabel sectionHint = new JLabel("Rows follow saved order; latest attempts are usually last.");
        sectionHint.setFont(AppTheme.BODY_FONT.deriveFont(12f));
        sectionHint.setForeground(AppTheme.SECONDARY_TEXT);

        JPanel tableHeaderRow = new JPanel(new BorderLayout(0, 4));
        tableHeaderRow.setOpaque(false);
        tableHeaderRow.add(sectionTitle, BorderLayout.NORTH);
        tableHeaderRow.add(sectionHint, BorderLayout.SOUTH);

        String[] columnNames = {"Date & time", "Score", "Total questions", "Percentage"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (DataStore.ScoreRecord entry : scoreHistory) {
            double percentage = entry.getTotalQuestions() == 0 ? 0.0 : (entry.getScore() * 100.0) / entry.getTotalQuestions();
            tableModel.addRow(new Object[]{
                    entry.getDateTime(),
                    entry.getScore(),
                    entry.getTotalQuestions(),
                    String.format("%.1f%%", percentage)
            });
        }

        JTable scoreTable = new JTable(tableModel);
        scoreTable.setRowHeight(36);
        scoreTable.setFont(AppTheme.BODY_FONT.deriveFont(13f));
        scoreTable.setForeground(AppTheme.PRIMARY_TEXT);
        scoreTable.setBackground(TABLE_ROW_EVEN);
        scoreTable.setGridColor(new Color(48, 58, 82));
        scoreTable.setShowGrid(true);
        scoreTable.setFillsViewportHeight(true);
        scoreTable.setSelectionBackground(new Color(60, 78, 130));
        scoreTable.setSelectionForeground(AppTheme.PRIMARY_TEXT);
        scoreTable.setIntercellSpacing(new Dimension(1, 1));

        Border cellPad = BorderFactory.createEmptyBorder(8, 12, 8, 12);
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(cellPad);
                }
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? TABLE_ROW_EVEN : TABLE_ROW_ODD);
                    c.setForeground(AppTheme.PRIMARY_TEXT);
                }
                return c;
            }
        };
        cellRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        scoreTable.setDefaultRenderer(Object.class, cellRenderer);

        JTableHeader header = scoreTable.getTableHeader();
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(new Color(190, 200, 230));
        header.setFont(AppTheme.BUTTON_FONT.deriveFont(12f));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(56, 68, 98)));
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                l.setBackground(TABLE_HEADER_BG);
                l.setForeground(new Color(200, 210, 240));
                l.setFont(AppTheme.BUTTON_FONT.deriveFont(12f));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
                l.setOpaque(true);
                return l;
            }
        };
        scoreTable.getTableHeader().setDefaultRenderer(headerRenderer);

        JScrollPane scroll = new JScrollPane(scoreTable);
        scroll.setBorder(new LineBorder(new Color(56, 68, 98), 1, true));
        scroll.getViewport().setBackground(TABLE_ROW_EVEN);
        scroll.setMinimumSize(new Dimension(200, 220));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel tableSection = new JPanel(new BorderLayout(0, 12));
        tableSection.setOpaque(false);
        tableSection.add(tableHeaderRow, BorderLayout.NORTH);
        tableSection.add(scroll, BorderLayout.CENTER);
        return tableSection;
    }

    private JPanel buildFooterPanel() {
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(8, 2, 0, 2));

        JButton backButton = AppTheme.createPrimaryButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Return to dashboard?",
                    "Confirm Navigation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                AppNavigator.open(this, new Dashboard(currentUser));
            }
        });
        buttonPanel.add(backButton, BorderLayout.EAST);
        return buttonPanel;
    }

}
