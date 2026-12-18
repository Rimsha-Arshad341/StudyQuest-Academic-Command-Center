package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

// Window where the student answers the 5 questions of one quiz.
// At least 3 correct answers are needed to get the reward (once per day for each quiz).
public class QuizDialog {

    public static void show(StudyQuestApp app, int id) {
        Student student = app.getStudent();
        String title = QuizBank.TITLES[id];
        int reward = QuizBank.REWARDS[id];
        QuizQuestion[] questions = QuizBank.getQuestions(id);

        JDialog dialog = new JDialog(app, title + " — Daily Quiz", true);
        dialog.setSize(700, 700);
        dialog.setLocationRelativeTo(app);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Style.CARD);
        root.setBorder(new EmptyBorder(20, 22, 20, 22));
        root.add(Style.label("Answer all 5 questions. You need at least 3 correct answers to earn the reward.",
                14, Style.MUTED), BorderLayout.NORTH);

        // the questions
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Style.CARD);
        JRadioButton[][] choices = new JRadioButton[questions.length][4];

        for (int i = 0; i < questions.length; i++) {
            RoundPanel box = new RoundPanel(Color.WHITE);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            box.setBorder(new EmptyBorder(12, 16, 12, 16));
            box.add(Style.boldLabel((i + 1) + ".  " + questions[i].question, 14, Style.TEXT));
            box.add(Box.createVerticalStrut(6));

            ButtonGroup group = new ButtonGroup();
            for (int j = 0; j < 4; j++) {
                choices[i][j] = new JRadioButton(questions[i].options[j]);
                choices[i][j].setOpaque(false);
                choices[i][j].setForeground(Style.TEXT);
                choices[i][j].setFont(Style.font(Font.PLAIN, 13));
                choices[i][j].setFocusPainted(false);
                group.add(choices[i][j]);
                box.add(choices[i][j]);
            }
            list.add(box);
            list.add(Box.createVerticalStrut(10));
        }
        root.add(Style.scroll(list), BorderLayout.CENTER);

        // bottom: info text and submit button
        RoundButton submitButton = Style.button("Submit answers", Style.LAVENDER);
        JLabel infoLabel = Style.label("Unanswered questions count as incorrect.", 12, Style.MUTED);
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(Style.CARD);
        footer.add(infoLabel, BorderLayout.CENTER);
        footer.add(submitButton, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            // count the score
            int score = 0;
            int answered = 0;
            for (int i = 0; i < questions.length; i++) {
                for (int j = 0; j < 4; j++) {
                    if (choices[i][j].isSelected()) {
                        answered++;
                        if (j == questions[i].answer) {
                            score++;
                        }
                    }
                }
            }
            if (answered < questions.length) {
                int confirm = JOptionPane.showConfirmDialog(dialog,
                        "You answered " + answered + " of 5 questions. Submit anyway?",
                        "Incomplete quiz", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            dialog.dispose();

            if (score >= 3) {
                giveReward(app, student, id, score);
            } else {
                JOptionPane.showMessageDialog(app, "You scored " + score
                                + "/5. You need 3 correct answers to earn the reward. Try again!",
                        "Keep learning", JOptionPane.INFORMATION_MESSAGE);
            }
            app.showPage("Daily Challenges");
        });

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    // gives XP and coins, but only once per day for each quiz
    private static void giveReward(StudyQuestApp app, Student student, int id, int score) {
        String today = LocalDate.now().toString();
        if (!student.quizDate.equals(today)) {
            student.quizDate = today;
            student.quizClaims = "";
        }
        if (isClaimed(student, id)) {
            return;
        }
        if (student.quizClaims.isEmpty()) {
            student.quizClaims = "" + id;
        } else {
            student.quizClaims = student.quizClaims + "," + id;
        }
        int reward = QuizBank.REWARDS[id];
        student.xp += reward;
        student.coins += 5;
        student.history.add("Passed " + QuizBank.TITLES[id] + " quiz: " + score + "/5 (+" + reward + " XP, +5 coins)");
        app.saveStudent();
        JOptionPane.showMessageDialog(app, "Great work! Score: " + score + "/5\n+" + reward
                        + " XP and +5 coins added to your Study World wallet.",
                "Quiz passed!", JOptionPane.INFORMATION_MESSAGE);
    }

    // has this quiz already been rewarded today?
    public static boolean isClaimed(Student student, int id) {
        if (!student.quizDate.equals(LocalDate.now().toString())) {
            return false;
        }
        String[] claims = student.quizClaims.split(",");
        for (int i = 0; i < claims.length; i++) {
            if (claims[i].equals("" + id)) {
                return true;
            }
        }
        return false;
    }
}
