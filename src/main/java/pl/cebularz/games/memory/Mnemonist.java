package pl.cebularz.games.memory;

import java.util.Arrays;

/** A player who forgets nothing: takes known pairs first, otherwise opens a new card. */
public final class Mnemonist {
    private final int[] seen;
    private int planned = -1;

    public Mnemonist(int cards) {
        seen = new int[cards];
        Arrays.fill(seen, -1);
    }

    /** The next card to open. */
    public int next(Memory m) {
        if (planned >= 0) { int c = planned; planned = -1; return look(m, c); }
        for (int a = 0; a < seen.length; a++) {
            if (seen[a] < 0 || m.isFound(a)) continue;
            int b = partner(m, a);
            if (b >= 0) { planned = b; return look(m, a); }
        }
        int c = 0;
        while (seen[c] >= 0) c++;
        look(m, c);
        int b = partner(m, c);
        planned = b >= 0 ? b : unknown(c);
        return c;
    }

    private int look(Memory m, int card) { seen[card] = m.picture(card); return card; }

    private int partner(Memory m, int card) {
        for (int b = 0; b < seen.length; b++) if (b != card && seen[b] == seen[card] && !m.isFound(b)) return b;
        return -1;
    }

    private int unknown(int after) {
        for (int i = after + 1; i < seen.length; i++) if (seen[i] < 0) return i;
        return -1;
    }

    /** Turns that such a player needs for a whole game. */
    public static int play(Memory m) {
        Mnemonist p = new Mnemonist(m.cards());
        while (!m.done()) m.open(p.next(m));
        return m.turns();
    }
}
