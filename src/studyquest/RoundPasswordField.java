package studyquest;

import javax.swing.*;
import java.awt.*;

// Password field with rounded corners.
public class RoundPasswordField extends JPasswordField {

    public RoundPasswordField() {
        Style.prepareField(this);
    }

    protected void paintComponent(Graphics g) {
        Style.paintFieldBackground(g, this);
        super.paintComponent(g);
    }
}
