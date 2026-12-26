package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.OptionalLong;
import java.util.Random;
import pl.cebularz.games.bounce.Bouncer;

/** A cebularz that bounces from the edges, and the exact number of steps to the next corner. */
public final class BounceWindow implements Program {
    private static final int S = 32;
    private final Buttons buttons = new Buttons();
    private final Random random;
    private int w = 236, h = 132, speed = 2, flash;
    private Bouncer b;
    private boolean corner;

    public BounceWindow(Random random) {
        this.random = random;
        size(236, 132);
        buttons.add(4, 140, 74, "Other size", () -> size(180 + random.nextInt(60), 90 + random.nextInt(46))).add(82, 140, 60, "Faster", () -> speed = speed >= 32 ? 1 : speed * 2);
    }

    private void size(int nw, int nh) { w = nw; h = nh; b = new Bouncer(w - S, h - S, random.nextInt(w - S), random.nextInt(h - S)); }

    @Override public void step() {
        for (int i = 0; i < speed; i++) if (b.step()) { corner = true; flash = 40; }
        if (flash > 0) flash--;
    }

    @Override public void demo() { if (b.untilCorner().isEmpty()) size(180 + random.nextInt(60), 90 + random.nextInt(46)); }
    @Override public void press(int x, int y) { buttons.press(x, y); }
    @Override public void release() { buttons.release(); }

    @Override public void paint(Pix p) {
        p.sunken(2, 2, 240, 136, new Color(60, 60, 60));
        Pix f = p.part(4, 4, w, h);
        f.rect(0, 0, w, h, flash > 0 && flash / 5 % 2 == 0 ? Pix.NAVY : Color.BLACK);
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
}
