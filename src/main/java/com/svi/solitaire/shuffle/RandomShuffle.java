package com.svi.solitaire.shuffle;

import com.svi.solitaire.model.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Fisher-Yates shuffle (via {@link Collections#shuffle}). The random source is injected so games can be seeded and reproduced. */
public class RandomShuffle implements ShuffleStrategyIfc {

    private final Random random;

    /**
     * Creates a shuffle that draws from the given random source.
     *
     * @param random the random source
     */
    public RandomShuffle(Random random) {
        this.random = random;
    }

    @Override
    public List<Card> shuffle(List<Card> cards) {
        List<Card> result = new ArrayList<>(cards);
        // Fisher-Yates, driven by the injected Random
        Collections.shuffle(result, random);
        return result;
    }

    @Override
    public String getName() {
        return "Random";
    }
}
