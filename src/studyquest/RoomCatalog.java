package studyquest;

import java.awt.Color;

// The list of all decorations, wallpapers and floors of the Study World.
public class RoomCatalog {

    // the room is drawn in a fixed 800 x 500 space and then scaled to the window
    public static final int ROOM_W = 800;
    public static final int ROOM_H = 500;
    public static final int FLOOR_TOP = 300;    // the floor starts at this y position

    // Desk, Lamp and Window are free. The others are bought with coins.
    public static final RoomItemInfo[] ITEMS = {
            new RoomItemInfo("Desk", "🖥", 0, RoomItemInfo.FLOOR, 210, 120, 215, 410),
            new RoomItemInfo("Lamp", "💡", 0, RoomItemInfo.FLOOR, 50, 150, 385, 405),
            new RoomItemInfo("Window", "🌤", 0, RoomItemInfo.WALL, 150, 110, 585, 125),
            new RoomItemInfo("Plant", "🌿", 10, RoomItemInfo.FLOOR, 70, 110, 725, 425),
            new RoomItemInfo("Bookshelf", "📚", 15, RoomItemInfo.FLOOR, 100, 170, 80, 375),
            new RoomItemInfo("Bean Bag", "🛋", 20, RoomItemInfo.FLOOR, 110, 80, 590, 465),
            new RoomItemInfo("Star Window", "🌙", 25, RoomItemInfo.WALL, 130, 115, 385, 125),
            new RoomItemInfo("Rug", "🧶", 15, RoomItemInfo.FLAT, 200, 60, 400, 470),
            new RoomItemInfo("Cat Cushion", "🐈", 20, RoomItemInfo.FLOOR, 100, 70, 715, 488),
            new RoomItemInfo("Study Chair", "💺", 15, RoomItemInfo.FLOOR, 70, 110, 330, 470),
            new RoomItemInfo("Poster", "🖼", 10, RoomItemInfo.WALL, 70, 90, 715, 115),
            new RoomItemInfo("Wall Clock", "🕒", 12, RoomItemInfo.WALL, 70, 70, 245, 85),
            new RoomItemInfo("Fairy Lights", "✨", 18, RoomItemInfo.WALL, 220, 50, 400, 34),
            new RoomItemInfo("Globe", "🌍", 15, RoomItemInfo.FLOOR, 60, 80, 490, 400),
            new RoomItemInfo("Teddy Bear", "🧸", 20, RoomItemInfo.FLOOR, 60, 70, 440, 462),
            new RoomItemInfo("Fish Bowl", "🐟", 25, RoomItemInfo.FLOOR, 80, 90, 640, 375)
    };

    public static RoomItemInfo find(String name) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (ITEMS[i].name.equals(name)) {
                return ITEMS[i];
            }
        }
        return null;
    }

    // ---------- wallpapers ----------
    public static final int PLAIN = 0;
    public static final int STRIPES = 1;
    public static final int DOTS = 2;

    public static final String[] WALL_NAMES = {
            "Lavender Stripes", "Mint Dots", "Blush Plain", "Sky Plain", "Butter Stripes", "Peach Dots"
    };
    public static final Color[] WALL_COLORS = {
            new Color(222, 210, 245), new Color(205, 236, 224), new Color(248, 218, 230),
            new Color(208, 228, 248), new Color(250, 238, 196), new Color(251, 222, 204)
    };
    public static final int[] WALL_PATTERNS = {STRIPES, DOTS, PLAIN, PLAIN, STRIPES, DOTS};

    // ---------- floors ----------
    public static final int WOOD = 0;
    public static final int TILES = 1;
    public static final int CARPET = 2;

    public static final String[] FLOOR_NAMES = {"Warm Wood", "Light Wood", "Pastel Tiles", "Soft Carpet"};
    public static final Color[] FLOOR_COLORS = {
            new Color(214, 170, 140), new Color(234, 208, 172), new Color(190, 222, 214), new Color(206, 190, 232)
    };
    public static final int[] FLOOR_KINDS = {WOOD, WOOD, TILES, CARPET};
}
