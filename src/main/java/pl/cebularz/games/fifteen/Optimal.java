package pl.cebularz.games.fifteen;

import java.util.ArrayList;
import java.util.List;

/** Shortest solutions with IDA star: depth first search under a growing limit, guided by a distance that is never too large. */
public final class Optimal {
    public enum Guide { TILES, MANHATTAN, MANHATTAN_CONFLICT }

    public record Result(List<Integer> cells, long nodes) { public int length() { return cells.size(); } }

    private final Guide guide;
    private final long limit;
    private int n;
    private byte[] c;
    private int[] path;
    private long nodes;
    private volatile boolean stopped;

    public Optimal(Guide guide) { this(guide, Long.MAX_VALUE); }
    public Optimal(Guide guide, long limit) { this.guide = guide; this.limit = limit; }

    /** Ends a search that runs in another thread: solve() returns null soon after that. */
    public void stop() { stopped = true; }

    /** The cells to press one after another, or null when the limit of nodes was reached or the search was stopped. */
    public Result solve(Board start) {
        if (!start.solvable()) throw new IllegalArgumentException("this position has no solution");
        n = start.size();
        c = start.copy();
        path = new int[256];
        nodes = 0;
        int bound = estimate(c, n, guide);
        while (true) {
            int r = search(start.hole(), -1, 0, bound);
            if (r < 0) {
                List<Integer> out = new ArrayList<>();
                for (int i = 0; path[i] >= 0; i++) out.add(path[i]);
                return new Result(out, nodes);
            }
            if (r == Integer.MAX_VALUE) return null;
            bound = r;
        }
    }

    private int search(int hole, int from, int depth, int bound) {
        int h = estimate(c, n, guide), f = depth + h;
        if (f > bound) return f;
        if (h == 0) { path[depth] = -1; return -1; }
        if (++nodes > limit || stopped) return Integer.MAX_VALUE;
        int best = Integer.MAX_VALUE;
        int row = hole / n, col = hole % n;
        for (int d = 0; d < 4; d++) {
            int cell = switch (d) {
                case 0 -> row > 0 ? hole - n : -1;
                case 1 -> col > 0 ? hole - 1 : -1;
                case 2 -> col < n - 1 ? hole + 1 : -1;
                default -> row < n - 1 ? hole + n : -1;
            };
            if (cell < 0 || cell == from) continue;
            c[hole] = c[cell];
            c[cell] = 0;
            path[depth] = cell;
            int r = search(cell, hole, depth + 1, bound);
            c[cell] = c[hole];
            c[hole] = 0;
            if (r < 0) return -1;
            best = Math.min(best, r);
            if (nodes > limit || stopped) return Integer.MAX_VALUE;
        }
        return best;
    }

    static int estimate(byte[] c, int n, Guide guide) {
        int sum = 0;
        for (int i = 0; i < c.length; i++) {
            int t = c[i] - 1;
            if (t < 0) continue;
            if (guide == Guide.TILES) { if (t != i) sum++; }
            else sum += Math.abs(t / n - i / n) + Math.abs(t % n - i % n);
        }
        return guide == Guide.MANHATTAN_CONFLICT ? sum + 2 * (conflicts(c, n, true) + conflicts(c, n, false)) : sum;
    }

    /** Two tiles in their own line but in the wrong order: one of them has to leave the line and come back. */
    private static int conflicts(byte[] c, int n, boolean rows) {
        int out = 0;
        int[] goal = new int[n];
        for (int line = 0; line < n; line++) {
            int m = 0;
            for (int k = 0; k < n; k++) {
                int t = c[rows ? line * n + k : k * n + line] - 1;
                if (t >= 0 && (rows ? t / n : t % n) == line) goal[m++] = rows ? t % n : t / n;
            }
            while (true) { // take out the tile with the most conflicts until there are none
                int worst = -1, most = 0;
                for (int i = 0; i < m; i++) {
                    int k = 0;
                    for (int j = 0; j < m; j++) if (j < i && goal[j] > goal[i] || j > i && goal[j] < goal[i]) k++;
                    if (k > most) { most = k; worst = i; }
                }
                if (worst < 0) break;
                System.arraycopy(goal, worst + 1, goal, worst, m - worst - 1);
                m--;
                out++;
            }
        }
        return out;
    }
}
