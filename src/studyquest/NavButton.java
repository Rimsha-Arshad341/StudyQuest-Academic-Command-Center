package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Button in the left menu. The page that is open is shown in purple.
public class NavButton extends JButton {

    private boolean active = false;
    private boolean hover = false;

    public NavButton(String icon, String text) {
        super(icon + "   " + text);
        setHorizontalAlignment(SwingConstants.LEFT);
        setFont(Style.font(Font.BOLD, 13));
        setForeground(Style.TEXT);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(11, 16, 11, 12));
        setMaximumSize(new Dimension(220, 44));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        if (active) {
            setForeground(Color.WHITE);
        } else {
            setForeground(Style.TEXT);
        }
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (active) {
            g2.setColor(Style.LAVENDER);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        } else if (hover) {
            g2.setColor(new Color(255, 255, 255, 170));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
