/**
 * The computer player that chooses each move.
 *
 * <p>{@link com.svi.solitaire.strategy.RuleBasedPlayer} asks the rules of {@code MoveRule} one by one,
 * from most wanted to least wanted, and plays what the first rule that finds a move offers.
 * The other classes support it: {@code Situation} sums up the moment, {@code BoardAnalysis} and
 * {@code BoardScan} look at the board, {@code BestMove} picks between moves of one rule, and
 * {@link com.svi.solitaire.strategy.PlayerMemory} is what the player remembers. The player only reads
 * what a person at the table could see.
 */
package com.svi.solitaire.strategy;
