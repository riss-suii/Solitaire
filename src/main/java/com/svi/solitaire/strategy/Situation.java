package com.svi.solitaire.strategy;

import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.piles.TableauPile;

/**
 * Everything the rules need to know about the moment, worked out once per move: the board and what the
 * player remembers about it.
 *
 * @param state         the board
 * @param stuck         true when the usual moves are exhausted (the position repeats, or no talon card can be played)
 * @param talonUseless  true when every talon card has been seen and none of them fits the board
 * @param kingReady     true when a King is available to fill an empty column
 * @param emptyPile     the first empty tableau pile, or -1
 * @param memory        what the player remembers: whether the stock order is known and whether this position repeats
 */
record Situation(GameState state, PlayerMemory memory, boolean stuck, boolean talonUseless,
                 boolean kingReady, int emptyPile) {

    /**
     * Works out the situation for a board.
     *
     * @param state  the board
     * @param memory what the player remembers
     * @return the situation
     */
    static Situation of(GameState state, PlayerMemory memory) {
        boolean talonUseless = BoardAnalysis.isTalonKnown(state, memory)
                && !BoardAnalysis.hasPlayableTalonCard(state, memory);
        return new Situation(state, memory, memory.positionRepeated() || talonUseless, talonUseless,
                BoardAnalysis.isKingReady(state, memory), BoardAnalysis.firstEmptyPile(state));
    }

    /** {@return the tableau pile with that index} */
    TableauPile pile(int index) {
        return state.getTableauPile(index);
    }
}
