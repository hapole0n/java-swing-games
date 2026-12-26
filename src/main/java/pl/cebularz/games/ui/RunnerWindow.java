package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.Map;
import java.util.Random;
import pl.cebularz.games.runner.Runner;

/** The cat and the boxes. A click or a key is a jump. */
public final class RunnerWindow implements Program {
    private static final int W = 300, H = 112, GROUND = 92;
    private static final Map<Character, Color> COLOURS = Map.of('K', Color.BLACK, 'O', new Color(240, 146, 40), 'B', new Color(170, 84, 20), 'W', Color.WHITE, 'P', new Color(240, 130, 150));
    private static final String[] BODY = {
        "...............K...K..", "...............KK.KK..", "KK.............KOOOK..", "KOK...........KOKOKOK.", ".KOK..........KOOOOOK.", ".KOK..KKKKKKKKKOWPWOK.",
        "..KOKKOOOOOOOOOOOOOOK.", "..KOOOOBOOBOOBOOOOOK..", "...KOOOBOOBOOBOOOOK...", "...KOOOOOOOOOOOOOK....", "...KOOOOOOOOOOOOOK...."};
    private static final String[][] LEGS = {
        {"...KOOKKOOOKKOOKOOK...", "..KOOK..KOOK.KOK.KOK..", ".KOOK....KOK..KOK.KOK.", ".KKK......KKK..KKK.KKK"},
        {"...KOOKKKKKKKKOOK.....", "....KOOK...KOOK.......", "....KOK.....KOK.......", "....KKK.....KKK......."}};
    private final Random random;
    private Runner game;
    private long best;
    private int rest;

    public RunnerWindow(Random random) { this.random = random; game = new Runner(random); }

    @Override public void step() {
        game.step(W);
        best = Math.max(best, game.jumped());
        if (game.over()) rest++;
    }

    private void act() {
        if (!game.over()) game.jump();
        else if (rest > 20) { game = new Runner(random); rest = 0; }
    }

    @Override public void press(int x, int y) { act(); }
    @Override public void type(char c) { act(); }
    @Override public void demo() { if (game.over() ? rest > 70 : game.shouldJump()) act(); }

    @Override public void paint(Pix p) {
        p.sunken(2, 2, W + 4, H + 4, new Color(168, 216, 240));
        Pix f = p.part(4, 4, W, H);
        long far = game.steps() / 3;
        for (int i = 0; i < 4; i++) { int x = Math.floorMod((int) (i * 97 - far), 380) - 40; f.rect(x, 16 + i % 3 * 9, 34, 7, Color.WHITE); f.rect(x + 8, 11 + i % 3 * 9, 16, 5, Color.WHITE); }
        for (int i = 0; i < 6; i++) { // houses far away
            int x = Math.floorMod((int) (i * 70 - game.steps() * 0.8), 420) - 60, h = 18 + i * 13 % 23;
            f.rect(x, GROUND - h, 40, h, new Color(132, 176, 196));
            for (int k = 0; k < 6; k++) f.rect(x + 5 + k % 3 * 12, GROUND - h + 5 + k / 3 * 10, 5, 5, new Color(214, 232, 240));
        }
        f.rect(0, GROUND, W, H - GROUND, new Color(120, 168, 88));
        f.rect(0, GROUND, W, 1, Color.BLACK);
        for (int i = 0; i < 20; i++) f.rect(Math.floorMod((int) (i * 31 - game.steps() * game.speed()), W), GROUND + 5 + i * 7 % 13, 6, 1, new Color(84, 124, 60));
        for (Runner.Box b : game.boxes()) {
            int x = (int) b.x();
            f.rect(x, GROUND - b.h(), b.w(), b.h(), Color.BLACK);
            f.rect(x + 1, GROUND - b.h() + 1, b.w() - 2, b.h() - 1, new Color(196, 142, 84));
            f.rect(x + b.w() / 2 - 1, GROUND - b.h() + 1, 2, b.h() - 1, new Color(150, 100, 52));
        }
        int y = GROUND - 15 - (int) game.height();
        f.sprite(BODY, Runner.CAT_X, y, COLOURS);
        f.sprite(LEGS[game.height() > 0 ? 0 : (int) (game.steps() / 6 % 2)], Runner.CAT_X, y + BODY.length, COLOURS);
        if (game.over()) { f.rect(92, 34, 116, 24, Color.WHITE); f.text("the cat sat down", 104, 50, Color.BLACK, Pix.UI); }
    }

    @Override public String status() { return "boxes " + game.jumped() + ", best " + best; }
    @Override public String title() { return "runner"; }
    @Override public String icon() { return "joystick"; }
    @Override public int width() { return W + 8; }
    @Override public int height() { return H + 8; }
    public Runner game() { return game; }
}
