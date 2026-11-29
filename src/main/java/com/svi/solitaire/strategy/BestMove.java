package com.svi.solitaire.strategy;

import com.svi.solitaire.models.BoardMove;

/**
 * Keeps the best of the moves one rule offers. Moves are compared by two tie-breakers where the
 * larger number wins; when both tie, the move offered first is kept.
 */
final class BestMove {

    private BoardMove move;
    private int major;
    private int minor;

    /**
     * Offers a move with no tie-breakers.
     *
     * @param candidate the move to consider
     */
    void offer(BoardMove candidate) {
        offer(candidate, 0, 0);
    }

    /**
     * Offers a move with one tie-breaker.
     *
     * @param candidate the move to consider
     * @param major     decides between moves of the same rule; larger wins
     */
    void offer(BoardMove candidate, int major) {
        offer(candidate, major, 0);
    }

    /**
     * Offers a move with two tie-breakers.
     *
     * @param candidate the move to consider
     * @param major     decides between moves of the same rule; larger wins
     * @param minor     decides when the major tie-breakers are equal; larger wins
     */
    void offer(BoardMove candidate, int major, int minor) {
        boolean better = move == null || major > this.major || (major == this.major && minor > this.minor);
        if (better) {
            move = candidate;
            this.major = major;
            this.minor = minor;
        }
    }

    /** {@return the best move offered, or null when the rule found none} */
    BoardMove move() {
        return move;
    }
}
