package pl.cebularz.games.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import pl.cebularz.games.bounce.Bouncer;

class BounceWindowTest {
    /** Pixels of the drawn way, without the picture of the cebularz, which has brown places too. */
    private static int way(BounceWindow w, Pix p) {
        w.paint(p);
        Bouncer b = w.bouncer();
        int n = 0, wide = b.rangeX() + 32, high = b.rangeY() + 32;
        int[] a = p.image.getRGB(4, 4, wide, high, null, 0, wide);
        for (int i = 0; i < a.length; i++) {
            int x = i % wide - b.x(), y = i / wide - b.y();
            if ((a[i] & 0xffffff) == 0x966014 && !(x >= 0 && x < 32 && y >= 0 && y < 32)) n++;
        }
        return n;
    }

    @Test void theWayIsHiddenWhileTheCornerFlashesAndNeverFillsTheRoom() {
        for (int seed = 0; seed < 2; seed++) {
            BounceWindow w = new BounceWindow(new Random(seed));
            Pix p = new Pix(w.width(), w.height());
            int flashes = 0, ways = 0;
            for (int i = 0; i < 2400; i++) {
                w.demo();
                w.step();
                int n = way(w, p), room = w.bouncer().rangeX() * w.bouncer().rangeY();
                if (w.flashing()) { flashes++; assertEquals(0, n, "a way during the flash, step " + i); }
                else {
                    if (n > 0) ways++;
                    assertTrue(n < room / 6, "a grid instead of a way, step " + i);
                    List<int[]> turns = w.bouncer().path(BounceWindow.TURNS);
                    int[] end = turns.getLast();
                    assertTrue(end[0] % w.bouncer().rangeX() == 0 && end[1] % w.bouncer().rangeY() == 0, "the way ends before the corner, step " + i);
                }
            }
            assertTrue(w.sawCorner());
            assertTrue(flashes >= 39 && ways > 1500, flashes + " steps with light, " + ways + " with a way");
        }
    }

    /** A person may ask for the way in any room, also when the corner is ten thousand steps away or never comes. */
    @Test void aLongWayIsShownOnlyAsFarAsItCanBeRead() {
        int far = 0;
        for (int seed = 0; seed < 40; seed++) {
            BounceWindow w = new BounceWindow(new Random(seed));
            Pix p = new Pix(w.width(), w.height());
            w.press(20, 150); // Size: another room
            assertEquals(0, way(w, p));
            w.press(120, 150); // Path
            if (w.bouncer().untilCorner().orElse(Long.MAX_VALUE) > 5000) far++;
            int n = way(w, p);
            assertTrue(n > 0 && n < w.bouncer().rangeX() * w.bouncer().rangeY() / 6, "seed " + seed + ", " + n + " pixels");
            assertFalse(w.flashing());
        }
        assertTrue(far > 5, "only " + far + " long ways");
    }
}
