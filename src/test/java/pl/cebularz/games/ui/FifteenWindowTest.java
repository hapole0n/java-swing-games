package pl.cebularz.games.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.cebularz.games.fifteen.Board;
import pl.cebularz.games.fifteen.Layers;
import pl.cebularz.games.fifteen.Optimal;

/** The other thread is replaced by a list here: the search for a hint runs exactly when the test says so. */
class FifteenWindowTest {
    private static final int BUTTONS = 200, FIVE = 41, HINT = 103, SOLVE = 129;
    private final Deque<Runnable> later = new ArrayDeque<>();
    private final FifteenWindow w = new FifteenWindow(new Random(1), later::add);

    /** A few random moves away from the solved board, so the shortest solution is known at once. */
    private static Board easy() {
        Random r = new Random(5);
        Board b = Board.solved(4);
        for (int i = 0; i < 24; i++) { List<Integer> m = b.movable(); b = b.slide(m.get(r.nextInt(m.size()))); }
        return b;
    }

    private static int length(Board b) { return new Optimal(Optimal.Guide.MANHATTAN_CONFLICT).solve(b).length(); }
    private void steps(int n) { for (int i = 0; i < n; i++) w.step(); }
    private void pressCell(int i) { w.press(4 + i % 4 * 40 + 20, 4 + i / 4 * 40 + 20); }

    @Test void theHintComesLaterAndBelongsToAShortestSolution() {
        Board b = easy();
        w.start(b);
        w.press(BUTTONS, HINT);
        steps(300);
        assertTrue(w.looking());
        assertEquals("looking for a hint, click again to stop", w.status());
        assertEquals(b, w.board());
        later.remove().run();
        steps(10);
        assertFalse(w.looking());
        assertEquals("moves 1", w.status());
        assertEquals(length(b) - 1, length(w.board()));
    }

    @Test void aSecondClickStopsTheSearchAndAThirdStartsAnother() {
        Board b = easy();
        w.start(b);
        w.press(BUTTONS, HINT);
        w.press(BUTTONS, HINT);
        assertFalse(w.looking());
        later.remove().run();
        steps(50);
        assertEquals(b, w.board());
        w.press(BUTTONS, HINT);
        later.remove().run();
        steps(10);
        assertNotEquals(b, w.board());
    }

    @Test void aMoveStopsTheSearch() {
        Board b = easy();
        w.start(b);
        for (int cell : b.movable()) {
            w.start(b);
            w.press(BUTTONS, HINT);
            pressCell(cell);
            assertFalse(w.looking());
            steps(10);
            later.remove().run();
            steps(50);
            assertEquals(b.slide(cell), w.board());
        }
    }

    @Test void aClickBesideTheHoleIsNoMoveAndTheSearchGoesOn() {
        Board b = easy();
        w.start(b);
        w.press(BUTTONS, HINT);
        pressCell(b.hole());
        assertTrue(w.looking());
    }

    @Test void anOldAnswerNeverMeetsANewBoard() {
        w.start(easy());
        w.press(BUTTONS, HINT);
        w.press(BUTTONS, FIVE);
        Board fresh = w.board();
        assertEquals(5, fresh.size());
        later.remove().run();
        steps(50);
        assertEquals(fresh, w.board());

        w.start(easy());
        w.press(BUTTONS, HINT);
        w.press(BUTTONS, SOLVE);
        later.remove().run();
        steps(5 * 400);
        assertEquals("solved in " + Layers.solve(easy()).size() + " moves", w.status());
    }

    @Test void aClickEndsARunningSolution() {
        w.start(Board.shuffled(4, new Random(2)));
        w.press(BUTTONS, SOLVE);
        steps(101);
        pressCell(0);
        steps(5); // the tile that is on its way arrives
        Board b = w.board();
        steps(500);
        assertEquals(b, w.board());
        assertFalse(b.isSolved());
    }

    /** This board needs more than two million positions, so the search is still running when we look for its thread. */
    @Test void withoutAnotherOrderTheSearchHasItsOwnDaemonThread() {
        FifteenWindow real = new FifteenWindow(new Random(1));
        real.start(Board.shuffled(4, new Random(8)));
        real.hint();
        assertTrue(real.looking());
        assertTrue(Thread.getAllStackTraces().keySet().stream().anyMatch(t -> t.getName().equals("hint") && t.isDaemon() && t != Thread.currentThread()));
        real.stop();
    }

    @ParameterizedTest @ValueSource(ints = {4, 5, 6}) void everyNumberIsWhiteOnADarkBox(int n) {
        w.start(Board.solved(n));
        Pix p = new Pix(w.width(), w.height());
        w.paint(p);
        int cell = 160 / n;
        for (int i = 0; i < n * n - 1; i++) {
            int x = 4 + i % n * cell + 2, y = 4 + i / n * cell + 2, wide = p.width(String.valueOf(i + 1), Pix.SMALL) + 4;
            assertTrue(wide < cell - 3, "the number needs the whole tile");
            Set<Integer> colours = new HashSet<>();
            for (int k = 0; k < wide * 12; k++) colours.add(p.image.getRGB(x + k % wide, y + k / wide) & 0xffffff);
            assertEquals(Set.of(0x000080, 0xffffff), colours, "tile " + (i + 1));
        }
    }
}
