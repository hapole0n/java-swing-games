package pl.cebularz.games.ui;

import java.awt.Color;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** Icons, windows and a task bar on a screen of 640 by 400 pixels. Knows nothing about Swing, so it can be tested and filmed without a display. */
public final class Desktop {
    public static final int W = 640, H = 400, BAR = 28;

    private record Icon(String name, String label, Supplier<Program> open) { }

    private static final class Window {
        final Program program;
        int x, y;
        boolean demo;
        Window(Program program, int x, int y) { this.program = program; this.x = x; this.y = y; }
        int w() { return program.width() + 8; }
        int h() { return program.height() + 45; }
        boolean has(int px, int py) { return px >= x && px < x + w() && py >= y && py < y + h(); }
    }

    private final List<Icon> icons = new ArrayList<>();
    private final List<Window> windows = new ArrayList<>(); // the last one is on top
    private final Random random;
    private Window dragged;
    private int dx, dy, selected = -1, opened;
    private String clock;

    public Desktop(Random random) {
        this.random = random;
        icons.add(new Icon("tiles", "Fifteen", () -> new FifteenWindow(random)));
        icons.add(new Icon("photos", "Memory", () -> new MemoryWindow(random)));
        icons.add(new Icon("cebularz", "Bouncer", () -> new BounceWindow(random)));
        icons.add(new Icon("joystick", "Runner", () -> new RunnerWindow(random)));
        icons.add(new Icon("question", "Divide", () -> new DivideWindow(random)));
    }

    /** Opens the program with this number. With demo the computer plays it until somebody clicks into the window. */
    public Program open(int icon, int x, int y, boolean demo) {
        Window w = new Window(icons.get(icon).open.get(), x, y);
        w.demo = demo;
        windows.add(w);
        return w.program;
    }

    public void step() { for (Window w : List.copyOf(windows)) { if (w.demo) w.program.demo(); w.program.step(); } }

    public void press(int x, int y, boolean twice) {
        selected = -1;
        for (int i = windows.size() - 1; i >= 0; i--) {
            Window w = windows.get(i);
            if (!w.has(x, y)) continue;
            windows.remove(i);
            int cx = x - w.x, cy = y - w.y;
            if (cy < 22 && cx > w.w() - 21) return; // closed
            windows.add(w);
            if (cy < 22) { dragged = w; dx = cx; dy = cy; }
            else { w.demo = false; w.program.press(cx - 4, cy - 22); }
            return;
        }
        for (int i = 0; i < icons.size(); i++)
            if (x < 72 && y >= 8 + i * 60 && y < 62 + i * 60) {
                selected = i;
                if (twice) { open(i, 96 + opened % 5 * 26, 14 + opened % 5 * 22, false); opened++; }
            }
    }

    public void move(int x, int y) {
        if (dragged == null) return;
        dragged.x = Math.clamp(x - dx, 30 - dragged.w(), W - 30);
        dragged.y = Math.clamp(y - dy, 0, H - BAR - 20);
    }

    public void release() { dragged = null; for (Window w : windows) w.program.release(); }
    public void type(char c) { if (!windows.isEmpty()) { Window w = windows.getLast(); w.demo = false; w.program.type(c); } }
    public void setClock(String text) { clock = text; }
    public int windows() { return windows.size(); }

    public void paint(Pix p) {
        p.rect(0, 0, W, H, Pix.TEAL);
        for (int i = 0; i < icons.size(); i++) {
            Icon ic = icons.get(i);
            p.icon(ic.name, 22, 8 + i * 60);
            int w = p.width(ic.label, Pix.SMALL);
            if (i == selected) p.rect(38 - w / 2 - 2, 43 + i * 60, w + 4, 13, Pix.NAVY);
            p.text(ic.label, 38 - w / 2, 53 + i * 60, Color.WHITE, Pix.SMALL);
        }
        for (Window w : windows) paint(p, w, w == windows.getLast());
        p.rect(0, H - BAR, W, BAR, Pix.FACE);
        p.rect(0, H - BAR, W, 1, Pix.LIGHT);
        p.rect(0, H - BAR + 1, W, 1, Color.WHITE);
        p.raised(3, H - 24, 62, 22);
        p.icon("cebularz-16", 7, H - 21);
        p.text("Start", 27, H - 9, Color.BLACK, Pix.BOLD);
        int x = 71;
        for (Window w : windows) {
            boolean top = w == windows.getLast();
            p.button(x, H - 24, 96, 22, "", top);
            p.icon(w.program.icon() + "-16", x + 5, H - 21);
            p.text(w.program.title(), x + 25, H - 9, Color.BLACK, top ? Pix.BOLD : Pix.UI);
            x += 99;
        }
        p.thin(W - 55, H - 24, 52, 22);
        p.text(clock != null ? clock : LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), W - 44, H - 9, Color.BLACK, Pix.UI);
    }

    private static void paint(Pix p, Window w, boolean top) {
        int ww = w.w(), hh = w.h();
        p.raised(w.x, w.y, ww, hh);
        p.rect(w.x + 3, w.y + 3, ww - 6, 18, top ? Pix.NAVY : Pix.SHADOW);
        p.icon(w.program.icon() + "-16", w.x + 5, w.y + 4);
        p.text(w.program.title(), w.x + 25, w.y + 16, top ? Color.WHITE : Pix.FACE, Pix.BOLD);
        int bx = w.x + ww - 21;
        p.raised(bx, w.y + 5, 16, 14);
        for (int i = 0; i < 7; i++) { p.rect(bx + 4 + i, w.y + 8 + i, 2, 1, Color.BLACK); p.rect(bx + 10 - i, w.y + 8 + i, 2, 1, Color.BLACK); }
        w.program.paint(p.part(w.x + 4, w.y + 22, w.program.width(), w.program.height()));
        p.thin(w.x + 4, w.y + hh - 21, ww - 8, 17);
        p.text(w.program.status(), w.x + 9, w.y + hh - 9, Color.BLACK, Pix.SMALL);
    }
}
