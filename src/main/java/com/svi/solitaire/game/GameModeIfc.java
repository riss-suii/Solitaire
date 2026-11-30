package com.svi.solitaire.game;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.model.Deck;

/** One way of playing from the main menu. The launcher builds its menu from the modes it is given. */
public interface GameModeIfc {

    /** {@return the text of this mode in the menu, without the number} */
    String menuLabel();

    /**
     * Plays this mode once.
     *
     * @param deck     the deck to start from
     * @param drawMode draw 1 or draw 3
     * @param shuffle  how the deck is shuffled
     */
    void start(Deck deck, DrawMode drawMode, ShuffleOption shuffle);
}
