package studyquest;

import javax.swing.*;
import java.awt.*;

// Small coloured box used to choose a wallpaper or a floor.
public class SwatchButton extends JButton {

    private Color color;
    private int pattern;      // wall pattern (plain, stripes, dots), or -1 for a floor
    private boolean chosen = false;

    public SwatchButton(String name, Color color, int pattern) {
        this.color = color;
        this.pattern = pattern;
        setToolTipText(name);
        setText(name);
        setFont(Style.font(Font.BOLD, 11));
        setForeground(Style.TEXT);
        setVerticalAlignment(SwingConstants.BOTTOM);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(96, 70));
    }

    public void setChosen(boolean chosen) {
        this.chosen = chosen;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 4;
        int h = getHeight() - 4;

        g2.translate(2, 2);
        g2.setClip(new java.awt.geom.RoundRectangle2D.Double(0, 0, w, h, 16, 16));
        g2.setColor(color);
        g2.fillRect(0, 0, w, h);
        if (pattern == RoomCatalog.STRIPES) {
            g2.setColor(new Color(255, 255, 255, 110));
            for (int x = 0; x < w; x += 16) {
                g2.fillRect(x, 0, 8, h);
            }
        } else if (pattern == RoomCatalog.DOTS) {
            g2.setColor(new Color(255, 255, 255, 150));
            for (int y = 8; y < h; y += 16) {
                for (int x = 8; x < w; x += 16) {
                    g2.fillOval(x - 3, y - 3, 6, 6);
                }
            }
        }
        // white strip for the name
        g2.setColor(new Color(255, 255, 255, 215));
        g2.fillRect(0, h - 22, w, 22);
        g2.setClip(null);

        if (chosen) {
            g2.setColor(Style.LAVENDER);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(1, 1, w - 2, h - 2, 16, 16);
        } else {
            g2.setColor(new Color(200, 188, 228));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
