package pl.cebularz.games.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Everything here runs without a display. */
class DesktopTest {
    private static int colours(Pix p, int x, int y, int w, int h) {
        Set<Integer> s = new HashSet<>();
        for (int i = x; i < x + w; i++) for (int j = y; j < y + h; j++) s.add(p.image.getRGB(i, j));
        return s.size();
    }

    @Test void aDoubleClickOpensAWindowAndTheCrossClosesIt() {
        Desktop d = new Desktop(new Random(1));
        Pix p = new Pix(Desktop.W, Desktop.H);
        d.paint(p);
        assertEquals(0x008080, p.image.getRGB(300, 200) & 0xffffff);
        d.press(38, 20, true);
        assertEquals(1, d.windows());
        d.paint(p);
        assertNotEquals(0x008080, p.image.getRGB(200, 120) & 0xffffff);
        d.press(96 + new FifteenWindow(new Random()).width() + 8 - 10, 14 + 10, false);
        assertEquals(0, d.windows());
    }

    @Test void aWindowMovesWithTheMouse() {
        Desktop d = new Desktop(new Random(1));
        d.open(2, 100, 50, false);
        d.press(150, 60, false);
        d.move(250, 160);
        d.release();
        Pix p = new Pix(Desktop.W, Desktop.H);
        d.paint(p);
        assertEquals(0x008080, p.image.getRGB(102, 52) & 0xffffff);
        assertEquals(0x000080, p.image.getRGB(330, 158) & 0xffffff);
    }

    @Test void everyProgramPlaysItselfForAMinute() {
        for (int i = 0; i < 5; i++) {
            Desktop d = new Desktop(new Random(i));
            Program g = d.open(i, 100, 10, true);
            Pix p = new Pix(Desktop.W, Desktop.H);
            for (int k = 0; k < 3600; k++) { d.step(); if (k % 60 == 0) d.paint(p); }
            assertTrue(colours(p, 104, 32, g.width(), g.height()) >= 4, g.title());
            assertTrue(!g.status().isEmpty(), g.title());
        }
    }

    @Test void theDividerIsTypedLikeOnAKeyboard() {
        Desktop d = new Desktop(new Random(1));
        DivideWindow w = assertInstanceOf(DivideWindow.class, d.open(4, 100, 10, false));
        for (char c : "1x\b\t7\n".toCharArray()) d.type(c);
        assertEquals("0.(142857)", w.result());
        for (char c : "\b0\n".toCharArray()) d.type(c);
        assertEquals("division by zero", w.result());
    }
}
