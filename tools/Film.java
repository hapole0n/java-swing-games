import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;
import pl.cebularz.games.ui.Desktop;
import pl.cebularz.games.ui.Pix;

/**
 * Films the real program without a display: java -cp target/classes tools/Film.java FOLDER FRAMES STEPS SEED WHAT ...
 * PROGRAM:X:Y opens a program that plays itself, PROGRAM:X:Y:person one that waits for a person. 840x460 sets the size of the screen. skip=600 lets 600 steps pass before the film.
 * STEP@click:X:Y, STEP@double:X:Y and STEP@type:TEXT are a person: the mouse goes there and presses. A film shows the pointer
 * only when there is such a person, because in the real program the operating system draws it.
 * The program looks for a hint in another thread, which takes a different time on every computer. In a film the answer always comes
 * after THINKING steps, so the same words give the same film.
 */
class Film {
    private record Act(int step, String what, int x, int y, String text) { }

    private static final int WAY = 45; // steps that the mouse needs from one place to the next
    private static final int THINKING = 90;
    private static final String[] POINTER = {
        "K...........", "KK..........", "KWK.........", "KWWK........", "KWWWK.......", "KWWWWK......", "KWWWWWK.....", "KWWWWWWK....", "KWWWWWWWK...",
        "KWWWWWWWWK..", "KWWWWWKKKKK.", "KWWKWWK.....", "KWK.KWWK....", "KK..KWWK....", "K....KWWK...", ".....KWWK...", "......KK...."};

    public static void main(String[] a) throws Exception {
        File dir = new File(a[0]);
        dir.mkdirs();
        int frames = Integer.parseInt(a[1]), steps = Integer.parseInt(a[2]), skip = 0;
        List<Runnable> asked = new ArrayList<>();
        Desktop d = new Desktop(new Random(Long.parseLong(a[3])), asked::add);
        int thinking = 0;
        d.setClock("12:26");
        List<Act> acts = new ArrayList<>();
        for (int i = 4; i < a.length; i++) {
            String s = a[i];
            if (s.matches("\\d+x\\d+")) d.resize(Integer.parseInt(s.split("x")[0]), Integer.parseInt(s.split("x")[1]));
            else if (s.startsWith("skip=")) skip = Integer.parseInt(s.substring(5));
            else if (s.contains("@")) {
                String[] p = s.split("[@:]", 4);
                boolean text = p[1].equals("type");
                acts.add(new Act(Integer.parseInt(p[0]), p[1], text ? -1 : Integer.parseInt(p[2]), text ? -1 : Integer.parseInt(p[3]), text ? p[2] : ""));
            } else {
                String[] p = s.split(":");
                d.open(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), p.length == 3);
            }
        }
        Pix screen = new Pix(d.width(), d.height());
        double mx = d.width() * .5, my = d.height() * .6, fromX = mx, fromY = my;
        boolean mouse = acts.stream().anyMatch(q -> q.x >= 0);
        for (int t = 0, f = 0; f < frames; t++) {
            int now = t;
            for (Act q : acts) {
                if (q.x >= 0 && t >= q.step - WAY && t <= q.step) {
                    if (t == q.step - WAY) { fromX = mx; fromY = my; }
                    double k = (t - q.step + WAY) / (double) WAY, e = k * k * (3 - 2 * k);
                    mx = fromX + (q.x - fromX) * e;
                    my = fromY + (q.y - fromY) * e;
                    d.hover((int) mx, (int) my);
                }
                if (t == q.step + 9 && q.x >= 0) d.release();
                if (t != q.step) continue;
                if (q.x >= 0) d.press(q.x, q.y, q.what.equals("double"));
                else for (char c : q.text.replace("ENTER", "\n").replace("TAB", "\t").toCharArray()) d.type(c);
            }
            if (!asked.isEmpty() && ++thinking > THINKING) { asked.removeFirst().run(); thinking = 0; }
            d.step();
            if (now < skip || (now - skip) % steps != 0) continue;
            d.paint(screen);
            if (mouse) screen.sprite(POINTER, (int) mx, (int) my, Map.of('K', Color.BLACK, 'W', Color.WHITE));
            ImageIO.write(screen.image, "png", new File(dir, "%04d.png".formatted(f++)));
        }
    }
}
