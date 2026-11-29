package com.svi.solitaire.strategy;

import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.BoardMove;

import java.util.Optional;

/**
 * Plays Klondike the way a careful person does, from what is on the table only.
 *
 * <p>It plays on the same {@link GameState} as the game and reads only what a person at the table
 * could see: face-up cards, how many cards are face down, foundations, waste and - once the stock has
 * been turned over - the stock order. Hidden cards are never read. Each call scans the whole board (rule 6) and returns one move.
 *
 * <p>The rules are the constants of {@link MoveRule}, from most wanted to least wanted: free foundation
 * moves, a King stack into an empty column, flipping a hidden card, emptying a column, a waste card
 * onto the tableau and, last of all, the stock. Each call asks the rules in that order and plays what
 * the first rule that finds a move offers. Once every talon card has been seen and none of them fits the
 * board, cycling the stock again is pointless, so the stock rules stand down.
 *
 * <p>When a position keeps coming back (the stock has been through a full cycle with no progress) the
 * caller sets {@code stuck}; then the player also accepts the moves it normally refuses: a card that
 * might still be needed goes to the foundation, or a partial run is shifted to uncover a foundation card.
 *
 * <p>The class has no per-game state, so one instance can be shared across threads.
 */
public class RuleBasedPlayer {

    /** Creates a player. It holds no game state, so one instance can be shared across threads. */
    public RuleBasedPlayer() {
    }

    /**
     * Returns the next move, or empty when none is possible.
     *
     * @param state  the board
     * @param memory what the player remembers: whether the stock order is known and whether this position is a repeat
     * @return the next move, or empty when none is possible
     */
    public Optional<BoardMove> nextMove(GameState state, PlayerMemory memory) {
        Situation situation = Situation.of(state, memory);
        for (MoveRule rule : MoveRule.values()) {
            BestMove best = new BestMove();
            rule.offer(situation, best);
            if (best.move() != null) {
                return Optional.of(best.move());
            }
        }
        return Optional.empty();
    }
}
