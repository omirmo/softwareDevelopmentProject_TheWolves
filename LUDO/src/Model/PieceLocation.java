package Model;

/**
 * The three big stages a game piece goes through.
 *
 * A piece starts in the castle, then it walks along its route on the board, and at the
 * end it reaches the finish in the middle of the board. The exact square of a piece that
 * is on the board is kept in the piece as a position on its route.
 */
public enum PieceLocation {

    // The piece waits in the castle of its owner. Every piece starts the game here.
    IN_CASTLE,

    // The piece left the castle and is on the shared track or on its home path.
    ON_BOARD,

    // The piece reached the finish in the middle of the board and stays there.
    FINISHED
}
