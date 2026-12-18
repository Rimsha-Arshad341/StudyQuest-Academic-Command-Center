package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Daily Knowledge Quests: six quizzes. Passing a quiz gives XP and coins once per day.
public class ChallengesPage extends RoundPanel {

    public ChallengesPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Daily Knowledge Quests"), BorderLayout.NORTH);

        JPanel wrap = Style.transparent(new BorderLayout(12, 14));
        wrap.add(Style.label("Choose a quiz, solve the MCQs yourself and earn XP + coins for your Study World.",
                14, Style.MUTED), BorderLayout.NORTH);

        // six quiz cards in 2 rows
        JPanel cards = Style.transparent(new GridLayout(2, 3, 14, 14));
        int doneToday = 0;
        for (int i = 0; i < QuizBank.QUIZ_COUNT; i++) {
            final int id = i;
            boolean claimed = QuizDialog.isClaimed(student, id);
            if (claimed) {
                doneToday++;
            }
            cards.add(makeCard(app, id, claimed));
        }
        wrap.add(cards, BorderLayout.CENTER);

        // bottom bar
        RoundPanel bottom = new RoundPanel(new Color(250, 248, 255));
        bottom.setLayout(new BorderLayout());
        bottom.setBorder(new EmptyBorder(12, 18, 12, 18));
        bottom.add(Style.boldLabel("Today's quiz rewards:  " + doneToday + " / " + QuizBank.QUIZ_COUNT
                + " collected", 14, Style.LAVENDER), BorderLayout.WEST);
        bottom.add(Style.boldLabel("XP: " + student.xp + "      ◈ Coins: " + student.coins, 15, Style.GOLD),
                BorderLayout.EAST);
        wrap.add(bottom, BorderLayout.SOUTH);

        add(wrap, BorderLayout.CENTER);
    }

    private RoundPanel makeCard(StudyQuestApp app, int id, boolean claimed) {
        RoundPanel card = new RoundPanel(new Color(250, 248, 255));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 14, 16, 14));

        // round coloured icon
        JLabel icon = new JLabel(QuizBank.ICONS[id], SwingConstants.CENTER) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(QuizBank.COLORS[id]);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icon.setFont(Style.font(Font.BOLD, 26));
        icon.setForeground(Style.TEXT);
        icon.setPreferredSize(new Dimension(58, 58));
        icon.setMaximumSize(new Dimension(58, 58));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(icon);
        card.add(Box.createVerticalStrut(10));
        card.add(centered(Style.boldLabel(QuizBank.TITLES[id], 17, Style.TEXT)));
        card.add(Box.createVerticalStrut(4));
        card.add(centered(Style.label(QuizBank.SUBTITLES[id], 12, Style.MUTED)));
        card.add(Box.createVerticalStrut(12));
        card.add(centered(Style.label("5 MCQs  •  3 correct to pass", 12, Style.MUTED)));
        card.add(Box.createVerticalStrut(4));
        card.add(centered(Style.boldLabel("+" + QuizBank.REWARDS[id] + " XP  •  +5 coins", 13, Style.GOLD)));
        card.add(Box.createVerticalStrut(16));

        RoundButton button;
        if (claimed) {
            button = Style.button("✓ Reward collected", new Color(190, 228, 208));
            button.setEnabled(false);
        } else {
            button = Style.button("Start quiz  →", Style.LAVENDER);
        }
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(1000, 42));
        button.addActionListener(e -> QuizDialog.show(app, id));
        card.add(button);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JComponent centered(JLabel label) {
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }
}
