import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.RenderingHints;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// Klasa glownego okna gry Ukladanka 4x4 (mozna zmienic rozmiar na 5x5, 6x6)
// dziedziczy po JFrame, obsluguje przyciski poprzez implementacje ActionListener
public class Ukladanka_kolo_naukowe_PRIVE extends JFrame implements ActionListener {
    // --- Pola klasy ---
    private int ROZMIAR;                      // aktualny rozmiar planszy NxN
    private BufferedImage obraz;             // odczytany obraz do podzialu na kafelki
    private int szerKaf, wysKaf;             // szerokosc i wysokosc jednego kafelka
    private List<BufferedImage> pola;        // aktualna kolejnosc kafelkow (z null jako puste)
    private List<BufferedImage> kopia;       // wzorcowa lista kafelkow w prawidlowym porzadku
    private JButton[] guziki;                // tablica przyciskow odpowiadajacych kafelkom
    private int pusteIndex;                  // indeks aktualnie pustego pola w tablicy

    private JButton btnSprawdz;              // przycisk „Sprawdz!” (pokazuje wzor podczas trzymania)
    private JButton btnCheat;                // przycisk „Cheat!” (pokazuje wzor na stale)
    private JButton btn4x4, btn5x5, btn6x6;   // przyciski wyboru trybu: 4x4, 5x5, 6x6
    private JPanel panelGry;                 // panel trzymajacy siatke kafelkow
    private List<BufferedImage> backupPola;  // backup kafelkow potrzebny do przywrocenia po Sprawdz
    private int backupPusteIndex;            // backup indeksu pustego pola

    // --- Konstruktor ---
    public Ukladanka_kolo_naukowe_PRIVE(String sciezkaObrazu) {
        // Wczytanie obrazu z pliku
        try {
            obraz = ImageIO.read(new File(sciezkaObrazu));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Nie mozna wczytac obrazu: " + e.getMessage());
            System.exit(1); // koniec, jezeli obraz nie zostanie zaladowany
        }
        // Jezeli obraz przekracza 800x800, przeskaluj go proporcjonalnie z wysokiej jakosci interpolacja
        if (obraz.getWidth() > 800 || obraz.getHeight() > 800) {
            double ratio = Math.min(800.0/obraz.getWidth(), 800.0/obraz.getHeight());
            int nw = (int)(obraz.getWidth() * ratio);
            int nh = (int)(obraz.getHeight() * ratio);
            BufferedImage tmp = new BufferedImage(nw, nh, obraz.getType());
            Graphics2D g2 = tmp.createGraphics();
            // ustawienie wysokiej jakosci
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.drawImage(obraz, 0, 0, nw, nh, null);
            g2.dispose();
            obraz = tmp;
        }

        // Ustawienia ramki: tytul, layout, domyslne zamkniecie
        setTitle("Ukladanka zbierz kolo naukowe PRIVE :)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- Panel gorny: wybor trybu rozmiaru planszy ---
        JPanel panelGora = new JPanel(new FlowLayout());
        btn4x4 = new JButton("4x4");  // przycisk rozmiaru 4x4
        btn5x5 = new JButton("5x5");  // przycisk rozmiaru 5x5
        btn6x6 = new JButton("6x6");  // przycisk rozmiaru 6x6
        styleTryb(btn4x4);
        styleTryb(btn5x5);
        styleTryb(btn6x6);
        panelGora.add(btn4x4);
        panelGora.add(btn5x5);
        panelGora.add(btn6x6);
        add(panelGora, BorderLayout.NORTH);

        // --- Panel srodkowy: plansza kafelkow ---
        panelGry = new JPanel();
        add(panelGry, BorderLayout.CENTER);

        // --- Panel dolny: przyciski Sprawdz i Cheat ---
        JPanel panelDol = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        btnSprawdz = new JButton("Sprawdz!"); // pokazuje wzor tylko podczas trzymania
        btnCheat   = new JButton("Cheat!");   // na stale pokazuje wzor
        styleFunkcja(btnSprawdz);
        styleFunkcja(btnCheat);
        panelDol.add(btnSprawdz);
        panelDol.add(btnCheat);
        add(panelDol, BorderLayout.SOUTH);

        // --- Rejestracja sluchaczy zdarzen ---
        btn4x4.addActionListener(this);
        btn5x5.addActionListener(this);
        btn6x6.addActionListener(this);
        btnCheat.addActionListener(this);
        btnSprawdz.addMouseListener(new CheckAdapter());

        // Uruchomienie gry w domyslnym trybie 4x4
        przygotujGre(4);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- Obsluga zdarzen ActionListener (klik na przyciski) ---
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btn4x4) przygotujGre(4);
        else if (src == btn5x5) przygotujGre(5);
        else if (src == btn6x6) przygotujGre(6);
        else if (src == btnCheat) {
            pokazWzor(); aktualizujGuziki();
        }
    }

    // --- Adapter do przycisku Sprawdz! ---
    private class CheckAdapter extends MouseAdapter {
        public void mousePressed(MouseEvent e) {
            backupPola = new ArrayList<>(pola);
            backupPusteIndex = pusteIndex;
            pokazWzor(); aktualizujGuziki();
        }
        public void mouseReleased(MouseEvent e) {
            pola = backupPola; pusteIndex = backupPusteIndex;
            aktualizujGuziki();
        }
    }

    // --- Adapter do klikniecia w kafelki ---
    private class TileAdapter extends MouseAdapter {
        private final int idx;
        TileAdapter(int idx) { this.idx = idx; }
        public void mouseClicked(MouseEvent e) {
            if (czyObok(idx, pusteIndex)) {
                Collections.swap(pola, idx, pusteIndex);
                pusteIndex = idx; aktualizujGuziki();
            }
        }
    }

    // --- Przygotowanie nowej gry o podanym rozmiarze ---
    private void przygotujGre(int rozmiar) {
        ROZMIAR = rozmiar;
        szerKaf = obraz.getWidth() / ROZMIAR;
        wysKaf  = obraz.getHeight() / ROZMIAR;

        kopia = new ArrayList<>();
        for (int y = 0; y < ROZMIAR; y++) {
            for (int x = 0; x < ROZMIAR; x++) {
                kopia.add(obraz.getSubimage(x*szerKaf, y*wysKaf, szerKaf, wysKaf));
            }
        }
        kopia.set(kopia.size()-1, null);

        pola = new ArrayList<>(kopia);
        Collections.shuffle(pola);
        pusteIndex = pola.indexOf(null);

        panelGry.removeAll();
        panelGry.setLayout(new GridLayout(ROZMIAR, ROZMIAR, 2, 2));
        guziki = new JButton[ROZMIAR * ROZMIAR];
        for (int i = 0; i < guziki.length; i++) {
            guziki[i] = new JButton();
            guziki[i].setPreferredSize(new Dimension(szerKaf, wysKaf));
            guziki[i].setBorder(BorderFactory.createLineBorder(
                    pola.get(i)==null?Color.RED:Color.GRAY,2));
            guziki[i].setOpaque(true);
            guziki[i].setBackground(
                    pola.get(i)==null?new Color(255,240,240):new Color(240,240,255)
            );
            guziki[i].addMouseListener(new TileAdapter(i));
            panelGry.add(guziki[i]);
        }
        aktualizujGuziki(); pack();
    }

    private void pokazWzor() { pola=new ArrayList<>(kopia); pusteIndex=pola.size()-1; }
    private void aktualizujGuziki() {
        for (int i=0;i<guziki.length;i++){
            if (pola.get(i)!=null){
                guziki[i].setIcon(new ImageIcon(pola.get(i))); guziki[i].setText("");
            } else { guziki[i].setIcon(null); guziki[i].setText("*"); }
        }
    }
    private boolean czyObok(int idx,int pusty){
        if(idx==pusty-ROZMIAR||idx==pusty+ROZMIAR)return true;
        if(idx==pusty-1&&pusty%ROZMIAR!=0)return true;
        if(idx==pusty+1&&idx%ROZMIAR!=0)return true;
        return false;
    }
    private void styleTryb(JButton b){ b.setFont(new Font("Comic Sans MS",Font.BOLD,16)); b.setBackground(new Color(255,230,180)); b.setForeground(new Color(80,30,120)); b.setOpaque(true); b.setBorder(BorderFactory.createDashedBorder(Color.MAGENTA,5,5)); }
    private void styleFunkcja(JButton b){ b.setFont(new Font("Comic Sans MS",Font.BOLD,18)); b.setBackground(new Color(200,255,200)); b.setForeground(new Color(10,100,10)); b.setOpaque(true); b.setBorder(BorderFactory.createLineBorder(Color.GREEN.darker(),3)); }

    // Metoda main uruchamia GUI w EDT
    public static void main(String[]args){ SwingUtilities.invokeLater(() -> new Ukladanka_kolo_naukowe_PRIVE("src/zdj/kolo.jpg")); }
}
