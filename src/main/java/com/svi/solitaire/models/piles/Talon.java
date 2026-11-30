package com.svi.solitaire.models.piles;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.models.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The stock and the waste as plain data: one list of cards and a pointer between them.
 *
 * <p>Cards at positions {@code [0, pointer)} are the waste (face up, the last of them is the
 * playable top card). Cards at positions {@code [pointer, size)} are the stock (face down, the
 * card at {@code pointer} is the next one drawn).
 *
 * <p>This class holds no game logic. Drawing, recycling and playing the waste card are done by
 * {@code MoveExecutor}, which changes the pointer and the list through the setters below. To keep a
 * caller's mistake from silently corrupting the position, {@link #setPointer(int)} rejects any value
 * outside {@code [0, size()]}.
 */
public class Talon {

    private final List<Card> cards = new ArrayList<>(GameConstants.STOCK_SIZE);

    /** Boundary between waste and stock: the number of cards currently in the waste. */
    private int pointer;

    /** Creates an empty talon. */
    public Talon() {
    }

    // ------------------------------------------------------------------ getters

    /**
     * Returns a read-only view of all talon cards: the waste first, then the stock.
     *
     * @return the cards in order; the list cannot be modified through this view
     */
    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    /**
     * Returns the pointer: the number of waste cards, which is also the position where the stock starts.
     *
     * @return a number from 0 to {@link #size()}
     */
    public int getPointer() {
        return pointer;
    }

    /**
     * Returns the card at a position in the combined sequence. Positions before the pointer are waste
     * cards, the rest are stock cards.
     *
     * @param index the position in the combined sequence
     * @return the card at that position
     * @throws IndexOutOfBoundsException if the index is outside {@code [0, size())}
     */
    public Card getCard(int index) {
        return cards.get(index);
    }

    /** {@return the top (playable) card of the waste, or null when the waste is empty} */
    public Card wasteTop() {
        if (pointer == 0) {
            return null;
        }
        return cards.get(pointer - 1);
    }

    /**
     * Returns the total number of cards in the talon (waste plus stock).
     *
     * @return the number of cards in both piles combined
     */
    public int size() {
        return cards.size();
    }

    /**
     * Returns the number of waste cards.
     *
     * @return the number of cards before the pointer
     */
    public int wasteSize() {
        return pointer;
    }

    /**
     * Returns the number of stock cards.
     *
     * @return the number of cards from the pointer onward
     */
    public int stockSize() {
        return cards.size() - pointer;
    }

    // ------------------------------------------------------------------ setters

    /**
     * Replaces the contents of the talon. All cards start in the stock (the pointer goes back to 0),
     * and the first card is the next one drawn.
     *
     * @param newCards the cards in draw order; the list is copied, so it may be any collection,
     *                 including a view of this talon's own cards such as {@code getCards().subList(..)}
     */
    public void setCards(List<Card> newCards) {
        List<Card> copy = List.copyOf(newCards);   // copy first: clearing below would empty a view of our own list
        cards.clear();
        cards.addAll(copy);
        pointer = 0;
    }

    /**
     * Moves the boundary between waste and stock.
     *
     * @param newPointer the new number of waste cards
     * @throws IllegalArgumentException if it is negative or larger than {@link #size()}
     */
    public void setPointer(int newPointer) {
        if (newPointer < 0 || newPointer > cards.size()) {
            throw new IllegalArgumentException(
                    "Talon pointer " + newPointer + " is outside 0.." + cards.size());
        }
        pointer = newPointer;
    }

    /**
     * Removes the card at a position from the combined sequence. It does <em>not</em> move the pointer:
     * a caller that removes a waste card must lower the pointer by one afterward with
     * {@link #setPointer(int)}.
     *
     * @param index the position of the card to remove
     * @return the removed card
     * @throws IndexOutOfBoundsException if the index is outside {@code [0, size())}
     */
    public Card removeCard(int index) {
        return cards.remove(index);
    }
}
