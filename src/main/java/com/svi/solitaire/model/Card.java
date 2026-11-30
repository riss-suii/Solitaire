package com.svi.solitaire.model;

import com.svi.solitaire.constant.GameConstants;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;

/**
 * An immutable playing card: a rank and a suit. Use {@code CardFactory} to get the shared instances.
 */
public final class Card implements Comparable<Card> {
    private final Rank rank;
    private final Suit suit;

    /**
     * Creates a card.
     *
     * @param rank the rank of the card
     * @param suit the suit of the card
     */
    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    /**
     * Returns the rank of the card.
     *
     * @return the rank of the card
     */
    public Rank getRank() {
        return rank;
    }

    /**
     * Returns the suit of the card.
     *
     * @return the suit of the card
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Returns true for hearts and diamonds.
     *
     * @return true for hearts and diamonds
     */
    public boolean isRed() {
        return suit.isRed();
    }

    /**
     * Returns a unique id from 0 to 51 (used for hashing positions).
     *
     * @return a unique id from 0 to 51 (used for hashing positions)
     */
    public int getId() {
        return suit.ordinal() * GameConstants.CARDS_PER_SUIT + rank.ordinal();
    }

    /**
     * Tells whether this card may be placed on another card in the tableau: opposite color and one rank lower.
     *
     * @param target the card at the top of the destination pile
     * @return true if this card fits on the target
     */
    public boolean canStackOn(Card target) {
        return isRed() != target.isRed() && target.rank.getValue() == rank.getValue() + 1;
    }

    /**
     * Natural ordering: by suit in foundation order (hearts, diamonds, clubs, spades), then by rank from
     * Ace to King. This is the order of a new deck, and it is consistent with {@link #equals(Object)}.
     *
     * @param other the card to compare with
     * @return a negative number, zero or a positive number as this card sorts before, with or after the other
     */
    @Override
    public int compareTo(Card other) {
        return Integer.compare(getId(), other.getId());
    }

    /** Identity is rank + suit. Whether a card is face up is tracked by its tableau pile in GameState. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card other)) return false;
        return rank == other.rank && suit == other.suit;
    }

    @Override
    public int hashCode() {
        return getId();
    }

    /**
     * Returns the card written as in deck files, for example {@code D-A} or {@code H-10}.
     *
     * @return the card written as in deck files, for example {@code D-A} or {@code H-10}
     */
    @Override
    public String toString() {
        return this.suit.getSymbol() + "-" + this.rank.getSymbol();
    }
}
