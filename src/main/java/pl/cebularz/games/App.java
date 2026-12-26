package pl.cebularz.games;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import pl.cebularz.games.ui.Desktop;
import pl.cebularz.games.ui.Pix;

/** The window of the operating system: shows the small screen enlarged a whole number of times and passes on the mouse and the keys. With --play all programs start at once and play themselves. */
public final class App extends JComponent {
    private static final int WIDE = 840, HIGH = 460; // room for all five windows side by side
    private final Desktop desktop = new Desktop(new Random());
    private Pix screen = new Pix(Desktop.W, Desktop.H);
    private long before = System.nanoTime(), owed;

    private App() {
        Rectangle room = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        boolean large = room.width >= 2 * WIDE && room.height >= 2 * HIGH + 40;
        int zoom = room.width >= 2 * Desktop.W && room.height >= 2 * Desktop.H + 40 ? 2 : 1;
        setPreferredSize(large ? new Dimension(2 * WIDE, 2 * HIGH) : new Dimension(zoom * Desktop.W, zoom * Desktop.H));
        setMinimumSize(new Dimension(Desktop.W, Desktop.H));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { requestFocusInWindow(); desktop.press(x(e), y(e), e.getClickCount() == 2); }
            @Override public void mouseDragged(MouseEvent e) { desktop.move(x(e), y(e)); }
            @Override public void mouseMoved(MouseEvent e) { desktop.hover(x(e), y(e)); }
            @Override public void mouseReleased(MouseEvent e) { desktop.release(); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addKeyListener(new KeyAdapter() { @Override public void keyTyped(KeyEvent e) { desktop.type(e.getKeyChar()); } });
        new Timer(16, e -> tick()).start();
    }

    /** Steps have a constant length. After a pause at most a quarter of a second is made up. */
    private void tick() {
        long now = System.nanoTime();
        owed = Math.min(owed + now - before, 250_000_000L);
        before = now;
        for (; owed >= 16_666_667L; owed -= 16_666_667L) desktop.step();
        repaint();
    }

    private int zoom() { return Math.max(1, Math.min(getWidth() / Desktop.W, getHeight() / Desktop.H)); }
    /** Gives the desktop all the room of the window and returns the zoom. */
    private int fit() {
        int z = zoom();
        desktop.resize(getWidth() / z, getHeight() / z);
        return z;
    }

    private int x(MouseEvent e) { return Math.floorDiv(e.getX(), zoom()); }
    private int y(MouseEvent e) { return Math.floorDiv(e.getY(), zoom()); }

    @Override protected void paintComponent(Graphics g) {
        int z = fit();
        if (screen.image.getWidth() != desktop.width() || screen.image.getHeight() != desktop.height()) screen = new Pix(desktop.width(), desktop.height());
        desktop.paint(screen);
        g.setColor(Pix.TEAL);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.drawImage(screen.image, 0, 0, z * desktop.width(), z * desktop.height(), null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("desktop games");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setIconImage(Pix.icon("cebularz"));
            App app = new App();
            f.setContentPane(app);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
            if (List.of(args).contains("--play")) { app.fit(); app.desktop.playAll(); }
        });
    }
}
