package studyquest;

import javax.swing.*;
import java.awt.*;

// Simple rounded progress bar. The value goes from 0.0 to 1.0.
public class RoundProgress extends JComponent {

    private double value = 0;
    private Color barColor;

    public RoundProgress(Color barColor) {
        this.barColor = barColor;
        setPreferredSize(new Dimension(100, 14));
        setMinimumSize(new Dimension(20, 14));
    }

    public void setValue(double value) {
        this.value = Math.max(0, Math.min(1, value));
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = getHeight();
        g2.setColor(new Color(230, 223, 246));
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);
        int filled = (int) (getWidth() * value);
        if (filled > 0) {
            g2.setColor(barColor);
            g2.fillRoundRect(0, 0, Math.max(filled, h), h, h, h);
        }
        g2.dispose();
    }
}
