package Model;

/**
 * The kinds of squares on the Easy board.
 *
 * Medium and Hard will add question squares and surprise squares in the next iteration.
 * We add those types only when we build those levels, so this list never offers something
 * that the board cannot have yet.
 */
public enum SquareType {

    // A normal square of the shared track
    REGULAR,

    // The square marked with a hash sign where the pieces of one color enter the board
    START,

    // A protected square marked with a star. Captures come in iteration 2.
    SAFE,

    // A square with an arrow in one color. A piece of that color turns here into its home path.
    ARROW,

    // One of the colored squares between the arrow and the finish in the middle
    HOME_PATH
}
