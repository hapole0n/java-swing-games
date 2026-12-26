package pl.cebularz.games.ui;

import java.awt.Color;
import java.util.Random;
import pl.cebularz.games.divide.Division;

/** Division with a cat: awake after a good result, frightened by a zero, asleep when there is nothing to do. */
public final class DivideWindow implements Program {
    private enum Mood { ASLEEP, AWAKE, AFRAID }

    private static final String[][] EXAMPLES = {{"1", "7"}, {"22", "7"}, {"100", "8"}, {"13", "0"}, {"355", "113"}, {"5", "6"}, {"1", "97"}};
    private final Buttons buttons = new Buttons();
    private final String[] field = {"", ""};
    private String result = "";
    private int active, quiet, example, typed;
    private Mood mood = Mood.ASLEEP;

    public DivideWindow(Random random) {
        example = random.nextInt(EXAMPLES.length);
        buttons.add(166, 6, 56, "Divide", this::divide);
    }

    public void divide() {
        quiet = 0;
        try {
            result = Division.of(Division.number(field[0]), Division.number(field[1])).toString();
            mood = Mood.AWAKE;
        } catch (Division.BadNumber | ArithmeticException e) {
            result = e.getMessage();
            mood = Mood.AFRAID;
        }
    }

    @Override public void step() { if (++quiet > 900) mood = Mood.ASLEEP; }

    @Override public void demo() {
        if (++typed % 14 != 0) return;
        String[] e = EXAMPLES[example];
        int k = typed / 14;
        if (k == 1) { field[0] = field[1] = result = ""; active = 0; }
        else if (k - 2 < e[0].length()) type(e[0].charAt(k - 2));
        else if (k - 2 == e[0].length()) active = 1;
        else if (k - 3 - e[0].length() < e[1].length()) type(e[1].charAt(k - 3 - e[0].length()));
        else if (k - 3 - e[0].length() == e[1].length()) divide();
        else if (k > 26) { typed = 0; example = (example + 1) % EXAMPLES.length; }
    }

    @Override public void press(int x, int y) {
        if (buttons.press(x, y)) return;
        if (y >= 6 && y < 28) active = x < 78 ? 0 : 1;
    }

    @Override public void release() { buttons.release(); }

    @Override public void type(char c) {
        quiet = 0;
        String s = field[active];
        if (c == '\n') divide();
        else if (c == '\t') active = 1 - active;
        else if (c == '\b') field[active] = s.isEmpty() ? s : s.substring(0, s.length() - 1);
        else if (c >= ' ' && c != 127 && s.length() < 60) field[active] = s + c;
    }

    @Override public void paint(Pix p) {
        for (int i = 0; i < 2; i++) {
            int x = 4 + i * 86;
            p.sunken(x, 6, 68, 22, Color.WHITE);
            Pix f = p.part(x + 3, 8, 62, 18);
            int w = f.width(field[i], Pix.MONO), o = Math.min(0, 56 - w);
            f.text(field[i], o + 1, 13, Color.BLACK, Pix.MONO);
            if (active == i && quiet / 30 % 2 == 0) f.rect(o + w + 2, 3, 1, 12, Color.BLACK);
        }
        p.text(":", 78, 21, Color.BLACK, Pix.BOLD);
        buttons.paint(p);
        p.sunken(4, 34, 218, 48, Color.WHITE);
        Pix r = p.part(8, 37, 212, 42);
        String s = result;
        for (int line = 0; line < 3 && !s.isEmpty(); line++) { // 29 letters in a line, the end of a long period is cut
            int n = Math.min(29, s.length());
            boolean more = line == 2 && s.length() > n;
            r.text(more ? s.substring(0, 26) + "..." : s.substring(0, n), 0, 11 + line * 14, mood == Mood.AFRAID ? Pix.RED : Pix.NAVY, Pix.MONO);
            s = s.substring(n);
        }
        cat(p, 96, 88);
    }

    private void cat(Pix p, int x, int y) {
        Color o = new Color(240, 146, 40);
        var g = p.g;
        g.setColor(Color.BLACK);
        g.fillPolygon(new int[]{x, x + 2, x + 12}, new int[]{y + 14, y - 2, y + 6}, 3);
        g.fillPolygon(new int[]{x + 38, x + 36, x + 26}, new int[]{y + 14, y - 2, y + 6}, 3);
        g.fillOval(x - 1, y + 3, 40, 32);
        g.setColor(o);
        g.fillPolygon(new int[]{x + 2, x + 4, x + 11}, new int[]{y + 12, y + 2, y + 7}, 3);
        g.fillPolygon(new int[]{x + 36, x + 34, x + 27}, new int[]{y + 12, y + 2, y + 7}, 3);
        g.fillOval(x + 1, y + 5, 36, 28);
        for (int e : new int[]{x + 9, x + 24}) {
            if (mood == Mood.ASLEEP) p.rect(e, y + 18, 6, 1, Color.BLACK);
            else {
                p.rect(e, y + (mood == Mood.AFRAID ? 12 : 14), 6, mood == Mood.AFRAID ? 9 : 6, Color.WHITE);
                p.rect(e + 2, y + 16, 2, 3, Color.BLACK);
            }
        }
        p.rect(x + 17, y + 22, 5, 3, new Color(240, 130, 150));
        if (mood == Mood.AFRAID) { p.rect(x + 16, y + 27, 7, 5, Color.BLACK); } else { p.rect(x + 14, y + 27, 5, 1, Color.BLACK); p.rect(x + 20, y + 27, 5, 1, Color.BLACK); }
        for (int i = 0; i < 2; i++) { p.rect(x - 8, y + 21 + i * 4, 10, 1, Color.BLACK); p.rect(x + 36, y + 21 + i * 4, 10, 1, Color.BLACK); }
        if (mood == Mood.ASLEEP) { p.text("z", x + 50, y + 8 - quiet / 40 % 3, Color.BLACK, Pix.BOLD); p.text("z", x + 58, y + 1 - quiet / 40 % 3, Color.BLACK, Pix.SMALL); }
    }

    @Override public String status() {
        if (mood == Mood.AFRAID) return "the cat is frightened";
        if (mood == Mood.ASLEEP) return "the cat sleeps";
        return result.isEmpty() ? "two whole numbers, then Enter" : result.contains("(") ? "digits in brackets repeat for ever" : "no digits after these";
    }
    @Override public String title() { return "divide"; }
    @Override public String icon() { return "question"; }
    @Override public int width() { return 226; }
    @Override public int height() { return 128; }
    public String result() { return result; }
}
