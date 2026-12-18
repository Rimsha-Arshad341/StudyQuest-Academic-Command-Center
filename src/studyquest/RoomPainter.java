package studyquest;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;

// Draws the room (wall and floor) and every decoration with Java2D shapes.
// Each decoration is drawn inside its own box: 0,0 is the top left corner and w,h is its size.
public class RoomPainter {

    private static final Color[] BOOK_COLORS = {
            new Color(240, 150, 175), new Color(150, 182, 238), new Color(250, 216, 140),
            new Color(160, 216, 186), new Color(198, 170, 236)
    };

    // ====================================================== wall and floor
    public static void drawRoom(Graphics2D g, int wallStyle, int floorStyle) {
        drawWall(g, wallStyle);
        drawFloor(g, floorStyle);
    }

    private static void drawWall(Graphics2D g, int style) {
        int w = RoomCatalog.ROOM_W;
        int top = RoomCatalog.FLOOR_TOP;
        Color base = RoomCatalog.WALL_COLORS[style];

        g.setPaint(new GradientPaint(0, 0, Style.mix(base, Color.WHITE, 0.35f), 0, top, base));
        g.fillRect(0, 0, w, top);

        int pattern = RoomCatalog.WALL_PATTERNS[style];
        if (pattern == RoomCatalog.STRIPES) {
            g.setColor(new Color(255, 255, 255, 85));
            for (int x = 0; x < w; x += 44) {
                g.fillRect(x, 0, 22, top);
            }
        } else if (pattern == RoomCatalog.DOTS) {
            g.setColor(new Color(255, 255, 255, 130));
            for (int y = 24; y < top - 20; y += 42) {
                int start = 24;
                if ((y / 42) % 2 == 1) {
                    start = 45;
                }
                for (int x = start; x < w; x += 42) {
                    g.fillOval(x - 5, y - 5, 10, 10);
                }
            }
        }

        // soft shadow under the ceiling
        g.setPaint(new GradientPaint(0, 0, new Color(90, 70, 140, 40), 0, 46, new Color(90, 70, 140, 0)));
        g.fillRect(0, 0, w, 46);

        // baseboard
        g.setColor(new Color(255, 255, 255, 240));
        g.fillRect(0, top - 14, w, 14);
        g.setColor(new Color(200, 190, 226));
        g.fillRect(0, top - 15, w, 1);
    }

    private static void drawFloor(Graphics2D g, int style) {
        int w = RoomCatalog.ROOM_W;
        int top = RoomCatalog.FLOOR_TOP;
        int bottom = RoomCatalog.ROOM_H;
        Color base = RoomCatalog.FLOOR_COLORS[style];
        int kind = RoomCatalog.FLOOR_KINDS[style];

        g.setPaint(new GradientPaint(0, top, Style.mix(base, Color.BLACK, 0.05f),
                0, bottom, Style.mix(base, Color.WHITE, 0.2f)));
        g.fillRect(0, top, w, bottom - top);

        if (kind == RoomCatalog.WOOD) {
            // wooden planks that spread out from the back wall
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(Style.mix(base, Color.BLACK, 0.16f));
            for (int i = -14; i <= 14; i++) {
                g.drawLine(400 + i * 26, top, 400 + i * 64, bottom);
            }
            g.setColor(new Color(255, 255, 255, 40));
            g.fillRect(0, top + 40, w, 3);
            g.fillRect(0, top + 105, w, 4);
        } else if (kind == RoomCatalog.TILES) {
            // square tiles that get bigger towards the front
            int[] rowEdges = {0, 14, 32, 56, 88, 130, 200};
            for (int r = 0; r < rowEdges.length - 1; r++) {
                int y0 = top + rowEdges[r];
                int y1 = top + rowEdges[r + 1];
                double tileWidth = 36 + rowEdges[r] * 0.6;
                int count = (int) (w / tileWidth) + 4;
                double startX = 400 - (count / 2) * tileWidth;
                for (int c = 0; c < count; c++) {
                    if ((r + c) % 2 == 0) {
                        g.setColor(base);
                    } else {
                        g.setColor(Style.mix(base, Color.WHITE, 0.55f));
                    }
                    g.fillRect((int) (startX + c * tileWidth), y0, (int) tileWidth + 1, y1 - y0);
                }
            }
        } else {
            // carpet with small dots
            g.setColor(new Color(255, 255, 255, 70));
            for (int y = top + 14; y < bottom; y += 22) {
                for (int x = 12 + (y / 22 % 2) * 11; x < w; x += 22) {
                    g.fillOval(x, y, 4, 4);
                }
            }
        }

        // shadow where the wall meets the floor
        g.setPaint(new GradientPaint(0, top, new Color(70, 50, 110, 55), 0, top + 30, new Color(70, 50, 110, 0)));
        g.fillRect(0, top, w, 30);
    }

    // ====================================================== decorations
    public static void drawItem(Graphics2D g, String name, int w, int h, double time, boolean night) {
        if (name.equals("Desk")) drawDesk(g, w, h);
        else if (name.equals("Lamp")) drawLamp(g, w, h);
        else if (name.equals("Window")) drawWindow(g, w, h, time, night);
        else if (name.equals("Plant")) drawPlant(g, time);
        else if (name.equals("Bookshelf")) drawBookshelf(g, w, h);
        else if (name.equals("Bean Bag")) drawBeanBag(g, w, h);
        else if (name.equals("Star Window")) drawStarWindow(g, w, h, time);
        else if (name.equals("Rug")) drawRug(g, w, h);
        else if (name.equals("Cat Cushion")) drawCatCushion(g, w, h, time);
        else if (name.equals("Study Chair")) drawChair(g);
        else if (name.equals("Poster")) drawPoster(g, w, h);
        else if (name.equals("Wall Clock")) drawClock(g, w, h);
        else if (name.equals("Fairy Lights")) drawFairyLights(g, w, time, night);
        else if (name.equals("Globe")) drawGlobe(g);
        else if (name.equals("Teddy Bear")) drawTeddy(g);
        else if (name.equals("Fish Bowl")) drawFishBowl(g, time);
    }

    private static void drawDesk(Graphics2D g, int w, int h) {
        Color wood = new Color(190, 150, 176);
        Color woodDark = new Color(160, 120, 150);

        // legs
        g.setColor(woodDark);
        g.fillRoundRect(14, 56, 12, 64, 4, 4);
        g.fillRoundRect(w - 26, 56, 12, 64, 4, 4);

        // drawers
        g.setColor(new Color(212, 178, 200));
        g.fillRoundRect(w - 96, 56, 76, 48, 8, 8);
        g.setColor(woodDark);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(w - 96, 56, 76, 48, 8, 8);
        g.drawLine(w - 96, 80, w - 20, 80);
        g.setColor(new Color(240, 206, 130));
        g.fillOval(w - 62, 64, 9, 9);
        g.fillOval(w - 62, 88, 9, 9);

        // table top
        g.setColor(wood);
        g.fillRoundRect(0, 42, w, 18, 10, 10);
        g.setColor(new Color(218, 188, 208));
        g.fillRoundRect(3, 42, w - 6, 7, 7, 7);

        // laptop
        g.setColor(new Color(110, 118, 160));
        g.fillRoundRect(42, 4, 70, 40, 6, 6);
        g.setColor(new Color(160, 198, 232));
        g.fillRoundRect(47, 9, 60, 30, 4, 4);
        g.setColor(new Color(255, 255, 255, 160));
        g.fillRoundRect(52, 14, 30, 3, 2, 2);
        g.fillRoundRect(52, 21, 44, 3, 2, 2);
        g.fillRoundRect(52, 28, 24, 3, 2, 2);
        g.setColor(new Color(150, 156, 190));
        g.fillRoundRect(34, 42, 86, 6, 4, 4);

        // mug
        g.setColor(Color.WHITE);
        g.fillRoundRect(150, 26, 18, 18, 5, 5);
        g.setColor(new Color(244, 170, 200));
        g.fillRect(150, 31, 18, 4);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(163, 29, 10, 11, -90, 180);

        // notebook
        g.setColor(new Color(247, 222, 150));
        g.fillRoundRect(100 + 78, 35, 24, 8, 2, 2);
    }

    private static void drawLamp(Graphics2D g, int w, int h) {
        g.setColor(new Color(190, 176, 214));
        g.fillOval(8, 138, 34, 11);
        g.setColor(new Color(206, 188, 160));
        g.fillRoundRect(23, 48, 5, 94, 3, 3);
        g.setColor(new Color(245, 205, 122));
        g.fillPolygon(new int[]{10, 40, 50, 0}, new int[]{4, 4, 52, 52}, 4);
        g.setColor(new Color(255, 234, 176));
        g.fillPolygon(new int[]{15, 25, 19, 8}, new int[]{8, 8, 48, 48}, 4);
    }

    private static void drawWindow(Graphics2D g, int w, int h, double time, boolean night) {
        int frameH = 100;
        g.setColor(new Color(250, 246, 255));
        g.fillRoundRect(0, 0, w, frameH, 12, 12);

        // the glass
        Shape oldClip = g.getClip();
        g.clip(new RoundRectangle2D.Double(8, 8, w - 16, frameH - 16, 6, 6));
        if (night) {
            g.setPaint(new GradientPaint(0, 8, new Color(40, 44, 96), 0, 90, new Color(92, 76, 156)));
            g.fillRect(8, 8, w - 16, frameH - 16);
            drawStars(g, time, 8, 8, w - 16, frameH - 16);
            g.setColor(new Color(255, 240, 190));
            g.fillOval(100, 18, 24, 24);
            g.setColor(new Color(58, 56, 120));
            g.fillOval(108, 14, 22, 22);
        } else {
            g.setPaint(new GradientPaint(0, 8, new Color(138, 194, 242), 0, 90, new Color(210, 234, 250)));
            g.fillRect(8, 8, w - 16, frameH - 16);
            g.setColor(new Color(255, 234, 150));
            g.fillOval(88, 16, 26, 26);
            g.setColor(new Color(255, 255, 255, 220));
            g.fillOval(24, 56, 40, 16);
            g.fillOval(38, 48, 34, 18);
            g.fillOval(92, 66, 36, 14);
        }
        g.setClip(oldClip);

        // cross bars
        g.setColor(new Color(250, 246, 255));
        g.fillRect(w / 2 - 3, 8, 6, frameH - 16);
        g.fillRect(8, 46, w - 16, 6);

        // curtains
        g.setColor(new Color(250, 200, 222, 215));
        g.fillPolygon(new int[]{8, 36, 26, 36, 8}, new int[]{8, 8, 50, 92, 92}, 5);
        g.fillPolygon(new int[]{w - 8, w - 36, w - 26, w - 36, w - 8}, new int[]{8, 8, 50, 92, 92}, 5);

        // window sill
        g.setColor(new Color(236, 200, 214));
        g.fillRoundRect(-6, 98, w + 12, 12, 6, 6);
    }

    // stars that blink slowly
    private static void drawStars(Graphics2D g, double time, int x, int y, int w, int h) {
        int[][] stars = {{20, 16}, {52, 40}, {84, 14}, {110, 52}, {40, 66}, {96, 70}, {70, 30}, {16, 48}};
        for (int i = 0; i < stars.length; i++) {
            double blink = 0.5 + 0.5 * Math.sin(time * 2.2 + i * 1.7);
            int size = 2 + (int) (blink * 3);
            g.setColor(new Color(255, 244, 200, 130 + (int) (blink * 125)));
            g.fillOval(x + stars[i][0] % w, y + stars[i][1] % h, size, size);
        }
    }

    private static void drawPlant(Graphics2D g, double time) {
        Color[] leafColors = {new Color(112, 186, 146), new Color(142, 206, 170)};
        double baseX = 35;
        double baseY = 78;
        for (int i = 0; i < 7; i++) {
            double angle = -60 + i * 20 + Math.sin(time * 1.4 + i) * 3;   // leaves sway a little
            AffineTransform old = g.getTransform();
            g.rotate(Math.toRadians(angle), baseX, baseY);
            g.setColor(leafColors[i % 2]);
            g.fillOval(28, 20 + (i % 3) * 7, 14, 58 - (i % 3) * 7);
            g.setTransform(old);
        }
        // pot
        g.setColor(new Color(224, 150, 164));
        g.fillPolygon(new int[]{16, 54, 48, 22}, new int[]{78, 78, 108, 108}, 4);
        g.setColor(new Color(238, 172, 186));
        g.fillRoundRect(12, 72, 46, 11, 6, 6);
    }

    private static void drawBookshelf(Graphics2D g, int w, int h) {
        Color wood = new Color(176, 132, 162);
        g.setColor(wood);
        g.fillRoundRect(0, 0, w, h, 10, 10);
        g.setColor(new Color(238, 218, 230));
        g.fillRoundRect(6, 6, w - 12, h - 12, 6, 6);

        int[] shelfBottoms = {58, 112, 164};
        for (int c = 0; c < 3; c++) {
            int x = 12;
            for (int b = 0; b < 6; b++) {
                int bookW = 9 + (b * 5 + c * 3) % 5;
                int bookH = 26 + (b * 7 + c * 11) % 17;
                g.setColor(BOOK_COLORS[(b + c * 2) % BOOK_COLORS.length]);
                g.fillRoundRect(x, shelfBottoms[c] - bookH, bookW, bookH, 3, 3);
                x += bookW + 2;
            }
        }
        g.setColor(wood);
        g.fillRect(6, 58, w - 12, 7);
        g.fillRect(6, 112, w - 12, 7);

        // a small ball on the middle shelf
        g.setColor(new Color(244, 170, 200));
        g.fillOval(76, 92, 14, 14);
    }

    private static void drawBeanBag(Graphics2D g, int w, int h) {
        g.setColor(new Color(186, 148, 198));
        g.fillRoundRect(0, 22, w, 58, 56, 56);
        g.fillOval(16, 2, w - 32, 56);
        g.setColor(new Color(212, 180, 222));
        g.fillOval(28, 10, 40, 18);
        g.setColor(new Color(158, 120, 176));
        g.setStroke(new BasicStroke(2f));
        g.drawArc(22, 20, w - 44, 40, 200, 140);
    }

    private static void drawStarWindow(Graphics2D g, int w, int h, double time) {
        // arch shaped frame
        Path2D.Double arch = archShape(0, 0, w, h);
        g.setColor(new Color(150, 120, 200));
        g.fill(arch);

        Path2D.Double glass = archShape(8, 8, w - 16, h - 16);
        Shape oldClip = g.getClip();
        g.clip(glass);
        g.setPaint(new GradientPaint(0, 8, new Color(34, 36, 90), 0, h, new Color(104, 80, 168)));
        g.fillRect(0, 0, w, h);
        drawStars(g, time, 8, 8, w - 16, h - 16);
        // moon
        g.setColor(new Color(255, 240, 190));
        g.fillOval(78, 26, 26, 26);
        g.setColor(new Color(52, 52, 116));
        g.fillOval(86, 22, 24, 24);
        g.setClip(oldClip);

        // cross bars
        g.setColor(new Color(150, 120, 200));
        g.fillRect(w / 2 - 3, 8, 6, h - 16);
        g.fillRect(8, h / 2 + 6, w - 16, 6);
    }

    private static Path2D.Double archShape(double x, double y, double w, double h) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(x, y + h);
        path.lineTo(x, y + w / 2);
        path.curveTo(x, y - w * 0.15, x + w, y - w * 0.15, x + w, y + w / 2);
        path.lineTo(x + w, y + h);
        path.closePath();
        return path;
    }

    private static void drawRug(Graphics2D g, int w, int h) {
        g.setColor(new Color(204, 174, 222));
        g.fillOval(0, 0, w, h);
        g.setColor(new Color(238, 210, 228));
        g.fillOval(10, 6, w - 20, h - 12);
        g.setColor(new Color(190, 160, 214));
        g.fillOval(24, 13, w - 48, h - 26);
        g.setColor(new Color(246, 228, 238));
        g.fillOval(60, 22, w - 120, h - 44);
    }

    private static void drawCatCushion(Graphics2D g, int w, int h, double time) {
        // cushion
        g.setColor(new Color(240, 196, 212));
        g.fillOval(0, 36, w, 34);
        g.setColor(new Color(250, 220, 232));
        g.fillOval(4, 30, w - 8, 30);

        // the cat breathes slowly
        double breathe = 1 + Math.sin(time * 2.2) * 0.04;
        AffineTransform old = g.getTransform();
        g.translate(0, 50);
        g.scale(1, breathe);
        g.translate(0, -50);

        g.setColor(new Color(246, 198, 142));
        g.fillOval(14, 14, 66, 36);                       // body
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(6, 24, 34, 26, 170, 140);               // tail
        g.setStroke(new BasicStroke(1f));
        g.fillOval(58, 16, 32, 28);                       // head
        g.fillPolygon(new int[]{62, 66, 75}, new int[]{22, 8, 20}, 3);   // ears
        g.fillPolygon(new int[]{76, 84, 88}, new int[]{20, 8, 24}, 3);
        g.setColor(new Color(255, 244, 232));
        g.fillOval(66, 30, 18, 12);                       // face patch
        g.setColor(new Color(90, 70, 110));
        g.setStroke(new BasicStroke(1.6f));
        g.drawArc(64, 26, 7, 5, 0, -180);                 // closed eyes
        g.drawArc(78, 26, 7, 5, 0, -180);
        g.setTransform(old);
    }

    private static void drawChair(Graphics2D g) {
        // wheels and legs
        g.setColor(new Color(150, 140, 172));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(35, 92, 10, 104);
        g.drawLine(35, 92, 60, 104);
        g.drawLine(35, 92, 35, 104);
        g.fillOval(4, 103, 11, 7);
        g.fillOval(55, 103, 11, 7);
        g.fillOval(30, 103, 11, 7);
        g.setStroke(new BasicStroke(1f));
        g.fillRect(32, 72, 6, 22);

        // seat and back
        g.setColor(new Color(150, 210, 185));
        g.fillRoundRect(4, 58, 62, 16, 10, 10);
        g.fillRoundRect(12, 0, 46, 54, 16, 16);
        g.setColor(new Color(192, 234, 214));
        g.fillRoundRect(18, 6, 34, 42, 12, 12);
    }

    private static void drawPoster(Graphics2D g, int w, int h) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, w, h, 6, 6);
        g.setPaint(new GradientPaint(0, 6, new Color(255, 214, 228), 0, h - 6, new Color(214, 232, 252)));
        g.fillRect(6, 6, w - 12, h - 12);
        g.setColor(new Color(255, 238, 172));
        g.fillOval(38, 14, 20, 20);
        g.setColor(new Color(172, 152, 216));
        g.fillPolygon(new int[]{6, 28, 50}, new int[]{h - 6, 42, h - 6}, 3);
        g.setColor(new Color(140, 206, 180));
        g.fillPolygon(new int[]{26, 48, w - 6}, new int[]{h - 6, 54, h - 6}, 3);
    }

    private static void drawClock(Graphics2D g, int w, int h) {
        g.setColor(new Color(232, 164, 194));
        g.fillOval(0, 0, w, h);
        g.setColor(new Color(255, 250, 244));
        g.fillOval(6, 6, w - 12, h - 12);

        double cx = w / 2.0;
        double cy = h / 2.0;
        g.setColor(new Color(120, 100, 150));
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30);
            g.drawLine((int) (cx + Math.sin(a) * 25), (int) (cy - Math.cos(a) * 25),
                    (int) (cx + Math.sin(a) * 29), (int) (cy - Math.cos(a) * 29));
        }

        // the hands show the real time
        LocalTime now = LocalTime.now();
        double minuteAngle = Math.toRadians(now.getMinute() * 6 + now.getSecond() * 0.1);
        double hourAngle = Math.toRadians((now.getHour() % 12) * 30 + now.getMinute() * 0.5);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(70, 56, 104));
        g.drawLine((int) cx, (int) cy, (int) (cx + Math.sin(hourAngle) * 15), (int) (cy - Math.cos(hourAngle) * 15));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) cx, (int) cy, (int) (cx + Math.sin(minuteAngle) * 22), (int) (cy - Math.cos(minuteAngle) * 22));
        g.fillOval((int) cx - 3, (int) cy - 3, 6, 6);
    }

    private static void drawFairyLights(Graphics2D g, int w, double time, boolean night) {
        Path2D.Double wire = new Path2D.Double();
        wire.moveTo(0, 6);
        for (int x = 0; x <= w; x += 4) {
            wire.lineTo(x, wireY(x));
        }
        g.setStroke(new BasicStroke(1.6f));
        g.setColor(new Color(150, 140, 172));
        g.draw(wire);

        Color[] colors = {
                new Color(255, 190, 120), new Color(244, 150, 190), new Color(160, 210, 245),
                new Color(190, 236, 170), new Color(250, 236, 140)
        };
        for (int i = 0; i <= 10; i++) {
            int x = i * 22;
            double y = wireY(x);
            double blink = 0.5 + 0.5 * Math.sin(time * 3 + i * 1.3);
            int alpha = 150 + (int) (blink * 105);
            if (night) {
                alpha = 255;
            }
            Color c = colors[i % colors.length];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha));
            g.fillOval(x - 4, (int) y + 1, 8, 12);
        }
    }

    private static double wireY(int x) {
        return 6 + 22 * Math.sin(Math.PI * (x % 110) / 110.0);
    }

    private static void drawGlobe(Graphics2D g) {
        g.setColor(new Color(176, 140, 110));
        g.fillOval(14, 70, 32, 10);
        g.fillRoundRect(27, 50, 6, 24, 3, 3);

        g.setColor(new Color(130, 184, 232));
        g.fillOval(6, 4, 48, 48);
        Shape oldClip = g.getClip();
        g.clip(new Ellipse2D.Double(6, 4, 48, 48));
        g.setColor(new Color(150, 208, 160));
        g.fillOval(12, 12, 18, 16);
        g.fillOval(30, 28, 18, 16);
        g.fillOval(8, 34, 12, 8);
        g.setClip(oldClip);

        g.setColor(new Color(255, 255, 255, 130));
        g.setStroke(new BasicStroke(1f));
        g.drawOval(18, 4, 24, 48);
        g.drawLine(6, 28, 54, 28);
        g.setColor(new Color(214, 170, 90));
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(2, 0, 56, 56, 60, 240);
        g.setColor(new Color(255, 255, 255, 110));
        g.fillOval(14, 10, 12, 8);
    }

    private static void drawTeddy(Graphics2D g) {
        Color fur = new Color(200, 150, 112);
        Color light = new Color(236, 206, 176);
        g.setColor(fur);
        g.fillOval(10, 6, 16, 16);          // ears
        g.fillOval(34, 6, 16, 16);
        g.fillOval(12, 34, 36, 34);         // body
        g.fillOval(2, 40, 14, 20);          // arms
        g.fillOval(44, 40, 14, 20);
        g.fillOval(10, 58, 16, 12);         // feet
        g.fillOval(34, 58, 16, 12);
        g.fillOval(13, 8, 34, 32);          // head
        g.setColor(light);
        g.fillOval(18, 42, 24, 20);         // tummy
        g.fillOval(22, 22, 16, 13);         // muzzle
        g.setColor(new Color(80, 62, 96));
        g.fillOval(27, 24, 6, 4);           // nose
        g.fillOval(21, 16, 4, 4);           // eyes
        g.fillOval(35, 16, 4, 4);
        g.setColor(new Color(244, 170, 200));
        g.fillPolygon(new int[]{30, 22, 38}, new int[]{40, 36, 36}, 3);   // bow
    }

    private static void drawFishBowl(Graphics2D g, double time) {
        // little table
        g.setColor(new Color(214, 184, 206));
        g.fillRoundRect(10, 64, 60, 8, 6, 6);
        g.fillRect(16, 72, 6, 18);
        g.fillRect(58, 72, 6, 18);

        // water
        g.setColor(new Color(150, 206, 236, 200));
        g.fillOval(6, 12, 68, 54);
        g.setColor(new Color(255, 255, 255, 120));
        g.fillOval(10, 14, 60, 12);

        // fish swims left and right
        double swim = Math.sin(time * 1.3);
        double fishX = 40 + swim * 14;
        boolean goingRight = Math.cos(time * 1.3) > 0;
        AffineTransform old = g.getTransform();
        g.translate(fishX, 42);
        if (!goingRight) {
            g.scale(-1, 1);
        }
        g.setColor(new Color(252, 160, 110));
        g.fillOval(-9, -6, 18, 12);
        g.fillPolygon(new int[]{-8, -16, -16}, new int[]{0, -6, 6}, 3);
        g.setColor(Color.WHITE);
        g.fillOval(3, -3, 4, 4);
        g.setColor(new Color(60, 50, 90));
        g.fillOval(4, -2, 2, 2);
        g.setTransform(old);

        // bubbles
        g.setColor(new Color(255, 255, 255, 190));
        for (int i = 0; i < 3; i++) {
            double rise = (time * 14 + i * 11) % 30;
            g.drawOval(30 + i * 9, (int) (56 - rise), 5, 5);
        }

        // glass
        g.setColor(new Color(255, 255, 255, 190));
        g.setStroke(new BasicStroke(2.5f));
        g.drawOval(6, 12, 68, 54);
    }
}
