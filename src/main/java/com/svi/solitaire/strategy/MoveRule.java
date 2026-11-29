package com.svi.solitaire.strategy;

import com.svi.solitaire.models.BoardMove;

/**
 * The player's rules, from most wanted to least wanted. The order of the constants <em>is</em> the
 * ranking: the player plays what the first rule that finds a move offers, and a rule with several
 * moves keeps the best by its tie-breakers (see {@link BestMove}). There are no scores to add up.
 */
enum MoveRule {

    /** A card that can never be needed in the tableau again goes to its foundation, preferring the higher-numbered pile (rule 2). */
    FREE_TO_FOUNDATION {
        @Override
        void offer(Situation s, BestMove best) {
            BoardScan.wasteToFoundation(s, best, card -> BoardAnalysis.isFree(s.state(), card));
            BoardScan.tableauToFoundation(s, best, card -> BoardAnalysis.isFree(s.state(), card));
        }
    },
    /** A King with a stack on top of hidden cards goes into an empty column, preferring the longest run (rule 3). */
    KING_STACK_TO_EMPTY {
        @Override
        void offer(Situation s, BestMove best) {
            BoardScan.wholeRuns(s, (from, to, source, target) -> {
                if (source.getFaceDownCount() > 0 && target.isEmpty()) {
                    best.offer(BoardMove.tableauToTableau(from, to, source.getFaceUpCount()), source.getFaceUpCount());
                }
            });
        }
    },
    /** Move a whole face-up run onto another pile to turn a hidden card over, preferring the higher-numbered source pile, then the target with fewer hidden cards (rule 1). */
    FLIP {
        @Override
        void offer(Situation s, BestMove best) {
            BoardScan.wholeRuns(s, (from, to, source, target) -> {
                if (source.getFaceDownCount() > 0 && !target.isEmpty()) {
                    best.offer(BoardMove.tableauToTableau(from, to, source.getFaceUpCount()), from, -target.getFaceDownCount());
                }
            });
        }
    },
    /** A King from the waste goes into an empty column (rule 3). */
    WASTE_KING_TO_EMPTY {
        @Override
        void offer(Situation s, BestMove best) {
            BoardScan.wasteToEmptyPile(s, best);
        }
    },
    /** Move a whole run away to empty a column, when a King is ready to fill it, preferring the higher-numbered source pile (rules 3 and 4). */
    EMPTY_A_COLUMN {
        @Override
        void offer(Situation s, BestMove best) {
            if (s.kingReady()) {
                BoardScan.emptyAColumn(s, best);
            }
        }
    },
    /** A waste card goes onto the tableau, preferring the pile with the fewest hidden cards. */
    WASTE_TO_TABLEAU {
        @Override
        void offer(Situation s, BestMove best) {
            BoardScan.wasteToBuiltPile(s, best);
        }
    },
    /** Stuck: a tableau card that might still be needed goes to the foundation anyway, preferring the higher-numbered pile. */
    STUCK_TABLEAU_TO_FOUNDATION {
        @Override
        void offer(Situation s, BestMove best) {
            if (s.stuck()) {
                BoardScan.tableauToFoundation(s, best, card -> true);
            }
        }
    },
    /** Stuck: a waste card that might still be needed goes to the foundation anyway. */
    STUCK_WASTE_TO_FOUNDATION {
        @Override
        void offer(Situation s, BestMove best) {
            if (s.stuck()) {
                BoardScan.wasteToFoundation(s, best, card -> true);
            }
        }
    },
    /** Stuck: shift part of a run to uncover a card the foundation can take, preferring the higher-numbered source pile. */
    STUCK_UNCOVER {
        @Override
        void offer(Situation s, BestMove best) {
            if (s.stuck()) {
                BoardScan.uncoveringRuns(s, best);
            }
        }
    },
    /** Stuck: empty a column even though no King is ready, preferring the higher-numbered source pile. */
    STUCK_EMPTY_A_COLUMN {
        @Override
        void offer(Situation s, BestMove best) {
            if (s.stuck()) {
                BoardScan.emptyAColumn(s, best);
            }
        }
    },
    /** Draw from the stock, the last resort (rule 5), unless no talon card could ever be played. */
    DRAW {
        @Override
        void offer(Situation s, BestMove best) {
            if (!s.talonUseless() && s.state().getTalon().stockSize() > 0) {
                best.offer(BoardMove.draw());
            }
        }
    },
    /** Turn the waste back into the stock, after every draw, unless no talon card could ever be played. */
    RECYCLE {
        @Override
        void offer(Situation s, BestMove best) {
            var talon = s.state().getTalon();
            if (!s.talonUseless() && talon.stockSize() == 0 && talon.wasteSize() > 0) {
                best.offer(BoardMove.recycle());
            }
        }
    };

    /**
     * Offers every move this rule wants in the situation. Offers nothing when the rule does not apply.
     *
     * @param s    the situation
     * @param best receives the offers
     */
    abstract void offer(Situation s, BestMove best);
}
