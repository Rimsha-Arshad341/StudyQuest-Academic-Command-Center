package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;

// Main window of StudyQuest. It keeps the logged in student and opens the pages.
public class StudyQuestApp extends JFrame {

    private static final String ALL_CLEAR = "You're all clear! No immediate deadline alerts.";

    private String user = "";
    private Student student;

    // custom data structures that live while the program is running
    private CustomStack<AcademicItem> undoStack = new CustomStack<>();
    private CustomQueue<AcademicItem> reminderQueue = new CustomQueue<>();
    private CustomGraph graph = new CustomGraph(100);

    private JPanel content;
    private NavButton[] navButtons;

    // name of the page, and the icon shown in the menu
    private String[] pageNames = {
            "Dashboard", "Tasks & Assignments", "Academic Calendar", "Notifications",
            "Study Dependencies", "My Study World", "Daily Challenges", "Rewards & Avatar",
            "Study Statistics", "Task History"
    };
    private String[] pageIcons = {"🏠", "📝", "📅", "🔔", "🧩", "🏡", "🎯", "🏅", "📊", "🕘"};

    public StudyQuestApp() {
        Style.init();
        setTitle("StudyQuest | Academic Command Center");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 740));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        showLogin();
    }

    // ====================================================== things the pages need
    public Student getStudent() {
        return student;
    }

    public CustomStack<AcademicItem> getUndoStack() {
        return undoStack;
    }

    public CustomGraph getGraph() {
        return graph;
    }

    public void saveStudent() {
        try {
            DataStore.saveStudent(student);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save data: " + e.getMessage());
        }
    }

    // ====================================================== login and register
    public void showLogin() {
        setContentPane(new LoginPage(this));
        revalidate();
        repaint();
    }

    public void showRegister() {
        setContentPane(new RegisterPage(this));
        revalidate();
        repaint();
    }

    // the password was correct
    public void loginSuccess(String name) {
        user = name;
        student = DataStore.loadStudent(name);
        updateLoginStreak();
        showMain();
    }

    // a new account was created
    public void registerSuccess(String name, String password, String avatar) {
        try {
            DataStore.saveAccount(name, password);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
            return;
        }
        user = name;
        student = new Student(name);
        student.avatar = avatar;
        student.fixMissingValues();
        saveStudent();
        showMain();
    }

    private void logout() {
        saveStudent();
        user = "";
        showLogin();
    }

    // ====================================================== main screen with the menu
    private void showMain() {
        // build the prerequisite graph again from the saved dependencies
        graph = new CustomGraph(100);
        for (int i = 0; i < student.dependencies.size(); i++) {
            String dependency = student.dependencies.get(i);
            int split = dependency.indexOf("|");
            if (split > 0) {
                graph.addPrerequisite(dependency.substring(0, split), dependency.substring(split + 1));
            }
        }
        undoStack = new CustomStack<>();

        BubbleBackground shell = new BubbleBackground(new BorderLayout(16, 0));
        shell.setBorder(new EmptyBorder(16, 16, 16, 16));
        shell.add(buildMenu(), BorderLayout.WEST);

        content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        shell.add(content, BorderLayout.CENTER);

        setContentPane(shell);
        showPage("Dashboard");
        revalidate();
        repaint();
        showAlerts();
    }

    private JPanel buildMenu() {
        RoundPanel menu = new RoundPanel(new Color(255, 255, 255, 205));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(22, 14, 18, 14));
        menu.setPreferredSize(new Dimension(246, 0));

        JLabel logo = Style.boldLabel("✦ StudyQuest", 22, Style.LAVENDER);
        logo.setBorder(new EmptyBorder(0, 6, 0, 0));
        menu.add(logo);
        JLabel hello = Style.label("Hello, " + user + "  " + student.avatar, 13, Style.MUTED);
        hello.setBorder(new EmptyBorder(2, 6, 0, 0));
        menu.add(hello);
        menu.add(Box.createVerticalStrut(22));

        navButtons = new NavButton[pageNames.length];
        for (int i = 0; i < pageNames.length; i++) {
            final String name = pageNames[i];
            navButtons[i] = new NavButton(pageIcons[i], name);
            navButtons[i].addActionListener(e -> showPage(name));
            menu.add(navButtons[i]);
            menu.add(Box.createVerticalStrut(4));
        }

        menu.add(Box.createVerticalGlue());
        RoundButton logoutButton = Style.button("Log out", Style.PINK);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(220, 42));
        logoutButton.addActionListener(e -> logout());
        menu.add(logoutButton);
        return menu;
    }

    // open one page in the right side of the window
    public void showPage(String page) {
        content.removeAll();

        RoundPanel pagePanel;
        if (page.equals("Dashboard")) {
            pagePanel = new DashboardPage(this);
        } else if (page.equals("Tasks & Assignments")) {
            pagePanel = new TasksPage(this);
        } else if (page.equals("Academic Calendar")) {
            pagePanel = new CalendarPage(this);
        } else if (page.equals("Notifications")) {
            pagePanel = new NotificationsPage(this);
        } else if (page.equals("Study Dependencies")) {
            pagePanel = new DependenciesPage(this);
        } else if (page.equals("My Study World")) {
            pagePanel = new StudyWorldPage(this);
        } else if (page.equals("Daily Challenges")) {
            pagePanel = new ChallengesPage(this);
        } else if (page.equals("Rewards & Avatar")) {
            pagePanel = new RewardsPage(this);
        } else if (page.equals("Study Statistics")) {
            pagePanel = new StatsPage(this);
        } else {
            pagePanel = new HistoryPage(this);
        }

        // show which menu button is active
        for (int i = 0; i < pageNames.length; i++) {
            navButtons[i].setActive(pageNames[i].equals(page));
        }

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(4, 8, 8, 8));
        topBar.add(Style.label("StudyQuest  /  Academic Command Center", 12, Style.MUTED), BorderLayout.WEST);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        topBar.add(Style.boldLabel(today, 12, Style.MUTED), BorderLayout.EAST);

        content.add(topBar, BorderLayout.NORTH);
        content.add(pagePanel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    // ====================================================== logic used by several pages
    public int completedCount() {
        int count = 0;
        for (int i = 0; i < student.records.size(); i++) {
            if (student.records.get(i).completed) {
                count++;
            }
        }
        return count;
    }

    // nearest deadlines come out of the min heap first
    public CustomMinHeap<AcademicItem> buildDeadlineHeap() {
        CustomMinHeap<AcademicItem> heap = new CustomMinHeap<>((a, b) -> a.deadline.compareTo(b.deadline));
        for (int i = 0; i < student.records.size(); i++) {
            AcademicItem item = student.records.get(i);
            if (!item.completed) {
                heap.add(item);
            }
        }
        return heap;
    }

    // the reminders are put in a queue and read one by one
    public String notificationText() {
        StringBuilder text = new StringBuilder();

        while (!reminderQueue.isEmpty()) {
            reminderQueue.dequeue();      // clear old reminders
        }
        LocalDate today = LocalDate.now();
        for (int i = 0; i < student.records.size(); i++) {
            AcademicItem item = student.records.get(i);
            if (item.completed) {
                continue;
            }
            long daysLeft = ChronoUnit.DAYS.between(today, item.deadline);
            if (daysLeft <= 3) {
                reminderQueue.enqueue(item);
            }
        }

        while (!reminderQueue.isEmpty()) {
            AcademicItem item = reminderQueue.dequeue();
            long days = ChronoUnit.DAYS.between(today, item.deadline);
            if (days < 0) {
                text.append("OVERDUE: ");
            } else if (days == 0) {
                text.append("DUE TODAY: ");
            } else {
                text.append("UPCOMING: ");
            }
            text.append(item.title).append(" — ").append(item.deadline).append(" (");
            if (days < 0) {
                text.append(-days).append(" day(s) late");
            } else {
                text.append(days).append(" day(s) left");
            }
            text.append(")\n");
        }

        if (text.length() == 0) {
            return ALL_CLEAR;
        }
        return text.toString();
    }

    // name of the theme of this week and how many tasks of this week are done
    public String weeklyTheme() {
        int due = 0;
        int done = 0;
        LocalDate now = LocalDate.now();
        int thisWeek = now.get(WeekFields.ISO.weekOfWeekBasedYear());
        for (int i = 0; i < student.records.size(); i++) {
            AcademicItem item = student.records.get(i);
            boolean sameWeek = item.deadline.get(WeekFields.ISO.weekOfWeekBasedYear()) == thisWeek;
            if (sameWeek && item.deadline.getYear() == now.getYear()) {
                due++;
                if (item.completed) {
                    done++;
                }
            }
        }
        String[] themes = {"Midnight Lavender", "Dusty Rose", "Sage Garden", "Plum Galaxy"};
        int bonus = 0;
        if (due > 0 && done == due) {
            bonus = 1;       // all tasks of the week are done, so the next theme is shown
        }
        return themes[(thisWeek + bonus) % themes.length] + " (" + done + "/" + due + ")";
    }

    private void updateLoginStreak() {
        String today = LocalDate.now().toString();
        if (student.lastLogin.equals(today)) {
            return;
        }
        if (!student.lastLogin.isEmpty() && LocalDate.parse(student.lastLogin).plusDays(1).equals(LocalDate.now())) {
            student.streak++;
        } else {
            student.streak = 1;
        }
        student.lastLogin = today;
        saveStudent();
    }

    private void showAlerts() {
        String text = notificationText();
        if (!text.equals(ALL_CLEAR)) {
            JOptionPane.showMessageDialog(this, text, "Upcoming academic reminders", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyQuestApp().setVisible(true));
    }
}
