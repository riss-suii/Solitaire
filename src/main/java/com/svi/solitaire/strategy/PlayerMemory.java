package com.svi.solitaire.strategy;

/**
 * What the player remembers from earlier in the game. The board itself is the single
 * {@code GameState}; this is the only extra knowledge the player has about it.
 *
 * @param stockOrderKnown  true once the stock has been turned over once, so the order of its cards is known
 * @param positionRepeated true when this exact position has already come up before
 */
public record PlayerMemory(boolean stockOrderKnown, boolean positionRepeated) {
}
