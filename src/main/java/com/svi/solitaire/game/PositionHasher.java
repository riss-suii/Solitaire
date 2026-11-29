package com.svi.solitaire.game;

import com.svi.solitaire.constants.GameConstants;

/**
 * Computes a 64-bit fingerprint of a position, so the engine can notice that a position has come
 * back. The fingerprint covers the exact tableau (including which cards are face up), the
 * foundations and the talon with its pointer, so every draw changes it.
 */
public final class PositionHasher {

    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;
    private static final long SEED = 0x243F6A8885A308D3L;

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
            h = mix(h, 1000 + state.getFaceUpCount(pile));
            for (int i = 0; i < state.getTableauSize(pile); i++) {
                h = mix(h, state.getTableauCard(pile, i).id() + 1);
            }
            h = mix(h, 2000);
        }
        for (int suit = 0; suit < GameConstants.FOUNDATION_COUNT; suit++) {
            h = mix(h, 3000 + state.getFoundation().height(suit));
        }
        for (int i = 0; i < state.getTalon().size(); i++) {
            h = mix(h, state.getTalon().getCard(i).id() + 1);
        }
        return mix(h, 4000 + state.getTalon().getPointer());
    }

    private static long mix(long h, long v) {
        long x = h ^ (v * 0x9E3779B97F4A7C15L);
        x = Long.rotateLeft(x, 27) * 0xBF58476D1CE4E5B9L;
        return x ^ (x >>> 31);
    }
}
