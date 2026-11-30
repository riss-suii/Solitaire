/**
 * Runs a game of Klondike Solitaire from the menu to the final result.
 *
 * <p>{@link com.svi.solitaire.game.GameLauncher} builds the objects and runs the menus. A mode
 * ({@link com.svi.solitaire.game.WatchMode} or {@link com.svi.solitaire.game.SimulationMode}) plays the
 * games. {@link com.svi.solitaire.game.GameInitializer} shuffles and deals a
 * {@link com.svi.solitaire.game.GameState}, and {@link com.svi.solitaire.game.GameEngine} plays it one
 * move at a time: the player chooses a move and {@link com.svi.solitaire.game.MoveExecutor} applies it.
 * {@link com.svi.solitaire.game.PositionHasher} fingerprints a position so the engine can tell when it
 * keeps repeating.
 */
package com.svi.solitaire.game;
