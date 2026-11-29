package com.svi.solitaire.io;

import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.BoardMove;
import com.svi.solitaire.models.Card;
import com.svi.solitaire.rules.GameRules;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;

/** Describes a move in words, for the step lines of a replay. One wording per move type, looked up by type. */
final class MoveDescriber {

    private final GameRules rules;
    private final Map<MoveType, BiFunction<BoardMove, GameState, String>> wording = new EnumMap<>(MoveType.class);

    /**
     * Creates a describer.
     *
     * @param rules used to find out how many cards a draw turns over and which card a move picks up
     */
    MoveDescriber(GameRules rules) {
        this.rules = rules;
        wording.put(MoveType.DRAW, (move, state) -> {
            int drawn = rules.cardsToDraw(state);
            return "Draw " + drawn + (drawn == 1 ? " card" : " cards") + " from the stock";
        });
        wording.put(MoveType.RECYCLE,
                (move, state) -> "Stock is empty: waste turned back into the stock (no shuffle)");
        wording.put(MoveType.WASTE_TO_TABLEAU,
                (move, state) -> "Move " + card(move, state) + " from the waste to tableau " + (move.to() + 1));
        wording.put(MoveType.WASTE_TO_FOUNDATION,
                (move, state) -> "Move " + card(move, state) + " from the waste to the foundation");
        wording.put(MoveType.TABLEAU_TO_FOUNDATION, (move, state) ->
                "Move " + card(move, state) + " from tableau " + (move.from() + 1) + " to the foundation");
        wording.put(MoveType.FOUNDATION_TO_TABLEAU, (move, state) ->
                "Move " + card(move, state) + " from the foundation to tableau " + (move.to() + 1));
        wording.put(MoveType.TABLEAU_TO_TABLEAU, (move, state) ->
                "Move " + card(move, state) + (move.count() > 1 ? " (+" + (move.count() - 1) + " more)" : "")
                        + " from tableau " + (move.from() + 1) + " to tableau " + (move.to() + 1));
    }

    /**
     * Describes a move in words, e.g. {@code Move H-5 from tableau 2 to tableau 4}.
     *
     * @param move  the move to describe
     * @param state the position the move is made in
     * @return a one-line description
     */
    String describe(BoardMove move, GameState state) {
        return wording.get(move.type()).apply(move, state);
    }

    private Card card(BoardMove move, GameState state) {
        return rules.movingCard(state, move);
    }
}
