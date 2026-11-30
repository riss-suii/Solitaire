package com.svi.solitaire.game;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.io.ConsoleDisplay;
import com.svi.solitaire.io.InputHandler;
import com.svi.solitaire.model.BoardMove;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.shuffle.ShuffleFactory;
import com.svi.solitaire.shuffle.ShuffleStrategyIfc;

/** The "watch one game" mode: asks how to shuffle and display, then plays the game on the console. */
public class WatchMode implements GameModeIfc {

    private final GameEngine engine;
    private final GameInitializer initializer;
    private final ShuffleFactory shuffles;
    private final ConsoleDisplay view;
    private final InputHandler input;

    /**
     * Creates the mode from its collaborators.
     *
     * @param engine      plays the game
     * @param initializer shuffles and deals the game
     * @param shuffles    creates the shuffle strategies
     * @param view        prints the game
     * @param input       reads the user's choices
     */
    public WatchMode(GameEngine engine, GameInitializer initializer, ShuffleFactory shuffles,
                     ConsoleDisplay view, InputHandler input) {
        this.engine = engine;
        this.initializer = initializer;
        this.shuffles = shuffles;
        this.view = view;
        this.input = input;
    }

    @Override
    public String menuLabel() {
        return "Watch one game being played";
    }

    /** Deals one game with the chosen shuffle and plays it, printing every step. */
    @Override
    public void start(Deck deck, DrawMode drawMode, ShuffleOption shuffle) {
        ShuffleStrategyIfc strategy = shuffle.single(shuffles, input);
        view.showMessage("Shuffle: " + strategy.getName() + "   |   Draw " + drawMode.getCount());

        view.showMenu("DISPLAY", "[1] Show the board after every move", "[2] Move list and final board only");
        boolean showEveryBoard = input.askChoice("Enter your choice : ", 1, 2) == 1;
        play(initializer.newGame(deck, strategy, drawMode), showEveryBoard);
    }

    /**
     * Plays the dealt game on the console, one move at a time. The player only sees face-up cards.
     *
     * @param state          the dealt game (it is played out in place)
     * @param showEveryBoard true: print the board after every step; false: only the steps and the final board
     */
    public void play(GameState state, boolean showEveryBoard) {
        view.showMessage("Initial deal:");
        view.showBoard(state);

        GameEngine.ListenerIfc listener = new GameEngine.ListenerIfc() {
            @Override
            public void beforeMove(int number, BoardMove move, GameState current) {
                view.showStep(number, move, current);
            }

            @Override
            public void afterMove(GameState current) {
                if (showEveryBoard) {
                    view.showBoard(current);
                }
            }
        };
        GameEngine.Outcome outcome = engine.play(state, listener);

        if (!showEveryBoard) {
            view.showMessage("");
            view.showBoard(state);
        }
        view.showResult(outcome.status(), outcome.moves(), state);
    }
}
