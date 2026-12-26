**English** | [Polski](README.pl.md)

![A sliding puzzle solves itself while a cat jumps over boxes](docs/assets/banner.gif)

[![CI](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml/badge.svg)](https://github.com/hapole0n/java-swing-games/actions/workflows/ci.yml)
[![Licence: MIT](https://img.shields.io/badge/licence-MIT-000080)](LICENSE)
[![Java 21](https://img.shields.io/badge/Java-21-008080)](https://openjdk.org/projects/jdk/21/)

# Desktop games

In May and June 2025 I wrote small Swing programs for a first degree course in Java: a sliding puzzle, a matching game, a picture that bounces from the edges, a runner and a calculator with a cat. A year and a half later I looked at them again and found that half of the shuffled puzzles could not be solved at all. This repository has two of the originals and all five programs written again, together on one small desktop.

![Memory, division and the bouncing cebularz, played by the program itself](docs/assets/desktop.gif)

```sh
mvn -q package
java -jar target/desktop-games.jar
```

Double click an icon to open a program, drag a window by its title bar. You need JDK 21 and Maven, there are no other libraries.

## The five programs

| Program | What it does | What is inside |
|---|---|---|
| Fifteen | sliding puzzle with a picture, 4 x 4 to 6 x 6, hint and automatic solution | parity test, IDA* search, a solver that works line by line |
| Memory | twelve pairs of icons | a bot with a perfect memory: 18.85 turns on average for 12 pairs |
| Bouncer | a cebularz (onion bread from Lublin) flies and bounces | the exact number of steps to the next corner, without simulation |
| Runner | a cat jumps over boxes, faster and faster | constant time step, a bot that ran 50 games of 60 minutes without a mistake |
| Divide | division of two whole numbers | the exact result with repeating digits marked: 1 : 7 = 0.(142857) |

All numbers come from `tools/Measure.java` and are stored in [results.json](results.json).

## Why half of the puzzles had no solution

The old program shuffled the tiles with `Collections.shuffle`. A slide to the left or to the right keeps the order of the tiles. A slide up or down carries one tile over n - 1 others. So on a 4 x 4 board the number of inversions (pairs in the wrong order) plus the row of the hole always keeps the same parity, whatever you do. A plain shuffle hits the right parity in one case out of two: I measured 50.1 % bad boards in 200 000. The new program shuffles the same way and, if the parity is wrong, swaps two tiles once. Every solvable position stays equally likely.

A test walks through all 181 440 positions of the 3 x 3 puzzle and checks that the longest one needs 31 moves, the number known from literature.

## How far can the search see

`Hint` looks for the shortest solution with IDA*. The search needs a guide that never promises too much. Three guides on the same boards:

![Positions searched against the length of the solution, logarithmic scale](docs/assets/search.png)

| Guide, 3 x 3, 300 random boards | Mean number of positions |
|---|---|
| tiles in the wrong place | 86 589 |
| Manhattan distance | 2 063 |
| Manhattan distance and line conflicts | 1 004 |

A line conflict means two tiles in their own row but in the wrong order. One of them has to step out and come back, which costs two more moves. On a random 4 x 4 board even the best guide can take too long, so after two million positions the hint comes from the second solver. That one works line by line like a person, needs 85 moves on average on a 4 x 4 board and answers in a few milliseconds.

## The corner

Everybody waits for the moment when the picture hits a corner. Unfolded, its way is a straight line that meets an edge at every multiple of the free width `a`, and of the free height `b`. A corner is a step `t` with `t = p (mod a)` and `t = q (mod b)`. That is the Chinese remainder theorem. It has a solution only if `p - q` is a multiple of `gcd(a, b)`, so in some windows the picture never reaches a corner and the program says so. The test compares 500 predictions with the real flight.

## What went wrong and what I changed

| 2025 | Now |
|---|---|
| half of the shuffled puzzles had no solution | parity is checked, every board can be solved |
| after the window was made smaller, the picture shook at the edge, because it turned around in every frame | the position is limited first, there is a test for it |
| animation in a thread that changed the picture while Swing was drawing it | one timer, constant steps, drawing only in the Swing thread |
| 7 : 2 gave 3, results larger than two billion were wrong | exact results of any length, with the repeating part |
| pictures and a tune that belonged to other people | my own icons, no sound |
| paths like `src/zdj/kolo.jpg`, the program started only from the editor | everything is in one jar file |

Two of the old programs used pictures of a known character and of internet memes, so I do not publish them. The puzzle and the division are in [coursework](coursework) as they were.

## Structure

```
src/main/java/pl/cebularz/games/
  fifteen/  memory/  bounce/  runner/  divide/   rules, solvers and bots, without graphics
  ui/       drawing in hard pixels, windows, the desktop
  App.java  the only class that knows Swing
src/test/   40 tests, no display needed
tools/      measurements, a camera that films the program without a display, pictures of this page
coursework/ two programs from 2025
```

## Limits

- The desktop has a fixed size of 640 by 400 pixels and is enlarged only by whole numbers.
- Results are not saved.
- The hint gives a move of a shortest solution only when the search ends within two million positions.

Course: programming in Java, first degree, Lublin University of Technology, spring 2025. Contact: mail@kropyva.com
