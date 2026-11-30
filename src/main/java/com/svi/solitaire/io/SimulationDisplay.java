package com.svi.solitaire.io;

import com.svi.solitaire.enums.Colors;
import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.simulation.SimulationStatistics;

import java.io.PrintStream;

/** Console output for simulation runs: the announcement, the progress lines and the results table. */
public class SimulationDisplay {

    private final PrintStream out;
    private final ConsoleStyle style;

    /**
     * Creates a simulation display.
     *
     * @param out   where everything is printed
     * @param color true to use ANSI colors, false for plain text
     */
    public SimulationDisplay(PrintStream out, boolean color) {
        this.out = out;
        this.style = new ConsoleStyle(color);
    }

    /**
     * Prints the line that announces a simulation run.
     *
     * @param games       the number of games about to be played
     * @param drawMode    the draw mode used
     * @param shuffleName the name of the shuffle used
     */
    public void showHeader(int games, DrawMode drawMode, String shuffleName) {
        out.println();
        String noun = " games";
        if (games == 1) {
            noun = " game";
        }
        out.println("  Simulating " + games + noun
                + "  |  Draw " + drawMode.getCount() + "  |  " + shuffleName);
    }

    /**
     * Prints a progress line during a simulation.
     *
     * @param done  how many games have finished
     * @param total how many games will be played
     */
    public void showProgress(int done, int total) {
        out.printf("  ... %d / %d games%n", done, total);
    }

    /**
     * Prints the results table of a simulation.
     *
     * @param stats       the collected results
     * @param drawMode    the draw mode used
     * @param shuffleName the name of the shuffle used
     */
    public void showStatistics(SimulationStatistics stats, DrawMode drawMode, String shuffleName) {
        out.println();
        out.println(style.style(Colors.CYAN, ConsoleStyle.titleLine("SIMULATION RESULTS")));
        out.printf("  Draw mode          : Draw %d%n", drawMode.getCount());
        out.printf("  Shuffle            : %s%n", shuffleName);
        out.printf("  Games played       : %d%n", stats.getGamesPlayed());
        out.printf("  Wins/Losses        : %d/%d%n", stats.getWins(), stats.getLosses());
        out.printf("  Win rate           : %.1f%%%n", stats.getWinRate());
        out.println(style.rule());
    }
}
