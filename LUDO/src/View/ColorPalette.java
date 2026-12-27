package View;

import Model.PlayerColor;
import Model.QuestionDifficulty;

import java.awt.Color;

/**
 * Turns the colors of the model into real screen colors.
 *
 * The model only knows the names of the four colors. Picking the exact shade is a question
 * of how things look, so it belongs to the view. We use the same shades as our prototype.
 *
 * In the colorblind mode of the Board tab the four players get other shades. About 8 of every
 * 100 men and 1 of every 200 women are born with a color vision deficiency, mostly of the red green
 * kind, and red and green are exactly two of the Ludo players. The shades come from the Okabe and
 * Ito palette, made popular by Bang Wong in Nature Methods 2011. Only the blue is darker than the
 * blue of that palette, because its blue and its bluish green look alike to people with the rare
 * blue yellow kind. ColorblindSimulationTest checks all four shades for every kind.
 * WCAG 2.2 rule 1.4.1 says color must never be the only way to tell things apart, so the mode
 * also gives every player a shape, see ColorMarks.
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
        // The colorblind mode has its own shades, see colorblindColorFor
        if (BoardOptions.isColorblind()) {
            return colorblindColorFor(playerColor);
        }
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

    /**
     * The shades of the colorblind mode. Green becomes the bluish green 009E73 of Okabe and Ito,
     * yellow their yellow F0E442, red their vermillion D55E00, and blue a deep blue 0048BA.
     */
    static Color colorblindColorFor(PlayerColor playerColor) {
        switch (playerColor) {
            case GREEN:
                return new Color(0, 158, 115);
            case YELLOW:
                return new Color(240, 228, 66);
            case BLUE:
                return new Color(0, 72, 186);
            case RED:
                return new Color(213, 94, 0);
            default:
                throw new IllegalArgumentException("Unknown color " + playerColor);
        }
    }
}
