package pl.cebularz.games.bounce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalLong;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BouncerTest {
    @Test void thePredictionAgreesWithTheFlight() {
        Random r = new Random(4);
        int never = 0;
        for (int i = 0; i < 500; i++) {
            int a = 1 + r.nextInt(60), b = 1 + r.nextInt(60);
            Bouncer p = new Bouncer(a, b, r.nextInt(a + 1), r.nextInt(b + 1));
            for (int k = r.nextInt(50); k > 0; k--) p.step();
            OptionalLong t = p.untilCorner();
            long period = 2L * a * b / Bouncer.gcd(a, b);
            if (t.isEmpty()) {
                never++;
                for (long k = 0; k < period; k++) assertFalse(p.step(), a + " by " + b);
            } else {
                for (long k = 1; k < t.getAsLong(); k++) assertFalse(p.step(), a + " by " + b + " too early");
                assertTrue(p.step(), a + " by " + b + " no corner after " + t.getAsLong());
            }
        }
        assertTrue(never > 50);
    }

    @Test void coprimeSidesAlwaysMeetInACorner() {
        for (int x = 0; x <= 7; x++) for (int y = 0; y <= 9; y++) assertTrue(new Bouncer(7, 9, x, y).untilCorner().isPresent());
    }

    @Test void aSmallerWindowDoesNotShakeThePicture() {
        Bouncer p = new Bouncer(100, 100, 99, 50);
        p.resize(40, 60);
        for (int i = 0; i < 300; i++) {
            p.step();
            assertTrue(p.x() >= 0 && p.x() <= 40 && p.y() >= 0 && p.y() <= 60);
        }
        assertEquals(300, p.steps());
    }
}
