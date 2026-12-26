package pl.cebularz.games.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import pl.cebularz.games.fifteen.Board;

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

    private static final int START_X = 30, ALL_PLAY = 5 * 22 + 11 + 22, CLOSE_ALL = ALL_PLAY + 22;

    /** Opens the start menu and presses the item that lies this many pixels under the first line of the menu. */
    private static void menu(Desktop d, int below) {
        int bar = d.height() - Desktop.BAR;
        d.press(START_X, bar + 15, false);
        d.release();
        d.press(START_X, bar - 8 * 22 - 3 + below, false);
        d.release();
    }

    @Test void theStartMenuLetsAllFivePlayAndClosesThem() {
        Desktop d = new Desktop(new Random(3));
        menu(d, ALL_PLAY);
        for (int i = 0; i < 100; i++) d.step();
        assertEquals(5, d.windows());
        assertTrue(d.topPlaysItself());
        menu(d, CLOSE_ALL);
        assertEquals(0, d.windows());
        menu(d, 11);
        assertInstanceOf(FifteenWindow.class, d.top());
        assertFalse(d.topPlaysItself());
    }

    @Test void onALargeScreenNoWindowCoversAnother() {
        Desktop d = new Desktop(new Random(3));
        d.resize(840, 460);
        d.playAll();
        for (int i = 0; i < 120; i++) d.step();
        List<Rectangle> r = d.places();
        assertEquals(6, r.size());
        Rectangle free = new Rectangle(72, 0, 768, 460 - Desktop.BAR);
        for (int i = 0; i < 6; i++) {
            assertTrue(free.contains(r.get(i)), "window " + i + " " + r.get(i));
            for (int k = 0; k < i; k++) assertFalse(r.get(i).intersects(r.get(k)), i + " covers " + k);
        }
    }

    @Test void theArrowInTheTitleBarStartsAndStopsTheComputer() {
        Desktop d = new Desktop(new Random(2));
        MemoryWindow m = assertInstanceOf(MemoryWindow.class, d.open(1, 100, 10, false));
        for (int i = 0; i < 600; i++) d.step();
        assertEquals(0, m.game().turns());
        int arrow = 100 + m.width() + 8 - 30;
        d.press(arrow, 20, false);
        assertTrue(d.topPlaysItself());
        for (int i = 0; i < 600; i++) d.step();
        long turns = m.game().turns();
        assertTrue(turns > 3);
        d.press(arrow, 20, false);
        assertFalse(d.topPlaysItself());
        for (int i = 0; i < 600; i++) d.step();
        assertEquals(turns, m.game().turns());
    }

    @Test void theTaskBarBringsAWindowToTheTop() {
        Desktop d = new Desktop(new Random(2));
        Program first = d.open(0, 100, 10, false);
        Program second = d.open(1, 120, 30, false);
        assertEquals(second, d.top());
        d.press(80, Desktop.H - 10, false);
        assertEquals(first, d.top());
    }

    @Test void manyWindowsLeaveTheClockFree() {
        Desktop d = new Desktop(new Random(2));
        d.setClock("12:26");
        Pix p = new Pix(Desktop.W, Desktop.H);
        d.paint(p);
        int[] before = p.image.getRGB(Desktop.W - 56, Desktop.H - 26, 56, 26, null, 0, 56);
        for (int i = 0; i < 12; i++) d.open(i % 5, 100, 10, false);
        d.paint(p);
        assertArrayEquals(before, p.image.getRGB(Desktop.W - 56, Desktop.H - 26, 56, 26, null, 0, 56));
    }

    @Test void aSmallerScreenBringsTheWindowsBack() {
        Desktop d = new Desktop(new Random(2));
        d.resize(1200, 800);
        d.open(3, 1100, 700, false);
        d.resize(100, 100);
        assertEquals(Desktop.W, d.width());
        assertEquals(Desktop.H, d.height());
        assertTrue(d.places().getFirst().intersects(new Rectangle(0, 0, Desktop.W, Desktop.H - Desktop.BAR)));
    }

    @Test void theOtherWindowsGoOnWhileAHintIsCalculatedAndClosingStopsIt() {
        List<Runnable> later = new ArrayList<>();
        Desktop d = new Desktop(new Random(4), later::add);
        FifteenWindow f = assertInstanceOf(FifteenWindow.class, d.open(0, 100, 150, false));
        RunnerWindow r = assertInstanceOf(RunnerWindow.class, d.open(3, 300, 0, true));
        d.press(100 + 4 + 200, 150 + 22 + 103, false); // Hint
        d.release();
        assertEquals(1, later.size());
        for (int i = 0; i < 600; i++) d.step();
        assertTrue(f.looking());
        assertEquals(600, r.game().steps());
        assertFalse(r.game().over());
        d.press(100 + f.width() + 8 - 10, 150 + 10, false); // the cross
        assertEquals(1, d.windows());
        assertFalse(f.looking());

        FifteenWindow g = assertInstanceOf(FifteenWindow.class, d.open(0, 100, 150, false));
        g.hint();
        assertTrue(g.looking());
        d.closeAll();
        assertFalse(g.looking());
    }

    @Test void theRedSquareAndAClickEndTheSolutionOfTheComputer() {
        for (boolean square : new boolean[]{true, false}) {
            Desktop d = new Desktop(new Random(3));
            FifteenWindow f = assertInstanceOf(FifteenWindow.class, d.open(0, 100, 10, true));
            for (int i = 0; i < 60; i++) d.step();
            assertTrue(d.topPlaysItself());
            if (square) d.press(100 + f.width() + 8 - 30, 20, false); else d.press(130, 80, false);
            d.release();
            assertFalse(d.topPlaysItself());
            for (int i = 0; i < 6; i++) d.step(); // the tile that is on its way arrives
            Board b = f.board();
            for (int i = 0; i < 1000; i++) d.step();
            assertEquals(b, f.board());
        }
    }
}
