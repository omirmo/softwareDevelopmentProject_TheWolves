package View;

import Model.PlayerColor;

import java.awt.Color;

/**
 * Turns the colors of the model into real screen colors.
 *
 * The model only knows the names of the four colors. Picking the exact shade is a question
 * of how things look, so it belongs to the view. We use the same shades as our prototype.
 */
public final class ColorPalette {

    // Nobody should create an object of this class, it only has a static method
    private ColorPalette() {
    }

    public static Color colorFor(PlayerColor playerColor) {
        switch (playerColor) {
            case GREEN:
                return new Color(46, 158, 79);
            case YELLOW:
                return new Color(249, 185, 21);
            case BLUE:
                return new Color(30, 136, 229);
            case RED:
                return new Color(229, 57, 53);
            default:
                throw new IllegalArgumentException("Unknown color " + playerColor);
        }
    }
}
