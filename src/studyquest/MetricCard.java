package studyquest;

import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// Small card that shows one number (for example "XP earned").
public class MetricCard extends RoundPanel {

    private Color bubbleColor;

    public MetricCard(String title, String value, String note, Color bubbleColor, Color valueColor) {
        this.bubbleColor = bubbleColor;
        setLayout(new BorderLayout(4, 4));
        setBorder(new EmptyBorder(16, 18, 16, 18));
        add(Style.label(title, 13, Style.MUTED), BorderLayout.NORTH);
        add(Style.boldLabel(value, 30, valueColor), BorderLayout.CENTER);
        if (note != null && !note.isEmpty()) {
            add(Style.label(note, 12, Style.MUTED), BorderLayout.SOUTH);
        }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // soft coloured bubble in the corner
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 5, 26, 26));
        g2.setColor(new Color(bubbleColor.getRed(), bubbleColor.getGreen(), bubbleColor.getBlue(), 120));
        g2.fillOval(getWidth() - 62, -26, 92, 92);
        g2.setColor(new Color(bubbleColor.getRed(), bubbleColor.getGreen(), bubbleColor.getBlue(), 70));
        g2.fillOval(getWidth() - 96, 20, 48, 48);
        g2.dispose();
    }
}
