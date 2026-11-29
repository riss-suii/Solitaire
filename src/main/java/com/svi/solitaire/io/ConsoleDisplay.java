package com.svi.solitaire.io;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.Colors;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.BoardMove;
import com.svi.solitaire.rules.GameRules;

import java.io.PrintStream;

/**
 * All console output. The stream is injected so output can be redirected or tested. Drawing the
 * board, describing moves and coloring are done by {@link BoardRenderer}, {@link MoveDescriber}
 * and {@link ConsoleStyle}; this class decides what to print and when.
 */
public class ConsoleDisplay {

    private final PrintStream out;
    private final ConsoleStyle style;
    private final BoardRenderer boardRenderer;
    private final MoveDescriber describer;

    /**
     * Creates a display.
     *
     * @param out   where everything is printed
     * @param color true to use ANSI colors, false for plain text
     * @param rules used to describe moves (how many cards a draw turns over)
     */
    public ConsoleDisplay(PrintStream out, boolean color, GameRules rules) {
        this.out = out;
        this.style = new ConsoleStyle(color);
        this.boardRenderer = new BoardRenderer(style);
        this.describer = new MoveDescriber(rules);
    }

    // ------------------------------------------------------------------ menus

    /** Prints the title banner and the draw-mode menu. */
    public void displayMainMenu() {
        out.println(style.style(Colors.CYAN, ConsoleStyle.titleLine("KLONDIKE SOLITAIRE")));
        out.println(style.style(Colors.BOLD, "                 Every move counts. Every card has its place.\n"));
        out.println(style.style(Colors.BOLD, "                               SELECT DRAW MODE \n"));
        out.println(style.style(Colors.BOLD, "                               [1] Draw 1 Card"));
        out.println(style.style(Colors.BOLD, "                               [3] Draw 3 Cards"));
        out.println(style.rule());
    }

    /**
     * Prints a centred menu block: title, options, closing rule.
     *
     * @param title   the heading of the menu
     * @param options one line per option
     */
    public void showMenu(String title, String... options) {
        out.println(style.rule());
        out.println(style.style(Colors.BOLD, ConsoleStyle.center(title)));
        for (String option : options) {
            out.println(style.style(Colors.BOLD, ConsoleStyle.center(option)));
        }
        out.println(style.rule());
    }

    // ------------------------------------------------------------------ board

    /**
     * Prints the header line for one step of the replay, e.g. {@code --- Step 14: Draw 3 cards from the stock ---}.
     *
     * @param number the 1-based step number
     * @param move   the move about to be made
     * @param before the position the move will be applied to
     */
    public void showStep(int number, BoardMove move, GameState before) {
        out.println();
        out.println("--- Step " + number + ": " + describe(move, before) + " ---");
    }

    /**
     * Prints the stock, waste, foundations and the seven tableau piles.
     *
     * @param state the position to show
     */
    public void showBoard(GameState state) {
        boardRenderer.render(state).forEach(out::println);
    }

    /**
     * Describes a move in words, e.g. {@code Move H-5 from tableau 2 to tableau 4}.
     *
     * @param move  the move to describe
     * @param state the position the move is made in
     * @return a one-line description
     */
    public String describe(BoardMove move, GameState state) {
        return describer.describe(move, state);
    }

    // ---------------------------------------------------------------- results

    /**
     * Prints the end-of-game banner with the move count and cards on the foundations.
     *
     * @param status     whether the game was won or lost
     * @param moves      how many moves were made
     * @param finalState the position the game ended in
     */
    public void showResult(GameStatus status, int moves, GameState finalState) {
        out.println(style.rule());
        if (status == GameStatus.WON) {
            out.println(style.style(Colors.GREEN, ConsoleStyle.center("YOU WIN!  All 52 cards are on the foundations.")));
        } else {
            out.println(style.style(Colors.YELLOW, ConsoleStyle.center("No winning line was found for this deal.")));
        }
        out.println(ConsoleStyle.center("Moves: " + moves + "    Cards on foundations: "
                + finalState.getFoundation().total() + "/" + GameConstants.TOTAL_CARDS));
        out.println(style.rule());
    }

    // ---------------------------------------------------------------- messages

    /**
     * Prints one line of plain text.
     *
     * @param message the text to print
     */
    public void showMessage(String message) {
        out.println(message);
    }

    /**
     * Prints an error line in red.
     *
     * @param message the text after {@code Error: }
     */
    public void showError(String message) {
        out.println(style.style(Colors.RED, "Error: " + message));
    }

    /**
     * Prints a question without a line break and leaves the cursor after it.
     *
     * @param text the question to print
     */
    public void prompt(String text) {
        out.print(style.style(Colors.GREEN, text));
        out.flush();
    }
}
