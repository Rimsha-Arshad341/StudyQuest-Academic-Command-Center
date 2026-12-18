package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Home page: totals, XP, coins and the nearest deadlines.
public class DashboardPage extends RoundPanel {

    public DashboardPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(14, 16));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        add(Style.pageTitle("Your Academic Dashboard  " + student.avatar), BorderLayout.NORTH);

        // four number cards
        JPanel cards = Style.transparent(new GridLayout(1, 4, 14, 14));
        cards.add(new MetricCard("Academic records", "" + student.records.size(),
                "tasks, assignments, projects", Style.LAVENDER, new Color(107, 84, 184)));
        cards.add(new MetricCard("Completed", "" + app.completedCount(),
                "finished so far", Style.MINT, Style.MINT_DEEP));
        cards.add(new MetricCard("XP earned", student.xp + " XP",
                "Level " + (1 + student.xp / 100), Style.PINK, Style.PINK_DEEP));
        cards.add(new MetricCard("Study coins", "" + student.coins,
                "spend them in Study World", Style.BUTTER, Style.GOLD));

        // upcoming deadlines (nearest first, taken from the min heap)
        RoundPanel lower = new RoundPanel(new Color(250, 248, 255));
        lower.setLayout(new BorderLayout(8, 10));

        JPanel header = Style.transparent(new BorderLayout());
        header.add(Style.boldLabel("Upcoming deadlines", 18, Style.LAVENDER), BorderLayout.WEST);
        JPanel chips = Style.transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        chips.add(chip("🔥 Login streak: " + student.streak + " day(s)", new Color(252, 230, 214)));
        chips.add(chip("🎨 Weekly theme: " + app.weeklyTheme(), new Color(226, 244, 236)));
        header.add(chips, BorderLayout.EAST);
        lower.add(header, BorderLayout.NORTH);

        StringBuilder text = new StringBuilder();
        CustomMinHeap<AcademicItem> heap = app.buildDeadlineHeap();
        int shown = Math.min(5, heap.size());
        for (int i = 0; i < shown; i++) {
            AcademicItem item = heap.removeMin();
            long days = ChronoUnit.DAYS.between(LocalDate.now(), item.deadline);
            String when;
            if (days < 0) {
                when = (-days) + " day(s) late";
            } else {
                when = days + " day(s) left";
            }
            text.append("•  ").append(item.title).append("  —  ").append(item.deadline)
                    .append("  (").append(item.type).append(", ").append(when).append(")\n\n");
        }
        if (text.length() == 0) {
            text.append("No upcoming deadlines. Add an assignment or task to get started.");
        }
        lower.add(Style.scroll(Style.textArea(text.toString())), BorderLayout.CENTER);

        JPanel body = Style.transparent(new BorderLayout(0, 16));
        body.add(cards, BorderLayout.NORTH);
        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JLabel chip(String text, Color back) {
        JLabel label = new JLabel(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(back);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(Style.font(Font.BOLD, 12));
        label.setForeground(Style.TEXT);
        label.setBorder(new EmptyBorder(6, 14, 6, 14));
        label.setOpaque(false);
        return label;
    }
}
