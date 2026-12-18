package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Shows overdue tasks and the tasks that are due in the next 3 days.
public class NotificationsPage extends RoundPanel {

    public NotificationsPage(StudyQuestApp app) {
        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Deadline Notifications"), BorderLayout.NORTH);
        add(Style.scroll(Style.textArea(app.notificationText())), BorderLayout.CENTER);
    }
}
