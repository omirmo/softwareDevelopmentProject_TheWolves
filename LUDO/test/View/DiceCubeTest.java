package View;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Unit tests of the die that is drawn as a real cube.
 *
 * The tests turn the cube and look at a picture in the memory, so no window is opened. How nice the
 * dice look was checked by hand in the running game. Every test method checks one thing only.
 */
public class DiceCubeTest {

    // Draws one die on an empty picture of 100 by 100 points
    private static BufferedImage pictureOf(int face, int highestNumber) {
        BufferedImage picture = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        DiceCube.draw(pen, 50, 50, 50, DiceCube.restingOn(face), highestNumber, Color.WHITE, Color.BLACK);
        pen.dispose();
        return picture;
    }

    // DC01. A die that stopped on a face shows this face on top, for all six faces
    @Test
    void restingFaceIsOnTop() {
        for (int face = 1; face <= 6; face++) {
            assertEquals(face, DiceCube.faceOnTop(DiceCube.restingOn(face)));
        }
    }

    // DC02. A die cannot stop on a face it does not have
    @Test
    void noFaceOutsideOneToSix() {
        assertThrows(IllegalArgumentException.class, () -> DiceCube.restingOn(0));
        assertThrows(IllegalArgumentException.class, () -> DiceCube.restingOn(7));
    }

    // DC03. When the die is turned upside down, the face 1 goes under it and the face 6 is on top
    @Test
    void upsideDownShowsTheOtherSide() {
        assertEquals(1, DiceCube.faceOnTop(DiceCube.Turn.NONE));
        assertEquals(6, DiceCube.faceOnTop(DiceCube.Turn.around(1, 0, 0, Math.PI)));
    }

    // DC04. A whole turn brings the die back to the same face
    @Test
    void wholeTurnChangesNothing() {
        DiceCube.Turn turned = DiceCube.restingOn(4).then(DiceCube.Turn.around(1, 2, 3, 2 * Math.PI));
        assertEquals(4, DiceCube.faceOnTop(turned));
    }

    // DC05. The Boost die has only the numbers 1, 2 and 3, each of them two times
    @Test
    void boostDieHasOnlyItsNumbers() {
        int[] times = new int[7];
        for (int face = 1; face <= 6; face++) {
            times[DiceCube.numberOn(face, 3)]++;
        }
        assertEquals(2, times[1]);
        assertEquals(2, times[2]);
        assertEquals(2, times[3]);
    }

    // DC06. A die with six numbers has every number one time
    @Test
    void usualDieHasEveryNumber() {
        Set<Integer> numbers = new HashSet<>();
        for (int face = 1; face <= 6; face++) {
            numbers.add(DiceCube.numberOn(face, 6));
        }
        assertEquals(6, numbers.size());
    }

    // DC07. The top of the die is bright and its side is darker, that is what makes it look like a cube
    @Test
    void sideIsDarkerThanTheTop() {
        BufferedImage picture = pictureOf(1, 6);
        int top = new Color(picture.getRGB(45, 24)).getGreen();
        int side = new Color(picture.getRGB(40, 82)).getGreen();
        assertTrue(top > side + 20, "top " + top + " side " + side);
    }

    // DC08. Nothing is drawn far away from the die
    @Test
    void cornersStayEmpty() {
        BufferedImage picture = pictureOf(6, 6);
        assertEquals(0, picture.getRGB(0, 0));
        assertEquals(0, picture.getRGB(99, 99));
    }
}
