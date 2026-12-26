package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** The menu over the Start button. */
final class StartMenu {
    private static final int W = 136, ROW = 22, X = 3;
    private record Item(String icon, String text, Runnable run) { }

    private final List<Item> items = new ArrayList<>();
    private boolean open;

    void add(String icon, String text, Runnable run) { items.add(new Item(icon, text, run)); }
    boolean isOpen() { return open; }
    void toggle() { open = !open; }

    private int top(int bar) { return bar - items.size() * ROW - 6; }

    /** A press while the menu is open: runs the item under the pointer, closes the menu in every case. bar is the upper edge of the task bar. */
    void press(int x, int y, int bar) {
        open = false;
        int i = Math.floorDiv(y - top(bar) - 3, ROW);
        if (x >= X && x < X + W && i >= 0 && i < items.size()) items.get(i).run.run();
    }

    void paint(Pix p, int bar, int mx, int my) {
        if (!open) return;
        int y = top(bar);
        p.raised(X, y, W, bar - y);
        p.rect(X + 3, y + 3, 16, bar - y - 6, Pix.NAVY);
        for (int i = 0; i < items.size(); i++) {
            int iy = y + 3 + i * ROW;
            boolean here = mx >= X && mx < X + W && my >= iy && my < iy + ROW;
            if (here) p.rect(X + 20, iy, W - 23, ROW, Pix.NAVY);
            p.icon(items.get(i).icon + "-16", X + 24, iy + 3);
            p.text(items.get(i).text, X + 45, iy + 15, here ? Color.WHITE : Color.BLACK, Pix.UI);
        }
    }
}
