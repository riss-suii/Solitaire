package com.svi.solitaire.shuffle;

import com.svi.solitaire.model.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * The deterministic "faro" shuffles. The deck is cut exactly in half and the halves are interleaved
 * one card at a time. Which half supplies the first card of each pair decides the kind:
 * <ul>
 *   <li>{@linkplain #out(int) out-shuffle}: the top card stays on top</li>
 *   <li>{@linkplain #in(int) in-shuffle}: the top card ends up second</li>
 * </ul>
 * The shuffle can be repeated {@code rounds} times.
 */
public final class PerfectShuffle implements ShuffleStrategyIfc {

    private final int rounds;
    private final boolean topHalfFirst;
    private final String baseName;

    private PerfectShuffle(int rounds, boolean topHalfFirst, String baseName) {
        if (rounds < 1) {
            throw new IllegalArgumentException("rounds must be >= 1, got " + rounds);
        }
        this.rounds = rounds;
        this.topHalfFirst = topHalfFirst;
        this.baseName = baseName;
    }

    /**
     * Creates an in-shuffle: the original top card moves to the second position.
     *
     * @param rounds how many times the deck is shuffled, at least 1
     * @return the shuffle
     * @throws IllegalArgumentException if rounds is less than 1
     */
    public static PerfectShuffle in(int rounds) {
        return new PerfectShuffle(rounds, false, "Perfect In");
    }

    /**
     * Creates an out-shuffle: the original top card stays on top.
     *
     * @param rounds how many times the deck is shuffled, at least 1
     * @return the shuffle
     * @throws IllegalArgumentException if rounds is less than 1
     */
    public static PerfectShuffle out(int rounds) {
        return new PerfectShuffle(rounds, true, "Perfect Out");
    }

    @Override
    public List<Card> shuffle(List<Card> cards) {
        if (cards.size() % 2 != 0) {
            throw new IllegalArgumentException("A perfect shuffle needs an even number of cards");
        }
        List<Card> result = new ArrayList<>(cards);
        for (int i = 0; i < rounds; i++) {
            result = riffleOnce(result);
        }
        return result;
    }

    private List<Card> riffleOnce(List<Card> cards) {
        int half = cards.size() / 2;
        List<Card> top = cards.subList(0, half);
        List<Card> bottom = cards.subList(half, cards.size());
        List<Card> first = top;
        List<Card> second = bottom;
        if (!topHalfFirst) {
            first = bottom;
            second = top;
        }

        List<Card> result = new ArrayList<>(cards.size());
        for (int i = 0; i < half; i++) {
            result.add(first.get(i));
            result.add(second.get(i));
        }
        return result;
    }

    @Override
    public String getName() {
        String unit = " rounds)";
        if (rounds == 1) {
            unit = " round)";
        }
        return baseName + " (" + rounds + unit;
    }
}
