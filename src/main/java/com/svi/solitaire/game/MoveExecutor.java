package com.svi.solitaire.game;

import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.models.BoardMove;
import com.svi.solitaire.models.Card;
import com.svi.solitaire.models.piles.TableauPile;
import com.svi.solitaire.models.piles.Talon;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Applies moves to a {@link GameState}. It looks up the handler for the type of move, so there is no
 * switch to extend when a move type is added. It is also the one place that changes the talon, so it
 * keeps the talon's list and pointer consistent.
 *
 * <p>It does not check the rules: the player only offers moves that fit the board. The checks here are
 * only a last guard that stops a bad call from leaving the talon in an impossible state.
 */
public class MoveExecutor {

    private final Map<MoveType, BiConsumer<GameState, BoardMove>> handlers = new EnumMap<>(MoveType.class);

    /** Creates a move executor. It holds no game state. */
    public MoveExecutor() {
        handlers.put(MoveType.DRAW, this::draw);
        handlers.put(MoveType.RECYCLE, this::recycle);
        handlers.put(MoveType.WASTE_TO_TABLEAU,
                (state, move) -> state.getTableauPile(move.to()).addFaceUp(takeWasteTop(state.getTalon())));
        handlers.put(MoveType.WASTE_TO_FOUNDATION,
                (state, move) -> state.getFoundation().push(takeWasteTop(state.getTalon()).getSuit()));
        handlers.put(MoveType.TABLEAU_TO_FOUNDATION, this::tableauToFoundation);
        handlers.put(MoveType.TABLEAU_TO_TABLEAU, this::moveRun);
        handlers.put(MoveType.FOUNDATION_TO_TABLEAU, this::foundationToTableau);
    }

    /**
     * Applies the move in place. When a move uncovers a face-down tableau card, it is turned over.
     *
     * @param state the position to change
     * @param move  a move that fits the position
     * @throws IllegalStateException if the move cannot be applied (for example a draw from an empty stock)
     */
    public void execute(GameState state, BoardMove move) {
        handlers.get(move.type()).accept(state, move);
    }

    // ------------------------------------------------------------------ talon

    /** Turns up to a draw's worth of cards from the stock onto the waste (fewer if the stock runs out). */
    private void draw(GameState state, BoardMove move) {
        Talon talon = state.getTalon();
        if (talon.stockSize() == 0) {
            throw new IllegalStateException("Cannot draw: the stock is empty.");
        }
        talon.setPointer(talon.getPointer() + Math.min(state.getDrawMode().getCount(), talon.stockSize()));
    }

    /** Turns the waste back into the stock. The card order is kept. */
    private void recycle(GameState state, BoardMove move) {
        Talon talon = state.getTalon();
        if (talon.stockSize() > 0) {
            throw new IllegalStateException("Cannot recycle: the stock is not empty.");
        }
        if (talon.wasteSize() == 0) {
            throw new IllegalStateException("Cannot recycle: the waste is empty.");
        }
        talon.setPointer(0);
    }

    /** Removes the top waste card. The card leaves the list, so the pointer drops by one with it. */
    private static Card takeWasteTop(Talon talon) {
        int top = talon.wasteSize() - 1;
        if (top < 0) {
            throw new IllegalStateException("The waste is empty.");
        }
        Card card = talon.removeCard(top);
        talon.setPointer(top);
        return card;
    }

    // ------------------------------------------------- tableau and foundation

    private void tableauToFoundation(GameState state, BoardMove move) {
        TableauPile source = state.getTableauPile(move.from());
        Card card = source.removeTop();
        source.revealTopIfHidden();
        state.getFoundation().push(card.getSuit());
    }

    private void foundationToTableau(GameState state, BoardMove move) {
        Suit suit = Suit.fromIndex(move.from());
        Card card = state.getFoundation().top(suit);
        state.getFoundation().pop(suit);
        state.getTableauPile(move.to()).addFaceUp(card);
    }

    private void moveRun(GameState state, BoardMove move) {
        TableauPile source = state.getTableauPile(move.from());
        TableauPile target = state.getTableauPile(move.to());
        Card[] run = new Card[move.count()];
        for (int i = run.length - 1; i >= 0; i--) {
            run[i] = source.removeTop();
        }
        source.revealTopIfHidden();
        for (Card card : run) {
            target.addFaceUp(card);
        }
    }
}
