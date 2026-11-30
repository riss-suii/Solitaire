package com.svi.solitaire.models.piles;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.models.Card;

/**
 * One of the seven tableau piles. The cards are kept in order from the bottom of the pile to the
 * top; the last {@code faceUpCount} cards are face up and the ones below them are face down.
 *
 * <p>It stores the pile and knows which cards it accepts ({@link #accepts(Card)}); whether a move is
 * legal as a whole is decided by {@code GameRules}.
 */
public class TableauPile {

    /** The cards from bottom (index 0) to top; only the first {@code size} slots are in use. */
    private final Card[] cards = new Card[GameConstants.MAX_TABLEAU_PILE_SIZE];

    /** Number of cards in the pile. */
    private int size;

    /** How many cards at the top of the pile are face up. */
    private int faceUpCount;

    /** Creates an empty pile. */
    public TableauPile() {
    }
    /** {@return the number of cards in the pile, face up and face down} */
    public int size() {
        return size;
    }

    /** {@return true when the pile has no cards} */
    public boolean isEmpty() {
        return size == 0;
    }

    /** {@return how many cards at the top of the pile are face up} */
    public int getFaceUpCount() {
        return faceUpCount;
    }

    /** {@return how many cards at the bottom of the pile are face down} */
    public int getFaceDownCount() {
        return size - faceUpCount;
    }

    /**
     * Returns the card at that position.
     *
     * @param index position from the bottom of the pile (0 = bottom)
     * @return the card at that position
     * @throws IndexOutOfBoundsException if the index is not inside the pile
     */
    public Card getPosition(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Pile index out of range: " + index);
        }
        return cards[index];
    }

    /** {@return the top (last) card, or null when the pile is empty} */
    public Card getTop() {
        if (size == 0) {
            return null;
        }
        return cards[size - 1];
    }

    /**
     * Tells whether a card may be placed on this pile: an empty pile takes only a King, any other
     * pile takes a card that stacks on its top card.
     *
     * @param moving the card (or the bottom card of the run) being moved
     * @return true if the card may be placed here
     */
    public boolean accepts(Card moving) {
        if (size == 0) {
            return moving.getRank() == Rank.KING;
        }
        return moving.canStackOn(cards[size - 1]);
    }

    /**
     * Returns a card of the face-up run.
     *
     * @param index the position in the run, 0 = the bottom card of the run
     * @return the card at that position
     * @throws IndexOutOfBoundsException if the index is not inside the face-up run
     */
    public Card getFaceUpCard(int index) {
        if (index < 0 || index >= faceUpCount) {
            throw new IndexOutOfBoundsException("Face-up index out of range: " + index);
        }
        return cards[size - faceUpCount + index];
    }

    /**
     * Puts a card on top of the pile during the initial deal.
     *
     * @param card     the card to deal
     * @param isFaceUp true if the card is dealt face up
     * @throws IllegalStateException if the pile is full
     */
    public void deal(Card card, boolean isFaceUp) {
        ensureNotFull();
        cards[size++] = card;
        if (isFaceUp) {
            faceUpCount++;
        }
    }

    /**
     * Puts a card face up on top of the pile (used by moves, not by the initial deal).
     *
     * @param card the card to add
     * @throws IllegalStateException if the pile is full
     */
    public void addFaceUp(Card card) {
        ensureNotFull();
        cards[size++] = card;
        faceUpCount++;
    }

    /**
     * Removes and returns the top card.
     *
     * @return the removed card
     * @throws IllegalStateException if the pile is empty
     */
    public Card removeTop() {
        if (size == 0) {
            throw new IllegalStateException("The pile is empty.");
        }
        Card card = cards[--size];
        cards[size] = null;
        if (faceUpCount > 0) {
            faceUpCount--;
        }
        return card;
    }

    /** Turns the top card over when the pile has cards but none of them is face up. */
    public void revealTopIfHidden() {
        if (size > 0 && faceUpCount == 0) {
            faceUpCount = 1;
        }
    }

    /** Throws if no more cards fit in the pile. */
    private void ensureNotFull() {
        if (size >= cards.length) {
            throw new IllegalStateException("The pile is full.");
        }
    }
}
