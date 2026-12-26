package pl.cebularz.games.ui;

import java.awt.Color;

/** What this is, in three lines. */
public final class AboutWindow implements Program {
    private static final String[] TEXT = {"Five small programs in Java 21,", "written in 2025, again in 2026.", "The arrow in a title bar lets", "the computer play."};
    private static final String[] ICONS = {"tiles", "photos", "cebularz", "joystick", "question"};

    @Override public void paint(Pix p) {
        p.sunken(2, 2, width() - 4, height() - 4, Color.WHITE);
        p.text("Desktop games", 10, 27, Pix.NAVY, Pix.BIG);
        for (int i = 0; i < TEXT.length; i++) p.text(TEXT[i], 11, 46 + i * 14, Color.BLACK, Pix.SMALL);
        for (int i = 0; i < ICONS.length; i++) p.icon(ICONS[i] + "-16", 11 + i * 22, 97);
    }

    @Override public boolean plays() { return false; }
    @Override public String status() { return "no libraries, no sound"; }
    @Override public String title() { return "about"; }
    @Override public String icon() { return "info"; }
    @Override public int width() { return 180; }
    @Override public int height() { return 120; }
}
