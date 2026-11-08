package Model;

/**
 * The four player colors of the board.
 *
 * Every player in a game must have a different color, and the color also tells us whose
 * pieces are whose. We list the colors in the order they sit around the board, going
 * clockwise from the top left corner, because the board uses the same order.
 *
 * The model only keeps a readable name here. The real screen color is chosen by the view,
 * so the model never needs any GUI class.
 */
public enum PlayerColor {
    GREEN("Green"),
    YELLOW("Yellow"),
    BLUE("Blue"),
    RED("Red");

    private final String displayName;

    PlayerColor(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    // Swing combo boxes call toString to show their items, so we return the friendly name
    @Override
    public String toString() {
        return displayName;
    }
}
