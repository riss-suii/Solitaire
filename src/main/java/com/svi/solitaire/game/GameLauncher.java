package com.svi.solitaire.game;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.io.ConsoleDisplay;
import com.svi.solitaire.io.DeckLoadException;
import com.svi.solitaire.io.FileLoader;
import com.svi.solitaire.io.InputHandler;
import com.svi.solitaire.io.SimulationDisplay;
import com.svi.solitaire.models.Deck;
import com.svi.solitaire.rules.GameRules;
import com.svi.solitaire.shuffle.ShuffleFactory;
import com.svi.solitaire.simulation.SimulationRunner;
import com.svi.solitaire.strategy.RuleBasedPlayer;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.IntStream;

/**
 * Sets up and starts the application: wires every collaborator ({@link #launch(String[])}) and runs
 * the menus. The two modes live in {@link WatchMode} and {@link SimulationMode}.
 */
public class GameLauncher {

    private static final String NO_COLOR_FLAG = "--no-color";

    private final ConsoleDisplay view;
    private final InputHandler input;
    private final FileLoader fileLoader;
    private final List<GameMode> modes;

    /**
     * Creates a launcher from its collaborators.
     *
     * @param view           prints the menus and messages
     * @param input          reads the user's choices
     * @param fileLoader     loads deck files
     * @param modes          the ways of playing, in menu order
     */
    public GameLauncher(ConsoleDisplay view, InputHandler input, FileLoader fileLoader, List<GameMode> modes) {
        this.view = view;
        this.input = input;
        this.fileLoader = fileLoader;
        this.modes = List.copyOf(modes);
    }

    /**
     * Builds the object graph and runs the menu loop.
     * Pass {@code --no-color} (or set the NO_COLOR environment variable) to turn ANSI colors off.
     *
     * @param args command-line arguments; only {@code --no-color} is recognized
     */
    public static void launch(String[] args) {
        boolean useColor = Arrays.stream(args).noneMatch(NO_COLOR_FLAG::equals) && System.getenv("NO_COLOR") == null;

        GameRules rules = new GameRules();
        GameEngine engine = new GameEngine(new RuleBasedPlayer(), new MoveExecutor(), rules);
        GameInitializer initializer = new GameInitializer();
        ShuffleFactory shuffles = new ShuffleFactory(new Random());

        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        ConsoleDisplay view = new ConsoleDisplay(out, useColor, rules);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        InputHandler input = new InputHandler(scanner, view);

        WatchMode watch = new WatchMode(engine, initializer, shuffles, view, input);
        SimulationMode simulate = new SimulationMode(new SimulationRunner(engine, initializer), shuffles, view,
                new SimulationDisplay(out, useColor), input);
        try {
            new GameLauncher(view, input, new FileLoader(), List.of(watch, simulate)).run();
        } catch (InputHandler.InputEndedException e) {
            out.println();
            out.println("Input ended. Goodbye!");
        } catch (Exception e) {
            out.println("An unexpected error occurred: " + e);
        } finally {
            scanner.close();
        }
    }

    // ------------------------------------------------------------------- menu

    /** Runs the menus until the user quits or the input ends. */
    public void run() {
        Deck deck = promptForDeck();                      // loaded once; every new game reuses it
        if (deck == null) {
            return;                                       // input ended
        }
        int again;
        do {
            view.displayMainMenu();
            DrawMode drawMode = DrawMode.fromCount(input.askDrawCount());

            List<String> shuffleLabels = Arrays.stream(ShuffleOption.values()).map(ShuffleOption::label).toList();
            ShuffleOption shuffle = ShuffleOption.fromNumber(choose("SELECT SHUFFLE", shuffleLabels));
            GameMode mode = modes.get(choose("SELECT MODE", modes.stream().map(GameMode::menuLabel).toList()) - 1);
            mode.start(deck, drawMode, shuffle);

            view.showMenu("PLAY AGAIN?", "[1] Yes, same deck", "[2] Yes, load another deck file", "[0] Quit");
            again = input.askChoice("Enter your choice : ", 0, 1, 2);
            if (again == 2) {
                deck = promptForDeck();
            }
            if (deck == null) {
                return;                                   // input ended
            }
        } while (again != 0);
        view.showMessage("Thanks for playing!");
    }

    /** Shows a numbered menu and returns the number the user picks, from 1 to the number of labels. */
    private int choose(String title, List<String> labels) {
        view.showMenu(title, IntStream.range(0, labels.size())
                .mapToObj(i -> "[" + (i + 1) + "] " + labels.get(i)).toArray(String[]::new));
        return input.askChoice("Enter your choice : ", IntStream.rangeClosed(1, labels.size()).toArray());
    }

    /**
     * Asks for the deck file and repeats until it loads as a valid 52-card deck. The loader reports
     * problems by throwing; this is the place that decides what to do about them (show the reason and ask again).
     *
     * @return the loaded deck, or null if the input ended
     */
    private Deck promptForDeck() {
        while (true) {
            String fileName = input.askDeckFile();
            if (fileName == null) {
                return null;
            }
            try {
                Deck deck = fileLoader.loadDeck(fileName);
                view.showMessage("Deck loaded.");
                return deck;
            } catch (DeckLoadException e) {
                view.showError(e.getMessage() + " Please check the " + fileName + " file.");
            }
        }
    }
}
