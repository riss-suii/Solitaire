package com.svi.solitaire.game;

import com.svi.solitaire.constant.PlayLimits;
import com.svi.solitaire.io.ConsoleDisplay;
import com.svi.solitaire.io.InputHandler;
import com.svi.solitaire.shuffle.ShuffleFactory;
import com.svi.solitaire.shuffle.ShuffleStrategyIfc;

import java.util.function.IntFunction;

/**
 * The shuffles the user can pick from the menu. Each option knows its menu text, how to build the one
 * shuffle used to watch a game, and how to plan a simulation (how many games, which shuffle for each).
 * The menu number of an option is its position in the list, starting at 1.
 */
public enum ShuffleOption {

    /** A different random deal every time. */
    RANDOM("Random") {
        @Override
        ShuffleStrategyIfc single(ShuffleFactory shuffles, InputHandler input) {
            return shuffles.random();
        }

        @Override
        Plan plan(ShuffleFactory shuffles, InputHandler input, ConsoleDisplay view) {
            int games = input.askNumber("Number of games : ", 1, PlayLimits.MAX_SIMULATION_GAMES);
            long baseSeed = System.nanoTime();
            // one Random per game, so parallel workers never share a generator (the base seed comes
            // from System.nanoTime(), so two runs give different games)
            return new Plan(games, i -> shuffles.seeded(baseSeed + i), "Random");
        }
    },
    /** Perfect in-shuffles, repeated a number of times. */
    PERFECT_IN("Perfect In") {
        @Override
        ShuffleStrategyIfc single(ShuffleFactory shuffles, InputHandler input) {
            return shuffles.perfectIn(askRounds(input));
        }

        @Override
        Plan plan(ShuffleFactory shuffles, InputHandler input, ConsoleDisplay view) {
            return perfectPlan(shuffles::perfectIn, "Perfect In", input, view);
        }
    },
    /** Perfect out-shuffles, repeated a number of times. */
    PERFECT_OUT("Perfect Out") {
        @Override
        ShuffleStrategyIfc single(ShuffleFactory shuffles, InputHandler input) {
            return shuffles.perfectOut(askRounds(input));
        }

        @Override
        Plan plan(ShuffleFactory shuffles, InputHandler input, ConsoleDisplay view) {
            return perfectPlan(shuffles::perfectOut, "Perfect Out", input, view);
        }
    },
    /** The deck is dealt as loaded, so every game is the same. */
    NONE("No shuffle") {
        @Override
        ShuffleStrategyIfc single(ShuffleFactory shuffles, InputHandler input) {
            return shuffles.none();
        }

        @Override
        Plan plan(ShuffleFactory shuffles, InputHandler input, ConsoleDisplay view) {
            view.showMessage("An unshuffled deck always deals the same game, so one game is played.");
            return new Plan(1, _ -> shuffles.none(), shuffles.none().getName());
        }
    };

    /**
     * How a simulation is set up.
     *
     * @param games      how many games to play
     * @param shuffleFor the shuffle for each game, by game number starting at 0
     * @param name       the name shown in the results
     */
    public record Plan(int games, IntFunction<ShuffleStrategyIfc> shuffleFor, String name) {
    }

    private final String label;

    ShuffleOption(String label) {
        this.label = label;
    }

    /**
     * Builds the one shuffle used to watch a game. It may ask the user for the number of shuffles.
     *
     * @param shuffles creates the shuffle strategies
     * @param input    reads the user's answers
     * @return the shuffle to use
     */
    abstract ShuffleStrategyIfc single(ShuffleFactory shuffles, InputHandler input);

    /**
     * Plans a simulation. It may tell the user something and ask for the number of games.
     *
     * @param shuffles creates the shuffle strategies
     * @param input    reads the user's answers
     * @param view     prints messages
     * @return the number of games and the shuffle for each
     */
    abstract Plan plan(ShuffleFactory shuffles, InputHandler input, ConsoleDisplay view);

    /** {@return the text of this option in the menu, without the number} */
    String label() {
        return label;
    }

    /**
     * Finds the option for a menu number.
     *
     * @param number the number typed by the user, 1 to the number of options
     * @return the option
     */
    static ShuffleOption fromNumber(int number) {
        return values()[number - 1];
    }

    private static int askRounds(InputHandler input) {
        return input.askNumber("Number of perfect shuffles : ", 1, PlayLimits.MAX_PERFECT_SHUFFLES);
    }

    /** A test where game {@code i} (from 0) uses {@code i + 1} perfect shuffles. */
    private static Plan perfectPlan(IntFunction<ShuffleStrategyIfc> byRounds, String name,
                                    InputHandler input, ConsoleDisplay view) {
        view.showMessage("Each game will use one more perfect shuffle than the previous game.");
        int games = input.askNumber("Enter the number of games to test : ", 1, PlayLimits.MAX_PERFECT_TEST_GAMES);
        return new Plan(games, i -> byRounds.apply(i + 1), name + " (rounds 1.." + games + ")");
    }
}
