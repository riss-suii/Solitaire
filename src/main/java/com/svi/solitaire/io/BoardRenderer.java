package com.svi.solitaire.io;

import com.svi.solitaire.constants.GameConstants;
import com.svi.solitaire.enums.Colors;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.models.Card;

import java.util.ArrayList;
import java.util.List;

/** Turns a {@link GameState} into the lines of text that show the board. It prints nothing itself. */
final class BoardRenderer {

    private static final String FACE_DOWN = "[####]";
    private static final String EMPTY_SLOT = "[    ]";
    private static final int CELL_WIDTH = 6;
    private static final int STOCK_COLUMN_WIDTH = 14;
    private static final int WASTE_COLUMN_WIDTH = 21;
    private static final List<Suit> FOUNDATION_ORDER =
            List.of(Suit.SPADES, Suit.HEARTS, Suit.DIAMONDS, Suit.CLUBS);
    private static final int PILES = GameConstants.TABLEAU_PILE_COUNT;

    private final ConsoleStyle style;

    /**
     * Creates a renderer.
     *
     * @param style decides whether the lines contain colors
     */
    BoardRenderer(ConsoleStyle style) {
        this.style = style;
    }

    /**
     * Renders the stock, waste, foundations and the seven tableau piles.
     *
     * @param state the position to show
     * @return the lines to print, one per list element, ending with a blank line
     */
    List<String> render(GameState state) {
        List<String> lines = new ArrayList<>();
        lines.add(ConsoleStyle.pad("STOCK", STOCK_COLUMN_WIDTH)
                + ConsoleStyle.pad("WASTE", WASTE_COLUMN_WIDTH) + "FOUNDATIONS");
        lines.add(stockText(state) + wasteText(state) + foundationsText(state));
        lines.add("");

        StringBuilder header = new StringBuilder();
        int rows = 1;
        for (int pile = 0; pile < PILES; pile++) {
            header.append(String.format("  %-" + (CELL_WIDTH - 1) + "d", pile + 1));
            rows = Math.max(rows, state.getTableauSize(pile));
        }
        lines.add(header.toString());

        for (int row = 0; row < rows; row++) {
            StringBuilder line = new StringBuilder();
            for (int pile = 0; pile < PILES; pile++) {
                if (pile > 0) {
                    line.append(' ');
                }
                line.append(tableauCell(state, pile, row));
            }
            lines.add(line.toString());
        }
        lines.add("");
        return lines;
    }

    /** The stock column: a face-down card with the number of cards left, or an empty slot. */
    private String stockText(GameState state) {
        if (state.getTalon().stockSize() == 0) {
            return ConsoleStyle.pad(EMPTY_SLOT, STOCK_COLUMN_WIDTH);
        }
        String count = " x" + state.getTalon().stockSize();
        return style.style(Colors.GRAY, FACE_DOWN) + ConsoleStyle.pad(count, STOCK_COLUMN_WIDTH - CELL_WIDTH);
    }

    /** The last cards of the waste (1 or 3 depending on draw mode); the playable top card is blue. */
    private String wasteText(GameState state) {
        int waste = state.getTalon().wasteSize();
        if (waste == 0) {
            return ConsoleStyle.pad(EMPTY_SLOT, WASTE_COLUMN_WIDTH);
        }
        int shown = Math.min(state.getDrawMode().getCount(), waste);
        StringBuilder text = new StringBuilder();
        for (int i = waste - shown; i < waste; i++) {
            Card card = state.getTalon().getCard(i);
            Colors color = ConsoleStyle.colorOf(card.getSuit());
            if (i == waste - 1) {
                color = Colors.CYAN;
            }
            text.append(style.style(color, cardCell(card)));
        }
        return text + " ".repeat(Math.max(0, WASTE_COLUMN_WIDTH - shown * CELL_WIDTH));
    }

    /** The four foundation tops in display order; an empty foundation shows its suit letter. */
    private String foundationsText(GameState state) {
        StringBuilder text = new StringBuilder();
        for (Suit suit : FOUNDATION_ORDER) {
            Card top = state.getFoundation().top(suit);
            if (top == null) {
                text.append(style.style(ConsoleStyle.colorOf(suit), "[  " + suit.getSymbol() + " ]"));
            } else {
                text.append(style.style(ConsoleStyle.colorOf(top.getSuit()), cardCell(top)));
            }
        }
        return text.toString();
    }

    /** One cell of the tableau grid: a face-down card, a face-up card, an empty slot or blank space. */
    private String tableauCell(GameState state, int pile, int row) {
        int size = state.getTableauSize(pile);
        if (row >= size) {
            if (row == 0) {
                return style.style(Colors.GRAY, EMPTY_SLOT);
            }
            return " ".repeat(CELL_WIDTH);
        }
        if (row < size - state.getFaceUpCount(pile)) {
            return style.style(Colors.GRAY, FACE_DOWN);
        }
        Card card = state.getTableauCard(pile, row);
        return style.style(ConsoleStyle.colorOf(card.getSuit()), cardCell(card));
    }

    /** Formats a card as {@code [ 4-H]} or {@code [10-H]}: right-aligned in four characters. */
    private static String cardCell(Card card) {
        return "[" + String.format("%4s", card) + "]";
    }
}
