**English** | [Polski](README.pl.md)

![The desktop filmed for 18 seconds: a puzzle solves itself, a cat jumps over boxes, pairs of icons are found, a round bread flies to a corner, a cat divides](docs/assets/banner.gif)

[![CI](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml/badge.svg)](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml)
[![Licence: MIT](https://img.shields.io/badge/licence-MIT-000080)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-008080)](https://openjdk.org/projects/jdk/21/)

# Desktop games

These five small Swing programs come from a Java course in May and June 2025. A year and a half later I looked at them again and found that half of the shuffled puzzles could not be solved at all (50.1 % of 200 000 boards). So all five got a new version on one small desktop, and each of them got a player: the film above is the real program at its real speed, nobody touches the games.

```sh
mvn -q package
java -jar target/desktop-games.jar --play
```

You need JDK 21 and Maven, there are no other libraries. With `--play` all five start at once and play themselves. Without it you get an empty desktop: a double click opens a program, the arrow in its title bar lets the computer play, a click into the window gives the game back to you.

## Fifteen

<img src="docs/assets/fifteen.gif" width="672" alt="Two hints, each after a short search, then the program solves a board of 4 by 4 in 81 moves and one of 5 by 5 in 175 moves">

**Why half of the puzzles had no solution.** The old program shuffled the tiles with `Collections.shuffle`. A slide to the left or to the right keeps the order of the tiles. A slide up or down carries one tile over n - 1 others. So on a 4 x 4 board the number of inversions (pairs in the wrong order) plus the row of the hole always keeps the same parity, whatever you do. A plain shuffle hits the right parity in one case out of two. The new program shuffles the same way and, if the parity is wrong, swaps two tiles once. Every solvable position stays equally likely.

A test walks through all 181 440 positions of the 3 x 3 puzzle and checks that the longest one needs 31 moves, the number known from literature.

**How far the search can see.** `Hint` looks for the shortest solution with IDA*. The search needs a guide that never promises too much. Three guides on the same boards:

![Positions searched against the length of the solution, logarithmic scale](docs/assets/search.png)

| Guide, 3 x 3, 300 random boards | Mean number of positions |
|---|---|
| tiles in the wrong place | 86 589 |
| Manhattan distance | 2 063 |
| Manhattan distance and line conflicts | 1 004 |

A line conflict means two tiles in their own row but in the wrong order. One of them has to step out and come back, which costs two more moves. On a random 4 x 4 board even the best guide can take too long, so after two million positions the hint comes from the second solver, the one behind `Solve`. It works line by line like a person, needs 85 moves on average on a 4 x 4 board and answers in a few milliseconds.

The search has its own thread, so the other games go on, and a second click or a move stops it. In the film the answer always comes after 1.5 seconds. In the program it takes as long as your computer needs.

## Bouncer

<img src="docs/assets/bouncer.gif" width="672" alt="A cebularz flies along a drawn line and hits the corner when the counter comes to zero">

A cebularz, the onion bread from Lublin, bounces from the edges, and everybody waits for the moment when it hits a corner. The program knows when: it writes the number of steps and draws the way, at most the next 40 turns. Unfolded, the way is a straight line that meets an edge at every multiple of the free width `a`, and of the free height `b`. A corner is a step `t` with `t = p (mod a)` and `t = q (mod b)`. That is the Chinese remainder theorem. It has a solution only if `p - q` is a multiple of `gcd(a, b)`, so in some windows the picture never reaches a corner and the program says so. A test compares 500 predictions with the real flight.

When the computer plays, it picks rooms in which a corner comes within 1 500 steps. Otherwise you could wait for minutes.

## Runner

<img src="docs/assets/runner.gif" width="672" alt="A cat runs and jumps over boxes of different sizes">

A click or a key is a jump. The game counts constant steps of time, so it is equally fast on every computer. The bot jumps when the highest part of the jump will be over the box. It ran 50 games of 60 minutes without a mistake, 3 844 boxes in each on average.

## Memory

<img src="docs/assets/memory.gif" width="672" alt="The bot opens cards and finds twelve pairs">

Twelve pairs. The bot forgets nothing and needs 18.85 turns on average (50 000 games).

## Divide

<img src="docs/assets/divide.gif" width="672" alt="22 : 7 = 3.(142857), then 100 : 8, then a division by zero that frightens the cat">

The exact result of a division of whole numbers, with the repeating digits in brackets: 1 : 7 = 0.(142857). A zero frightens the cat.

## What went wrong and what I changed

| Before | Now |
|---|---|
| 2025: half of the shuffled puzzles had no solution | parity is checked, every board can be solved |
| 2025: after the window was made smaller, the picture shook at the edge, because it turned around in every frame | the position is limited first, there is a test for it |
| 2025: animation in a thread that changed the picture while Swing was drawing it | one timer, constant steps, drawing only in the Swing thread |
| 2025: 7 : 2 gave 3, results larger than two billion were wrong | exact results of any length, with the repeating part |
| 2025: pictures and a tune that belonged to other people | my own icons, no sound |
| 2025: paths like `src/zdj/kolo.jpg`, the program started only from the editor | everything is in one jar file |
| 1.0.0: the bots played only in the films, the Start button did nothing | a start menu and an arrow in every title bar |
| 1.0.0: in the task bar the button of the sixth window ran under the clock | the buttons share the room, there is a test with twelve windows |
| 1.0.0: a hard hint stopped all windows until it was found | the search runs in its own thread and can be stopped |
| 1.0.0: white numbers on light tiles could not be read | every number has a dark box behind it |

Two of the old programs used pictures of a known character and of internet memes, so I do not publish them. The puzzle and the division are in [coursework](coursework) as they were.

## Numbers, tests, packages

```sh
java -cp target/classes tools/Measure.java results.json   # all numbers of this page, several minutes
python tools/make_assets.py                               # all pictures (numpy, pillow, matplotlib, gifsicle)
tools/package.sh                                          # a folder with its own small Java, 82 MB on Linux
```

The results are stored in [results.json](results.json). 62 tests run without a display. The camera, `tools/Film.java`, needs none either: it moves a mouse that it draws itself and saves the screen of the program. The CI opens the real window too and builds the packages on Linux, Windows and macOS. They are not signed.

```
src/main/java/pl/cebularz/games/
  fifteen/  memory/  bounce/  runner/  divide/   rules, solvers and bots, without graphics
  ui/       drawing in hard pixels, windows, start menu, the desktop
  App.java  the only class that knows Swing
src/test/   62 tests
tools/      measurements, the camera, pictures of this page, packages
coursework/ two programs from 2025
```

## Limits

- The desktop is enlarged only by whole numbers. On a small screen it has 640 by 400 pixels and the windows cover each other.
- Results are not saved.
- The hint gives a move of a shortest solution only when the search ends within two million positions.

Course: programming in Java, first degree, Lublin University of Technology, spring 2025. The files in `coursework/` were put into git in December 2026, each commit carries the date of its file. Everything else carries the day on which it was written. Contact: mail@kropyva.com
