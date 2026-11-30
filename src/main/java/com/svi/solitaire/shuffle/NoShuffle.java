package com.svi.solitaire.shuffle;

import com.svi.solitaire.model.Card;

import java.util.ArrayList;
import java.util.List;

/** Leaves the deck in the order it was loaded, so the same file always deals the same game. */
public class NoShuffle implements ShuffleStrategyIfc {

    /** Creates a shuffle that keeps the deck as it is. */
    public NoShuffle() {
    }

    @Override
    public List<Card> shuffle(List<Card> cards) {
        return new ArrayList<>(cards);
    }

    @Override
    public String getName() {
        return "None (deck as loaded)";
    }
}
