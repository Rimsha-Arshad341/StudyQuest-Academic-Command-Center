package studyquest;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

// Thin rounded scroll bar in the pastel colours.
public class PastelScrollBarUI extends BasicScrollBarUI {

    protected void configureScrollBarColors() {
        thumbColor = new Color(190, 175, 230);
        trackColor = new Color(244, 241, 252);
    }

    protected JButton createDecreaseButton(int orientation) {
        return emptyButton();
    }

    protected JButton createIncreaseButton(int orientation) {
        return emptyButton();
    }

    private JButton emptyButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        return button;
    }

    protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
        g.setColor(trackColor);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
        if (bounds.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(thumbColor);
        g2.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 10, 10);
        g2.dispose();
    }
}
