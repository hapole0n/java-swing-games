package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.Random;
import pl.cebularz.games.memory.Memory;
import pl.cebularz.games.memory.Mnemonist;

/** Twelve pairs of icons. */
public final class MemoryWindow implements Program {
    private static final String[] ICONS = {"robot", "bcm", "radar", "sun", "ball", "house", "lamp", "globe", "disk", "mail", "key", "motor"};
    private static final int COLS = 6, W = 40, H = 42;
    private final Random random;
    private final Buttons buttons = new Buttons();
    private Memory game;
    private Mnemonist player;
    private int look, pause;

    public MemoryWindow(Random random) {
        this.random = random;
        start();
        buttons.add(4, 4 * H + 8, 70, "New game", this::start);
    }

    private void start() { game = new Memory(ICONS.length, random); player = new Mnemonist(game.cards()); look = pause = 0; }

    @Override public void step() { if (game.waiting() && ++look > 45) { game.hide(); look = 0; } }

    @Override public void demo() {
        if (++pause < 24) return;
        pause = 0;
        if (game.done()) { pause = -90; start(); return; }
        if (!game.waiting()) game.open(player.next(game));
    }

    @Override public void press(int x, int y) {
        if (buttons.press(x, y)) return;
        int c = (x - 4) / W, r = (y - 4) / H;
        if (x < 4 || y < 4 || c >= COLS || r >= 4) return;
        look = 0;
        game.open(r * COLS + c);
    }

    @Override public void release() { buttons.release(); }

    @Override public void paint(Pix p) {
        for (int i = 0; i < game.cards(); i++) {
            int x = 4 + i % COLS * W, y = 4 + i / COLS * H;
            if (game.isOpen(i)) {
                p.sunken(x, y, W - 2, H - 2, game.isFound(i) ? new Color(214, 240, 214) : Color.WHITE);
                p.icon(ICONS[game.picture(i)], x + 3, y + 4);
            } else {
                p.raised(x, y, W - 2, H - 2);
                p.rect(x + 4, y + 4, W - 10, H - 10, Pix.NAVY);
                for (int k = 0; k < 12; k++) p.rect(x + 7 + k * 5 % 25, y + 7 + k * 7 % 26, 2, 2, Pix.GOLD);
            }
        }
        buttons.paint(p);
    }

    @Override public String status() { return game.done() ? "done in " + game.turns() + " turns" : "turns " + game.turns(); }
    @Override public String title() { return "memory"; }
    @Override public String icon() { return "photos"; }
    @Override public int width() { return COLS * W + 6; }
    @Override public int height() { return 4 * H + 34; }
    public Memory game() { return game; }
}
