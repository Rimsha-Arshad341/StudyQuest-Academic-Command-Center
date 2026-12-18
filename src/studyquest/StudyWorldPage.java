package studyquest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// My Study World: a small room decorating game.
// Coins earned from tasks and quizzes are spent in the shop. Bought items are placed in the room
// and can be dragged around. The student can also change the wallpaper and the floor.
public class StudyWorldPage extends RoundPanel implements RoomCanvas.RoomListener {

    private StudyQuestApp app;
    private Student student;
    private RoomCanvas canvas;

    private JLabel coinLabel;
    private JLabel cozyLabel;
    private JLabel selectedLabel;

    private JPanel shopList;
    private JPanel myItemsList;
    private CardLayout cards;
    private JPanel cardPanel;
    private RoundButton[] tabButtons = new RoundButton[3];
    private int currentTab = 0;

    private RoundButton flipButton;
    private RoundButton smallerButton;
    private RoundButton biggerButton;
    private RoundButton storeButton;
    private RoundButton nightButton;

    private SwatchButton[] wallButtons;
    private SwatchButton[] floorButtons;

    public StudyWorldPage(StudyQuestApp app) {
        this.app = app;
        this.student = app.getStudent();

        setLayout(new BorderLayout(14, 10));
        setBorder(new EmptyBorder(18, 22, 18, 22));

        add(buildTop(), BorderLayout.NORTH);

        JPanel middle = Style.transparent(new BorderLayout(16, 0));
        middle.add(buildRoomArea(), BorderLayout.CENTER);
        middle.add(buildSidePanel(), BorderLayout.EAST);
        add(middle, BorderLayout.CENTER);

        refreshAll();
    }

    // ====================================================== top bar
    private JPanel buildTop() {
        JPanel top = Style.transparent(new BorderLayout());

        JPanel titles = Style.transparent(new GridLayout(2, 1, 0, 2));
        titles.add(Style.pageTitle("My Study World"));
        titles.add(Style.label("Decorate your own study room. Drag the items to move them.", 13, Style.MUTED));
        top.add(titles, BorderLayout.WEST);

        JPanel info = Style.transparent(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        cozyLabel = new Pill(new Color(231, 223, 248), Style.LAVENDER);
        coinLabel = new Pill(new Color(252, 238, 190), Style.GOLD);
        info.add(cozyLabel);
        info.add(coinLabel);
        top.add(info, BorderLayout.EAST);
        return top;
    }

    // ====================================================== room and tool buttons
    private JPanel buildRoomArea() {
        // the room keeps its shape and the buttons stay right under it
        JPanel area = Style.transparent(new RoomAreaLayout());

        canvas = new RoomCanvas(app, this);
        area.add(canvas);

        JPanel tools = Style.transparent(new FlowLayout(FlowLayout.LEFT, 8, 0));
        flipButton = Style.button("⇄ Flip", Style.LAVENDER_SOFT);
        smallerButton = Style.button("− Size", Style.LAVENDER_SOFT);
        biggerButton = Style.button("+ Size", Style.LAVENDER_SOFT);
        storeButton = Style.button("Put away", Style.PINK);
        nightButton = Style.button("🌙 Night", Style.BLUE);
        RoundButton resetButton = Style.button("↺ Reset", Style.BUTTER);

        flipButton.addActionListener(e -> canvas.flipSelected());
        smallerButton.addActionListener(e -> canvas.resizeSelected(-10));
        biggerButton.addActionListener(e -> canvas.resizeSelected(10));
        storeButton.addActionListener(e -> canvas.storeSelected());
        nightButton.addActionListener(e -> toggleNight());
        resetButton.addActionListener(e -> resetRoom());

        RoundButton[] toolButtons = {flipButton, smallerButton, biggerButton, storeButton, nightButton, resetButton};
        for (int i = 0; i < toolButtons.length; i++) {
            toolButtons[i].setBorder(new EmptyBorder(9, 11, 9, 11));
        }
        smallerButton.setToolTipText("Make the selected item smaller");
        biggerButton.setToolTipText("Make the selected item bigger");

        tools.add(flipButton);
        tools.add(smallerButton);
        tools.add(biggerButton);
        tools.add(storeButton);
        tools.add(nightButton);
        tools.add(resetButton);

        JPanel bottom = Style.transparent(new BorderLayout(0, 4));
        bottom.add(tools, BorderLayout.NORTH);
        selectedLabel = Style.label(" ", 13, Style.MUTED);
        selectedLabel.setBorder(new EmptyBorder(2, 4, 0, 0));
        bottom.add(selectedLabel, BorderLayout.SOUTH);
        area.add(bottom);
        return area;
    }

    private void toggleNight() {
        canvas.setNight(!canvas.isNight());
        if (canvas.isNight()) {
            nightButton.setText("☀ Day");
        } else {
            nightButton.setText("🌙 Night");
        }
    }

    private void resetRoom() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Put all your decorations back on their starting places?",
                "Reset room", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            canvas.resetLayout();
        }
    }

    // ====================================================== right side (shop, my items, style)
    private JPanel buildSidePanel() {
        RoundPanel side = new RoundPanel(new Color(250, 248, 255));
        side.setLayout(new BorderLayout(0, 10));
        side.setBorder(new EmptyBorder(14, 14, 14, 14));
        side.setPreferredSize(new Dimension(340, 100));

        // the three tab buttons
        JPanel tabs = Style.transparent(new GridLayout(1, 3, 6, 0));
        String[] names = {"Shop", "My Items", "Room Style"};
        for (int i = 0; i < 3; i++) {
            final int number = i;
            tabButtons[i] = Style.button(names[i], Style.LAVENDER_SOFT);
            tabButtons[i].setBorder(new EmptyBorder(9, 4, 9, 4));
            tabButtons[i].addActionListener(e -> showTab(number));
            tabs.add(tabButtons[i]);
        }
        side.add(tabs, BorderLayout.NORTH);

        cards = new CardLayout();
        cardPanel = Style.transparent(cards);

        shopList = new JPanel();
        shopList.setLayout(new BoxLayout(shopList, BoxLayout.Y_AXIS));
        shopList.setOpaque(false);
        cardPanel.add(listScroll(shopList), "0");

        myItemsList = new JPanel();
        myItemsList.setLayout(new BoxLayout(myItemsList, BoxLayout.Y_AXIS));
        myItemsList.setOpaque(false);
        cardPanel.add(listScroll(myItemsList), "1");

        cardPanel.add(buildStylePanel(), "2");
        side.add(cardPanel, BorderLayout.CENTER);

        JLabel hint = Style.label("<html>Earn coins by finishing tasks and passing daily quizzes.</html>", 12, Style.MUTED);
        side.add(hint, BorderLayout.SOUTH);

        showTab(0);
        return side;
    }

    private JScrollPane listScroll(JPanel list) {
        JScrollPane pane = Style.scroll(list);
        pane.setBorder(null);
        pane.getViewport().setOpaque(false);
        pane.setOpaque(false);
        return pane;
    }

    private void showTab(int number) {
        currentTab = number;
        cards.show(cardPanel, "" + number);
        for (int i = 0; i < 3; i++) {
            if (i == number) {
                tabButtons[i].setFillColor(Style.LAVENDER);
                tabButtons[i].setForeground(Color.WHITE);
            } else {
                tabButtons[i].setFillColor(Style.LAVENDER_SOFT);
                tabButtons[i].setForeground(Style.TEXT);
            }
        }
        refreshLists();
    }

    // ---------- shop ----------
    private void fillShop() {
        shopList.removeAll();
        for (int i = 0; i < RoomCatalog.ITEMS.length; i++) {
            RoomItemInfo info = RoomCatalog.ITEMS[i];
            if (info.price > 0) {
                shopList.add(makeShopRow(info));
                shopList.add(Box.createVerticalStrut(8));
            }
        }
        shopList.revalidate();
        shopList.repaint();
    }

    private JPanel makeShopRow(RoomItemInfo info) {
        boolean owned = student.hasRoomItem(info.name);

        RoundPanel row = new RoundPanel(Color.WHITE);
        row.setShadow(false);
        row.setArc(18);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(8, 12, 8, 10));
        row.setMaximumSize(new Dimension(1000, 64));

        JLabel icon = new JLabel(info.icon, SwingConstants.CENTER);
        icon.setFont(Style.font(Font.PLAIN, 26));
        icon.setPreferredSize(new Dimension(40, 40));
        row.add(icon, BorderLayout.WEST);

        JPanel text = Style.transparent(new GridLayout(2, 1, 0, 0));
        text.add(Style.boldLabel(info.name, 14, Style.TEXT));
        text.add(Style.label(info.zoneText(), 12, Style.MUTED));
        row.add(text, BorderLayout.CENTER);

        RoundButton button;
        if (owned) {
            button = Style.button("✓ Owned", new Color(200, 232, 214));
            button.setEnabled(false);
        } else if (student.coins >= info.price) {
            button = Style.button("Buy  ◈ " + info.price, Style.LAVENDER);
        } else {
            button = Style.button("🔒 ◈ " + info.price, Style.LAVENDER_SOFT);
        }
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        final RoomItemInfo chosenItem = info;
        button.addActionListener(e -> buyItem(chosenItem));
        row.add(button, BorderLayout.EAST);
        return row;
    }

    private void buyItem(RoomItemInfo info) {
        if (student.coins < info.price) {
            JOptionPane.showMessageDialog(this, "You need " + (info.price - student.coins)
                    + " more coins. Complete academic tasks or quizzes to earn coins.");
            return;
        }
        student.coins -= info.price;
        student.addRoomItem(info.name);
        student.history.add("Unlocked room decoration: " + info.name);
        app.saveStudent();
        canvas.placeItem(info.name);     // the new item appears in the room
        refreshAll();
    }

    // ---------- my items ----------
    private void fillMyItems() {
        myItemsList.removeAll();
        for (int i = 0; i < RoomCatalog.ITEMS.length; i++) {
            RoomItemInfo info = RoomCatalog.ITEMS[i];
            if (student.hasRoomItem(info.name)) {
                myItemsList.add(makeItemRow(info));
                myItemsList.add(Box.createVerticalStrut(8));
            }
        }
        myItemsList.revalidate();
        myItemsList.repaint();
    }

    private JPanel makeItemRow(RoomItemInfo info) {
        boolean placed = canvas.isPlaced(info.name);

        RoundPanel row = new RoundPanel(Color.WHITE);
        row.setShadow(false);
        row.setArc(18);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(8, 12, 8, 10));
        row.setMaximumSize(new Dimension(1000, 64));

        JLabel icon = new JLabel(info.icon, SwingConstants.CENTER);
        icon.setFont(Style.font(Font.PLAIN, 26));
        icon.setPreferredSize(new Dimension(40, 40));
        row.add(icon, BorderLayout.WEST);

        JPanel text = Style.transparent(new GridLayout(2, 1, 0, 0));
        text.add(Style.boldLabel(info.name, 14, Style.TEXT));
        if (placed) {
            text.add(Style.label("In your room", 12, Style.MINT_DEEP));
        } else {
            text.add(Style.label("In storage", 12, Style.MUTED));
        }
        row.add(text, BorderLayout.CENTER);

        RoundButton button;
        if (placed) {
            button = Style.button("Put away", Style.PINK);
        } else {
            button = Style.button("Place", Style.MINT);
        }
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        final String itemName = info.name;
        button.addActionListener(e -> {
            if (canvas.isPlaced(itemName)) {
                canvas.storeItem(itemName);
            } else {
                canvas.placeItem(itemName);
            }
        });
        row.add(button, BorderLayout.EAST);
        return row;
    }

    // ---------- room style ----------
    private JPanel buildStylePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(4, 2, 0, 2));

        panel.add(leftAligned(Style.boldLabel("Wallpaper", 15, Style.TEXT)));
        panel.add(Box.createVerticalStrut(8));
        JPanel wallGrid = Style.transparent(new GridLayout(0, 3, 8, 8));
        wallButtons = new SwatchButton[RoomCatalog.WALL_NAMES.length];
        for (int i = 0; i < wallButtons.length; i++) {
            final int number = i;
            wallButtons[i] = new SwatchButton(RoomCatalog.WALL_NAMES[i], RoomCatalog.WALL_COLORS[i],
                    RoomCatalog.WALL_PATTERNS[i]);
            wallButtons[i].addActionListener(e -> {
                canvas.setWallStyle(number);
                refreshStyleButtons();
            });
            wallGrid.add(wallButtons[i]);
        }
        panel.add(wallGrid);

        panel.add(Box.createVerticalStrut(18));
        panel.add(leftAligned(Style.boldLabel("Floor", 15, Style.TEXT)));
        panel.add(Box.createVerticalStrut(8));
        JPanel floorGrid = Style.transparent(new GridLayout(0, 3, 8, 8));
        floorButtons = new SwatchButton[RoomCatalog.FLOOR_NAMES.length];
        for (int i = 0; i < floorButtons.length; i++) {
            final int number = i;
            floorButtons[i] = new SwatchButton(RoomCatalog.FLOOR_NAMES[i], RoomCatalog.FLOOR_COLORS[i], -1);
            floorButtons[i].addActionListener(e -> {
                canvas.setFloorStyle(number);
                refreshStyleButtons();
            });
            floorGrid.add(floorButtons[i]);
        }
        panel.add(floorGrid);

        panel.add(Box.createVerticalStrut(14));
        panel.add(leftAligned(Style.label("<html>Wallpapers and floors are free.<br>Try the Night button to see the lights glow.</html>", 12, Style.MUTED)));
        panel.add(Box.createVerticalGlue());
        refreshStyleButtons();
        return panel;
    }

    private JPanel leftAligned(JComponent component) {
        JPanel row = Style.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.add(component);
        row.setMaximumSize(new Dimension(1000, 60));
        return row;
    }

    private void refreshStyleButtons() {
        for (int i = 0; i < wallButtons.length; i++) {
            wallButtons[i].setChosen(i == student.wallStyle);
        }
        for (int i = 0; i < floorButtons.length; i++) {
            floorButtons[i].setChosen(i == student.floorStyle);
        }
    }

    // ====================================================== updating the labels and lists
    private void refreshAll() {
        coinLabel.setText("◈ " + student.coins + " coins");
        cozyLabel.setText("♥ Cozy score " + canvas.getCozyScore());
        updateToolButtons();
        refreshLists();
    }

    private void refreshLists() {
        fillShop();
        fillMyItems();
    }

    private void updateToolButtons() {
        PlacedItem item = canvas.getSelected();
        boolean hasSelection = item != null;
        flipButton.setEnabled(hasSelection);
        smallerButton.setEnabled(hasSelection);
        biggerButton.setEnabled(hasSelection);
        storeButton.setEnabled(hasSelection);
        if (hasSelection) {
            selectedLabel.setText("Selected: " + item.name + "  -  drag to move, Delete to put away.");
        } else {
            selectedLabel.setText("Click an item in the room, then drag it to move it.");
        }
    }

    // called by the room every time an item is selected, placed or put away
    public void roomChanged() {
        coinLabel.setText("◈ " + student.coins + " coins");
        cozyLabel.setText("♥ Cozy score " + canvas.getCozyScore());
        updateToolButtons();
        fillMyItems();
    }

    // places the room (keeping 800 x 500 shape) and the button row right under it
    private static class RoomAreaLayout implements LayoutManager {
        public void addLayoutComponent(String name, Component c) {
        }

        public void removeLayoutComponent(Component c) {
        }

        public Dimension preferredLayoutSize(Container parent) {
            return new Dimension(700, 520);
        }

        public Dimension minimumLayoutSize(Container parent) {
            return new Dimension(420, 330);
        }

        public void layoutContainer(Container parent) {
            Component room = parent.getComponent(0);
            Component tools = parent.getComponent(1);
            int width = parent.getWidth();
            int height = parent.getHeight();
            int gap = 10;
            int toolsHeight = tools.getPreferredSize().height;

            int roomWidth = Math.min(width, (int) ((height - toolsHeight - gap) * 800.0 / 500.0));
            roomWidth = Math.max(roomWidth, 100);
            int roomHeight = roomWidth * 500 / 800;
            int left = (width - roomWidth) / 2;
            int top = Math.max(0, (height - roomHeight - gap - toolsHeight) / 2);

            room.setBounds(left, top, roomWidth, roomHeight);
            tools.setBounds(left, top + roomHeight + gap, roomWidth, toolsHeight);
        }
    }

    // rounded label for the coins and score
    private static class Pill extends JLabel {
        private Color back;

        Pill(Color back, Color textColor) {
            super(" ");
            this.back = back;
            setFont(Style.font(Font.BOLD, 14));
            setForeground(textColor);
            setBorder(new EmptyBorder(7, 16, 7, 16));
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(back);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
