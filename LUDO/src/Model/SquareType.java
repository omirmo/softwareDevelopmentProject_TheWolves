package Model;

/**
 * The kinds of squares on the board.
 *
 * Every square also knows if it is protected. On a protected square pieces of different
 * players may stand together and nobody gets captured there, see FR CAPT 2 in our SRS.
 */
public enum SquareType {

    // A normal square of a shared track
    REGULAR(false),

    // The square marked with a hash sign where the pieces of one color enter the board
    START(true),

    // A protected square marked with a star
    SAFE(true),

    // A square with an arrow in one color. A piece of that color turns here to the next
    // inner track or into its home path. For the other colors it is a regular square.
    ARROW(false),

    // One of the colored squares between the last arrow and the finish in the middle
    HOME_PATH(true),

    // A square with a question mark. Landing on it asks a question of its question level.
    // The SRS says question squares are not protected, so a capture can happen here.
    QUESTION(false),

    // A square with a gift. Landing on it draws one surprise event. It is also protected.
    SURPRISE(true);

    private final boolean protectedSquare;

    SquareType(boolean protectedSquare) {
        this.protectedSquare = protectedSquare;
    }

    /**
     * True when pieces of different players may share this square without a capture.
     */
    public boolean isProtected() {
        return protectedSquare;
    }
}
