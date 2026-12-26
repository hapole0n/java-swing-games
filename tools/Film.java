import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;
import pl.cebularz.games.ui.Desktop;
import pl.cebularz.games.ui.Pix;

/** Films the real program without a display: java -cp target/classes tools/Film.java FOLDER FRAMES STEPS SEED PROGRAM:X:Y ... */
class Film {
    public static void main(String[] a) throws Exception {
        File dir = new File(a[0]);
        dir.mkdirs();
        int frames = Integer.parseInt(a[1]), steps = Integer.parseInt(a[2]);
        Desktop d = new Desktop(new Random(Long.parseLong(a[3])));
        d.setClock("12:26");
        for (int i = 4; i < a.length; i++) {
            String[] p = a[i].split(":");
            d.open(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), true);
        }
        Pix screen = new Pix(Desktop.W, Desktop.H);
        for (int f = 0; f < frames; f++) {
            for (int s = 0; s < steps; s++) d.step();
            d.paint(screen);
            ImageIO.write(screen.image, "png", new File(dir, "%04d.png".formatted(f)));
        }
    }
}
