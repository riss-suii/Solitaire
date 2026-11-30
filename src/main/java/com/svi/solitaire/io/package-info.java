/**
 * Everything that reads from or writes to the outside world.
 *
 * <p>Reading: {@link com.svi.solitaire.io.FileLoader} loads and validates a deck file, and
 * {@link com.svi.solitaire.io.InputHandler} asks the user for choices. Writing:
 * {@link com.svi.solitaire.io.ConsoleDisplay} and {@link com.svi.solitaire.io.SimulationDisplay} print
 * menus, boards and results, with {@link com.svi.solitaire.io.BoardRenderer},
 * {@link com.svi.solitaire.io.MoveDescriber} and {@link com.svi.solitaire.io.ConsoleStyle} doing the
 * drawing and wording.
 */
package com.svi.solitaire.io;
