package pl.cebularz.games.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class MemoryTest {
    @Test void everyPictureIsThereTwice() {
        Memory m = new Memory(12, new Random(1));
        int[] count = new int[12];
        for (int i = 0; i < m.cards(); i++) count[m.picture(i)]++;
        for (int c : count) assertEquals(2, c);
    }

    @Test void aPairStaysOpenAndADifferenceIsClosed() {
        Memory m = new Memory(6, new Random(3));
        int a = 0, same = 1, other = 1;
        while (m.picture(same) != m.picture(a)) same++;
        while (m.picture(other) == m.picture(a)) other++;
        assertTrue(m.open(a));
        assertFalse(m.open(a), "the same card twice is not a turn");
        assertTrue(m.open(other));
        assertTrue(m.waiting());
        m.hide();
        assertFalse(m.isOpen(a));
        m.open(a);
        m.open(same);
        assertTrue(m.isFound(a) && m.isFound(same));
        assertEquals(2, m.turns());
        assertFalse(m.open(a));
    }

    /** With a perfect memory a big game takes (3 - 2 ln 2) turns for a pair, about 1.61. */
    @Test void perfectMemoryNeedsTheKnownNumberOfTurns() {
        Random r = new Random(11);
        long turns = 0;
        for (int i = 0; i < 400; i++) turns += Mnemonist.play(new Memory(100, r));
        assertEquals(3 - 2 * Math.log(2), turns / 400.0 / 100, 0.012);
    }
}
