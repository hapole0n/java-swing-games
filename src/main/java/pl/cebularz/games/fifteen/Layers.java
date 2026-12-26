package pl.cebularz.games.fifteen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Solves a board of any size at once, the way a person does: the upper row, the left column, and so on down to three by three. */
public final class Layers {
    private Layers() { }

    public static List<Integer> solve(Board board) {
        if (!board.solvable()) throw new IllegalArgumentException("this position has no solution");
        int n = board.size();
        byte[] c = board.copy();
        boolean[] fixed = new boolean[n * n];
        List<Integer> out = new ArrayList<>();
        int[] hole = {board.hole()};
        for (int k = 0; k < n - 3; k++) {
            List<Integer> row = new ArrayList<>(), col = new ArrayList<>();
            for (int x = k; x < n; x++) row.add(k * n + x);
            for (int y = k + 1; y < n; y++) col.add(y * n + k);
            place(c, n, fixed, hole, row, out);
            place(c, n, fixed, hole, col, out);
        }
        finish(c, n, hole, out);
        return out;
    }

    /** Puts the tiles of a line one by one, the last two together, because the last one alone would push the previous out. */
    private static void place(byte[] c, int n, boolean[] fixed, int[] hole, List<Integer> line, List<Integer> out) {
        for (int i = 0; i < line.size(); i++) {
            int[] goal = i == line.size() - 2 ? new int[]{line.get(i), line.get(i + 1)} : new int[]{line.get(i)};
            for (int cell : walk(c, n, fixed, hole[0], goal)) {
                c[hole[0]] = c[cell];
                c[cell] = 0;
                hole[0] = cell;
                out.add(cell);
            }
            for (int g : goal) fixed[g] = true;
            if (goal.length == 2) return;
        }
    }

    /** Breadth first search over the positions of the hole and of one or two tiles, everything else is grey. */
    private static List<Integer> walk(byte[] c, int n, boolean[] fixed, int hole, int[] goal) {
        int m = n * n, two = goal.length;
        int a = find(c, goal[0] + 1), b = two == 2 ? find(c, goal[1] + 1) : 0;
        int start = (hole * m + a) * m + b;
        int[] from = new int[m * m * m];
        Arrays.fill(from, -1);
        from[start] = start;
        ArrayDeque<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            int s = queue.poll(), q = s % m, p = s / m % m, h = s / m / m;
            if (p == goal[0] && (two == 1 || q == goal[1])) {
                List<Integer> path = new ArrayList<>();
                for (int t = s; t != start; t = from[t]) path.add(0, t / m / m);
                return path;
            }
            for (int d = 0; d < 4; d++) {
                int r = h / n, x = h % n;
                int k = d == 0 ? (r > 0 ? h - n : -1) : d == 1 ? (x > 0 ? h - 1 : -1) : d == 2 ? (x < n - 1 ? h + 1 : -1) : r < n - 1 ? h + n : -1;
                if (k < 0 || fixed[k]) continue;
                int t = (k * m + (p == k ? h : p)) * m + (two == 2 && q == k ? h : q);
                if (from[t] < 0) { from[t] = s; queue.add(t); }
            }
        }
        throw new IllegalStateException("no way to the goal");
    }

    /** The last three by three square, renumbered and solved in the fewest moves. */
    private static void finish(byte[] c, int n, int[] hole, List<Integer> out) {
        int o = n - 3;
        int[] small = new int[9];
        for (int i = 0; i < 9; i++) {
            int t = c[(o + i / 3) * n + o + i % 3] - 1;
            small[i] = t < 0 ? 0 : (t / n - o) * 3 + t % n - o + 1;
        }
        for (int cell : new Optimal(Optimal.Guide.MANHATTAN_CONFLICT).solve(Board.of(3, small)).cells()) out.add((o + cell / 3) * n + o + cell % 3);
    }

    private static int find(byte[] c, int tile) {
        int i = 0;
        while (c[i] != tile) i++;
        return i;
    }
}
