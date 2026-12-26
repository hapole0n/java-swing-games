package pl.cebularz.games.fifteen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class FifteenTest {
    private static Board play(Board b, List<Integer> cells) {
        for (int c : cells) b = b.slide(c);
        return b;
    }

    /** Distances of all positions of the small puzzle from the solved one. */
    private static Map<Board, Integer> allPositions() {
        Map<Board, Integer> far = new HashMap<>();
        ArrayDeque<Board> queue = new ArrayDeque<>(List.of(Board.solved(3)));
        far.put(Board.solved(3), 0);
        while (!queue.isEmpty()) {
            Board b = queue.poll();
            for (int c : b.movable()) {
                Board d = b.slide(c);
                if (far.putIfAbsent(d, far.get(b) + 1) == null) queue.add(d);
            }
        }
        return far;
    }

    @Test void theSmallPuzzleHasHalfOfNineFactorialPositionsAndNeedsAtMost31Moves() {
        Map<Board, Integer> far = allPositions();
        assertEquals(181_440, far.size());
        assertEquals(31, far.values().stream().mapToInt(Integer::intValue).max().orElseThrow());
        assertTrue(far.keySet().stream().allMatch(Board::solvable));
        Random r = new Random(1);
        List<Board> some = far.keySet().stream().filter(b -> r.nextInt(900) == 0).toList();
        for (Optimal.Guide g : List.of(Optimal.Guide.MANHATTAN, Optimal.Guide.MANHATTAN_CONFLICT))
            for (Board b : some) {
                assertTrue(Optimal.estimate(b.copy(), 3, g) <= far.get(b), "the guide promises too much");
                assertEquals(far.get(b), new Optimal(g).solve(b).length());
            }
    }

    @ParameterizedTest @ValueSource(ints = {3, 4, 5, 6}) void parityAgreesWithReality(int n) {
        Random r = new Random(n);
        Board b = Board.solved(n);
        for (int i = 0; i < 2000; i++) { // every position reached by moves is solvable
            List<Integer> m = b.movable();
            b = b.slide(m.get(r.nextInt(m.size())));
            assertTrue(b.solvable());
        }
        int bad = 0;
        for (int i = 0; i < 4000; i++) if (!Board.fairShuffle(n, r).solvable()) bad++;
        assertEquals(0.5, bad / 4000.0, 0.04); // a plain shuffle fails every second time
        for (int i = 0; i < 500; i++) assertTrue(Board.shuffled(n, r).solvable());
    }

    @Test void theFamousPuzzleWithTwoSwappedTilesIsRefused() {
        Board b = Board.of(4, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 15, 14, 0);
        assertFalse(b.solvable());
        assertThrows(IllegalArgumentException.class, () -> Layers.solve(b));
        assertThrows(IllegalArgumentException.class, () -> new Optimal(Optimal.Guide.MANHATTAN).solve(b));
    }

    @ParameterizedTest @ValueSource(ints = {3, 4, 5, 6}) void layersSolveEveryBoard(int n) {
        Random r = new Random(7);
        for (int i = 0; i < 40; i++) {
            Board b = Board.shuffled(n, r);
            assertTrue(play(b, Layers.solve(b)).isSolved());
        }
    }

    @ParameterizedTest @EnumSource(Optimal.Guide.class) void allGuidesFindTheSameLength(Optimal.Guide g) {
        Random r = new Random(5);
        Board b = Board.solved(4);
        for (int i = 0; i < 16; i++) { List<Integer> m = b.movable(); b = b.slide(m.get(r.nextInt(m.size()))); }
        Optimal.Result best = new Optimal(Optimal.Guide.MANHATTAN_CONFLICT).solve(b), other = new Optimal(g).solve(b);
        assertEquals(best.length(), other.length());
        assertTrue(play(b, other.cells()).isSolved());
        assertTrue(other.nodes() >= best.nodes());
    }

    @Test void theLimitOfNodesStopsTheSearch() {
        assertEquals(null, new Optimal(Optimal.Guide.TILES, 1000).solve(Board.shuffled(4, new Random(2))));
        assertNotNull(new Optimal(Optimal.Guide.TILES, 1000).solve(Board.solved(4)));
    }

    /** With the simplest guide and without a limit this search would take hours. */
    @Test void aSearchInAnotherThreadCanBeStopped() throws Exception {
        Optimal o = new Optimal(Optimal.Guide.TILES);
        CompletableFuture<Optimal.Result> r = CompletableFuture.supplyAsync(() -> o.solve(Board.shuffled(4, new Random(2))));
        assertThrows(TimeoutException.class, () -> r.get(200, TimeUnit.MILLISECONDS));
        o.stop();
        assertNull(r.get(20, TimeUnit.SECONDS));
    }

    @Test void wrongBoardsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> Board.of(3, 1, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> Board.of(3, 1, 1, 2, 3, 4, 5, 6, 7, 0));
        assertThrows(IllegalArgumentException.class, () -> Board.solved(3).slide(0));
    }
}
