package com.svi.solitaire.game;

import com.svi.solitaire.constants.GameConstants;

/**
 * Computes a 64-bit fingerprint of a position, so the engine can notice that a position has come
 * back. The fingerprint covers the exact tableau (including which cards are face up), the
 * foundations and the talon with its pointer, so every draw changes it.
 */
public final class PositionHasher {

    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;

    /** Starting value: the first 64 bits of the fractional part of pi. */
    private static final long SEED = 0x243F6A8885A308D3L;

    /** 2^64 divided by the golden ratio; spreads each input value across all 64 bits. */
    private static final long SPREAD = 0x9E3779B97F4A7C15L;

    /** Multiplier borrowed from the SplitMix64 finalizer; scrambles the bits after the rotate. */
    private static final long SCRAMBLE = 0xBF58476D1CE4E5B9L;

    private static final int ROTATE_BITS = 27;
    private static final int FOLD_SHIFT = 31;

    /*
     * Each kind of value is offset by its own tag so values from different parts of the
     * position can never be mistaken for each other (for example a face-up count of 3 and a
     * foundation height of 3). The gaps of 1000 are far larger than any value added to a tag.
     */

    /** Tag for a pile's face-up card count. */
    private static final int FACE_UP_TAG = 1000;

    /** Marks where one pile's cards stop and the next pile's begin. */
    private static final int PILE_END_TAG = 2000;

    /** Tag for a foundation's height. */
    private static final int FOUNDATION_TAG = 3000;

    /** Tag for the talon pointer. */
    private static final int POINTER_TAG = 4000;

    /** Not instantiable: this class only holds a static method. */
    private PositionHasher() {
    }

    /**
     * Fingerprints the exact position, including how far the stock has been turned.
     *
     * @param state the position to fingerprint
     * @return the fingerprint; equal positions always give equal values
     */
    public static long hash(GameState state) {
        long h = SEED;
        for (int pile = 0; pile < PILES; pile++) {
            h = mix(h, FACE_UP_TAG + state.getFaceUpCount(pile));
            for (int i = 0; i < state.getTableauSize(pile); i++) {
                // + 1 so that a card with id 0 still changes the hash
                h = mix(h, state.getTableauCard(pile, i).id() + 1);
            }
            h = mix(h, PILE_END_TAG);
        }
        for (int suit = 0; suit < GameConstants.FOUNDATION_COUNT; suit++) {
            h = mix(h, FOUNDATION_TAG + state.getFoundation().height(suit));
        }
        for (int i = 0; i < state.getTalon().size(); i++) {
            h = mix(h, state.getTalon().getCard(i).id() + 1);
        }
        return mix(h, POINTER_TAG + state.getTalon().getPointer());
    }

    private static long mix(long h, long v) {
        long x = h ^ (v * SPREAD);
        x = Long.rotateLeft(x, ROTATE_BITS) * SCRAMBLE;
        return x ^ (x >>> FOLD_SHIFT);
    }
}