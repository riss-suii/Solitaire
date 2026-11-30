package com.svi.solitaire.game;

import com.svi.solitaire.constant.GameConstants;
import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.shuffle.ShuffleStrategyIfc;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Shuffles a deck with the given strategy and deals a new Klondike layout.
 * It holds no state, so one instance serves every game.
 */
public class GameInitializer {

    /** Creates an initializer. It holds no state. */
    public GameInitializer() {
    }

    /**
     * Starting deck, then shuffle (the starting deck itself is left untouched), then deal.
     *
     * @param startingDeck the deck to start from
     * @param shuffle      how to shuffle it
     * @param drawMode     how many cards a draw turns over
     * @return the dealt game
     */
    public GameState newGame(Deck startingDeck, ShuffleStrategyIfc shuffle, DrawMode drawMode) {
        return deal(new Deck(shuffle.shuffle(startingDeck.getCards())), drawMode);
    }

    /**
     * Deals the deck as is (no shuffling): the tableau is dealt row by row, the last card of each
     * pile face up, and the remaining 24 cards form the stock in deck order. The deck passed in is
     * left untouched: its cards are only read, through an iterator.
     *
     * @param deck     the 52 cards in deal order, top card first
     * @param drawMode how many cards a draw turns over
     * @return the dealt game
     */
    public GameState deal(Deck deck, DrawMode drawMode) {
        Iterator<Card> next = deck.getCards().iterator();
        int piles = GameConstants.TABLEAU_PILE_COUNT;
        GameState state = new GameState(drawMode);

        for (int row = 0; row < piles; row++) {
            for (int pile = row; pile < piles; pile++) {
                state.dealToTableau(pile, next.next(), pile == row);
            }
        }
        List<Card> stock = new ArrayList<>(GameConstants.STOCK_SIZE);
        next.forEachRemaining(stock::add);
        state.setStock(stock);
        return state;
    }
}
