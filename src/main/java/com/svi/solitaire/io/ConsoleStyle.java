package com.svi.solitaire.io;

import com.svi.solitaire.enums.Colors;
import com.svi.solitaire.enums.Suit;

/** ANSI colors and text layout shared by the console classes. Colors can be switched off. */
final class ConsoleStyle {

    /** Width of the banners, in characters. */
    static final int WIDTH = 78;

    private final boolean useColor;

    /**
     * Creates a style.
     *
     * @param useColor true to use ANSI colors, false for plain text
     */
    ConsoleStyle(boolean useColor) {
        this.useColor = useColor;
    }

    /**
     * Wraps text in an ANSI color; plain text when colors are off.
     *
     * @param color the color to use
     * @param text  the text to color
     * @return the colored text, or the text unchanged when colors are off
     */
    String style(Colors color, String text) {
        if (useColor) {
            return color.colorize(text);
        }
        return text;
    }

    /**
     * Returns the cyan line of equals signs that opens and closes a banner.
     *
     * @return the rule, {@link #WIDTH} characters wide
     */
    String rule() {
        return style(Colors.CYAN, "=".repeat(WIDTH));
    }

    /**
     * Returns the color of a suit: red for hearts and diamonds, no color for clubs and spades.
     *
     * @param suit the suit
     * @return the color to print it in
     */
    static Colors colorOf(Suit suit) {
        if (suit.isRed()) {
            return Colors.RED;
        }
        return Colors.RESET;
    }

    /**
     * Pads plain (uncolored) text on the right.
     *
     * @param text  the text to pad
     * @param width the wanted width
     * @return the text, padded with spaces up to the width
     */
    static String pad(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        return text + " ".repeat(width - text.length());
    }

    /**
     * Indents text so that it is centred in the console width.
     *
     * @param text the text to center
     * @return the indented text
     */
    static String center(String text) {
        int left = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(left) + text;
    }

    /**
     * Returns a title centred in a line of equals signs, such as {@code ===== TITLE =====}.
     *
     * @param title the title text
     * @return the line, {@link #WIDTH} characters wide
     */
    static String titleLine(String title) {
        String padded = " " + title + " ";
        int side = Math.max(0, (WIDTH - padded.length()) / 2);
        return "=".repeat(side) + padded + "=".repeat(Math.max(0, WIDTH - side - padded.length()));
    }
}
