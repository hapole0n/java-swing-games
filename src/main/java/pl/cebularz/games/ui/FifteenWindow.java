package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import pl.cebularz.games.fifteen.Board;
import pl.cebularz.games.fifteen.Layers;
import pl.cebularz.games.fifteen.Optimal;

/** The sliding puzzle with a picture of a cebularz, the flat bread from Lublin. */
public final class FifteenWindow implements Program {
    private static final int SIDE = 160, FRAMES = 5;
    private final Random random;
    private final Buttons buttons = new Buttons();
    private final Deque<Integer> plan = new ArrayDeque<>();
    private Board board;
    private int moves, moving = -1, frame, cell, wait;

    public FifteenWindow(Random random) {
        this.random = random;
        start(4);
        int x = SIDE + 14;
        buttons.add(x, 4, 62, "4 x 4", () -> start(4)).add(x, 30, 62, "5 x 5", () -> start(5)).add(x, 56, 62, "6 x 6", () -> start(6))
            .add(x, 92, 62, "Hint", this::hint).add(x, 118, 62, "Solve", this::solve);
    }

    public void start(int n) {
        board = Board.shuffled(n, random);
        cell = SIDE / n;
        moves = 0;
        moving = -1;
        plan.clear();
    }

    /** One good move. Up to 4 x 4 it belongs to a shortest solution if that is found among two million positions. */
    public void hint() {
        if (board.isSolved() || moving >= 0) return;
        Optimal.Result r = board.size() <= 4 ? new Optimal(Optimal.Guide.MANHATTAN_CONFLICT, 2_000_000).solve(board) : null;
        plan.clear();
        plan.add(r != null ? r.cells().getFirst() : Layers.solve(board).getFirst());
    }

    public void solve() { plan.clear(); if (moving < 0) plan.addAll(Layers.solve(board)); }

    @Override public void step() {
        if (moving >= 0 && ++frame >= FRAMES) { board = board.slide(moving); moves++; moving = -1; }
        if (moving < 0 && !plan.isEmpty()) { moving = plan.poll(); frame = 0; }
    }

    @Override public void demo() {
        if (!plan.isEmpty() || moving >= 0) return;
        if (!board.isSolved()) solve();
        else if (++wait > 90) { wait = 0; start(4 + random.nextInt(2)); }
    }

    @Override public void press(int x, int y) {
        if (buttons.press(x, y)) return;
        int c = (x - 4) / cell, r = (y - 4) / cell, i = r * board.size() + c;
        if (x < 4 || y < 4 || c >= board.size() || r >= board.size()) return;
        if (moving < 0 && board.movable().contains(i)) { plan.clear(); plan.add(i); }
    }

    @Override public void release() { buttons.release(); }

    @Override public void paint(Pix p) {
        int n = board.size(), side = cell * n;
        p.sunken(2, 2, side + 4, side + 4, new Color(64, 64, 64));
        Pix f = p.part(4, 4, side, side);
        for (int i = 0; i < n * n; i++) {
            int t = board.tile(i);
            if (t == 0) continue;
            int x = i % n * cell, y = i / n * cell;
            if (i == moving) {
                x += (board.hole() % n - i % n) * cell * frame / FRAMES;
                y += (board.hole() / n - i / n) * cell * frame / FRAMES;
            }
            Pix k = f.part(x, y, cell, cell);
            int sx = (t - 1) % n * cell, sy = (t - 1) / n * cell;
            k.rect(0, 0, cell, cell, Pix.TEAL);
            k.g.drawImage(Pix.icon("cebularz"), -sx, -sy, side, side, null);
            k.rect(0, 0, cell, 1, Color.WHITE);
            k.rect(0, 0, 1, cell, Color.WHITE);
            k.rect(cell - 1, 0, 1, cell, Color.BLACK);
            k.rect(0, cell - 1, cell, 1, Color.BLACK);
            k.text(String.valueOf(t), 4, 12, Color.BLACK, Pix.SMALL);
            k.text(String.valueOf(t), 3, 11, Color.WHITE, Pix.SMALL);
        }
        buttons.paint(p);
    }

    @Override public String status() { return board.isSolved() ? "solved in " + moves + " moves" : "moves " + moves; }
    @Override public String title() { return "fifteen"; }
    @Override public String icon() { return "tiles"; }
    @Override public int width() { return SIDE + 82; }
    @Override public int height() { return SIDE + 8; }
    public Board board() { return board; }
}
