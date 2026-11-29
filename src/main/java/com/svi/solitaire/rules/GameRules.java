package com.svi.solitaire.rules;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.BoardMove;
import com.svi.solitaire.models.Card;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Klondike rules that are about the game as a whole: when it is won, how many cards a draw turns over
 * and which card a move picks up. What may be stacked where is known by the cards and piles themselves
 * ({@code Card.canStackOn}, {@code TableauPile.accepts}, {@code Foundation.accepts}).
 */
public class GameRules {

    private final Map<MoveType, BiFunction<GameState, BoardMove, Card>> pickedUp = new EnumMap<>(MoveType.class);

    /** Creates the rules. They hold no game state. */
    public GameRules() {
        pickedUp.put(MoveType.DRAW, (state, move) -> null);
        pickedUp.put(MoveType.RECYCLE, (state, move) -> null);
        pickedUp.put(MoveType.WASTE_TO_TABLEAU, (state, move) -> state.getTalon().wasteTop());
        pickedUp.put(MoveType.WASTE_TO_FOUNDATION, (state, move) -> state.getTalon().wasteTop());
        pickedUp.put(MoveType.TABLEAU_TO_FOUNDATION, (state, move) -> state.getTopTableauCard(move.from()));
        pickedUp.put(MoveType.TABLEAU_TO_TABLEAU, (state, move) ->
                state.getTableauCard(move.from(), state.getTableauSize(move.from()) - move.count()));
        pickedUp.put(MoveType.FOUNDATION_TO_TABLEAU,
                (state, move) -> state.getFoundation().top(Suit.fromIndex(move.from())));
    }

    /**
     * The card a move picks up (the bottom card of the run for multi-card moves).
     *
     * @param state the position the move is made in
     * @param move  the move
     * @return the card that is picked up, or null for draws and recycles (and for an empty source)
     */
    public Card movingCard(GameState state, BoardMove move) {
        return pickedUp.get(move.type()).apply(state, move);
    }

    /**
     * A draw turns over the draw-mode count (1 or 3) of cards, or whatever is left in the stock.
     *
     * @param state the current position
     * @return how many cards the next draw turns over
     */
    public int cardsToDraw(GameState state) {
        return Math.min(state.getDrawMode().getCount(), state.getTalon().stockSize());
    }

    /**
     * The game is won when all 52 cards are on the foundations.
     *
     * @param state the position to check
     * @return true if every card is on a foundation
     */
    public boolean isWon(GameState state) {
        return state.getFoundation().total() == GameConstants.TOTAL_CARDS;
    }
}
