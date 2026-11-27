package View;

import Model.PlayerColor;
import Model.QuestionDifficulty;

import java.awt.Color;

/**
 * Turns the colors of the model into real screen colors.
 *
 * The model only knows the names of the four colors. Picking the exact shade is a question
 * of how things look, so it belongs to the view. We use the same shades as our prototype.
 */
public final class ColorPalette {

    // The purple of the gift on a surprise square
    public static final Color SURPRISE_COLOR = new Color(123, 31, 162);

    // Nobody should create an object of this class, it only has static methods
    private ColorPalette() {
    }

    /**
     * The light background of a question square. The SRS colors the question levels green,
     * yellow and red, like the table in the spec.
     */
    public static Color lightColorFor(QuestionDifficulty questionLevel) {
        switch (questionLevel) {
            case EASY:
                return new Color(200, 235, 205);
            case MEDIUM:
                return new Color(255, 236, 170);
            case HARD:
                return new Color(250, 205, 205);
            default:
                throw new IllegalArgumentException("Unknown question level " + questionLevel);
        }
    }

    /**
     * The dark color of the question mark, so it stays easy to read on the light background.
     */
    public static Color darkColorFor(QuestionDifficulty questionLevel) {
        switch (questionLevel) {
            case EASY:
                return new Color(27, 94, 32);
            case MEDIUM:
                return new Color(130, 90, 0);
            case HARD:
                return new Color(183, 28, 28);
            default:
                throw new IllegalArgumentException("Unknown question level " + questionLevel);
        }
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
