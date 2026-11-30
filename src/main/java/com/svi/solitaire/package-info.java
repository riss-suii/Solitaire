/**
 * Entry point of the Klondike Solitaire console application.
 *
 * <p>{@link com.svi.solitaire.Main} hands over to {@link com.svi.solitaire.game.GameLauncher}, which builds
 * every object the program needs and runs the menus. The code is split by job: {@code model} and
 * {@code model.pile} hold the cards and piles, {@code game} runs a game, {@code strategy} chooses the
 * moves, {@code shuffle} mixes the deck, {@code simulation} plays many games, and {@code io} talks to
 * the user.
 */
package com.svi.solitaire;
