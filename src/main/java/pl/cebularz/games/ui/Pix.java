package pl.cebularz.games.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/** A picture drawn in hard pixels, without antialiasing. Windows and buttons have the four edge lines of a desktop from the nineties. */
public final class Pix {
    public static final Color TEAL = new Color(0, 128, 128), FACE = new Color(192, 192, 192), LIGHT = new Color(223, 223, 223), SHADOW = new Color(128, 128, 128),
        NAVY = new Color(0, 0, 128), RED = new Color(208, 32, 32), GREEN = new Color(46, 230, 110), GOLD = new Color(242, 178, 51);
    public static final Font UI = font("LiberationSans-Regular.ttf", 12), BOLD = font("LiberationSans-Bold.ttf", 12), SMALL = font("LiberationSans-Regular.ttf", 11),
        MONO = font("LiberationMono-Regular.ttf", 12), BIG = font("LiberationSans-Bold.ttf", 22);
    private static final Map<String, BufferedImage> ICONS = new ConcurrentHashMap<>();

    public final BufferedImage image;
    public final Graphics2D g;
    private final int ox, oy;

    public Pix(int w, int h) { this(new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)); }

    private Pix(BufferedImage image) {
        this.image = image;
        this.g = image.createGraphics();
        this.ox = 0;
        this.oy = 0;
        plain(g);
    }

    private Pix(Pix p, int x, int y, int w, int h) {
        this.image = p.image;
        this.g = (Graphics2D) p.g.create(x, y, w, h);
        this.ox = p.ox + x;
        this.oy = p.oy + y;
        plain(g);
    }

    /** A part of the picture with its own zero point, nothing can be drawn outside of it. */
    public Pix part(int x, int y, int w, int h) { return new Pix(this, x, y, w, h); }

    private static void plain(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    private static Font font(String file, float size) {
        try (InputStream in = Pix.class.getResourceAsStream("/fonts/" + file)) {
            return Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(size);
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("font " + file, e);
        }
    }

    public static BufferedImage icon(String name) {
        return ICONS.computeIfAbsent(name, n -> {
            try (InputStream in = Pix.class.getResourceAsStream("/icons/" + n + ".png")) {
                if (in == null) throw new IllegalArgumentException("no icon " + n);
                return ImageIO.read(in);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    public void rect(int x, int y, int w, int h, Color c) { g.setColor(c); g.fillRect(x, y, w, h); }

    private void edge(int x, int y, int w, int h, Color tl, Color br) {
        rect(x, y, w, 1, tl);
        rect(x, y, 1, h, tl);
        rect(x + w - 1, y, 1, h, br);
        rect(x, y + h - 1, w, 1, br);
    }

    public void raised(int x, int y, int w, int h) {
        rect(x, y, w, h, FACE);
        edge(x, y, w, h, Color.WHITE, Color.BLACK);
        edge(x + 1, y + 1, w - 2, h - 2, LIGHT, SHADOW);
    }

    public void sunken(int x, int y, int w, int h, Color fill) {
        rect(x, y, w, h, fill);
        edge(x, y, w, h, SHADOW, Color.WHITE);
        edge(x + 1, y + 1, w - 2, h - 2, Color.BLACK, LIGHT);
    }

    public void thin(int x, int y, int w, int h) { rect(x, y, w, h, FACE); edge(x, y, w, h, SHADOW, Color.WHITE); }

    public void button(int x, int y, int w, int h, String text, boolean down) {
        if (down) { rect(x, y, w, h, LIGHT); edge(x, y, w, h, Color.BLACK, Color.WHITE); edge(x + 1, y + 1, w - 2, h - 2, SHADOW, LIGHT); }
        else raised(x, y, w, h);
        int o = down ? 1 : 0;
        text(text, x + (w - width(text, UI)) / 2 + o, y + h / 2 + 4 + o, Color.BLACK, UI);
    }

    public void line(int x0, int y0, int x1, int y1, Color c) { g.setColor(c); g.drawLine(x0, y0, x1, y1); }

    /** y is the line on which the letters stand. */
    public void text(String s, int x, int y, Color c, Font f) { g.setColor(c); g.setFont(f); g.drawString(s, x, y); }
    public int width(String s, Font f) { return g.getFontMetrics(f).stringWidth(s); }
    public void icon(String name, int x, int y) { g.drawImage(icon(name), x, y, null); }

    /** Pixel art written as text, one letter for a colour. */
    public void sprite(String[] rows, int x, int y, Map<Character, Color> colours) {
        for (int j = 0; j < rows.length; j++)
            for (int i = 0; i < rows[j].length(); i++) {
                Color c = colours.get(rows[j].charAt(i));
                if (c != null) rect(x + i, y + j, 1, 1, c);
            }
    }
}
