package com.svi.solitaire.model;

import com.svi.solitaire.enums.MoveType;

/**
 * One single move.
 *
 * @param type     what kind of move
 * @param fromPile source tableau pile; {@link #NO_PILE} when the move does not start from a pile
 * @param toPile   destination tableau pile; {@link #NO_PILE} when the move does not end on a pile
 * @param count    number of cards moved (tableau-to-tableau runs); 1 otherwise
 */
public record BoardMove(MoveType type, int fromPile, int toPile, int count) {

    /** Marks a source or destination that is not a tableau pile. */
    public static final int NO_PILE = -1;

    private static final BoardMove DRAW = new BoardMove(MoveType.DRAW, NO_PILE, NO_PILE, 0);
    private static final BoardMove RECYCLE = new BoardMove(MoveType.RECYCLE, NO_PILE, NO_PILE, 0);

    /**
     * Returns the move that draws from the stock.
     *
     * @return the move that draws from the stock
     */
    public static BoardMove draw() {
        return DRAW;
    }

    /**
     * Returns the move that turns the waste back into the stock.
     *
     * @return the move that turns the waste back into the stock
     */
    public static BoardMove recycle() {
        return RECYCLE;
    }

    /**
     * Returns a move of the top waste card onto that pile.
     *
     * @param toPile the destination tableau pile
     * @return a move of the top waste card onto that pile
     */
    public static BoardMove wasteToTableau(int toPile) {
        return new BoardMove(MoveType.WASTE_TO_TABLEAU, NO_PILE, toPile, 1);
    }

    /**
     * Returns a move of the top waste card onto its foundation. The foundation is the one for the
     * card's suit, so the move does not need to say which.
     *
     * @return a move of the top waste card onto its foundation
     */
    public static BoardMove wasteToFoundation() {
        return new BoardMove(MoveType.WASTE_TO_FOUNDATION, NO_PILE, NO_PILE, 1);
    }

    /**
     * Returns a move of a run from one pile to another.
     *
     * @param fromPile the source tableau pile
     * @param toPile   the destination tableau pile
     * @param count    how many cards are moved, counted from the top of the source pile
     * @return a move of a run from one pile to another
     */
    public static BoardMove tableauToTableau(int fromPile, int toPile, int count) {
        return new BoardMove(MoveType.TABLEAU_TO_TABLEAU, fromPile, toPile, count);
    }

    /**
     * Returns a move of the top card of a pile onto its foundation. The foundation is the one for
     * the card's suit, so the move does not need to say which.
     *
     * @param fromPile the source tableau pile
     * @return a move of the top card of a pile onto its foundation
     */
    public static BoardMove tableauToFoundation(int fromPile) {
        return new BoardMove(MoveType.TABLEAU_TO_FOUNDATION, fromPile, NO_PILE, 1);
    }
}