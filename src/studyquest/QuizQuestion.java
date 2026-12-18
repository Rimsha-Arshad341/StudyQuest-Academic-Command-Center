package studyquest;

// One multiple choice question with 4 options.
public class QuizQuestion {

    public String question;
    public String[] options;
    public int answer;       // number of the correct option (0 to 3)

    public QuizQuestion(String question, String a, String b, String c, String d, int answer) {
        this.question = question;
        this.options = new String[]{a, b, c, d};
        this.answer = answer;
    }
}
