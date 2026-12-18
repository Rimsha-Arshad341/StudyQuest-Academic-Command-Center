package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// List of everything the student did (newest first).
public class HistoryPage extends RoundPanel {

    public HistoryPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Academic Activity History"), BorderLayout.NORTH);

        StringBuilder text = new StringBuilder();
        for (int i = student.history.size() - 1; i >= 0; i--) {
            text.append("•  ").append(student.history.get(i)).append("\n");
        }
        if (text.length() == 0) {
            text.append("Your activity will appear here.");
        }
        add(Style.scroll(Style.textArea(text.toString())), BorderLayout.CENTER);
    }
}
