import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JFrame implements ActionListener {
    private JTextField liczba1Field, liczba2Field;
    private JLabel wynikLabel;
    private String[] kotAscii = {
            "     /\\_/\\",
            "    ( o.o )",
            "     > ^ <"
    };

    public Main() {
        // Tworzymy glowne okno programu
        setTitle("Dzielenie z kotem i wyjatkami");
        setSize(500, 330);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Tworzymy glowny panel z interfejsem
        MainPanel panel = new MainPanel();
        setContentPane(panel);
        setVisible(true);
    }

    class MainPanel extends JPanel {
        private JTextField liczba1Field, liczba2Field;
        private JLabel wynikLabel;

        public MainPanel() {
            // Uklad graficzny FlowLayout
            setLayout(new FlowLayout());

            // Pola tekstowe i etykieta wyniku
            liczba1Field = new JTextField(10);
            liczba2Field = new JTextField(10);
            wynikLabel = new JLabel("Wynik: ");

            // Przycisk do uruchomienia dzialania
            JButton obliczButton = new JButton("Oblicz");
            obliczButton.addActionListener(Main.this);

            // Dodajemy elementy do panelu
            add(new JLabel("Liczba 1:"));
            add(liczba1Field);
            add(new JLabel("Liczba 2:"));
            add(liczba2Field);
            add(obliczButton);
            add(wynikLabel);
        }

        public void paintComponent(Graphics g) {
            super.paintComponent(g);

            // Rysujemy ASCII kota w tle – tylko graficzny dodatek
            g.setFont(new Font("Monospaced", Font.PLAIN, 24));
            g.setColor(new Color(180, 180, 180, 100));
            int y = 190;
            for (int i = 0; i < kotAscii.length; i++) {
                g.drawString(kotAscii[i], 140, y);
                y += 30;
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        MainPanel panel = (MainPanel) getContentPane();

        try {
            // Przyklad 1 z wykladu – prosta operacja dzielenia
            int liczba1 = Integer.parseInt(panel.liczba1Field.getText());
            int liczba2 = Integer.parseInt(panel.liczba2Field.getText());

            // Przyklad 3 i 21 – celowo generujemy blad indeksowania
            // tylko jesli liczba1 == 999 kontrolowana sytuacja testowa
            if (liczba1 == 999) {
                int[] tablica = new int[3];
                tablica[5] = 99; // przekroczenie zakresu
            }

            // Operacja dzielenia – moze wystapic ArithmeticException dzielenie przez zero
            int wynik = liczba1 / liczba2;

            // Dodanie zabawnej logiki – jesli wynik to 13
            if (wynik == 13) {
                panel.wynikLabel.setText("Wynik: 13 – czarne koty juz czekaja");
            } else {
                panel.wynikLabel.setText("Wynik: " + wynik);
            }

        } catch (ArithmeticException ex) {
            // Przyklad 1 i 12 – obsluga bledu dzielenia przez zero
            panel.wynikLabel.setText("Blad: dzielenie przez zero!");

        } catch (ArrayIndexOutOfBoundsException ex) {
            // Przyklad 17 i 21 – obsluga bledu indeksowania tablicy
            panel.wynikLabel.setText("Blad: indeks poza tablica!");

        } catch (NumberFormatException ex) {
            // Sytuacja, gdy uzytkownik wpisze tekst zamiast liczby
            panel.wynikLabel.setText("Blad: wpisz poprawne liczby!");

        } finally {
            // Przyklad 7 – blok finally wykonuje sie zawsze
            System.out.println("Obsluga zakonczona (kot juz spi)");

            // Czyszczenie pol tekstowych po wykonaniu operacji
            panel.liczba1Field.setText("");
            panel.liczba2Field.setText("");
        }
    }

    public static void main(String[] args) {
        new Main(); // Uruchomienie programu
    }
}
