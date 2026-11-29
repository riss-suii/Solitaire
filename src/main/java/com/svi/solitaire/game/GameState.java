package com.svi.solitaire.game;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.models.Card;
import com.svi.solitaire.models.piles.Foundation;
import com.svi.solitaire.models.piles.TableauPile;
import com.svi.solitaire.models.piles.Talon;

import java.util.List;

/**
 * A complete game position: seven tableau piles, the foundations and the talon (stock and waste).
 *
 * <p>This class only holds the parts and answers questions about them. Moves are applied by
 * {@code MoveExecutor}, which changes the parts through {@link #getTableauPile(int)},
 * {@link #getFoundation()} and {@link #getTalon()}; legality is decided by {@code GameRules}.
 */
public class GameState {

    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;

    private final DrawMode drawMode;
    private final TableauPile[] tableau = new TableauPile[PILES];
    private final Foundation foundation = new Foundation();
    private final Talon talon = new Talon();

    /**
     * Creates an empty position: empty piles, empty foundations and an empty talon.
     *
     * @param drawMode how many cards a draw turns over
     */
    public GameState(DrawMode drawMode) {
        this.drawMode = drawMode;
        for (int pile = 0; pile < PILES; pile++) {
            tableau[pile] = new TableauPile();
        }
    }

    // ------------------------------------------------------------------ parts

    /**
     * Returns one tableau pile.
     *
     * @param pile the tableau pile, 0 to 6
     * @return the pile, which the caller may change
     */
    public TableauPile getTableauPile(int pile) {
        return tableau[pile];
    }

    /** {@return the four foundations, which the caller may change} */
    public Foundation getFoundation() {
        return foundation;
    }

    /** {@return the stock and waste, which the caller may change} */
    public Talon getTalon() {
        return talon;
    }

    /** {@return how many cards a draw turns over} */
    public DrawMode getDrawMode() {
        return drawMode;
    }

    // ---------------------------------------------------------------- tableau

    /**
     * Returns the number of cards in the pile, face up and face down.
     *
     * @param pile the tableau pile, 0 to 6
     * @return the number of cards in the pile
     */
    public int getTableauSize(int pile) {
        return tableau[pile].size();
    }

    /**
     * Returns how many cards at the top of the pile are face up.
     *
     * @param pile the tableau pile, 0 to 6
     * @return the number of face-up cards
     */
    public int getFaceUpCount(int pile) {
        return tableau[pile].getFaceUpCount();
    }

    /**
     * Returns the card at that position.
     *
     * @param pile  the tableau pile, 0 to 6
     * @param index the position in the pile, 0 = bottom
     * @return the card at that position
     * @throws IndexOutOfBoundsException if the index is not inside the pile
     */
    public Card getTableauCard(int pile, int index) {
        return tableau[pile].getPosition(index);
    }

    /**
     * Returns the top (last) card of the pile.
     *
     * @param pile the tableau pile, 0 to 6
     * @return the top card, or null when the pile is empty
     */
    public Card getTopTableauCard(int pile) {
        return tableau[pile].getTop();
    }

    // ------------------------------------------------------------------ setup

    /**
     * Puts a card on top of a tableau pile during the initial deal.
     *
     * @param pile     the tableau pile, 0 to 6
     * @param card     the card to deal
     * @param isFaceUp true if the card is dealt face up
     */
    public void dealToTableau(int pile, Card card, boolean isFaceUp) {
        tableau[pile].deal(card, isFaceUp);
    }

    /**
     * Fills the stock in draw order (first element is drawn first) and empties the waste.
     *
     * @param cards the cards for the stock
     * @throws IllegalArgumentException if there are more cards than the stock can hold
     */
    public void setStock(List<Card> cards) {
        if (cards.size() > GameConstants.STOCK_SIZE) {
            throw new IllegalArgumentException("Too many stock cards: " + cards.size());
        }
        talon.setCards(cards);
    }
}
