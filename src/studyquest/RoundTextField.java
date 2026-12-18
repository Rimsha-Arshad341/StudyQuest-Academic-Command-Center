package studyquest;

import javax.swing.*;
import java.awt.*;

// Text field with rounded corners.
public class RoundTextField extends JTextField {

    public RoundTextField() {
        Style.prepareField(this);
    }

    protected void paintComponent(Graphics g) {
        Style.paintFieldBackground(g, this);
        super.paintComponent(g);
    }
}
