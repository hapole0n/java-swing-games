package pl.cebularz.games.ui;

import java.util.ArrayList;
import java.util.List;

/** A column or a row of buttons inside a window. */
public final class Buttons {
    private record Button(int x, int y, int w, int h, String text, Runnable run) { }

    private final List<Button> all = new ArrayList<>();
    private Button down;

    public Buttons add(int x, int y, int w, String text, Runnable run) { all.add(new Button(x, y, w, 22, text, run)); return this; }
    public void paint(Pix p) { for (Button b : all) p.button(b.x, b.y, b.w, b.h, b.text, b == down); }

    public boolean press(int x, int y) {
        for (Button b : all)
            if (x >= b.x && x < b.x + b.w && y >= b.y && y < b.y + b.h) { down = b; b.run.run(); return true; }
        return false;
    }

    public void release() { down = null; }
}
