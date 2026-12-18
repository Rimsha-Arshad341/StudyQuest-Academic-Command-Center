package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

// Colours, fonts and small helper methods used by all the pages.
public class Style {

    // ---------- colours (soft pastel theme) ----------
    public static final Color BG_TOP = new Color(233, 223, 251);
    public static final Color BG_BOTTOM = new Color(213, 238, 238);
    public static final Color PANEL = new Color(255, 255, 255, 215);
    public static final Color CARD = new Color(247, 244, 254);
    public static final Color LINE = new Color(222, 213, 241);

    public static final Color TEXT = new Color(58, 46, 92);
    public static final Color MUTED = new Color(108, 98, 140);

    public static final Color LAVENDER = new Color(123, 100, 201);
    public static final Color LAVENDER_SOFT = new Color(231, 223, 248);
    public static final Color PINK = new Color(244, 170, 200);
    public static final Color PINK_DEEP = new Color(194, 71, 127);
    public static final Color MINT = new Color(160, 217, 189);
    public static final Color MINT_DEEP = new Color(47, 143, 107);
    public static final Color BLUE = new Color(150, 190, 235);
    public static final Color BLUE_DEEP = new Color(58, 111, 176);
    public static final Color BUTTER = new Color(247, 222, 150);
    public static final Color GOLD = new Color(150, 102, 12);
    public static final Color CORAL = new Color(214, 92, 92);

    // call this once when the program starts
    public static void init() {
        UIManager.put("Button.disabledText", new Color(125, 115, 155));
        UIManager.put("Panel.background", CARD);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
        UIManager.put("Button.background", LAVENDER_SOFT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("RadioButton.foreground", TEXT);
        UIManager.put("ToolTip.background", new Color(58, 46, 92));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", new EmptyBorder(5, 8, 5, 8));
    }

    // ---------- fonts and labels ----------
    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    public static JLabel boldLabel(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    public static JLabel pageTitle(String text) {
        return boldLabel(text, 26, TEXT);
    }

    // puts a component in the middle of a row
    public static JPanel center(Component component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        panel.add(component);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    // ---------- buttons ----------
    public static RoundButton button(String text, Color fill) {
        return new RoundButton(text, fill, textColorFor(fill));
    }

    // dark fill -> white text, light fill -> dark text
    public static Color textColorFor(Color fill) {
        int brightness = (fill.getRed() * 299 + fill.getGreen() * 587 + fill.getBlue() * 114) / 1000;
        if (brightness < 150) {
            return Color.WHITE;
        }
        return TEXT;
    }

    // mix two colours, amount 0 = first colour, 1 = second colour
    public static Color mix(Color a, Color b, double amount) {
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * amount);
        int g = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * amount);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * amount);
        return new Color(r, g, bl);
    }

    // ---------- text fields ----------
    public static void prepareField(JTextField field) {
        field.setOpaque(false);
        field.setFont(font(Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(new EmptyBorder(8, 14, 8, 14));
        field.setPreferredSize(new Dimension(220, 42));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                field.repaint();
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                field.repaint();
            }
        });
    }

    public static void paintFieldBackground(Graphics g, JTextField field) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(252, 250, 255));
        g2.fillRoundRect(0, 0, field.getWidth() - 1, field.getHeight() - 1, 16, 16);
        if (field.hasFocus()) {
            g2.setColor(LAVENDER);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, field.getWidth() - 3, field.getHeight() - 3, 16, 16);
        } else {
            g2.setColor(new Color(205, 192, 231));
            g2.drawRoundRect(0, 0, field.getWidth() - 1, field.getHeight() - 1, 16, 16);
        }
        g2.dispose();
    }

    public static JTextField field() {
        return new RoundTextField();
    }

    // ---------- big text boxes ----------
    public static JTextArea textArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(252, 250, 255));
        area.setForeground(TEXT);
        area.setFont(font(Font.PLAIN, 14));
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        return area;
    }

    // scroll pane with thin pastel scroll bars
    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(new LineBorder(LINE));
        pane.getViewport().setBackground(new Color(252, 250, 255));
        pane.getVerticalScrollBar().setUI(new PastelScrollBarUI());
        pane.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
        pane.getHorizontalScrollBar().setUI(new PastelScrollBarUI());
        pane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 12));
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    // ---------- tables ----------
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(236, 230, 248));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(214, 200, 245));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 38));
        header.setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new RowRenderer());
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setBackground(new Color(226, 217, 247));
            setForeground(TEXT);
            setFont(font(Font.BOLD, 13));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    private static class RowRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            if (!selected) {
                if (row % 2 == 0) {
                    setBackground(Color.WHITE);
                } else {
                    setBackground(new Color(250, 248, 255));
                }
                setForeground(TEXT);
            }
            setFont(font(Font.PLAIN, 13));
            // colour the status words
            String text = String.valueOf(value);
            if (text.equals("Completed")) {
                setForeground(MINT_DEEP);
                setFont(font(Font.BOLD, 13));
            } else if (text.equals("Overdue")) {
                setForeground(CORAL);
                setFont(font(Font.BOLD, 13));
            } else if (text.equals("Pending")) {
                setForeground(GOLD);
                setFont(font(Font.BOLD, 13));
            }
            return this;
        }
    }
}
