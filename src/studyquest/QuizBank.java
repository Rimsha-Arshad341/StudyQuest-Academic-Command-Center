package studyquest;

import java.awt.Color;

// All the daily quizzes (6 quizzes, 5 questions each).
public class QuizBank {

    public static final int QUIZ_COUNT = 6;

    public static final String[] TITLES = {
            "Java Fundamentals", "DSA Challenge", "Academic Skills",
            "Python Basics", "Database & SQL", "Computer Networks"
    };

    public static final String[] SUBTITLES = {
            "Core Java concepts", "Data structures & algorithms", "Study planning & learning",
            "Easy first steps in Python", "Tables, keys and queries", "How computers talk"
    };

    public static final String[] ICONS = {"☕", "◇", "✦", "🐍", "🗄", "🌐"};

    // XP reward of each quiz (every quiz also gives 5 coins)
    public static final int[] REWARDS = {25, 30, 25, 25, 30, 30};

    public static final Color[] COLORS = {
            Style.BLUE, Style.PINK, Style.LAVENDER_SOFT, Style.MINT, Style.BUTTER, new Color(190, 226, 238)
    };

    public static QuizQuestion[] getQuestions(int id) {
        if (id == 0) {
            return new QuizQuestion[]{
                    new QuizQuestion("Which keyword is used to create a class in Java?", "class", "define", "struct", "object", 0),
                    new QuizQuestion("Which method is the entry point of a Java application?", "start()", "main()", "run()", "init()", 1),
                    new QuizQuestion("Which type stores true or false?", "int", "char", "boolean", "String", 2),
                    new QuizQuestion("Which keyword creates an object?", "new", "this", "void", "static", 0),
                    new QuizQuestion("Which collection follows index-based ordering?", "HashMap", "ArrayList", "HashSet", "TreeSet", 1)
            };
        }
        if (id == 1) {
            return new QuizQuestion[]{
                    new QuizQuestion("Which structure follows LIFO?", "Queue", "Stack", "Graph", "Heap", 1),
                    new QuizQuestion("Which structure follows FIFO?", "Stack", "Tree", "Queue", "Heap", 2),
                    new QuizQuestion("BFS commonly uses which structure?", "Queue", "Stack", "Min Heap", "Array only", 0),
                    new QuizQuestion("Which structure is best for repeated minimum extraction?", "Stack", "Queue", "Min Heap", "Linked List", 2),
                    new QuizQuestion("A graph consists mainly of...", "Rows and columns", "Vertices and edges", "Keys and values", "Roots and leaves", 1)
            };
        }
        if (id == 2) {
            return new QuizQuestion[]{
                    new QuizQuestion("A good assignment plan starts by...", "Ignoring the deadline", "Breaking work into steps", "Waiting until the last day", "Deleting reminders", 1),
                    new QuizQuestion("What should receive highest priority?", "A task due tomorrow", "A task due next month", "An optional task", "A completed task", 0),
                    new QuizQuestion("A prerequisite topic is...", "A topic needed before another", "A final grade", "A calendar month", "A completed project", 0),
                    new QuizQuestion("Which habit helps track progress?", "Never reviewing tasks", "Recording completed work", "Hiding deadlines", "Adding duplicate tasks", 1),
                    new QuizQuestion("If a deadline is missed, the best next step is...", "Ignore it forever", "Review and make a recovery plan", "Delete all subjects", "Stop planning", 1)
            };
        }
        if (id == 3) {
            return new QuizQuestion[]{
                    new QuizQuestion("Which symbol starts a single-line comment in Python?", "//", "#", "--", "/*", 1),
                    new QuizQuestion("Which function prints text on the screen in Python?", "echo()", "printf()", "print()", "cout()", 2),
                    new QuizQuestion("What is the result of len([1, 2, 3])?", "2", "3", "4", "Error", 1),
                    new QuizQuestion("Which keyword defines a function in Python?", "function", "fun", "define", "def", 3),
                    new QuizQuestion("Which of these data types can be changed after it is created?", "tuple", "string", "list", "int", 2)
            };
        }
        if (id == 4) {
            return new QuizQuestion[]{
                    new QuizQuestion("Which SQL command reads data from a table?", "INSERT", "SELECT", "UPDATE", "DROP", 1),
                    new QuizQuestion("What does a PRIMARY KEY do?", "Uniquely identifies each row", "Sorts the table", "Deletes duplicate tables", "Hides the data", 0),
                    new QuizQuestion("Which clause is used to filter rows?", "ORDER BY", "GROUP BY", "WHERE", "FROM", 2),
                    new QuizQuestion("Which SQL command removes a row from a table?", "REMOVE", "DELETE", "CUT", "ERASE", 1),
                    new QuizQuestion("A column of a table is also called a(n)...", "Tuple", "Attribute", "Schema", "View", 1)
            };
        }
        return new QuizQuestion[]{
                new QuizQuestion("What does IP stand for in networking?", "Internal Program", "Input Port", "Internet Protocol", "Index Pointer", 2),
                new QuizQuestion("Which device forwards data between different networks?", "Router", "Keyboard", "Monitor", "Speaker", 0),
                new QuizQuestion("Which protocol loads web pages in a secure way?", "HTTP", "HTTPS", "FTP", "SMTP", 1),
                new QuizQuestion("How many bits does an IPv4 address have?", "8", "16", "64", "32", 3),
                new QuizQuestion("In which topology are all devices connected to one central switch?", "Star", "Ring", "Bus", "Mesh", 0)
        };
    }
}
