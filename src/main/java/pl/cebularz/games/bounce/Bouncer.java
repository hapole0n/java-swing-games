package pl.cebularz.games.bounce;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

/**
 * A picture that flies one pixel right or left and one pixel down or up in every step and turns at the edges.
 * It can move from 0 to a in x and from 0 to b in y.
 */
public final class Bouncer {
    private int a, b, x, y, dx = 1, dy = 1;
    private long steps, corners;

    public Bouncer(int a, int b, int x, int y) {
        if (a < 1 || b < 1) throw new IllegalArgumentException("no room to move");
        this.a = a;
        this.b = b;
        this.x = Math.floorMod(x, a + 1);
        this.y = Math.floorMod(y, b + 1);
    }

    /** One step. Returns true in a corner. */
    public boolean step() {
        if (x + dx < 0 || x + dx > a) dx = -dx;
        if (y + dy < 0 || y + dy > b) dy = -dy;
        x += dx;
        y += dy;
        steps++;
        boolean corner = (x == 0 || x == a) && (y == 0 || y == b);
        if (corner) corners++;
        return corner;
    }

    /** The window has a new size. The program from 2025 shook at the edge after that, because it turned around in every frame. */
    public void resize(int a, int b) {
        this.a = Math.max(1, a);
        this.b = Math.max(1, b);
        x = Math.min(x, this.a);
        y = Math.min(y, this.b);
    }

    /**
     * Steps to the next corner, without trying. Unfolded, the way in x is a straight line that meets an edge at every multiple of a,
     * so the edge in x comes at t = p (mod a) and the edge in y at t = q (mod b). Both at once is the Chinese remainder theorem,
     * and it has a solution only when p and q differ by a multiple of gcd(a, b).
     */
    public OptionalLong untilCorner() {
        long p = dx > 0 ? a - x : x, q = dy > 0 ? b - y : y;
        if (p == 0) p = a;
        if (q == 0) q = b;
        long g = gcd(a, b);
        if ((q - p) % g != 0) return OptionalLong.empty();
        long m = b / g, k = m == 1 ? 0 : Math.floorMod((q - p) / g % m * inverse(a / g % m, m), m);
        long t = p + a * k;
        return OptionalLong.of(t);
    }

    /** Where the picture is now and the points where it will turn, up to the next corner, at most this many turns. */
    public List<int[]> path(int turns) {
        List<int[]> p = new ArrayList<>();
        int px = x, py = y, vx = dx, vy = dy;
        p.add(new int[]{px, py});
        for (int i = 0; i < turns; i++) {
            if (px + vx < 0 || px + vx > a) vx = -vx;
            if (py + vy < 0 || py + vy > b) vy = -vy;
            int n = Math.min(vx > 0 ? a - px : px, vy > 0 ? b - py : py);
            px += n * vx;
            py += n * vy;
            p.add(new int[]{px, py});
            if ((px == 0 || px == a) && (py == 0 || py == b)) break;
        }
        return p;
    }

    static long gcd(long a, long b) { return b == 0 ? a : gcd(b, a % b); }

    private static long inverse(long v, long m) {
        long r0 = m, r1 = Math.floorMod(v, m), t0 = 0, t1 = 1;
        while (r1 != 0) {
            long q = r0 / r1, r = r0 - q * r1, t = t0 - q * t1;
            r0 = r1; r1 = r; t0 = t1; t1 = t;
        }
        return Math.floorMod(t0, m);
    }

    public int x() { return x; }
    public int y() { return y; }
    public int rangeX() { return a; }
    public int rangeY() { return b; }
    public long steps() { return steps; }
    public long corners() { return corners; }
}
