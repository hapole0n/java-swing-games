package pl.cebularz.games.fifteen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** A sliding puzzle of n by n cells. Tiles are numbered from 1, the hole is 0. Boards never change, a move gives a new one. */
public final class Board {
    private final int n;
    private final byte[] cells;
    private final int hole;

    private Board(int n, byte[] cells) {
        this.n = n;
        this.cells = cells;
        int h = 0;
        while (cells[h] != 0) h++;
        this.hole = h;
    }

    public static Board of(int n, int... tiles) {
        if (tiles.length != n * n) throw new IllegalArgumentException("expected " + n * n + " cells");
        byte[] c = new byte[tiles.length];
        boolean[] seen = new boolean[tiles.length];
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] < 0 || tiles[i] >= tiles.length || seen[tiles[i]]) throw new IllegalArgumentException("not a permutation");
            seen[tiles[i]] = true;
            c[i] = (byte) tiles[i];
        }
        return new Board(n, c);
    }

    public static Board solved(int n) {
        byte[] c = new byte[n * n];
        for (int i = 0; i < c.length - 1; i++) c[i] = (byte) (i + 1);
        return new Board(n, c);
    }

    /** Every solvable position with the same probability: a fair shuffle, and one swap of two tiles when its parity is wrong. */
    public static Board shuffled(int n, Random random) {
        Board b = fairShuffle(n, random);
        if (b.solvable()) return b;
        byte[] c = b.cells.clone();
        int i = c[0] != 0 && c[1] != 0 ? 0 : c.length - 2;
        byte t = c[i];
        c[i] = c[i + 1];
        c[i + 1] = t;
        return new Board(n, c);
    }

    /** What the program from 2025 did: half of these positions cannot be solved. */
    public static Board fairShuffle(int n, Random random) {
        byte[] c = solved(n).cells.clone();
        for (int i = c.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            byte t = c[i];
            c[i] = c[j];
            c[j] = t;
        }
        return new Board(n, c);
    }

    /**
     * A slide to the side keeps the order of the tiles, a slide up or down carries a tile over n - 1 others.
     * For odd n the number of inversions therefore never changes its parity, for even n it changes together with the row of the hole.
     */
    public boolean solvable() {
        int inversions = 0;
        for (int i = 0; i < cells.length; i++)
            for (int j = i + 1; j < cells.length; j++)
                if (cells[i] != 0 && cells[j] != 0 && cells[i] > cells[j]) inversions++;
        int rowFromBottom = n - 1 - hole / n;
        return n % 2 == 1 ? inversions % 2 == 0 : (inversions + rowFromBottom) % 2 == 0;
    }

    public boolean isSolved() {
        for (int i = 0; i < cells.length - 1; i++) if (cells[i] != i + 1) return false;
        return true;
    }

    /** Cells whose tile can slide into the hole. */
    public List<Integer> movable() {
        List<Integer> out = new ArrayList<>(4);
        int r = hole / n, c = hole % n;
        if (r > 0) out.add(hole - n);
        if (c > 0) out.add(hole - 1);
        if (c < n - 1) out.add(hole + 1);
        if (r < n - 1) out.add(hole + n);
        return out;
    }

    /** Slides the tile from this cell into the hole. */
    public Board slide(int cell) {
        if (!movable().contains(cell)) throw new IllegalArgumentException("cell " + cell + " is not next to the hole");
        byte[] c = cells.clone();
        c[hole] = c[cell];
        c[cell] = 0;
        return new Board(n, c);
    }

    public int size() { return n; }
    public int hole() { return hole; }
    public int tile(int cell) { return cells[cell]; }
    byte[] copy() { return cells.clone(); }

    @Override public boolean equals(Object o) { return o instanceof Board b && Arrays.equals(b.cells, cells); }
    @Override public int hashCode() { return Arrays.hashCode(cells); }
    @Override public String toString() { return Arrays.toString(cells); }
}
