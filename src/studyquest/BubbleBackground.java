package studyquest;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

// Pastel gradient background with soft bubbles that slowly float upwards.
public class BubbleBackground extends JPanel {

    private static class Bubble {
        double x;        // 0 to 1 across the width
        double y;        // 0 to 1 down the height
        double size;     // diameter in pixels
        double speed;    // how fast it goes up
        double sway;     // how far it moves left and right
        double phase;    // different start for the swaying
        int colorNumber;
    }

    private Color[] colors = {
            new Color(255, 255, 255, 110),
            new Color(190, 172, 235, 80),
            new Color(244, 170, 205, 80),
            new Color(160, 210, 235, 80),
            new Color(247, 222, 150, 80),
            new Color(160, 217, 189, 80)
    };

    private ArrayList<Bubble> bubbles = new ArrayList<>();
    private Random random = new Random();
    private Timer timer;
    private long lastTime;
    private double seconds = 0;

    public BubbleBackground(LayoutManager layout) {
        super(layout);
        setOpaque(true);
        setBackground(Style.BG_TOP);

        for (int i = 0; i < 18; i++) {
            Bubble b = new Bubble();
            newBubble(b);
            b.y = random.nextDouble();     // spread them over the whole screen at the start
            bubbles.add(b);
        }

        timer = new Timer(33, e -> moveBubbles());
    }

    // give a bubble a new random size, colour and start place
    private void newBubble(Bubble b) {
        b.x = random.nextDouble();
        b.y = 1.1;
        b.size = 22 + random.nextInt(90);
        b.speed = 0.012 + random.nextDouble() * 0.03;
        b.sway = 8 + random.nextInt(28);
        b.phase = random.nextDouble() * Math.PI * 2;
        b.colorNumber = random.nextInt(colors.length);
    }

    private void moveBubbles() {
        long now = System.currentTimeMillis();
        double passed = (now - lastTime) / 1000.0;
        lastTime = now;
        seconds += passed;

        for (int i = 0; i < bubbles.size(); i++) {
            Bubble b = bubbles.get(i);
            b.y -= b.speed * passed;
            if (b.y < -0.2) {
                newBubble(b);     // it left the top, so start a new one at the bottom
            }
        }
        repaint();
    }

    // the timer only runs while this panel is on the screen
    public void addNotify() {
        super.addNotify();
        lastTime = System.currentTimeMillis();
        timer.start();
    }

    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Style.BG_TOP, w, h, Style.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        for (int i = 0; i < bubbles.size(); i++) {
            Bubble b = bubbles.get(i);
            int d = (int) b.size;
            int px = (int) (b.x * w + Math.sin(seconds * 0.7 + b.phase) * b.sway);
            int py = (int) (b.y * h);

            g2.setColor(colors[b.colorNumber]);
            g2.fillOval(px, py, d, d);
            g2.setColor(new Color(255, 255, 255, 120));
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawOval(px, py, d, d);
            g2.drawArc(px + d / 5, py + d / 6, d / 3, d / 3, 35, 105);   // little shine
        }
        g2.dispose();
    }
}
