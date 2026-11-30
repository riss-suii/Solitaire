package com.svi.solitaire.game;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.io.ConsoleDisplay;
import com.svi.solitaire.io.InputHandler;
import com.svi.solitaire.io.SimulationDisplay;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.shuffle.ShuffleFactory;
import com.svi.solitaire.simulation.SimulationRunner;
import com.svi.solitaire.simulation.SimulationStatistics;

/** The "run a simulation" mode: asks how many games and which shuffle, plays them and shows the statistics. */
public class SimulationMode implements GameModeIfc {

    private final SimulationRunner simulation;
    private final ShuffleFactory shuffles;
    private final ConsoleDisplay view;
    private final SimulationDisplay report;
    private final InputHandler input;

    /**
     * Creates the mode from its collaborators.
     *
     * @param simulation plays the games in parallel
     * @param shuffles   creates the shuffle strategies
     * @param view       prints plain messages
     * @param report     prints the header, progress and results
     * @param input      reads the user's choices
     */
    public SimulationMode(SimulationRunner simulation, ShuffleFactory shuffles, ConsoleDisplay view,
                          SimulationDisplay report, InputHandler input) {
        this.simulation = simulation;
        this.shuffles = shuffles;
        this.view = view;
        this.report = report;
        this.input = input;
    }

    @Override
    public String menuLabel() {
        return "Run a simulation (win-rate statistics)";
    }

    /** Plans the games with the chosen shuffle, plays them all and prints the results. */
    @Override
    public void start(Deck deck, DrawMode drawMode, ShuffleOption shuffle) {
        ShuffleOption.Plan plan = shuffle.plan(shuffles, input, view);
        int games = plan.games();
        report.showHeader(games, drawMode, plan.name());
        int step = Math.max(1, games / 10);
        SimulationStatistics stats = simulation.run(deck, games, drawMode, plan.shuffleFor(), done -> {
            if (done % step == 0 && done != games) {
                report.showProgress(done, games);
            }
        });
        report.showStatistics(stats, drawMode, plan.name());
    }
}
