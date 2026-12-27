package View;

import Model.PlayerColor;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the colors of the colorblind mode the way people with color blindness see them.
 *
 * The test turns every color into the color that a person with one kind of color blindness sees,
 * with the matrices of Machado, Oliveira and Fernandes from 2009 at full strength. Protanopia and
 * deuteranopia are the two red green kinds, about 8 of every 100 men and 1 of every 200 women
 * have one of them, and tritanopia is the rare blue yellow kind. Then the test measures how far
 * apart two colors look with the CIE76 delta E, the distance of two colors in Lab, where a bigger
 * number means a bigger difference to the eye.
 *
 * We ask for a delta E of at least 25 between every two players. The red and the green of the
 * normal colors are only about 20 apart for a person with deuteranopia, which is why the mode
 * exists, and the colors of the mode stay more than 30 apart for every kind.
 * Every test method checks one thing only.
 */
public class ColorblindSimulationTest {

    // Two players must look at least this far apart, see the comment of the class
    private static final double FAR_ENOUGH = 25;

    // The matrices of Machado, Oliveira and Fernandes 2009 at full strength, used on linear RGB
    private static final double[][] PROTANOPIA = {
        {0.152286, 1.052583, -0.204868}, {0.114503, 0.786281, 0.099216}, {-0.003882, -0.048116, 1.051998}};
    private static final double[][] DEUTERANOPIA = {
        {0.367322, 0.860646, -0.227968}, {0.280085, 0.672501, 0.047413}, {-0.011820, 0.042940, 0.968881}};
    private static final double[][] TRITANOPIA = {
        {1.255528, -0.076749, -0.178779}, {-0.078411, 0.930809, 0.147602}, {0.004733, 0.691367, 0.303900}};
    // Normal vision changes nothing
    private static final double[][] NORMAL = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};

    // CS01. People with protanopia can tell the four players of the mode apart
    @Test
    void protanopiaKeepsPlayersApart() {
        assertPlayersApart(PROTANOPIA);
    }

    // CS02. People with deuteranopia can tell the four players of the mode apart
    @Test
    void deuteranopiaKeepsPlayersApart() {
        assertPlayersApart(DEUTERANOPIA);
    }

    // CS03. People with tritanopia can tell the four players of the mode apart
    @Test
    void tritanopiaKeepsPlayersApart() {
        assertPlayersApart(TRITANOPIA);
    }

    // CS04. People with normal vision can tell the four players of the mode apart too
    @Test
    void normalVisionKeepsPlayersApart() {
        assertPlayersApart(NORMAL);
    }

    // CS05. The normal red and green look almost the same with deuteranopia, this is why the mode exists
    @Test
    void normalRedAndGreenLookAlikeWithDeuteranopia() {
        double distance = distance(see(new Color(229, 57, 53), DEUTERANOPIA), see(new Color(46, 158, 79), DEUTERANOPIA));

        assertTrue(distance < FAR_ENOUGH, "red and green are " + distance + " apart");
    }

    // CS06. White stays white in every simulation, which shows the matrices are used the right way
    @Test
    void whiteStaysWhite() {
        for (double[][] matrix : new double[][][] {PROTANOPIA, DEUTERANOPIA, TRITANOPIA}) {
            double[] seen = see(Color.WHITE, matrix);
            assertEquals(255, seen[0], 1);
            assertEquals(255, seen[1], 1);
            assertEquals(255, seen[2], 1);
        }
    }

    // Every two players of the colorblind mode look at least FAR_ENOUGH apart through this matrix
    private static void assertPlayersApart(double[][] matrix) {
        PlayerColor[] colors = PlayerColor.values();
        for (int first = 0; first < colors.length; first++) {
            for (int second = first + 1; second < colors.length; second++) {
                double distance = distance(see(ColorPalette.colorblindColorFor(colors[first]), matrix),
                        see(ColorPalette.colorblindColorFor(colors[second]), matrix));
                assertTrue(distance >= FAR_ENOUGH, colors[first] + " and " + colors[second] + " are " + distance + " apart");
            }
        }
    }

    /**
     * The color a person sees through the given matrix, as red, green and blue from 0 to 255.
     * The screen color is first made linear, then the matrix is used, then it goes back to screen color.
     */
    static double[] see(Color color, double[][] matrix) {
        double[] linear = {toLinear(color.getRed()), toLinear(color.getGreen()), toLinear(color.getBlue())};
        double[] seen = new double[3];
        for (int row = 0; row < 3; row++) {
            double sum = 0;
            for (int column = 0; column < 3; column++) {
                sum += matrix[row][column] * linear[column];
            }
            seen[row] = toScreen(sum) * 255;
        }
        return seen;
    }

    // The sRGB rule that turns a screen value from 0 to 255 into light from 0 to 1
    private static double toLinear(double screenValue) {
        double value = screenValue / 255;
        if (value <= 0.04045) {
            return value / 12.92;
        }
        return Math.pow((value + 0.055) / 1.055, 2.4);
    }

    // The sRGB rule back, light from 0 to 1 into a screen value from 0 to 1. Light outside 0 to 1 is cut off first.
    private static double toScreen(double light) {
        double value = Math.min(1, Math.max(0, light));
        if (value <= 0.0031308) {
            return value * 12.92;
        }
        return 1.055 * Math.pow(value, 1 / 2.4) - 0.055;
    }

    // The CIE76 delta E of two colors given as red, green and blue from 0 to 255
    static double distance(double[] one, double[] two) {
        double[] labOne = toLab(one);
        double[] labTwo = toLab(two);
        return Math.sqrt(Math.pow(labOne[0] - labTwo[0], 2) + Math.pow(labOne[1] - labTwo[1], 2)
                + Math.pow(labOne[2] - labTwo[2], 2));
    }

    // Turns red, green and blue from 0 to 255 into Lab, with the white of a normal screen
    private static double[] toLab(double[] rgb) {
        double red = toLinear(rgb[0]);
        double green = toLinear(rgb[1]);
        double blue = toLinear(rgb[2]);
        double x = (0.4124 * red + 0.3576 * green + 0.1805 * blue) / 0.95047;
        double y = 0.2126 * red + 0.7152 * green + 0.0722 * blue;
        double z = (0.0193 * red + 0.1192 * green + 0.9505 * blue) / 1.08883;
        double fx = labPart(x);
        double fy = labPart(y);
        double fz = labPart(z);
        return new double[] {116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz)};
    }

    // The bent curve of Lab, a cube root for normal values and a straight line near black
    private static double labPart(double value) {
        if (value > 0.008856) {
            return Math.cbrt(value);
        }
        return 7.787 * value + 16.0 / 116;
    }
}
