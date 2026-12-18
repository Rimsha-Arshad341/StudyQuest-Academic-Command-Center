package studyquest;

import java.io.Serializable;

// Everything we save for one student.
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    public String username;
    public int xp;
    public int coins;
    public String roomItems = "Desk,Lamp,Window";   // names of the decorations the student owns
    public String avatar = "🦊";
    public String challengeDate = "";
    public String challengeClaims = "";
    public String quizDate = "";
    public String quizClaims = "";
    public String lastLogin = "";
    public int streak = 0;
    public CustomLinkedList<String> dependencies = new CustomLinkedList<>();
    public CustomLinkedList<String> history = new CustomLinkedList<>();
    public CustomLinkedList<AcademicItem> records = new CustomLinkedList<>();

    // Study World game (these were added later, so old save files have empty values)
    public String roomLayout = "";   // where every decoration is placed in the room
    public int wallStyle = 0;
    public int floorStyle = 0;

    public Student(String username) {
        this.username = username;
    }

    // Old save files do not know the newer fields, so we fix them after loading.
    public void fixMissingValues() {
        if (quizDate == null) quizDate = "";
        if (quizClaims == null) quizClaims = "";
        if (roomItems == null) roomItems = "Desk,Lamp,Window";
        if (roomLayout == null) roomLayout = "";
        if (avatar == null) avatar = "🦊";
        if (lastLogin == null) lastLogin = "";
        if (history == null) history = new CustomLinkedList<>();
        if (dependencies == null) dependencies = new CustomLinkedList<>();
        if (records == null) records = new CustomLinkedList<>();
        // these three are free for everyone
        if (!hasRoomItem("Desk")) addRoomItem("Desk");
        if (!hasRoomItem("Lamp")) addRoomItem("Lamp");
        if (!hasRoomItem("Window")) addRoomItem("Window");
    }

    public boolean hasRoomItem(String name) {
        String[] owned = roomItems.split(",");
        for (int i = 0; i < owned.length; i++) {
            if (owned[i].equals(name)) {
                return true;
            }
        }
        return false;
    }

    public void addRoomItem(String name) {
        if (roomItems.isEmpty()) {
            roomItems = name;
        } else {
            roomItems = roomItems + "," + name;
        }
    }
}
