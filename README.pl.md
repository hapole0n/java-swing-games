[English](README.md) | **Polski**

![Pulpit filmowany przez 18 sekund: układanka układa się sama, kot przeskakuje pudełka, bot znajduje pary ikon, cebularz leci do rogu, kot dzieli](docs/assets/banner.gif)

[![CI](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml/badge.svg)](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml)
[![Licencja: MIT](https://img.shields.io/badge/licencja-MIT-000080)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-008080)](https://openjdk.org/projects/jdk/21/)

# Gry na pulpicie

W maju i czerwcu 2025 na zajęcia z Javy napisałem kilka małych programów w Swingu. Półtora roku później zajrzałem do nich jeszcze raz i okazało się, że połowy wylosowanych układanek w ogóle nie dało się ułożyć (50,1 % z 200 000 plansz). Napisałem więc całą piątkę od nowa, na jednym małym pulpicie, i każdemu programowi dodałem gracza. Film u góry pokazuje prawdziwy program w normalnym tempie, gier nikt nie dotyka.

```sh
mvn -q package
java -jar target/desktop-games.jar --play
```

Potrzebne są JDK 21 i Maven, innych bibliotek nie ma. Z opcją `--play` wszystkie pięć programów startuje od razu i gra samo. Bez niej pulpit jest pusty: program otwiera się podwójnym kliknięciem ikony, strzałka na pasku tytułu oddaje grę komputerowi, a kliknięcie w okno zwraca ją graczowi.

## Fifteen, układanka

<img src="docs/assets/fifteen.gif" width="672" alt="Dwie podpowiedzi, każda po krótkim szukaniu, potem program układa planszę 4 na 4 w 81 ruchach i 5 na 5 w 175 ruchach">

**Dlaczego połowa układanek nie miała rozwiązania.** Stary program mieszał kafelki przez `Collections.shuffle`. Ruch w lewo lub w prawo nie zmienia kolejności kafelków, a ruch w górę lub w dół przenosi jeden kafelek nad n - 1 innymi. Dlatego na planszy 4 x 4 liczba inwersji (par w złej kolejności) powiększona o numer wiersza z dziurą zawsze zachowuje parzystość. Zwykłe tasowanie trafia w dobrą parzystość tylko w połowie przypadków. Nowy program tasuje tak samo, a gdy parzystość się nie zgadza, zamienia raz dwa kafelki. Każde rozwiązywalne ustawienie jest nadal tak samo prawdopodobne.

Test przechodzi przez wszystkie 181 440 ustawień układanki 3 x 3 i sprawdza, że najtrudniejsze wymaga 31 ruchów, czyli tyle, ile podaje literatura.

**Jak daleko sięga przeszukiwanie.** `Hint` szuka najkrótszego rozwiązania algorytmem IDA*. Potrzebuje do tego oszacowania, które nigdy nie jest za duże. Trzy oszacowania na tych samych planszach:

![Liczba sprawdzonych ustawień w zależności od długości rozwiązania, skala logarytmiczna](docs/assets/search.png)

| Oszacowanie, 3 x 3, 300 losowych plansz | Średnia liczba ustawień |
|---|---|
| kafelki nie na swoim miejscu | 86 589 |
| odległość Manhattan | 2 063 |
| odległość Manhattan i konflikty w linii | 1 004 |

Konflikt w linii to dwa kafelki we własnym wierszu, ale w złej kolejności. Jeden musi zejść z drogi i wrócić, co kosztuje dwa dodatkowe ruchy. Na losowej planszy 4 x 4 nawet z najlepszym oszacowaniem liczenie może trwać za długo, więc po dwóch milionach ustawień podpowiedź daje drugi algorytm, ten sam, który działa pod przyciskiem `Solve`. Układa on linia po linii, tak jak człowiek, na planszy 4 x 4 potrzebuje średnio 85 ruchów i odpowiada w kilka milisekund.

Szukanie działa we własnym wątku, więc pozostałe gry toczą się dalej, a drugie kliknięcie albo ruch je przerywa. Na filmie odpowiedź przychodzi zawsze po 1,5 sekundy. W programie trwa to tyle, ile potrzebuje komputer.

## Bouncer, lot do rogu

<img src="docs/assets/bouncer.gif" width="672" alt="Cebularz leci po narysowanej linii i trafia w róg, gdy licznik dochodzi do zera">

Cebularz odbija się od krawędzi, a każdy czeka, aż trafi dokładnie w róg. Program wie, kiedy to nastąpi: podaje liczbę kroków i rysuje drogę, najwyżej 40 kolejnych odbić. Po rozwinięciu ta droga jest linią prostą, która spotyka krawędź w każdej wielokrotności wolnej szerokości `a` i wolnej wysokości `b`. Róg to taki krok `t`, że `t = p (mod a)` i `t = q (mod b)`, a to jest chińskie twierdzenie o resztach. Rozwiązanie istnieje tylko wtedy, gdy `p - q` dzieli się przez `nwd(a, b)`. W niektórych oknach obrazek nigdy więc do rogu nie doleci i program o tym informuje. Test porównuje 500 przewidywań z prawdziwym lotem.

Gdy gra komputer, wybiera okna, w których róg wypada w ciągu 1500 kroków. Inaczej można by czekać kilka minut.

## Runner, biegnący kot

<img src="docs/assets/runner.gif" width="672" alt="Kot biegnie i przeskakuje pudełka różnej wielkości">

Skok to kliknięcie albo dowolny klawisz. Gra liczy stałe kroki czasu, więc na każdym komputerze jest tak samo szybka. Bot skacze wtedy, gdy najwyższy punkt skoku wypadnie nad pudełkiem. Przebiegł bez błędu 50 gier po 60 minut, średnio 3844 pudełka w każdej.

## Memory, pary

<img src="docs/assets/memory.gif" width="672" alt="Bot odkrywa karty i znajduje dwanaście par">

Dwanaście par ikon. Bot niczego nie zapomina i potrzebuje średnio 18,85 ruchu (50 000 gier).

## Divide, dzielenie

<img src="docs/assets/divide.gif" width="672" alt="22 : 7 = 3.(142857), potem 100 : 8, potem dzielenie przez zero, które straszy kota">

Dokładny wynik dzielenia liczb całkowitych z okresem w nawiasie: 1 : 7 = 0.(142857). Zera kot się boi.

## Co nie działało i co zmieniłem

| Wcześniej | Teraz |
|---|---|
| 2025: połowa układanek nie miała rozwiązania | parzystość jest sprawdzana, każdą planszę da się ułożyć |
| 2025: po zmniejszeniu okna obrazek drżał przy krawędzi, bo zawracał w każdej klatce | położenie jest najpierw ograniczane, pilnuje tego test |
| 2025: animacja w osobnym wątku zmieniała obraz w trakcie rysowania | jeden zegar, stałe kroki, rysowanie tylko w wątku Swinga |
| 2025: 7 : 2 dawało 3, a wyniki powyżej dwóch miliardów były błędne | dokładne wyniki dowolnej długości, razem z okresem |
| 2025: cudze obrazki i cudza melodia | własne ikony, bez dźwięku |
| 2025: ścieżki w rodzaju `src/zdj/kolo.jpg`, program działał tylko z edytora | wszystko jest w jednym pliku jar |
| 1.0.0: boty grały tylko na filmach, a przycisk Start nic nie robił | jest menu Start i strzałka na każdym pasku tytułu |
| 1.0.0: przycisk szóstego okna na pasku zadań wchodził pod zegar | przyciski dzielą się miejscem, test sprawdza dwanaście okien |
| 1.0.0: trudna podpowiedź zatrzymywała wszystkie okna, dopóki się nie znalazła | szukanie działa we własnym wątku i można je przerwać |
| 1.0.0: białych numerów na jasnych kafelkach nie dało się odczytać | każdy numer ma pod sobą ciemne pole |

Dwa stare programy używały obrazków znanej postaci i memów, dlatego ich nie publikuję. Układanka i dzielenie są w folderze [coursework](coursework) w niezmienionej postaci.

## Liczby, testy, paczki

```sh
java -cp target/classes tools/Measure.java results.json   # wszystkie liczby z tej strony, kilka minut
python tools/make_assets.py                               # wszystkie obrazki (numpy, pillow, matplotlib, gifsicle)
tools/package.sh                                          # folder z własną małą Javą, na Linuksie 82 MB
```

Wyniki są zapisane w [results.json](results.json). 62 testy działają bez ekranu. Kamera `tools/Film.java` też go nie potrzebuje: porusza myszą, którą sama rysuje, i zapisuje obraz programu. CI otwiera również prawdziwe okno i buduje paczki na Linuksie, Windowsie i macOS. Nie są one podpisane.

```
src/main/java/pl/cebularz/games/
  fifteen/  memory/  bounce/  runner/  divide/   zasady, algorytmy i boty, bez grafiki
  ui/       rysowanie ostrych pikseli, okna, menu Start, pulpit
  App.java  jedyna klasa, która zna Swinga
src/test/   62 testy
tools/      pomiary, kamera, obrazki z tej strony, paczki
coursework/ dwa programy z 2025 roku
```

## Ograniczenia

- Pulpit powiększa się tylko całkowitą liczbę razy. Na małym ekranie ma 640 na 400 pikseli i okna zachodzą na siebie.
- Wyniki nie są zapisywane.
- Podpowiedź należy do najkrótszego rozwiązania tylko wtedy, gdy przeszukiwanie skończy się przed dwoma milionami ustawień.

Przedmiot: programowanie w Javie, studia pierwszego stopnia, Politechnika Lubelska, wiosna 2025. Pliki z `coursework/` trafiły do gita w grudniu 2026, każdy commit ma datę swojego pliku. Cała reszta ma datę dnia, w którym powstała. Kontakt: mail@kropyva.com
