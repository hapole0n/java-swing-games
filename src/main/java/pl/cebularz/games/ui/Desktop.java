package pl.cebularz.games.ui;

import java.awt.Color;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/** Icons, windows, a start menu and a task bar on a screen of 640 by 400 pixels or more. Knows nothing about Swing, so it can be tested and filmed without a display. */
public final class Desktop {
    public static final int W = 640, H = 400, BAR = 28;

    /** Where the windows stand when all play at once: 0 is left or top, 1 is right or bottom. On 840 by 460 nothing covers anything. */
    private static final double[][] PLACES = {{0, 1}, {1, 0}, {.5, 1}, {.43, 0}, {1, 1}, {0, 0}};
    private static final int ABOUT = 5;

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
    private final StartMenu menu = new StartMenu();
    private final Deque<Integer> waiting = new ArrayDeque<>(); // programs that open one after another
    private int w = W, h = H;
    private Window dragged;
    private int dx, dy, mx, my, selected = -1, opened, pause;
    private String clock;

    public Desktop(Random random) { this(random, FifteenWindow.BACKGROUND); }

    /** Long calculations are given to this executor. */
    public Desktop(Random random, Executor background) {
        icons.add(new Icon("tiles", "Fifteen", () -> new FifteenWindow(random, background)));
        icons.add(new Icon("photos", "Memory", () -> new MemoryWindow(random)));
        icons.add(new Icon("cebularz", "Bouncer", () -> new BounceWindow(random)));
        icons.add(new Icon("joystick", "Runner", () -> new RunnerWindow(random)));
        icons.add(new Icon("question", "Divide", () -> new DivideWindow(random)));
        icons.add(new Icon("info", "About", AboutWindow::new));
        for (int i = 0; i < icons.size(); i++) {
            int n = i;
            menu.add(icons.get(i).name, icons.get(i).label, () -> openNext(n));
        }
        menu.add("robot", "All five play", this::playAll);
        menu.add("power", "Close all", this::closeAll);
    }

    /** A new size of the screen. Windows that would be outside come back. */
    public void resize(int width, int height) {
        w = Math.max(W, width);
        h = Math.max(H, height);
        for (Window q : windows) { q.x = Math.min(q.x, w - 30); q.y = Math.min(q.y, h - BAR - 20); }
    }

    private void openNext(int icon) { open(icon, 96 + opened % 5 * 26, 14 + opened % 5 * 22, false); opened++; }

    /** Opens all programs one after another, each played by the computer. */
    public void playAll() {
        closeAll();
        if (w >= 840 && h >= 460) waiting.add(ABOUT);
        for (int i = 0; i < ABOUT; i++) waiting.add(i);
    }

    public void closeAll() { for (Window q : windows) q.program.stop(); windows.clear(); waiting.clear(); dragged = null; pause = 0; }

    /** Opens the program with this number. With demo the computer plays it until somebody clicks into the window. */
    public Program open(int icon, int x, int y, boolean demo) {
        Window w = new Window(icons.get(icon).open.get(), x, y);
        w.demo = demo;
        windows.add(w);
        return w.program;
    }

    public void step() {
        if (!waiting.isEmpty() && --pause <= 0) {
            int i = waiting.poll();
            Window q = new Window(icons.get(i).open.get(), 0, 0);
            q.x = 76 + (int) (PLACES[i][0] * (w - 78 - q.w()));
            q.y = 3 + (int) (PLACES[i][1] * (h - BAR - 6 - q.h()));
            q.demo = q.program.plays();
            windows.add(q);
            pause = 15;
        }
        for (Window q : List.copyOf(windows)) { if (q.demo) q.program.demo(); q.program.step(); }
    }

    public void press(int x, int y, boolean twice) {
        hover(x, y);
        selected = -1;
        if (menu.isOpen()) { menu.press(x, y, h - BAR); return; }
        if (y >= h - BAR) { pressBar(x); return; }
        for (int i = windows.size() - 1; i >= 0; i--) {
            Window w = windows.get(i);
            if (!w.has(x, y)) continue;
            windows.remove(i);
            int cx = x - w.x, cy = y - w.y;
            if (cy < 22 && cx > w.w() - 21) { w.program.stop(); return; } // closed
            windows.add(w);
            if (cy < 22 && cx > w.w() - 40 && w.program.plays()) { if (w.demo) takeOver(w); else w.demo = true; }
            else if (cy < 22) { dragged = w; dx = cx; dy = cy; }
            else { takeOver(w); w.program.press(cx - 4, cy - 22); }
            return;
        }
        for (int i = 0; i < icons.size(); i++)
            if (x < 72 && y >= 8 + i * 60 && y < 62 + i * 60) {
                selected = i;
                if (twice) openNext(i);
            }
    }

    /** From now on a person plays. */
    private static void takeOver(Window w) { if (w.demo) w.program.stop(); w.demo = false; }

    private void pressBar(int x) {
        if (x < 66) { menu.toggle(); return; }
        int i = (x - 71) / slot();
        if (x >= 71 && i < windows.size()) windows.add(windows.remove(i));
    }

    /** The width of one place in the task bar. Many windows share the room, none reaches the clock. */
    private int slot() { return Math.min(99, (w - 71 - 58) / Math.max(1, windows.size())); }

    /** The pointer is here. */
    public void hover(int x, int y) { mx = x; my = y; }

    public void move(int x, int y) {
        hover(x, y);
        if (dragged == null) return;
        dragged.x = Math.clamp(x - dx, 30 - dragged.w(), w - 30);
        dragged.y = Math.clamp(y - dy, 0, h - BAR - 20);
    }

    public void release() { dragged = null; for (Window w : windows) w.program.release(); }
    public void type(char c) { if (!windows.isEmpty()) { Window w = windows.getLast(); takeOver(w); w.program.type(c); } }
    public void setClock(String text) { clock = text; }
    public int windows() { return windows.size(); }
    public int width() { return w; }
    public int height() { return h; }
    List<Rectangle> places() { return windows.stream().map(q -> new Rectangle(q.x, q.y, q.w(), q.h())).toList(); }
    /** The program in the window on top, or null. */
    public Program top() { return windows.isEmpty() ? null : windows.getLast().program; }
    /** Does the computer play in the window on top? */
    public boolean topPlaysItself() { return !windows.isEmpty() && windows.getLast().demo; }

    public void paint(Pix p) {
        p.rect(0, 0, w, h, Pix.TEAL);
        for (int i = 0; i < icons.size(); i++) {
            Icon ic = icons.get(i);
            p.icon(ic.name, 22, 8 + i * 60);
            int tw = p.width(ic.label, Pix.SMALL);
            if (i == selected) p.rect(38 - tw / 2 - 2, 43 + i * 60, tw + 4, 13, Pix.NAVY);
            p.text(ic.label, 38 - tw / 2, 53 + i * 60, Color.WHITE, Pix.SMALL);
        }
        for (Window q : windows) paint(p, q, q == windows.getLast());
        int bar = h - BAR, slot = slot(), x = 71;
        p.rect(0, bar, w, BAR, Pix.FACE);
        p.rect(0, bar, w, 1, Pix.LIGHT);
        p.rect(0, bar + 1, w, 1, Color.WHITE);
        p.button(3, bar + 4, 62, 22, "", menu.isOpen());
        p.icon("cebularz-16", 7, bar + 7);
        p.text("Start", 27, bar + 19, Color.BLACK, Pix.BOLD);
        for (Window q : windows) {
            boolean top = q == windows.getLast();
            p.button(x, bar + 4, slot - 3, 22, "", top);
            Pix in = p.part(x + 2, bar + 4, slot - 7, 22);
            in.icon(q.program.icon() + "-16", 3, 3);
            in.text(q.program.title(), 23, 15, Color.BLACK, top ? Pix.BOLD : Pix.UI);
            x += slot;
        }
        p.thin(w - 55, bar + 4, 52, 22);
        p.text(clock != null ? clock : LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), w - 44, bar + 19, Color.BLACK, Pix.UI);
        menu.paint(p, bar, mx, my);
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
        if (w.program.plays()) { // an arrow: the computer plays, a square: stop
            int px = bx - 18;
            if (w.demo) p.button(px, w.y + 5, 16, 14, "", true); else p.raised(px, w.y + 5, 16, 14);
            if (w.demo) p.rect(px + 5, w.y + 9, 6, 6, Pix.RED);
            else for (int i = 0; i < 4; i++) p.rect(px + 6 + i, w.y + 8 + i, 1, 7 - 2 * i, Pix.NAVY);
        }
        w.program.paint(p.part(w.x + 4, w.y + 22, w.program.width(), w.program.height()));
        p.thin(w.x + 4, w.y + hh - 21, ww - 8, 17);
        p.text(w.program.status(), w.x + 9, w.y + hh - 9, Color.BLACK, Pix.SMALL);
    }
}
