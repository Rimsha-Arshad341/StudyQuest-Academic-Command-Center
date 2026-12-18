package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Study statistics. The subject-wise count is made with our own hash map.
public class StatsPage extends RoundPanel {

    public StatsPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(12, 16));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Study Statistics"), BorderLayout.NORTH);

        int total = student.records.size();
        int completed = app.completedCount();
        int percent = 0;
        if (total > 0) {
            percent = completed * 100 / total;
        }

        JPanel cards = Style.transparent(new GridLayout(1, 4, 14, 14));
        cards.add(new MetricCard("Total records", "" + total, "", Style.LAVENDER, new Color(107, 84, 184)));
        cards.add(new MetricCard("Completed", "" + completed, "", Style.MINT, Style.MINT_DEEP));
        cards.add(new MetricCard("Pending", "" + (total - completed), "", Style.PINK, Style.PINK_DEEP));
        cards.add(new MetricCard("Completion", percent + "%", "", Style.BUTTER, Style.GOLD));

        RoundProgress bar = new RoundProgress(Style.MINT_DEEP);
        bar.setValue(percent / 100.0);

        // count the records of every subject
        CustomHashMap<String, Integer> subjects = new CustomHashMap<>();
        for (int i = 0; i < total; i++) {
            String subject = student.records.get(i).subject;
            Integer count = subjects.get(subject);
            if (count == null) {
                subjects.put(subject, 1);
            } else {
                subjects.put(subject, count + 1);
            }
        }

        StringBuilder text = new StringBuilder("Subject-wise workload (custom HashMap):\n\n");
        for (int i = 0; i < total; i++) {
            String subject = student.records.get(i).subject;
            if (!seenBefore(student, subject, i)) {
                text.append("•  ").append(subject).append(":  ").append(subjects.get(subject)).append(" record(s)\n");
            }
        }
        if (total == 0) {
            text.append("No records yet.");
        }

        RoundPanel lower = new RoundPanel(new Color(250, 248, 255));
        lower.setLayout(new BorderLayout(0, 12));
        lower.add(bar, BorderLayout.NORTH);
        lower.add(Style.scroll(Style.textArea(text.toString())), BorderLayout.CENTER);

        JPanel body = Style.transparent(new BorderLayout(0, 16));
        body.add(cards, BorderLayout.NORTH);
        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    // true if this subject already appeared in an earlier record
    private boolean seenBefore(Student student, String subject, int end) {
        for (int i = 0; i < end; i++) {
            if (student.records.get(i).subject.equals(subject)) {
                return true;
            }
        }
        return false;
    }
}
