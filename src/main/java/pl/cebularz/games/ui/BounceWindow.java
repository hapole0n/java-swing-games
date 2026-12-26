package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.List;
import java.util.OptionalLong;
import java.util.Random;
import pl.cebularz.games.bounce.Bouncer;

/** A cebularz that bounces from the edges, and the exact number of steps to the next corner. */
public final class BounceWindow implements Program {
    private static final int S = 32;
    static final int TURNS = 40; // more of the way would fill the window with a grid
    private static final Color PATH = new Color(150, 96, 20);
    private final Buttons buttons = new Buttons();
    private final Random random;
    private int w = 236, h = 132, speed = 2, flash;
    private Bouncer b;
    private boolean corner, path;

    public BounceWindow(Random random) {
        this.random = random;
        size(236, 132);
        buttons.add(4, 140, 40, "Size", () -> size(180 + random.nextInt(60), 90 + random.nextInt(46))).add(47, 140, 52, "Faster", () -> speed = speed >= 32 ? 1 : speed * 2)
            .add(102, 140, 40, "Path", () -> path = !path);
    }

    private void size(int nw, int nh) { w = nw; h = nh; b = new Bouncer(w - S, h - S, random.nextInt(w - S), random.nextInt(h - S)); }

    @Override public void step() {
        for (int i = 0; i < speed; i++) if (b.step()) { corner = true; flash = 40; }
        if (flash > 0) flash--;
    }

    /** Looks for a room where a corner comes within 1500 steps and shows the way to it. The next room comes when the light of the corner goes out. */
    @Override public void demo() {
        path = true;
        for (int i = 0; i < 1000 && flash <= 1 && b.untilCorner().orElse(Long.MAX_VALUE) > 1500; i++) size(180 + random.nextInt(60), 90 + random.nextInt(46));
    }
    @Override public void press(int x, int y) { buttons.press(x, y); }
    @Override public void release() { buttons.release(); }

    @Override public void paint(Pix p) {
        p.sunken(2, 2, 240, 136, new Color(60, 60, 60));
        Pix f = p.part(4, 4, w, h);
        f.rect(0, 0, w, h, flash / 5 % 2 == 1 ? Pix.NAVY : Color.BLACK);
        if (path && flash == 0) {
            List<int[]> way = b.path(TURNS);
            for (int i = 1; i < way.size(); i++) f.line(way.get(i - 1)[0] + S / 2, way.get(i - 1)[1] + S / 2, way.get(i)[0] + S / 2, way.get(i)[1] + S / 2, PATH);
        }
        f.icon("cebularz", b.x(), b.y());
        buttons.paint(p);
        OptionalLong t = b.untilCorner();
        p.text(t.isPresent() ? "corner in " + t.getAsLong() : "never a corner", 150, 155, Color.BLACK, Pix.UI);
    }

    @Override public String status() { return b.rangeX() + " by " + b.rangeY() + ", corners " + b.corners(); }
    @Override public String title() { return "bouncer"; }
    @Override public String icon() { return "cebularz"; }
    @Override public int width() { return 244; }
    @Override public int height() { return 166; }
    public Bouncer bouncer() { return b; }
    public boolean sawCorner() { return corner; }
    boolean flashing() { return flash > 0; }
}
