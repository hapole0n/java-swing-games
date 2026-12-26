package pl.cebularz.games.runner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class RunnerTest {
    @Test void aCatThatNeverJumpsHitsTheFirstBox() {
        Runner r = new Runner(new Random(1));
        while (!r.over()) r.step(300);
        assertEquals(0, r.jumped());
        long steps = r.steps();
        r.step(300);
        assertEquals(steps, r.steps());
    }

    @Test void theSimplePlayerRunsForTenMinutes() {
        for (int seed = 0; seed < 5; seed++) {
            Runner r = new Runner(new Random(seed));
            for (int i = 0; i < 36_000 && !r.over(); i++) { if (r.shouldJump()) r.jump(); r.step(300); }
            assertFalse(r.over(), "seed " + seed + " after " + r.jumped() + " boxes");
            assertTrue(r.jumped() > 300);
        }
    }

    @Test void theJumpLastsAsLongAsCalculated() {
        Runner r = new Runner(new Random(1));
        r.jump();
        int n = 0;
        do { r.step(100_000); n++; } while (r.height() > 0);
        assertEquals(Math.ceil(Runner.airTime()), n);
    }
}
