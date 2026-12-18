package studyquest;

// Information about one decoration that can be placed in the Study World room.
public class RoomItemInfo {

    public static final int FLOOR = 0;   // stands on the floor
    public static final int WALL = 1;    // hangs on the wall
    public static final int FLAT = 2;    // lies on the floor (like a rug)

    public String name;
    public String icon;
    public int price;
    public int zone;
    public int width;
    public int height;
    public int startX;     // where it is placed the first time
    public int startY;     // floor items: bottom line, wall items: centre

    public RoomItemInfo(String name, String icon, int price, int zone,
                        int width, int height, int startX, int startY) {
        this.name = name;
        this.icon = icon;
        this.price = price;
        this.zone = zone;
        this.width = width;
        this.height = height;
        this.startX = startX;
        this.startY = startY;
    }

    public String zoneText() {
        if (zone == WALL) {
            return "Wall decoration";
        }
        if (zone == FLAT) {
            return "Floor decoration";
        }
        return "Furniture";
    }
}
