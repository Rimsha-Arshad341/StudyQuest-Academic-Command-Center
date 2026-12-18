package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

// Tasks, assignments and projects: add, edit, delete, complete and undo.
public class TasksPage extends RoundPanel {

    private StudyQuestApp app;
    private Student student;
    private DefaultTableModel tableModel;
    private JTable table;

    public TasksPage(StudyQuestApp app) {
        this.app = app;
        this.student = app.getStudent();

        setLayout(new BorderLayout(12, 14));
        setBorder(new EmptyBorder(22, 24, 22, 24));
        add(Style.pageTitle("Tasks, Assignments & Projects"), BorderLayout.NORTH);

        // table
        String[] columns = {"Title", "Subject", "Type", "Priority", "Deadline", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Style.styleTable(table);
        refreshTable();
        add(Style.scroll(table), BorderLayout.CENTER);

        // buttons
        JPanel buttons = Style.transparent(new FlowLayout(FlowLayout.LEFT, 10, 4));
        RoundButton addButton = Style.button("+ Add record", Style.LAVENDER);
        RoundButton editButton = Style.button("Edit selected", Style.BLUE);
        RoundButton deleteButton = Style.button("Delete selected", Style.PINK);
        RoundButton doneButton = Style.button("Mark complete", Style.MINT);
        RoundButton undoButton = Style.button("Undo last completion", Style.BUTTER);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(doneButton);
        buttons.add(undoButton);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> showItemDialog(null));

        editButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                showItemDialog(student.records.get(row));
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                AcademicItem removed = student.records.remove(row);
                student.history.add("Deleted " + removed.type + ": " + removed.title);
                app.saveStudent();
                refreshTable();
            }
        });

        // marking as complete gives XP and coins, and the item goes on the undo stack
        doneButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                AcademicItem item = student.records.get(row);
                if (!item.completed) {
                    app.getUndoStack().push(item);
                    item.completed = true;
                    student.xp += 20;
                    student.coins += 5;
                    student.history.add("Completed " + item.type + ": " + item.title + " (+20 XP)");
                    app.saveStudent();
                    refreshTable();
                }
            }
        });

        // undo takes the last completed item from the stack (last in, first out)
        undoButton.addActionListener(e -> {
            AcademicItem item = app.getUndoStack().pop();
            if (item != null) {
                item.completed = false;
                student.xp = Math.max(0, student.xp - 20);
                student.coins = Math.max(0, student.coins - 5);
                app.saveStudent();
                refreshTable();
            }
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < student.records.size(); i++) {
            AcademicItem item = student.records.get(i);
            String status;
            if (item.completed) {
                status = "Completed";
            } else if (item.deadline.isBefore(LocalDate.now())) {
                status = "Overdue";
            } else {
                status = "Pending";
            }
            tableModel.addRow(new Object[]{item.title, item.subject, item.type, item.priority, item.deadline, status});
        }
    }

    // window to add a new record or edit an old one (old is null when adding)
    private void showItemDialog(AcademicItem old) {
        JTextField titleField = Style.field();
        JTextField subjectField = Style.field();
        JTextField descField = Style.field();
        JTextField dateField = Style.field();
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Task", "Assignment", "Project"});
        JComboBox<String> priorityBox = new JComboBox<>(new String[]{"Low", "Medium", "High", "Urgent"});
        typeBox.setFont(Style.font(Font.PLAIN, 14));
        priorityBox.setFont(Style.font(Font.PLAIN, 14));

        if (old != null) {
            titleField.setText(old.title);
            subjectField.setText(old.subject);
            descField.setText(old.description);
            dateField.setText(old.deadline.toString());
            typeBox.setSelectedItem(old.type);
            priorityBox.setSelectedItem(old.priority);
        } else {
            dateField.setText(LocalDate.now().plusDays(3).toString());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(Style.CARD);
        form.add(Style.label("Title", 13, Style.TEXT));
        form.add(titleField);
        form.add(Style.label("Subject", 13, Style.TEXT));
        form.add(subjectField);
        form.add(Style.label("Description", 13, Style.TEXT));
        form.add(descField);
        form.add(Style.label("Category", 13, Style.TEXT));
        form.add(typeBox);
        form.add(Style.label("Priority", 13, Style.TEXT));
        form.add(priorityBox);
        form.add(Style.label("Deadline (YYYY-MM-DD)", 13, Style.TEXT));
        form.add(dateField);

        String windowTitle = "Add academic record";
        if (old != null) {
            windowTitle = "Edit academic record";
        }
        int answer = JOptionPane.showConfirmDialog(this, form, windowTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (titleField.getText().isBlank() || subjectField.getText().isBlank()) {
                throw new IllegalArgumentException("title or subject is empty");
            }
            AcademicItem item = new AcademicItem(titleField.getText().trim(), subjectField.getText().trim(),
                    descField.getText().trim(), (String) typeBox.getSelectedItem(),
                    (String) priorityBox.getSelectedItem(), LocalDate.parse(dateField.getText().trim()));

            if (old == null) {
                student.records.add(item);
                student.history.add("Added " + item.type + ": " + item.title);
            } else {
                student.history.add("Edited " + item.type + ": " + item.title);
                old.title = item.title;
                old.subject = item.subject;
                old.description = item.description;
                old.type = item.type;
                old.priority = item.priority;
                old.deadline = item.deadline;
            }
            app.saveStudent();
            refreshTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter title, subject and a valid date (YYYY-MM-DD).",
                    "Invalid details", JOptionPane.WARNING_MESSAGE);
        }
    }
}
