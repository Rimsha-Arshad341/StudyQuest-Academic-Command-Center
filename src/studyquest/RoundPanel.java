package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// A white card with rounded corners and a soft shadow.
public class RoundPanel extends JPanel {

    private Color fill = Style.PANEL;
    private int arc = 26;
    private boolean shadow = true;

    public RoundPanel() {
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));
    }

    public RoundPanel(Color fill) {
        this();
        this.fill = fill;
    }

    public void setArc(int arc) {
        this.arc = arc;
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        int bottom = 0;      // space kept free for the shadow
        if (shadow) {
            bottom = 5;
            g2.setColor(new Color(88, 70, 140, 12));
            g2.fillRoundRect(0, 5, w, h - 5, arc, arc);
            g2.setColor(new Color(88, 70, 140, 14));
            g2.fillRoundRect(2, 4, w - 4, h - 6, arc, arc);
        }

        // card
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1 - bottom, arc, arc);
        g2.setColor(Style.LINE);
        g2.drawRoundRect(0, 0, w - 2, h - 2 - bottom, arc, arc);
        g2.dispose();
    }
}
