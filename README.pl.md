[English](README.md) | **Polski**

![Układanka układa się sama, a kot przeskakuje pudełka](docs/assets/banner.gif)

[![CI](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml/badge.svg)](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml)
[![Licencja: MIT](https://img.shields.io/badge/licencja-MIT-000080)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-008080)](https://openjdk.org/projects/jdk/21/)

# Gry na pulpicie

W maju i czerwcu 2025 na przedmiot z programowania w Javie (studia pierwszego stopnia) napisałem kilka małych programów w Swingu: układankę, dopasowywanie obrazków, obrazek odbijający się od krawędzi, biegnącą postać i kalkulator z kotem. Półtora roku później zajrzałem do nich jeszcze raz i okazało się, że połowy wylosowanych układanek w ogóle nie dało się ułożyć. W tym repozytorium są dwa oryginały oraz wszystkie pięć programów napisanych od nowa, razem na jednym małym pulpicie.

![Memory, dzielenie i odbijający się cebularz, program gra sam](docs/assets/desktop.gif)

```sh
mvn -q package
java -jar target/desktop-games.jar
```

Program otwiera się podwójnym kliknięciem ikony, a okno przesuwa za pasek tytułu. Potrzebne są JDK 21 i Maven, innych bibliotek nie ma.

## Pięć programów

| Program | Co robi | Co jest w środku |
|---|---|---|
| Fifteen | układanka z obrazkiem, od 4 x 4 do 6 x 6, podpowiedź i automatyczne rozwiązanie | sprawdzanie parzystości, przeszukiwanie IDA*, układanie linia po linii |
| Memory | dwanaście par ikon | bot z doskonałą pamięcią: średnio 18,85 ruchu na 12 par |
| Bouncer | cebularz lata i odbija się od krawędzi | dokładna liczba kroków do najbliższego rogu, bez symulacji |
| Runner | kot przeskakuje pudełka, coraz szybciej | stały krok czasu, bot, który przebiegł bez błędu 50 gier po 60 minut |
| Divide | dzielenie dwóch liczb całkowitych | dokładny wynik z zaznaczonym okresem: 1 : 7 = 0.(142857) |

Wszystkie liczby liczy `tools/Measure.java`, zapisane są w [results.json](results.json).

## Dlaczego połowa układanek nie miała rozwiązania

Stary program mieszał kafelki przez `Collections.shuffle`. Ruch w lewo lub w prawo nie zmienia kolejności kafelków, a ruch w górę lub w dół przenosi jeden kafelek nad n - 1 innymi. Dlatego na planszy 4 x 4 liczba inwersji (par w złej kolejności) powiększona o numer wiersza z dziurą zawsze zachowuje parzystość. Zwykłe tasowanie trafia w dobrą parzystość w połowie przypadków: na 200 000 plansz złych było 50,1 %. Nowy program tasuje tak samo, a gdy parzystość się nie zgadza, zamienia raz dwa kafelki. Każde rozwiązywalne ustawienie jest nadal tak samo prawdopodobne.

Test przechodzi przez wszystkie 181 440 ustawień układanki 3 x 3 i sprawdza, że najtrudniejsze wymaga 31 ruchów, czyli tyle, ile podaje literatura.

## Jak daleko widzi przeszukiwanie

`Hint` szuka najkrótszego rozwiązania algorytmem IDA*. Potrzebuje do tego oszacowania, które nigdy nie jest za duże. Trzy oszacowania na tych samych planszach:

![Liczba sprawdzonych ustawień w zależności od długości rozwiązania, skala logarytmiczna](docs/assets/search.png)

| Oszacowanie, 3 x 3, 300 losowych plansz | Średnia liczba ustawień |
|---|---|
| kafelki nie na swoim miejscu | 86 589 |
| odległość Manhattan | 2 063 |
| odległość Manhattan i konflikty w linii | 1 004 |

Konflikt w linii to dwa kafelki we własnym wierszu, ale w złej kolejności. Jeden musi zejść z drogi i wrócić, co kosztuje dwa dodatkowe ruchy. Na losowej planszy 4 x 4 nawet najlepsze oszacowanie potrafi liczyć za długo, więc po dwóch milionach ustawień podpowiedź daje drugi algorytm. Układa on linia po linii, tak jak człowiek, na planszy 4 x 4 potrzebuje średnio 85 ruchów i odpowiada w kilka milisekund.

## Róg

Każdy czeka, aż obrazek trafi dokładnie w róg. Po rozwinięciu jego droga jest linią prostą, która spotyka krawędź w każdej wielokrotności wolnej szerokości `a` i wolnej wysokości `b`. Róg to taki krok `t`, że `t = p (mod a)` i `t = q (mod b)`, a to jest chińskie twierdzenie o resztach. Rozwiązanie istnieje tylko wtedy, gdy `p - q` dzieli się przez `nwd(a, b)`. W niektórych oknach obrazek nigdy więc do rogu nie doleci i program o tym informuje. Test porównuje 500 przewidywań z prawdziwym lotem.

## Co nie działało i co zmieniłem

| 2025 | Teraz |
|---|---|
| połowa układanek nie miała rozwiązania | parzystość jest sprawdzana, każdą planszę da się ułożyć |
| po zmniejszeniu okna obrazek drżał przy krawędzi, bo zawracał w każdej klatce | położenie jest najpierw ograniczane, pilnuje tego test |
| animacja w osobnym wątku zmieniała obraz w trakcie rysowania | jeden zegar, stałe kroki, rysowanie tylko w wątku Swinga |
| 7 : 2 dawało 3, a wyniki powyżej dwóch miliardów były błędne | dokładne wyniki dowolnej długości, razem z okresem |
| cudze obrazki i cudza melodia | własne ikony, bez dźwięku |
| ścieżki w rodzaju `src/zdj/kolo.jpg`, program działał tylko z edytora | wszystko jest w jednym pliku jar |

Dwa stare programy używały obrazków znanej postaci i memów, dlatego ich nie publikuję. Układanka i dzielenie są w folderze [coursework](coursework) w niezmienionej postaci.

## Pliki

```
src/main/java/pl/cebularz/games/
  fifteen/  memory/  bounce/  runner/  divide/   zasady, algorytmy i boty, bez grafiki
  ui/       rysowanie ostrych pikseli, okna, pulpit
  App.java  jedyna klasa, która zna Swinga
src/test/   40 testów, ekran nie jest potrzebny
tools/      pomiary, kamera filmująca program bez ekranu, obrazki z tej strony
coursework/ dwa programy z 2025 roku
```

## Ograniczenia

- Pulpit ma stały rozmiar 640 na 400 pikseli i powiększa się tylko całkowitą liczbę razy.
- Wyniki nie są zapisywane.
- Podpowiedź należy do najkrótszego rozwiązania tylko wtedy, gdy przeszukiwanie skończy się przed dwoma milionami ustawień.

Przedmiot: programowanie w Javie, studia pierwszego stopnia, Politechnika Lubelska, wiosna 2025. Kontakt: mail@kropyva.com
