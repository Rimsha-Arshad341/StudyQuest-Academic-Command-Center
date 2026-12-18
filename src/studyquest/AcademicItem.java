package studyquest;

import java.io.Serializable;
import java.time.LocalDate;

// One task, assignment or project of the student.
public class AcademicItem implements Serializable {

    private static final long serialVersionUID = 1L;

    public String title;
    public String subject;
    public String description;
    public String type;        // Task, Assignment or Project
    public String priority;    // Low, Medium, High or Urgent
    public LocalDate deadline;
    public boolean completed;

    public AcademicItem(String title, String subject, String description,
                        String type, String priority, LocalDate deadline) {
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.type = type;
        this.priority = priority;
        this.deadline = deadline;
    }
}
