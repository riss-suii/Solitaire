package com.svi.solitaire.enums;

/**
 * The four suits. The declaration order is also the foundation order (index = {@code ordinal()}).
 */
public enum Suit {
    /** Hearts (red). */
    HEARTS("H", true),
    /** Diamonds (red). */
    DIAMONDS("D", true),
    /** Clubs (black). */
    CLUBS("C", false),
    /** Spades (black). */
    SPADES("S", false);

    /** Cached copy of {@link #values()}, which would otherwise allocate a new array on every call. */
    private static final Suit[] VALUES = values();

    private final String symbol;
    private final boolean red;

    Suit(String symbol, boolean red) {
        this.symbol = symbol;
        this.red = red;
    }

    /**
     * Returns the symbol used in deck files and on the board, for example {@code H}.
     *
     * @return the symbol used in deck files and on the board, for example {@code H}
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Returns true for hearts and diamonds, false for clubs and spades.
     *
     * @return true for hearts and diamonds, false for clubs and spades
     */
    public boolean isRed() {
        return red;
    }

    /**
     * Finds the suit by its ordinal (the foundation index).
     *
     * @param index the suit's ordinal, 0 to 3
     * @return the matching suit
     * @throws IndexOutOfBoundsException if the index is not 0 to 3
     */
    public static Suit fromIndex(int index) {
        return VALUES[index];
    }

    /**
     * Finds the suit with the given symbol.
     *
     * @param text the suit symbol, for example {@code D}
     * @return the matching suit
     * @throws IllegalArgumentException if no suit has that symbol
     */
    public static Suit fromSymbol(String text) {
        for (Suit currentSuit : values()) {
            if (currentSuit.symbol.equals(text)) {
                return currentSuit;
            }
        }
        throw new IllegalArgumentException("Unknown suit \"" + text + "\"");
    }
}
