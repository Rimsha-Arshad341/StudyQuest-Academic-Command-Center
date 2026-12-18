package studyquest;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

// The room of the Study World game.
// The student can click an item, drag it around, flip it, make it bigger or smaller and put it back in storage.
public class RoomCanvas extends JPanel implements MouseListener, MouseMotionListener, KeyListener {

    // the page gets a message every time something in the room changes
    public interface RoomListener {
        void roomChanged();
    }

    private StudyQuestApp app;
    private Student student;
    private RoomListener listener;

    private ArrayList<PlacedItem> items = new ArrayList<>();
    private PlacedItem selected = null;
    private PlacedItem hovered = null;
    private boolean dragging = false;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;

    private boolean night = false;
    private double time = 0;
    private long startMillis = System.currentTimeMillis();
    private Timer timer;

    // how the 800 x 500 room is fitted into the panel
    private double scale = 1;
    private double offsetX = 0;
    private double offsetY = 0;

    public RoomCanvas(StudyQuestApp app, RoomListener listener) {
        this.app = app;
        this.student = app.getStudent();
        this.listener = listener;

        setOpaque(false);
        setFocusable(true);
        setPreferredSize(new Dimension(760, 475));
        setMinimumSize(new Dimension(420, 262));
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);

        loadLayout();

        timer = new Timer(40, e -> {
            time = (System.currentTimeMillis() - startMillis) / 1000.0;
            repaint();
        });
    }

    // the animation only runs while the room is on the screen
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    // ====================================================== layout (load and save)
    private void loadLayout() {
        items.clear();
        String text = student.roomLayout;
        if (text == null || text.isEmpty()) {
            // nothing saved yet, so place everything the student owns
            String[] owned = student.roomItems.split(",");
            for (int i = 0; i < owned.length; i++) {
                if (RoomCatalog.find(owned[i]) != null) {
                    items.add(createStartItem(owned[i]));
                }
            }
        } else if (!text.equals("-")) {
            String[] lines = text.split(";");
            for (int i = 0; i < lines.length; i++) {
                PlacedItem item = PlacedItem.fromText(lines[i]);
                if (item != null && student.hasRoomItem(item.name)) {
                    keepInsideRoom(item);
                    items.add(item);
                }
            }
        }
    }

    private void saveLayout() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                text.append(";");
            }
            text.append(items.get(i).toText());
        }
        if (text.length() == 0) {
            text.append("-");      // "-" means the room is empty on purpose
        }
        student.roomLayout = text.toString();
        app.saveStudent();
    }

    private PlacedItem createStartItem(String name) {
        RoomItemInfo info = RoomCatalog.find(name);
        PlacedItem item = new PlacedItem(name);
        item.x = info.startX;
        if (info.zone == RoomItemInfo.WALL) {
            item.y = info.startY;
        } else {
            item.y = info.startY - info.height / 2.0;
        }
        return item;
    }

    private void tellListener() {
        if (listener != null) {
            listener.roomChanged();
        }
    }

    // ====================================================== actions used by the buttons
    public boolean isPlaced(String name) {
        return findPlaced(name) != null;
    }

    private PlacedItem findPlaced(String name) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).name.equals(name)) {
                return items.get(i);
            }
        }
        return null;
    }

    // put an owned item into the room (with a little pop animation)
    public void placeItem(String name) {
        PlacedItem existing = findPlaced(name);
        if (existing != null) {
            selected = existing;
        } else {
            PlacedItem item = createStartItem(name);
            item.bornTime = System.currentTimeMillis();
            items.add(item);
            selected = item;
            saveLayout();
        }
        repaint();
        tellListener();
    }

    // take an item out of the room, it stays in the student's storage
    public void storeItem(String name) {
        PlacedItem item = findPlaced(name);
        if (item == null) {
            return;
        }
        items.remove(item);
        if (selected == item) {
            selected = null;
        }
        saveLayout();
        repaint();
        tellListener();
    }

    public void storeSelected() {
        if (selected != null) {
            storeItem(selected.name);
        }
    }

    public void flipSelected() {
        if (selected != null) {
            selected.flipped = !selected.flipped;
            saveLayout();
            repaint();
        }
    }

    public void resizeSelected(int change) {
        if (selected != null) {
            selected.scale = Math.max(60, Math.min(160, selected.scale + change));
            keepInsideRoom(selected);
            saveLayout();
            repaint();
        }
    }

    // put every owned item back on its starting place
    public void resetLayout() {
        items.clear();
        String[] owned = student.roomItems.split(",");
        for (int i = 0; i < owned.length; i++) {
            if (RoomCatalog.find(owned[i]) != null) {
                items.add(createStartItem(owned[i]));
            }
        }
        selected = null;
        saveLayout();
        repaint();
        tellListener();
    }

    public void setNight(boolean night) {
        this.night = night;
        repaint();
    }

    public boolean isNight() {
        return night;
    }

    public void setWallStyle(int style) {
        student.wallStyle = style;
        app.saveStudent();
        repaint();
    }

    public void setFloorStyle(int style) {
        student.floorStyle = style;
        app.saveStudent();
        repaint();
    }

    public PlacedItem getSelected() {
        return selected;
    }

    // a fun score: the more (and the nicer) decorations in the room, the higher it is
    public int getCozyScore() {
        int score = 0;
        for (int i = 0; i < items.size(); i++) {
            int price = items.get(i).info().price;
            if (price == 0) {
                price = 5;
            }
            score += price;
        }
        return score;
    }

    // ====================================================== keeping items inside the room
    private void keepInsideRoom(PlacedItem item) {
        double w = item.width();
        double h = item.height();
        int zone = item.info().zone;

        item.x = Math.max(w / 2, Math.min(RoomCatalog.ROOM_W - w / 2, item.x));
        if (zone == RoomItemInfo.WALL) {
            // wall items must stay above the baseboard
            item.y = Math.max(h / 2 + 4, Math.min(RoomCatalog.FLOOR_TOP - 14 - h / 2, item.y));
        } else {
            // floor items must stand on the floor
            double bottom = item.y + h / 2;
            bottom = Math.max(RoomCatalog.FLOOR_TOP + 14, Math.min(RoomCatalog.ROOM_H - 8, bottom));
            item.y = bottom - h / 2;
        }
    }

    // ====================================================== drawing order
    // wall items first, then rugs, then furniture (items lower on the screen are drawn later)
    private ArrayList<PlacedItem> itemsInDrawOrder() {
        ArrayList<PlacedItem> sorted = new ArrayList<>(items);
        for (int i = 1; i < sorted.size(); i++) {
            PlacedItem key = sorted.get(i);
            int j = i - 1;
            while (j >= 0 && depth(sorted.get(j)) > depth(key)) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }
            sorted.set(j + 1, key);
        }
        return sorted;
    }

    private int depth(PlacedItem item) {
        int zone = item.info().zone;
        int rank = 2;
        if (zone == RoomItemInfo.WALL) {
            rank = 0;
        } else if (zone == RoomItemInfo.FLAT) {
            rank = 1;
        }
        return rank * 1000 + (int) item.bottom();
    }

    // ====================================================== painting
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double scaleX = getWidth() / (double) RoomCatalog.ROOM_W;
        double scaleY = getHeight() / (double) RoomCatalog.ROOM_H;
        scale = Math.min(scaleX, scaleY);
        offsetX = (getWidth() - RoomCatalog.ROOM_W * scale) / 2;
        offsetY = (getHeight() - RoomCatalog.ROOM_H * scale) / 2;

        g.translate(offsetX, offsetY);
        g.scale(scale, scale);

        RoundRectangle2D.Double roomShape = new RoundRectangle2D.Double(0, 0, RoomCatalog.ROOM_W, RoomCatalog.ROOM_H, 30, 30);
        g.clip(roomShape);

        RoomPainter.drawRoom(g, student.wallStyle, student.floorStyle);

        ArrayList<PlacedItem> order = itemsInDrawOrder();
        for (int i = 0; i < order.size(); i++) {
            drawPlacedItem(g, order.get(i));
        }

        if (night) {
            drawNight(g, order);
        }

        for (int i = 0; i < order.size(); i++) {
            drawSparkles(g, order.get(i));
        }

        drawSelection(g);

        g.setClip(null);
        g.setColor(new Color(255, 255, 255, 230));
        g.setStroke(new BasicStroke(4f));
        g.draw(roomShape);
        g.dispose();
    }

    private void drawPlacedItem(Graphics2D g, PlacedItem item) {
        RoomItemInfo info = item.info();
        double factor = item.scale / 100.0;
        double pop = popSize(item);

        AffineTransform old = g.getTransform();
        g.translate(item.x, item.y);
        g.scale(pop, pop);

        // soft shadow on the floor
        if (info.zone == RoomItemInfo.FLOOR) {
            g.setColor(new Color(60, 40, 100, 45));
            g.fillOval((int) (-item.width() * 0.45), (int) (item.height() / 2 - 7), (int) (item.width() * 0.9), 14);
        }

        double flip = 1;
        if (item.flipped) {
            flip = -1;
        }
        g.scale(factor * flip, factor);
        g.translate(-info.width / 2.0, -info.height / 2.0);
        RoomPainter.drawItem(g, item.name, info.width, info.height, time, night);
        g.setTransform(old);
    }

    // new items grow with a small bounce
    private double popSize(PlacedItem item) {
        if (item.bornTime == 0) {
            return 1;
        }
        double age = (System.currentTimeMillis() - item.bornTime) / 450.0;
        if (age >= 1) {
            return 1;
        }
        double t = age - 1;
        return 1 + 2.7 * t * t * t + 1.7 * t * t;    // goes a bit over 1 and settles back
    }

    // little stars that fly out when an item has just been placed
    private void drawSparkles(Graphics2D g, PlacedItem item) {
        if (item.bornTime == 0) {
            return;
        }
        double age = (System.currentTimeMillis() - item.bornTime) / 900.0;
        if (age >= 1) {
            return;
        }
        int alpha = (int) (255 * (1 - age));
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45 + 20);
            double distance = 20 + age * 55 + item.width() / 4;
            int sx = (int) (item.x + Math.cos(angle) * distance);
            int sy = (int) (item.y + Math.sin(angle) * distance);
            int size = 6 - (int) (age * 3);
            g.setColor(new Color(255, 226, 120, alpha));
            g.fillOval(sx - size / 2, sy - size / 2, size, size);
            g.setColor(new Color(255, 255, 255, alpha));
            g.fillOval(sx - 1, sy - 1, 2, 2);
        }
    }

    // dark blue overlay and warm glows around the lights
    private void drawNight(Graphics2D g, ArrayList<PlacedItem> order) {
        g.setColor(new Color(24, 20, 70, 125));
        g.fillRect(0, 0, RoomCatalog.ROOM_W, RoomCatalog.ROOM_H);

        for (int i = 0; i < order.size(); i++) {
            PlacedItem item = order.get(i);
            double factor = item.scale / 100.0;
            if (item.name.equals("Lamp")) {
                glow(g, item.x, item.top() + 30 * factor, 190 * factor, new Color(255, 214, 130, 170));
            } else if (item.name.equals("Fairy Lights")) {
                for (int b = 0; b <= 10; b++) {
                    double bx = item.left() + b * 22 * factor;
                    double by = item.top() + (6 + 22 * Math.sin(Math.PI * ((b * 22) % 110) / 110.0) + 8) * factor;
                    glow(g, bx, by, 34 * factor, new Color(255, 226, 160, 120));
                }
            } else if (item.name.equals("Window") || item.name.equals("Star Window")) {
                glow(g, item.x, item.y, 120 * factor, new Color(170, 190, 255, 90));
            }
        }
    }

    private void glow(Graphics2D g, double cx, double cy, double radius, Color color) {
        Color clear = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) radius,
                new float[]{0f, 1f}, new Color[]{color, clear}));
        g.fill(new java.awt.geom.Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2));
    }

    private void drawSelection(Graphics2D g) {
        Stroke dashed = new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{7f, 5f}, 0f);

        if (hovered != null && hovered != selected) {
            g.setColor(new Color(255, 255, 255, 190));
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Double(hovered.left() - 4, hovered.top() - 4,
                    hovered.width() + 8, hovered.height() + 8, 12, 12));
        }

        if (selected != null) {
            double x = selected.left() - 6;
            double y = selected.top() - 6;
            double w = selected.width() + 12;
            double h = selected.height() + 12;

            g.setColor(Style.LAVENDER);
            g.setStroke(dashed);
            g.draw(new RoundRectangle2D.Double(x, y, w, h, 14, 14));

            // handles in the corners
            g.setStroke(new BasicStroke(1f));
            double[][] corners = {{x, y}, {x + w, y}, {x, y + h}, {x + w, y + h}};
            for (int i = 0; i < corners.length; i++) {
                g.setColor(Color.WHITE);
                g.fillOval((int) corners[i][0] - 5, (int) corners[i][1] - 5, 10, 10);
                g.setColor(Style.LAVENDER);
                g.drawOval((int) corners[i][0] - 5, (int) corners[i][1] - 5, 10, 10);
            }

            // name tag
            g.setFont(Style.font(Font.BOLD, 13));
            FontMetrics fm = g.getFontMetrics();
            String tag = selected.name;
            int tagW = fm.stringWidth(tag) + 18;
            int tagX = (int) (selected.x - tagW / 2.0);
            int tagY = (int) Math.max(4, y - 28);
            g.setColor(Style.LAVENDER);
            g.fillRoundRect(tagX, tagY, tagW, 22, 12, 12);
            g.setColor(Color.WHITE);
            g.drawString(tag, tagX + 9, tagY + 16);
        }
    }

    // ====================================================== mouse and keyboard
    // change mouse position (pixels) into room position
    private double roomX(MouseEvent e) {
        return (e.getX() - offsetX) / scale;
    }

    private double roomY(MouseEvent e) {
        return (e.getY() - offsetY) / scale;
    }

    // find the item on top at this position
    private PlacedItem itemAt(double x, double y) {
        ArrayList<PlacedItem> order = itemsInDrawOrder();
        for (int i = order.size() - 1; i >= 0; i--) {
            if (order.get(i).contains(x, y)) {
                return order.get(i);
            }
        }
        return null;
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        double x = roomX(e);
        double y = roomY(e);
        PlacedItem hit = itemAt(x, y);
        selected = hit;
        if (hit != null) {
            dragging = true;
            dragOffsetX = x - hit.x;
            dragOffsetY = y - hit.y;
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        }
        repaint();
        tellListener();
    }

    public void mouseDragged(MouseEvent e) {
        if (dragging && selected != null) {
            selected.x = roomX(e) - dragOffsetX;
            selected.y = roomY(e) - dragOffsetY;
            keepInsideRoom(selected);
            repaint();
        }
    }

    public void mouseReleased(MouseEvent e) {
        if (dragging) {
            dragging = false;
            saveLayout();
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    public void mouseMoved(MouseEvent e) {
        PlacedItem hit = itemAt(roomX(e), roomY(e));
        if (hit != hovered) {
            hovered = hit;
            if (hit == null) {
                setCursor(Cursor.getDefaultCursor());
                setToolTipText(null);
            } else {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText(hit.name + " - drag to move");
            }
            repaint();
        }
    }

    public void mouseExited(MouseEvent e) {
        hovered = null;
        repaint();
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void keyPressed(KeyEvent e) {
        if (selected == null) {
            return;
        }
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT) {
            selected.x -= 6;
        } else if (key == KeyEvent.VK_RIGHT) {
            selected.x += 6;
        } else if (key == KeyEvent.VK_UP) {
            selected.y -= 6;
        } else if (key == KeyEvent.VK_DOWN) {
            selected.y += 6;
        } else if (key == KeyEvent.VK_DELETE || key == KeyEvent.VK_BACK_SPACE) {
            storeSelected();
            return;
        } else {
            return;
        }
        keepInsideRoom(selected);
        saveLayout();
        repaint();
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }
}
