package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// A button with rounded corners that gets lighter when the mouse is over it.
public class RoundButton extends JButton {

    private Color fillColor;
    private boolean hover = false;

    public RoundButton(String text, Color fillColor, Color textColor) {
        super(text);
        this.fillColor = fillColor;
        setForeground(textColor);
        setFont(Style.font(Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setBorder(new EmptyBorder(10, 16, 10, 16));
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

    public void setFillColor(Color color) {
        fillColor = color;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color color = fillColor;
        if (!isEnabled()) {
            color = Style.mix(fillColor, Color.WHITE, 0.45);
        } else if (getModel().isPressed()) {
            color = Style.mix(fillColor, Color.BLACK, 0.12);
        } else if (hover) {
            color = Style.mix(fillColor, Color.WHITE, 0.22);
        }

        // small shadow under the button
        g2.setColor(new Color(70, 50, 120, 28));
        g2.fillRoundRect(0, 2, getWidth(), getHeight() - 2, 18, 18);
        g2.setColor(color);
        g2.fillRoundRect(0, 0, getWidth(), getHeight() - 2, 18, 18);
        g2.dispose();

        super.paintComponent(g);   // this draws the text
    }
}
