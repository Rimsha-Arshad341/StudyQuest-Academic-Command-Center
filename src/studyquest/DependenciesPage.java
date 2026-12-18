package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Study dependency tracker. The topics are stored in our own graph class.
// BFS gives a learning order and DFS explores one path of topics.
public class DependenciesPage extends RoundPanel {

    private StudyQuestApp app;
    private Student student;

    public DependenciesPage(StudyQuestApp app) {
        this.app = app;
        this.student = app.getStudent();

        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Study Dependency Tracker"), BorderLayout.NORTH);

        JTextField beforeField = Style.field();
        JTextField afterField = Style.field();
        JTextArea output = Style.textArea("Example: Algebra → Calculus means revise Algebra before Calculus.");

        // form with the two topic fields
        JPanel form = Style.transparent(new GridLayout(0, 2, 12, 12));
        form.add(Style.boldLabel("Prerequisite", 14, Style.TEXT));
        form.add(beforeField);
        form.add(Style.boldLabel("Dependent topic", 14, Style.TEXT));
        form.add(afterField);

        RoundButton addButton = Style.button("Add dependency", Style.LAVENDER);
        RoundButton bfsButton = Style.button("Show learning order (BFS)", Style.PINK);
        RoundButton dfsButton = Style.button("Explore dependency path (DFS)", Style.MINT);

        JPanel buttons = Style.transparent(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.add(addButton);
        buttons.add(bfsButton);
        buttons.add(dfsButton);

        JPanel top = Style.transparent(new BorderLayout(0, 14));
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);

        RoundPanel box = new RoundPanel(new Color(250, 248, 255));
        box.setLayout(new BorderLayout(0, 14));
        box.add(top, BorderLayout.NORTH);
        box.add(Style.scroll(output), BorderLayout.CENTER);
        add(box, BorderLayout.CENTER);

        addButton.addActionListener(e -> {
            String before = beforeField.getText().trim();
            String after = afterField.getText().trim();
            if (before.isEmpty() || after.isEmpty()) {
                return;
            }
            app.getGraph().addPrerequisite(before, after);

            // save the relation as text "before|after" if it is not saved already
            String relation = before + "|" + after;
            boolean exists = false;
            for (int k = 0; k < student.dependencies.size(); k++) {
                if (student.dependencies.get(k).equalsIgnoreCase(relation)) {
                    exists = true;
                }
            }
            if (!exists) {
                student.dependencies.add(relation);
            }
            app.saveStudent();
            output.setText("Added prerequisite: " + before + " → " + after);
        });

        bfsButton.addActionListener(e -> output.setText(traversal(beforeField.getText().trim(), false)));
        dfsButton.addActionListener(e -> output.setText(traversal(beforeField.getText().trim(), true)));
    }

    // runs BFS or DFS from the start topic and writes the result as a numbered list
    private String traversal(String start, boolean useDfs) {
        String[] order;
        if (useDfs) {
            order = app.getGraph().dfs(start);
        } else {
            order = app.getGraph().bfs(start);
        }
        if (order.length == 0) {
            return "Topic not found. Add a dependency first.";
        }
        StringBuilder text = new StringBuilder();
        if (useDfs) {
            text.append("DFS exploration:\n");
        } else {
            text.append("Suggested learning order (BFS):\n");
        }
        for (int i = 0; i < order.length; i++) {
            text.append(i + 1).append(". ").append(order[i]).append("\n");
        }
        return text.toString();
    }
}
