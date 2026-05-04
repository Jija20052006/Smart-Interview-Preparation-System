package com.smartinterviewprep.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

import com.smartinterviewprep.AppNavigator;
import com.smartinterviewprep.UserSession;

/**
 * Browse common HR interview questions with suggested sample answers.
 */
public class HRQuestions extends JFrame {

    private static final Color PANEL_INNER = new Color(17, 22, 36);
    private static final Color ACCENT_LINE = new Color(91, 125, 255);
    private static final Color ANSWER_MUTED = new Color(186, 204, 255);

    private static final HrItem[] ITEMS = {
            new HrItem(
                    "Tell me about yourself.",
                    "Give a concise 60–90 second pitch: current role or study focus, one or two relevant achievements with metrics if possible, and why this opportunity fits your direction. End by connecting your strengths to what they need."),
            new HrItem(
                    "Why do you want this job?",
                    "Mention specific responsibilities that excite you, how they match your skills, and what you admire about the team, product, or mission. Avoid generic praise; show you researched the role."),
            new HrItem(
                    "Why should we hire you?",
                    "Summarize three strengths tied to the job description, back each with a short example, and state how you will help them hit goals faster or with less risk."),
            new HrItem(
                    "What are your greatest strengths?",
                    "Pick strengths that map to the role (e.g., communication, ownership, analytical thinking). For each, give a one-line proof: situation, action, result."),
            new HrItem(
                    "What is your greatest weakness?",
                    "Choose a real but safe area you are actively improving. Describe the impact, what you are doing about it (training, habits, feedback), and a recent improvement."),
            new HrItem(
                    "Where do you see yourself in five years?",
                    "Show ambition without sounding entitled: deeper expertise in this domain, broader impact (mentoring, architecture, leadership), and long-term alignment with the company’s trajectory."),
            new HrItem(
                    "Why are you leaving your current job?",
                    "Stay positive: seeking growth, new challenges, or better alignment with your skills. Never bad-mouth managers or peers; keep it forward-looking."),
            new HrItem(
                    "Describe a challenging situation and how you handled it.",
                    "Use STAR: context, your task, actions you owned, measurable outcome, and what you learned. Emphasize collaboration and calm problem-solving."),
            new HrItem(
                    "How do you handle stress and pressure?",
                    "Explain your system: prioritization, breaking work into milestones, communicating early when at risk, and healthy resets. Give a brief example of a tight deadline you met."),
            new HrItem(
                    "Tell me about a time you failed.",
                    "Pick a real mistake with limited blast radius. Focus on accountability, what you changed afterward, and how it made you more reliable."),
            new HrItem(
                    "How do you prioritize your work?",
                    "Describe how you align tasks to business impact and deadlines, use lists or tools, clarify expectations with stakeholders, and renegotiate when scope conflicts."),
            new HrItem(
                    "What motivates you?",
                    "Blend intrinsic drivers (mastery, purpose, craft) with extrinsic ones (clear goals, recognition). Tie motivation to outcomes you can deliver in this role."),
            new HrItem(
                    "How do you work in a team?",
                    "Highlight proactive communication, documenting decisions, giving constructive feedback, and stepping in when others are blocked."),
            new HrItem(
                    "Do you prefer working alone or in a team?",
                    "Say you adapt: deep focus for individual work, structured collaboration for alignment. Give an example of each working well for you."),
            new HrItem(
                    "What salary are you expecting?",
                    "Defer if early: ask their range or say you are flexible within market data. If pressed, give a researched band and emphasize total compensation and growth."),
            new HrItem(
                    "How do you stay updated in your field?",
                    "Name credible sources: documentation, courses, communities, conferences, side projects. Relate one recent learning to how you applied it."),
            new HrItem(
                    "Describe your ideal work environment.",
                    "Mention psychological safety, clear goals, autonomy with support, and modern tooling. Mirror traits you observed about their culture if you researched it."),
            new HrItem(
                    "What do you know about our company?",
                    "Summarize product, customers, recent news, values, and competitors. Connect one insight to why you want to contribute there."),
            new HrItem(
                    "Tell me about a time you showed leadership.",
                    "Leadership without title counts: you spotted a gap, aligned people, drove clarity, and delivered. Quantify the benefit if you can."),
            new HrItem(
                    "How do you handle feedback or criticism?",
                    "Listen without defending first, ask clarifying questions, thank them, and commit to a concrete change. Share a time feedback improved your work."),
            new HrItem(
                    "What questions do you have for us?",
                    "Prepare 3–5 about team priorities, success metrics, onboarding, tech/process, and culture. Avoid only asking about vacation unless they invite it."),
            new HrItem(
                    "Are you willing to relocate or travel?",
                    "Answer honestly with any constraints. If flexible, say what range works; if not, propose hybrid alternatives that still meet role needs."),
    };

    private final String currentUser;
    private int index;

    private final JLabel progressLabel;
    private final JTextArea questionArea;
    private final JTextArea answerArea;
    private final JButton prevButton;
    private final JButton nextButton;

    public HRQuestions() {
        this(UserSession.effectiveUsername(null));
    }

    public HRQuestions(String currentUser) {
        this.currentUser = currentUser;
        setTitle(UserSession.windowTitle("HR Questions", currentUser));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(880, 620));
        setPreferredSize(new Dimension(960, 680));
        AppTheme.applyWindowIcon(this);

        JPanel root = AppTheme.createRootPanel();
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel card = AppTheme.createCardPanel();
        card.setBorder(BorderFactory.createCompoundBorder(
                card.getBorder(),
                new EmptyBorder(4, 4, 8, 4)));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel eyebrow = new JLabel("HR INTERVIEW PREP");
        eyebrow.setFont(AppTheme.BUTTON_FONT.deriveFont(Font.PLAIN, 11f));
        eyebrow.setForeground(new Color(120, 138, 178));

        JLabel title = new JLabel("Common HR questions");
        title.setFont(AppTheme.TITLE_FONT.deriveFont(24f));
        title.setForeground(AppTheme.PRIMARY_TEXT);

        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.setOpaque(false);
        titles.add(eyebrow, BorderLayout.NORTH);
        titles.add(title, BorderLayout.CENTER);

        progressLabel = new JLabel();
        progressLabel.setFont(AppTheme.BUTTON_FONT.deriveFont(13f));
        progressLabel.setForeground(AppTheme.SECONDARY_TEXT);
        progressLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titles, BorderLayout.WEST);
        header.add(progressLabel, BorderLayout.EAST);

        questionArea = createTextPanel(false);
        JScrollPane questionScroll = wrapScroll(questionArea, "Question");
        questionScroll.setPreferredSize(new Dimension(200, 160));

        answerArea = createTextPanel(true);
        JScrollPane answerScroll = wrapScroll(answerArea, "Suggested sample answer");

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 0.45;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 0, 14, 0);
        center.add(questionScroll, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0.55;
        gbc.insets = new Insets(0, 0, 8, 0);
        center.add(answerScroll, gbc);

        prevButton = AppTheme.createSecondaryButton("Previous");
        nextButton = AppTheme.createPrimaryButton("Next");
        styleNavButton(prevButton);
        styleNavButton(nextButton);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        nav.setOpaque(false);
        nav.add(prevButton);
        nav.add(nextButton);

        JButton backButton = AppTheme.createSecondaryButton("Back to Dashboard");
        styleNavButton(backButton);
        backButton.addActionListener(e -> AppNavigator.open(this, new Dashboard(currentUser)));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));
        footer.add(nav, BorderLayout.CENTER);
        footer.add(backButton, BorderLayout.EAST);

        prevButton.addActionListener(e -> step(-1));
        nextButton.addActionListener(e -> step(1));

        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);

        showItem(0);
        pack();
        setLocationRelativeTo(null);
    }

    private void step(int delta) {
        int next = index + delta;
        if (next < 0 || next >= ITEMS.length) {
            return;
        }
        showItem(next);
    }

    private void showItem(int i) {
        index = i;
        HrItem item = ITEMS[index];
        questionArea.setText(item.question);
        questionArea.setCaretPosition(0);
        answerArea.setText(item.sampleAnswer);
        answerArea.setCaretPosition(0);
        progressLabel.setText("Question " + (index + 1) + " of " + ITEMS.length);
        prevButton.setEnabled(index > 0);
        nextButton.setEnabled(index < ITEMS.length - 1);
    }

    private static JTextArea createTextPanel(boolean answerStyle) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(true);
        area.setBackground(PANEL_INNER);
        area.setForeground(answerStyle ? ANSWER_MUTED : AppTheme.PRIMARY_TEXT);
        area.setCaretColor(AppTheme.PRIMARY_TEXT);
        area.setFont(answerStyle ? AppTheme.BODY_FONT.deriveFont(14f) : AppTheme.TITLE_FONT.deriveFont(18f));
        area.setMargin(new Insets(14, 16, 14, 16));
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    private JScrollPane wrapScroll(JTextArea area, String title) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT_LINE),
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(52, 64, 94), 1, true),
                        new EmptyBorder(0, 0, 0, 0))));
        scroll.getViewport().setBackground(PANEL_INNER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        TitledBorder tb = BorderFactory.createTitledBorder(
                scroll.getBorder(),
                title);
        tb.setTitleFont(AppTheme.BUTTON_FONT.deriveFont(12f));
        tb.setTitleColor(new Color(160, 176, 210));
        scroll.setBorder(tb);
        return scroll;
    }

    private static void styleNavButton(JButton button) {
        button.setFont(AppTheme.BUTTON_FONT.deriveFont(14f));
    }

    private static final class HrItem {
        private final String question;
        private final String sampleAnswer;

        private HrItem(String question, String sampleAnswer) {
            this.question = question;
            this.sampleAnswer = sampleAnswer;
        }
    }
}
