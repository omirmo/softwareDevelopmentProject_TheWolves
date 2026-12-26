package Model;

import java.util.Locale;

/**
 * The four player colors of the board.
 *
 * Every player in a game must have a different color, and the color also tells us whose
 * pieces are whose. We list the colors in the order they sit around the board, going
 * clockwise from the top left corner, because the board uses the same order.
 *
 * The model only keeps a readable name here, taken from the texts file of the chosen language.
 * The real screen color is chosen by the view, so the model never needs any GUI class.
 */
public enum PlayerColor {
    GREEN,
    YELLOW,
    BLUE,
    RED;

    /**
     * The name of the color in the chosen language. The texts files call it color.green and so on.
     */
    public String getDisplayName() {
        return Texts.get("color." + name().toLowerCase(Locale.ROOT));
    }

    // Swing combo boxes call toString to show their items, so we return the friendly name
    @Override
    public String toString() {
        return getDisplayName();
    }
}
