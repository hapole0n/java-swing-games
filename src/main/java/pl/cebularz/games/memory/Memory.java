package pl.cebularz.games.memory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Pairs of cards face down. Two cards make a turn, equal ones stay open. */
public final class Memory {
    private final int[] picture;
    private final boolean[] found;
    private int first = -1, second = -1, turns, pairs;

    public Memory(int pairs, Random random) {
        List<Integer> deck = new ArrayList<>();
        for (int i = 0; i < pairs; i++) { deck.add(i); deck.add(i); }
        Collections.shuffle(deck, random);
        picture = deck.stream().mapToInt(Integer::intValue).toArray();
        found = new boolean[picture.length];
    }

    /** Turns a card. Returns false when the card is open already. Two open cards that differ are closed first. */
    public boolean open(int card) {
        if (found[card] || card == first && second < 0) return false;
        if (second >= 0) hide();
        if (first < 0) { first = card; return true; }
        second = card;
        turns++;
        if (picture[first] == picture[second]) {
            found[first] = found[second] = true;
            pairs++;
            first = second = -1;
        }
        return true;
    }

    /** Closes two different cards after a look at them. */
    public void hide() { if (second >= 0) first = second = -1; }

    public boolean isOpen(int card) { return found[card] || card == first || card == second; }
    public boolean isFound(int card) { return found[card]; }
    public boolean waiting() { return second >= 0; }
    public int picture(int card) { return picture[card]; }
    public int cards() { return picture.length; }
    public int turns() { return turns; }
    public boolean done() { return pairs * 2 == picture.length; }
}
