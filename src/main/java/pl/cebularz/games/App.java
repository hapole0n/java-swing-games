package pl.cebularz.games;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import pl.cebularz.games.ui.Desktop;
import pl.cebularz.games.ui.Pix;

/** The window of the operating system: shows the small screen enlarged a whole number of times and passes on the mouse and the keys. */
public final class App extends JComponent {
    private final Desktop desktop = new Desktop(new Random());
    private final Pix screen = new Pix(Desktop.W, Desktop.H);
    private long before = System.nanoTime(), owed;

    private App() {
        setPreferredSize(new Dimension(2 * Desktop.W, 2 * Desktop.H));
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { requestFocusInWindow(); desktop.press(x(e), y(e), e.getClickCount() == 2); }
            @Override public void mouseDragged(MouseEvent e) { desktop.move(x(e), y(e)); }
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
    private int left() { return (getWidth() - zoom() * Desktop.W) / 2; }
    private int top() { return (getHeight() - zoom() * Desktop.H) / 2; }
    private int x(MouseEvent e) { return Math.floorDiv(e.getX() - left(), zoom()); }
    private int y(MouseEvent e) { return Math.floorDiv(e.getY() - top(), zoom()); }

    @Override protected void paintComponent(Graphics g) {
        desktop.paint(screen);
        g.setColor(Pix.TEAL);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.drawImage(screen.image, left(), top(), zoom() * Desktop.W, zoom() * Desktop.H, null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("desktop games");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setIconImage(Pix.icon("cebularz"));
            f.setContentPane(new App());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
