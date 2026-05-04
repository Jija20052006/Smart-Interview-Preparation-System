package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.GridLayout;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;
import com.smartinterviewprep.model.Question;
import com.smartinterviewprep.storage.APIService;
import com.smartinterviewprep.storage.DataStore;

/**
 * Timed multiple-choice Java quiz with per-question countdown and results dialog.
 */
public class QuizPage extends JFrame {

    private static final int TIME_PER_QUESTION_SECONDS = 15;

    private static final Color QUESTION_CARD_BG = new Color(17, 22, 36);
    private static final Color QUESTION_CARD_BORDER = new Color(52, 64, 94);
    private static final Color ACCENT = new Color(91, 125, 255);
    private static final Color TIMER_BG = new Color(28, 36, 56);

    private final List<Question> questions;
    private final String currentUser;
    private String selectedCategory;
    private int currentIndex;
    private int score;
    private int timeLeftSeconds;

    private JLabel progressLabel;
    private JLabel scoreLabel;
    private JLabel timerValueLabel;
    private JLabel questionBadgeLabel;
    private JLabel questionLabel;
    private JProgressBar overallProgressBar;
    private JProgressBar questionTimeBar;
    private JRadioButton optionButton1;
    private JRadioButton optionButton2;
    private JRadioButton optionButton3;
    private JRadioButton optionButton4;
    private ButtonGroup optionGroup;
    private JButton nextButton;
    private Timer questionTimer;

    public QuizPage() {
    this("Java", UserSession.effectiveUsername(null)); // default category
}

    public QuizPage(String category, String currentUser) {
    this.selectedCategory = category;
    this.currentUser = currentUser;

    this.questions = APIService.fetchQuestions(category);

    if (questions == null || questions.isEmpty()) {
    JOptionPane.showMessageDialog(this, "No questions loaded. Please try again.");
    dispose();
    return;
    }
    this.currentIndex = 0;
    this.score = 0;
    questionTimer = new Timer(1000, e -> updateTimerTick());
    setTitle(category + " Interview Quiz");
    setSize(900, 600);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    
    initUI();          
    loadQuestion();    
    setVisible(true);
    }
    private void initUI() {

    JPanel root = new JPanel(new BorderLayout(20, 20));
    root.setBorder(new EmptyBorder(20, 20, 20, 20));
    root.setBackground(AppTheme.BACKGROUND);

    // TOP
    JPanel top = new JPanel();
    top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
    top.setOpaque(false);

    timerValueLabel = new JLabel("15s");
    timerValueLabel.setForeground(Color.ORANGE);

    // PROGRESS BAR
    overallProgressBar = new JProgressBar();
    overallProgressBar.setForeground(new Color(91, 125, 255));
    overallProgressBar.setBackground(new Color(40, 50, 80));
    overallProgressBar.setStringPainted(true);

    // BADGE (Q1 / total)
    questionBadgeLabel = new JLabel();
    questionBadgeLabel.setForeground(Color.LIGHT_GRAY);
    
    //LABELS
    progressLabel = new JLabel();
    progressLabel.setForeground(Color.WHITE);

    scoreLabel = new JLabel();
    scoreLabel.setForeground(Color.WHITE);

    // LEFT SIDE (progress + score)
    JPanel leftTop = new JPanel(new GridLayout(2, 1));
    leftTop.setOpaque(false);
    leftTop.add(progressLabel);
    leftTop.add(scoreLabel);

    // TOP ROW (left + right badge)
    JPanel topRow = new JPanel(new BorderLayout());
    topRow.setOpaque(false);
    topRow.add(leftTop, BorderLayout.WEST);
    topRow.add(questionBadgeLabel, BorderLayout.EAST);

    // ADD TO TOP
    top.add(topRow);
    top.add(Box.createVerticalStrut(10));
    top.add(overallProgressBar);
    top.add(Box.createVerticalStrut(10));

    

    

    
    top.add(timerValueLabel);

    
    top.add(Box.createVerticalStrut(12));

    // CENTER
    JPanel center = new JPanel(new BorderLayout());
    center.setOpaque(false);

    // Question at top
    questionLabel = new JLabel();
    center.add(questionLabel, BorderLayout.NORTH);

    // 🔥 Options panel in center (CRITICAL)
    center.add(buildOptionsPanel(), BorderLayout.CENTER);

    // BOTTOM
    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setOpaque(false);

    questionTimeBar = new JProgressBar(0, TIME_PER_QUESTION_SECONDS);
    nextButton = new JButton("Next");
    nextButton.addActionListener(e -> goToNextQuestion(false));

    bottom.add(questionTimeBar, BorderLayout.CENTER);
    bottom.add(nextButton, BorderLayout.EAST);

    // ADD ALL
    root.add(top, BorderLayout.NORTH);
    root.add(center, BorderLayout.CENTER);
    root.add(bottom, BorderLayout.SOUTH);

    setContentPane(root);
}

    private JPanel buildOptionsPanel() {
        optionButton1 = createOptionButton();
        optionButton2 = createOptionButton();
        optionButton3 = createOptionButton();
        optionButton4 = createOptionButton();

        optionGroup = new ButtonGroup();
        optionGroup.add(optionButton1);
        optionGroup.add(optionButton2);
        optionGroup.add(optionButton3);
        optionGroup.add(optionButton4);

        JPanel opts = new JPanel();
        opts.setLayout(new BoxLayout(opts, BoxLayout.Y_AXIS));
        opts.setOpaque(false);

        opts.add(wrapOption(optionButton1));
        opts.add(Box.createVerticalStrut(12));
        opts.add(wrapOption(optionButton2));
        opts.add(Box.createVerticalStrut(12));
        opts.add(wrapOption(optionButton3));
        opts.add(Box.createVerticalStrut(12));
        opts.add(wrapOption(optionButton4));

        return opts;
    }

    private JPanel wrapOption(JRadioButton button) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(AppTheme.INPUT_BACKGROUND);
        row.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 74, 108), 1, true),
                new EmptyBorder(4, 6, 4, 6)));
        row.add(button, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return row;
    }

    private JRadioButton createOptionButton() {
        JRadioButton button = new JRadioButton();
        button.setFont(AppTheme.BODY_FONT.deriveFont(15f));
        button.setForeground(AppTheme.PRIMARY_TEXT);
        button.setBackground(AppTheme.INPUT_BACKGROUND);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setIconTextGap(12);
        return button;
    }

    
    private void loadQuestion() {
        if (questions == null || questions.isEmpty()) {
        System.out.println("No questions available");
        return;
        }

        if (currentIndex < 0 || currentIndex >= questions.size()) {
            System.out.println("Invalid question index: " + currentIndex);
            return;
        }

        if (progressLabel == null) System.out.println("progressLabel NULL");
        if (scoreLabel == null) System.out.println("scoreLabel NULL");
        if (overallProgressBar == null) System.out.println("overallProgressBar NULL");
        if (questionBadgeLabel == null) System.out.println("questionBadgeLabel NULL");


        if (questionLabel == null) System.out.println("questionLabel NULL");
        if (optionButton1 == null) System.out.println("optionButton1 NULL");
        if (optionButton2 == null) System.out.println("optionButton2 NULL");
        if (optionButton3 == null) System.out.println("optionButton3 NULL");
        if (optionButton4 == null) System.out.println("optionButton4 NULL");


        Question currentQuestion = questions.get(currentIndex);
        int n = questions.size();
        int displayNum = currentIndex + 1;

        progressLabel.setText("Progress: " + displayNum + "/" + n);
        scoreLabel.setText("Score: " + score);

        

        overallProgressBar.setMaximum(n);
        overallProgressBar.setValue(displayNum);
        overallProgressBar.setString(formatQuestionProgress(displayNum));
        questionBadgeLabel.setText("Q" + displayNum + " · " + n + " total");

        questionLabel.setText("<html><div style='width:640px'>" + currentQuestion.getQuestion() + "</div></html>");
        optionButton1.setText(currentQuestion.getOp1());
        optionButton2.setText(currentQuestion.getOp2());
        optionButton3.setText(currentQuestion.getOp3());
        optionButton4.setText(currentQuestion.getOp4());
        optionGroup.clearSelection();

        if (currentIndex == questions.size() - 1) {
            nextButton.setText("Finish quiz");
        } else {
            nextButton.setText("Next question");
        }

        restartQuestionTimer();
    }

    private String formatQuestionProgress(int displayNum) {
        return "Question " + displayNum + " of " + questions.size();
    }

    private void goToNextQuestion(boolean autoNextOnTimeout) {
        String selectedAnswer = getSelectedAnswer();
        if (selectedAnswer == null && !autoNextOnTimeout) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an option before continuing.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        questionTimer.stop();

        Question currentQuestion = questions.get(currentIndex);
        if (selectedAnswer != null && currentQuestion.isCorrect(selectedAnswer)) {
            score++;
        }

        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            loadQuestion();
        } else {
            showFinalScore();
        }
    }

    private void restartQuestionTimer() {
        questionTimer.stop();
        timeLeftSeconds = TIME_PER_QUESTION_SECONDS;
        updateTimerLabel();
        questionTimeBar.setMaximum(TIME_PER_QUESTION_SECONDS);
        questionTimeBar.setValue(timeLeftSeconds);
        questionTimer.start();
    }

    private void updateTimerTick() {
        timeLeftSeconds--;
        updateTimerLabel();
        questionTimeBar.setValue(Math.max(0, timeLeftSeconds));

        if (timeLeftSeconds <= 0) {
            questionTimer.stop();
            goToNextQuestion(true);
        }
    }

    private void updateTimerLabel() {
        int m = Math.max(0, timeLeftSeconds) / 60;
        int s = Math.max(0, timeLeftSeconds) % 60;
        if (m > 0) {
            timerValueLabel.setText(String.format("%d:%02d", m, s));
        } else {
            timerValueLabel.setText(s + "s");
        }
        if (timeLeftSeconds <= 5) {
            timerValueLabel.setForeground(new Color(255, 100, 90));
        } else {
            timerValueLabel.setForeground(AppTheme.WARNING_TEXT);
        }
    }

    private String getSelectedAnswer() {
        if (optionButton1.isSelected()) {
            return optionButton1.getText();
        }
        if (optionButton2.isSelected()) {
            return optionButton2.getText();
        }
        if (optionButton3.isSelected()) {
            return optionButton3.getText();
        }
        if (optionButton4.isSelected()) {
            return optionButton4.getText();
        }
        return null;
    }

    private void showFinalScore() {
        questionTimer.stop();
        try {
            DataStore.saveQuizAttempt(currentUser, score, questions.size());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Unable to save quiz score. " + ex.getMessage(), "Save Warning", JOptionPane.WARNING_MESSAGE);
        }

        int total = questions.size();
        double pct = total == 0 ? 0.0 : (score * 100.0) / total;
        int wrong = total - score;

        JDialog dialog = new JDialog(this, "Quiz results", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel root = AppTheme.createRootPanel();
        root.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(AppTheme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(56, 68, 98), 1, true),
                new EmptyBorder(22, 24, 22, 24)));

        JLabel doneEyebrow = new JLabel("SESSION COMPLETE");
        doneEyebrow.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        doneEyebrow.setForeground(new Color(130, 148, 182));

        JLabel doneTitle = new JLabel("Great effort, " + currentUser + "!");
        doneTitle.setFont(AppTheme.TITLE_FONT.deriveFont(22f));
        doneTitle.setForeground(AppTheme.PRIMARY_TEXT);

        JLabel summaryLine = new JLabel(String.format("You scored %d of %d (%.0f%%).", score, total, pct));
        summaryLine.setFont(AppTheme.SUBTITLE_FONT);
        summaryLine.setForeground(AppTheme.SECONDARY_TEXT);

        JPanel stats = new JPanel(new GridBagLayout());
        stats.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridx = 0;
        c.gridy = 0;
        stats.add(summaryStat("Correct", String.valueOf(score)), c);
        c.gridx = 1;
        stats.add(summaryStat("Incorrect", String.valueOf(wrong)), c);
        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        stats.add(summaryStat("Accuracy", String.format("%.1f%%", pct)), c);

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setOpaque(false);
        north.add(doneEyebrow);
        north.add(Box.createVerticalStrut(8));
        north.add(doneTitle);
        north.add(Box.createVerticalStrut(8));
        north.add(summaryLine);

        JButton dashboardBtn = AppTheme.createPrimaryButton("Back to dashboard");
        dashboardBtn.setFont(AppTheme.BUTTON_FONT.deriveFont(14f));
        dashboardBtn.addActionListener(e -> dialog.dispose());

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                AppNavigator.open(QuizPage.this, new Dashboard(currentUser));
            }
        });

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(dashboardBtn, BorderLayout.EAST);

        card.add(north, BorderLayout.NORTH);
        card.add(stats, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(dialog.getPreferredSize());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel summaryStat(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(true);
        p.setBackground(new Color(17, 22, 36));
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(60, 74, 108), 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        JLabel v = new JLabel(value, SwingConstants.CENTER);
        v.setFont(AppTheme.TITLE_FONT.deriveFont(24f));
        v.setForeground(AppTheme.PRIMARY_TEXT);

        JLabel l = new JLabel(label.toUpperCase(), SwingConstants.CENTER);
        l.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        l.setForeground(new Color(150, 168, 200));

        p.add(v, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    

}
