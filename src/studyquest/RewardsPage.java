package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Avatar, level, XP, coins and achievements.
public class RewardsPage extends RoundPanel {

    public RewardsPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Rewards & Avatar"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // level card
        int level = 1 + student.xp / 100;
        RoundPanel levelCard = new RoundPanel(new Color(250, 248, 255));
        levelCard.setLayout(new BorderLayout(18, 6));
        levelCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        levelCard.setMaximumSize(new Dimension(2000, 130));
        levelCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bigAvatar = new JLabel(student.avatar, SwingConstants.CENTER);
        bigAvatar.setFont(Style.font(Font.PLAIN, 52));
        bigAvatar.setPreferredSize(new Dimension(90, 90));
        levelCard.add(bigAvatar, BorderLayout.WEST);

        JPanel info = Style.transparent(new GridLayout(3, 1, 0, 4));
        info.add(Style.boldLabel("Level " + level, 24, Style.LAVENDER));
        info.add(Style.label("XP: " + student.xp + "     Coins: " + student.coins
                + "     (" + (100 - student.xp % 100) + " XP to the next level)", 14, Style.MUTED));
        RoundProgress progress = new RoundProgress(Style.LAVENDER);
        progress.setValue((student.xp % 100) / 100.0);
        info.add(progress);
        levelCard.add(info, BorderLayout.CENTER);
        body.add(levelCard);
        body.add(Box.createVerticalStrut(18));

        // avatar choice
        JLabel chooseLabel = Style.boldLabel("Choose your profile avatar", 15, Style.TEXT);
        chooseLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(chooseLabel);
        body.add(Box.createVerticalStrut(8));

        JPanel choices = Style.transparent(new FlowLayout(FlowLayout.LEFT, 8, 4));
        choices.setAlignmentX(Component.LEFT_ALIGNMENT);
        String[] avatars = {"🦊", "🐼", "🐱", "🐸", "🐰", "🦁", "🐻", "🐨", "🐯", "🐧", "🦄", "🐙"};
        for (int i = 0; i < avatars.length; i++) {
            final String avatar = avatars[i];
            Color fill = Style.LAVENDER_SOFT;
            if (avatar.equals(student.avatar)) {
                fill = Style.PINK;
            }
            RoundButton button = new RoundButton(avatar, fill, Style.TEXT);
            button.setFont(Style.font(Font.PLAIN, 24));
            button.setBorder(new EmptyBorder(8, 10, 8, 10));
            button.addActionListener(e -> {
                student.avatar = avatar;
                app.saveStudent();
                app.showPage("Rewards & Avatar");
            });
            choices.add(button);
        }
        body.add(choices);
        body.add(Box.createVerticalStrut(20));

        // achievements
        JLabel achievementLabel = Style.boldLabel("Achievements", 18, Style.LAVENDER);
        achievementLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(achievementLabel);
        body.add(Box.createVerticalStrut(8));

        JPanel badges = Style.transparent(new GridLayout(1, 2, 14, 0));
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);
        badges.setMaximumSize(new Dimension(2000, 90));
        badges.add(makeBadge("First Quest", "You started your academic journey!",
                "Add your first academic record to unlock First Quest.", student.records.size() > 0));
        badges.add(makeBadge("Task Champion", "5 records completed!",
                "Complete 5 academic records to unlock Task Champion.", app.completedCount() >= 5));
        body.add(badges);

        add(body, BorderLayout.CENTER);
    }

    private RoundPanel makeBadge(String title, String unlockedText, String lockedText, boolean unlocked) {
        Color fill = new Color(246, 244, 250);
        if (unlocked) {
            fill = new Color(232, 247, 239);
        }
        RoundPanel badge = new RoundPanel(fill);
        badge.setShadow(false);
        badge.setArc(20);
        badge.setLayout(new BorderLayout(12, 0));
        badge.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel icon = new JLabel("✦", SwingConstants.CENTER);
        icon.setFont(Style.font(Font.BOLD, 28));
        icon.setPreferredSize(new Dimension(44, 44));
        JPanel text = Style.transparent(new GridLayout(2, 1, 0, 2));
        if (unlocked) {
            icon.setForeground(Style.MINT_DEEP);
            text.add(Style.boldLabel(title, 15, Style.MINT_DEEP));
            text.add(Style.label(unlockedText, 13, Style.TEXT));
        } else {
            icon.setForeground(new Color(170, 160, 195));
            text.add(Style.boldLabel(title + "  (locked)", 15, Style.MUTED));
            text.add(Style.label("<html>" + lockedText + "</html>", 12, Style.MUTED));
        }
        badge.add(icon, BorderLayout.WEST);
        badge.add(text, BorderLayout.CENTER);
        return badge;
    }
}
