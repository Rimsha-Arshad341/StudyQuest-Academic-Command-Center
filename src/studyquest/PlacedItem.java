package studyquest;

// One decoration that is standing (or hanging) somewhere in the room.
public class PlacedItem {

    public String name;
    public double x;          // centre of the item in room space
    public double y;
    public boolean flipped = false;
    public int scale = 100;   // size in percent
    public long bornTime = 0; // when it was placed (used for the pop animation)

    public PlacedItem(String name) {
        this.name = name;
    }

    public RoomItemInfo info() {
        return RoomCatalog.find(name);
    }

    public double width() {
        return info().width * scale / 100.0;
    }

    public double height() {
        return info().height * scale / 100.0;
    }

    public double left() {
        return x - width() / 2;
    }

    public double top() {
        return y - height() / 2;
    }

    public double bottom() {
        return y + height() / 2;
    }

    public boolean contains(double px, double py) {
        return px >= left() && px <= left() + width() && py >= top() && py <= top() + height();
    }

    // text used when the layout is saved, for example "Plant,725,370,0,100"
    public String toText() {
        int flip = 0;
        if (flipped) {
            flip = 1;
        }
        return name + "," + (int) x + "," + (int) y + "," + flip + "," + scale;
    }

    // read one item from the saved text, returns null if the text is not valid
    public static PlacedItem fromText(String text) {
        try {
            String[] parts = text.split(",");
            if (parts.length < 5 || RoomCatalog.find(parts[0]) == null) {
                return null;
            }
            PlacedItem item = new PlacedItem(parts[0]);
            item.x = Double.parseDouble(parts[1]);
            item.y = Double.parseDouble(parts[2]);
            item.flipped = parts[3].equals("1");
            item.scale = Integer.parseInt(parts[4]);
            return item;
        } catch (Exception e) {
            return null;
        }
    }
}
