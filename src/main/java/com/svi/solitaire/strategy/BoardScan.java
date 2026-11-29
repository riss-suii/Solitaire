package com.svi.solitaire.strategy;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.models.BoardMove;
import com.svi.solitaire.models.Card;
import com.svi.solitaire.models.piles.TableauPile;

import java.util.function.Predicate;

/** The scans the rules share: which cards can go up, and which runs fit onto which piles. */
final class BoardScan {

    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;

    /**
     * Sees one whole-run move: a pile's face-up run that fits on another pile.
     */
    @FunctionalInterface
    interface RunVisitor {
        void visit(int from, int to, TableauPile source, TableauPile target);
    }

    private BoardScan() {
    }

    /**
     * Offers the top waste card for its foundation when the foundation takes it and the test accepts it.
     */
    static void wasteToFoundation(Situation s, BestMove best, Predicate<Card> wanted) {
        Card card = s.state().getTalon().wasteTop();
        if (card != null && s.state().getFoundation().accepts(card) && wanted.test(card)) {
            best.offer(BoardMove.wasteToFoundation(card.getSuit().ordinal()));
        }
    }

    /**
     * Offers each pile's top card for its foundation when the foundation takes it and the test accepts it.
     */
    static void tableauToFoundation(Situation s, BestMove best, Predicate<Card> wanted) {
        for (int pile = 0; pile < PILES; pile++) {
            Card card = s.pile(pile).getTop();
            if (card != null && s.state().getFoundation().accepts(card) && wanted.test(card)) {
                best.offer(BoardMove.tableauToFoundation(pile, card.getSuit().ordinal()), pile);
            }
        }
    }

    /**
     * Visits every pile's whole face-up run that fits on another pile (empty piles: only the first one).
     */
    static void wholeRuns(Situation s, RunVisitor visitor) {
        for (int from = 0; from < PILES; from++) {
            TableauPile source = s.pile(from);
            if (source.getFaceUpCount() == 0) {
                continue;
            }
            for (int to = 0; to < PILES; to++) {
                TableauPile target = s.pile(to);
                boolean skip = to == from || (target.isEmpty() && to != s.emptyPile());
                if (!skip && target.accepts(source.getFaceUpCard(0))) {
                    visitor.visit(from, to, source, target);
                }
            }
        }
    }

    /**
     * Offers every partial run that fits on another pile and uncovers a card the foundation can take.
     */
    static void uncoveringRuns(Situation s, BestMove best) {
        for (int from = 0; from < PILES; from++) {
            TableauPile source = s.pile(from);
            int runSize = source.getFaceUpCount();
            for (int count = 1; count < runSize; count++) {
                if (!s.state().getFoundation().accepts(source.getFaceUpCard(runSize - count - 1))) {
                    continue;
                }
                Card moving = source.getFaceUpCard(runSize - count);
                for (int to = 0; to < PILES; to++) {
                    TableauPile target = s.pile(to);
                    if (to != from && !target.isEmpty() && target.accepts(moving)) {
                        best.offer(BoardMove.tableauToTableau(from, to, count), from);
                    }
                }
            }
        }
    }

    /**
     * Offers a pile's whole run (with no hidden cards under it) onto a non-empty pile, so the column empties.
     */
    static void emptyAColumn(Situation s, BestMove best) {
        BoardScan.wholeRuns(s, (from, to, source, target) -> {
            if (source.getFaceDownCount() == 0 && !target.isEmpty()) {
                best.offer(BoardMove.tableauToTableau(from, to, source.getFaceUpCount()), from);
            }
        });
    }

    /**
     * The waste card (only a King fits) goes into the first empty column.
     */
    static void wasteToEmptyPile(Situation s, BestMove best) {
        Card card = s.state().getTalon().wasteTop();
        int to = s.emptyPile();
        if (card != null && to >= 0 && s.pile(to).accepts(card)) {
            best.offer(BoardMove.wasteToTableau(to));
        }
    }

    /**
     * The waste card goes onto a non-empty column, preferring the one with the fewest hidden cards.
     */
    static void wasteToBuiltPile(Situation s, BestMove best) {
        Card card = s.state().getTalon().wasteTop();
        if (card == null) return;
        for (int to = 0; to < PILES; to++) {
            TableauPile target = s.pile(to);
            if (!target.isEmpty() && target.accepts(card)) {
                best.offer(BoardMove.wasteToTableau(to), -target.getFaceDownCount());
            }
        }
    }
}
