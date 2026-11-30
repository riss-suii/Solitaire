package com.svi.solitaire.game;

import com.svi.solitaire.constant.PlayLimits;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.rules.GameRules;
import com.svi.solitaire.strategy.PlayerMemory;
import com.svi.solitaire.strategy.RuleBasedPlayer;
import com.svi.solitaire.model.BoardMove;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Controls one game from start to finish, one move at a time. Before each move the player gets the
 * board and a {@link PlayerMemory}; it only reads what a real player could see. Stateless, so it can be shared across threads.
 */
public class GameEngine {

    /** Called around every move (for the console display). Both methods do nothing by default. */
    public interface ListenerIfc {
        /**
         * Called just before a move is applied.
         *
         * @param number the 1-based number of the move
         * @param move   the move about to be made
         * @param state  the position the move will be applied to
         */
        default void beforeMove(int number, BoardMove move, GameState state) {
        }

        /**
         * Called just after a move has been applied.
         *
         * @param state the position after the move
         */
        default void afterMove(GameState state) {
        }
    }

    /**
     * How a game ended.
     *
     * @param status whether the game was won or lost
     * @param moves  how many moves were made (draws and recycles included)
     */
    public record Outcome(GameStatus status, int moves) {
    }

    private static final ListenerIfc SILENT = new ListenerIfc() {
    };

    private final RuleBasedPlayer player;
    private final MoveExecutor executor;
    private final GameRules rules;

    /**
     * Creates an engine.
     *
     * @param player   chooses each move from the board and its memory
     * @param executor applies the chosen moves
     * @param rules    detects a win
     */
    public GameEngine(RuleBasedPlayer player, MoveExecutor executor, GameRules rules) {
        this.player = player;
        this.executor = executor;
        this.rules = rules;
    }

    /**
     * Plays the game in place. It ends when the game is won, when no move is left, or when the same
     * position keeps coming back (nothing more can be achieved).
     *
     * @param state    the dealt game; it is modified as the game is played
     * @param listener told about every move, or null for none
     * @return how the game ended and how many moves were made
     */
    public Outcome play(GameState state, ListenerIfc listener) {
        ListenerIfc events = listener == null ? SILENT : listener;
        Map<Long, Integer> visits = new HashMap<>();
        // true once the stock has been turned over: its order is known
        boolean stockSeen = false;
        int moves = 0;

        while (!rules.isWon(state) && moves < PlayLimits.MAX_GAME_MOVES) {
            int seen = visits.merge(PositionHasher.hash(state), 1, Integer::sum);
            if (seen > PlayLimits.MAX_POSITION_REPEATS) {
                break;
            }
            // the same position again means the stock has been through a full cycle with nothing to play
            Optional<BoardMove> choice = player.nextMove(state, new PlayerMemory(stockSeen, seen > 1));
            if (choice.isEmpty()) {
                break;
            }
            BoardMove move = choice.get();
            events.beforeMove(++moves, move, state);
            executor.execute(state, move);
            if (move.type() == MoveType.RECYCLE) {
                stockSeen = true;
            }
            events.afterMove(state);
        }
        GameStatus status = GameStatus.LOST;
        if (rules.isWon(state)) {
            status = GameStatus.WON;
        }
        return new Outcome(status, moves);
    }
}
