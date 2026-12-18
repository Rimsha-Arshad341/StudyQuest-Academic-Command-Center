package studyquest;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

// Calendar of this month. Deadlines are written inside the day boxes.
public class CalendarPage extends RoundPanel {

    public CalendarPage(StudyQuestApp app) {
        Student student = app.getStudent();
        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));

        YearMonth month = YearMonth.now();
        add(Style.pageTitle("Academic Calendar · " + month), BorderLayout.NORTH);

        JPanel grid = Style.transparent(new GridLayout(0, 7, 6, 6));

        String[] days = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        for (int i = 0; i < days.length; i++) {
            JLabel dayName = Style.boldLabel(days[i], 12, Style.LAVENDER);
            dayName.setHorizontalAlignment(SwingConstants.CENTER);
            grid.add(dayName);
        }

        // empty boxes before the first day of the month
        int emptyBoxes = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < emptyBoxes; i++) {
            grid.add(new JLabel(""));
        }

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);

            StringBuilder text = new StringBuilder("<html><b>" + day + "</b>");
            for (int j = 0; j < student.records.size(); j++) {
                AcademicItem item = student.records.get(j);
                if (item.deadline.equals(date)) {
                    String color = "#C2477F";
                    if (item.completed) {
                        color = "#2F8F6B";
                    }
                    text.append("<br><font color='").append(color).append("'>• ")
                            .append(escape(item.title)).append("</font>");
                }
            }
            text.append("</html>");

            JLabel cell = new JLabel(text.toString());
            cell.setVerticalAlignment(SwingConstants.TOP);
            cell.setFont(Style.font(Font.PLAIN, 12));
            cell.setOpaque(true);
            if (date.equals(LocalDate.now())) {
                // today is highlighted
                cell.setBackground(new Color(222, 210, 248));
                cell.setBorder(new CompoundBorder(new LineBorder(Style.LAVENDER, 2, true), new EmptyBorder(5, 6, 5, 6)));
            } else {
                cell.setBackground(Color.WHITE);
                cell.setBorder(new CompoundBorder(new LineBorder(Style.LINE, 1, true), new EmptyBorder(6, 7, 6, 7)));
            }
            cell.setForeground(Style.TEXT);
            grid.add(cell);
        }
        add(grid, BorderLayout.CENTER);
    }

    // so a title with < or > cannot break the html text
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
