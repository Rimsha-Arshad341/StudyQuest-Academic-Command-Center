package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Screen to create a new account. The student also picks an avatar here.
public class RegisterPage extends BubbleBackground {

    private String chosenAvatar = "🦊";

    public RegisterPage(StudyQuestApp app) {
        super(new GridBagLayout());

        RoundPanel card = new RoundPanel(new Color(255, 255, 255, 235));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 46, 30, 46));
        card.setPreferredSize(new Dimension(540, 700));

        card.add(Style.center(Style.boldLabel("Create your account", 28, Style.LAVENDER)));
        card.add(Style.center(Style.label("Start your academic journey", 13, Style.MUTED)));
        card.add(Box.createVerticalStrut(18));

        JTextField nameField = Style.field();
        JPasswordField passField = new RoundPasswordField();
        JPasswordField confirmField = new RoundPasswordField();

        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(5));
        card.add(nameField);
        card.add(Box.createVerticalStrut(10));
        card.add(fieldLabel("Create password"));
        card.add(Box.createVerticalStrut(5));
        card.add(passField);
        card.add(Box.createVerticalStrut(10));
        card.add(fieldLabel("Confirm password"));
        card.add(Box.createVerticalStrut(5));
        card.add(confirmField);
        card.add(Box.createVerticalStrut(14));

        // avatar choice
        card.add(fieldLabel("Choose your avatar"));
        card.add(Box.createVerticalStrut(6));
        card.add(buildAvatarPicker());
        card.add(Box.createVerticalStrut(16));

        RoundButton createButton = Style.button("Create account", Style.LAVENDER);
        RoundButton backButton = Style.button("Back to login", Style.PINK);
        createButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createButton.setMaximumSize(new Dimension(1000, 44));
        backButton.setMaximumSize(new Dimension(1000, 44));
        card.add(createButton);
        card.add(Box.createVerticalStrut(10));
        card.add(backButton);

        JLabel message = Style.label("Use a demo username and password (4+ characters).", 12, Style.MUTED);
        card.add(Box.createVerticalStrut(12));
        card.add(Style.center(message));

        createButton.addActionListener(e -> {
            String username = nameField.getText().trim();
            String password = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());
            message.setForeground(Style.CORAL);
            if (username.isEmpty() || password.length() < 4) {
                message.setText("Username required; password must be 4+ characters.");
            } else if (!password.equals(confirm)) {
                message.setText("Passwords do not match.");
            } else if (DataStore.accountExists(username)) {
                message.setText("Username already exists. Please go back and log in.");
            } else {
                app.registerSuccess(username, password, chosenAvatar);
            }
        });
        backButton.addActionListener(e -> app.showLogin());

        add(card);
    }

    // row of emoji buttons, the chosen one is highlighted
    private JPanel buildAvatarPicker() {
        String[] avatars = {"🦊", "🐼", "🐱", "🐸", "🐰", "🦁", "🐻", "🐨", "🐯", "🐧", "🦄", "🐙"};
        JPanel grid = Style.transparent(new GridLayout(2, 6, 6, 6));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(1000, 110));
        RoundButton[] buttons = new RoundButton[avatars.length];

        for (int i = 0; i < avatars.length; i++) {
            final String avatar = avatars[i];
            buttons[i] = new RoundButton(avatar, Style.LAVENDER_SOFT, Style.TEXT);
            buttons[i].setFont(Style.font(Font.PLAIN, 22));
            buttons[i].setBorder(new EmptyBorder(6, 4, 6, 4));
            if (avatar.equals(chosenAvatar)) {
                buttons[i].setFillColor(Style.PINK);
            }
            buttons[i].addActionListener(e -> {
                chosenAvatar = avatar;
                for (int j = 0; j < buttons.length; j++) {
                    if (buttons[j].getText().equals(chosenAvatar)) {
                        buttons[j].setFillColor(Style.PINK);
                    } else {
                        buttons[j].setFillColor(Style.LAVENDER_SOFT);
                    }
                }
            });
            grid.add(buttons[i]);
        }
        return grid;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Style.boldLabel(text, 12, Style.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
