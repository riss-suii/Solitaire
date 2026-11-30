package com.svi.solitaire.strategy;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.Card;
import com.svi.solitaire.models.piles.TableauPile;
import com.svi.solitaire.models.piles.Talon;

import java.util.function.Predicate;

/**
 * Questions the player asks about the board. The player reads the same {@link GameState} the game
 * uses, but only what a person at the table could see: face-up cards, the waste, the foundations
 * and, once it has been turned over, the stock. Hidden cards are never read.
 */
final class BoardAnalysis {

    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;

    /** {@return the first empty tableau pile, or -1 when there is none} */
    static int firstEmptyPile(GameState state) {
        for (int pile = 0; pile < PILES; pile++) {
            if (state.getTableauPile(pile).isEmpty()) {
            return pile;
        }
    }
        return -1;
}

/** Rule 2: Aces and 2s are never needed in the tableau; others only when both parents are already up. */
static boolean isFree(GameState state, Card card) {
    int rank = card.getRank().getValue();
        if (rank <= 2) {
            return true;
        }
        for (Suit suit : Suit.values()) {
            if (suit.isRed() != card.isRed() && state.getFoundation().height(suit) < rank - 1) {
                return false;
            }
        }
        return true;
    }

    /**
     * Rules 3 and 4: is there a King that could fill an empty column? It may be in the waste, in the
     * stock (once its order is known), or at the bottom of a face-up run that sits on hidden cards.
     */
    static boolean isKingReady(GameState state, PlayerMemory memory) {
        if (anyTalonCard(state, memory, card -> card.getRank() == Rank.KING)) {
            return true;
        }
        for (int pile = 0; pile < PILES; pile++) {
            TableauPile column = state.getTableauPile(pile);
            if (column.getFaceUpCount() > 0 && column.getFaceDownCount() > 0
                    && column.getFaceUpCard(0).getRank() == Rank.KING) {
                return true;
            }
        }
        return false;
    }

    /** {@return true when the player has seen every card of the waste and stock} */
    static boolean isTalonKnown(GameState state, PlayerMemory memory) {
        return state.getTalon().stockSize() == 0 || memory.stockOrderKnown();
    }

    /** {@return true when any remembered talon card could be played on the board as it is now} */
    static boolean hasPlayableTalonCard(GameState state, PlayerMemory memory) {
        return anyTalonCard(state, memory, card -> isPlayable(state, card));
    }

    private static boolean isPlayable(GameState state, Card card) {
        if (state.getFoundation().accepts(card)) {
            return true;
        }
        for (int pile = 0; pile < PILES; pile++) {
            if (state.getTableauPile(pile).accepts(card)) {
                return true;
            }
        }
        return false;
    }

    /**
     * True when any talon card the player may look at satisfies the test. The waste is always
     * visible; the stock only once the player has seen its order. This is the one place that
     * decides how much of the talon the player may read.
     */
    private static boolean anyTalonCard(GameState state, PlayerMemory memory, Predicate<Card> test) {
        Talon talon = state.getTalon();
        int visibleEnd = talon.getPointer();
        if (memory.stockOrderKnown()) {
            visibleEnd = talon.size();
        }
        // plain loop: this runs for every move of every simulated game
        for (int i = 0; i < visibleEnd; i++) {
            if (test.test(talon.getCard(i))) {
                return true;
            }
        }
        return false;
    }
}
