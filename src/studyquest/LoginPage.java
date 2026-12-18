package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Login screen.
public class LoginPage extends BubbleBackground {

    public LoginPage(StudyQuestApp app) {
        super(new GridBagLayout());

        RoundPanel card = new RoundPanel(new Color(255, 255, 255, 235));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 48, 36, 48));
        card.setPreferredSize(new Dimension(500, 540));

        card.add(Style.center(Style.boldLabel("✦ STUDYQUEST", 32, Style.LAVENDER)));
        card.add(Style.center(Style.label("Your personal academic universe", 14, Style.MUTED)));
        card.add(Box.createVerticalStrut(30));

        JTextField nameField = Style.field();
        JPasswordField passField = new RoundPasswordField();

        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(6));
        card.add(nameField);
        card.add(Box.createVerticalStrut(14));
        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(6));
        card.add(passField);
        card.add(Box.createVerticalStrut(22));

        RoundButton loginButton = Style.button("Login", Style.LAVENDER);
        RoundButton registerButton = Style.button("Create account", Style.PINK);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(1000, 44));
        registerButton.setMaximumSize(new Dimension(1000, 44));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(registerButton);

        JLabel message = Style.label("Pastel dreams • Plan, learn, achieve", 12, Style.MUTED);
        card.add(Box.createVerticalStrut(20));
        card.add(Style.center(message));

        // login button
        java.awt.event.ActionListener doLogin = e -> {
            String name = nameField.getText().trim();
            String password = new String(passField.getPassword());
            if (DataStore.checkLogin(name, password)) {
                app.loginSuccess(name);
            } else {
                message.setForeground(Style.CORAL);
                message.setText("Account not found. Register first or check password.");
            }
        };
        loginButton.addActionListener(doLogin);
        passField.addActionListener(doLogin);        // pressing Enter also logs in
        registerButton.addActionListener(e -> app.showRegister());

        add(card);
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Style.boldLabel(text, 12, Style.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
}
