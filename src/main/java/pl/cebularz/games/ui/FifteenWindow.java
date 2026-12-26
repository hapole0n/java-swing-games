package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import pl.cebularz.games.fifteen.Board;
import pl.cebularz.games.fifteen.Layers;
import pl.cebularz.games.fifteen.Optimal;

/** The sliding puzzle with a picture of a cebularz, the flat bread from Lublin. */
public final class FifteenWindow implements Program {
    private static final int SIDE = 160, FRAMES = 5;
    /** One thread for one search, so the windows stay alive. It does not keep the program from closing. */
    static final Executor BACKGROUND = task -> Thread.ofPlatform().daemon().name("hint").start(task);

    private final Random random;
    private final Executor background;
    private final Buttons buttons = new Buttons();
    private final Deque<Integer> plan = new ArrayDeque<>();
    private Board board;
    private Optimal search;
    private CompletableFuture<Integer> answer; // null when nobody looks for a hint
    private int moves, moving = -1, frame, cell, wait;

    public FifteenWindow(Random random) { this(random, BACKGROUND); }

    /** Searches for a hint are given to this executor, step() takes the answers. */
    public FifteenWindow(Random random, Executor background) {
        this.random = random;
        this.background = background;
        start(4);
        int x = SIDE + 14;
        buttons.add(x, 4, 62, "4 x 4", () -> start(4)).add(x, 30, 62, "5 x 5", () -> start(5)).add(x, 56, 62, "6 x 6", () -> start(6))
            .add(x, 92, 62, "Hint", this::hint).add(x, 118, 62, "Solve", this::solve);
    }

    public void start(int n) { start(Board.shuffled(n, random)); }

    void start(Board b) {
        stop();
        board = b;
        cell = SIDE / b.size();
        moves = 0;
        moving = -1;
    }

    /**
     * One good move. Up to 4 x 4 it belongs to a shortest solution if that is found among two million positions.
     * That can take seconds, so another thread does it. A second click stops the search.
     */
    public void hint() {
        boolean second = looking();
        stop();
        if (second || board.isSolved() || moving >= 0) return;
        Board b = board;
        Optimal o = new Optimal(Optimal.Guide.MANHATTAN_CONFLICT, 2_000_000);
        search = o;
        answer = CompletableFuture.supplyAsync(() -> {
            Optimal.Result r = b.size() <= 4 ? o.solve(b) : null;
            return (r != null ? r.cells() : Layers.solve(b)).getFirst();
        }, background);
    }

    public boolean looking() { return answer != null; }

    public void solve() { stop(); if (moving < 0) plan.addAll(Layers.solve(board)); }

    /** Ends a running solution and a search for a hint. The board changes only after this, so an old answer never meets a new board. */
    @Override public void stop() {
        plan.clear();
        if (looking()) search.stop();
        answer = null;
    }

    @Override public void step() {
        if (looking() && answer.isDone()) { plan.add(answer.join()); answer = null; }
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
        plan.clear(); // a click ends a running solution
        int c = (x - 4) / cell, r = (y - 4) / cell, i = r * board.size() + c;
        if (x < 4 || y < 4 || c >= board.size() || r >= board.size()) return;
        if (moving < 0 && board.movable().contains(i)) { stop(); plan.add(i); }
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
            String number = String.valueOf(t); // on a dark box, because the picture has light and dark places
            k.rect(2, 2, k.width(number, Pix.SMALL) + 4, 12, Pix.NAVY);
            k.text(number, 4, 12, Color.WHITE, Pix.SMALL);
        }
        buttons.paint(p);
    }

    @Override public String status() {
        if (looking()) return "looking for a hint, click again to stop";
        return board.isSolved() ? "solved in " + moves + " moves" : "moves " + moves;
    }
    @Override public String title() { return "fifteen"; }
    @Override public String icon() { return "tiles"; }
    @Override public int width() { return SIDE + 82; }
    @Override public int height() { return SIDE + 8; }
    public Board board() { return board; }
}
