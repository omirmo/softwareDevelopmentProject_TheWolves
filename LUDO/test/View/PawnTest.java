package View;

import Model.AppSettings;
import Model.PlayerColor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the drawing of one game piece that stands on the board.
 *
 * The piece is painted into a picture in memory, no window is opened. In all the tests the middle of
 * its foot is at 100 and 150, and the foot is 60 points wide. Every test method checks one thing only.
 */
public class PawnTest {

    private final Pawn red = new Pawn(PlayerColor.RED, 100, 150, 60);

    @AfterEach
    void colorblindOff() {
        BoardOptions.setColorblind(new AppSettings(null), false);
    }

    private static BufferedImage painted(Pawn pawn) {
        BufferedImage picture = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        pawn.draw(pen, 1);
        pen.dispose();
        return picture;
    }

    // PN01. The piece is higher than it is wide, like a piece that stands
    @Test
    void pieceStands() {
        Rectangle area = red.getOutline().getBounds();
        assertTrue(area.height > area.width * 1.3);
    }

    // PN02. The foot fills the whole width the board gives the piece
    @Test
    void footFillsTheWidth() {
        assertEquals(60, red.getOutline().getBounds2D().getWidth(), 0.5);
    }

    // PN03. A click on the head, on the body or on the foot is a click on the piece
    @Test
    void everyPartCanBeClicked() {
        assertTrue(red.getOutline().contains(100, 90));
        assertTrue(red.getOutline().contains(100, 125));
        assertTrue(red.getOutline().contains(80, 148));
    }

    // PN04. A click beside the thin neck is not on the piece
    @Test
    void besideTheNeckIsNotThePiece() {
        assertFalse(red.getOutline().contains(75, 120));
    }

    // PN05. The left side of the body is brighter than the right side, that makes it look round
    @Test
    void lightComesFromTheLeft() {
        BufferedImage picture = painted(red);
        Color left = new Color(picture.getRGB(92, 128));
        Color right = new Color(picture.getRGB(108, 128));
        assertTrue(left.getGreen() > right.getGreen() + 30);
    }

    // PN06. On a tiny board the head gets wider, so the number still has room
    @Test
    void smallPieceHasABigHead() {
        Pawn small = new Pawn(PlayerColor.RED, 100, 150, 13);
        // A normal head would end 4 points from the middle, the big one still is there after 5 points
        assertTrue(small.getOutline().contains(105, 150 - 13 * Pawn.HEIGHT + 6));
    }

    // PN07. In the colorblind mode the head has the shape of the color. The upper corner of a square
    // head is part of the piece, and with a round head it is not.
    @Test
    void headHasTheShapeOfTheColor() {
        double cornerX = 100 + 60 * 0.3;
        double cornerY = 150 - 60 * Pawn.HEIGHT + 7;
        assertFalse(new Pawn(PlayerColor.YELLOW, 100, 150, 60).getOutline().contains(cornerX, cornerY));
        BoardOptions.setColorblind(new AppSettings(null), true);
        assertTrue(new Pawn(PlayerColor.YELLOW, 100, 150, 60).getOutline().contains(cornerX, cornerY));
    }

    // PN08. The ring of a piece that may move shows around the piece
    @Test
    void ringShowsAroundThePiece() {
        BufferedImage picture = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        red.drawRing(pen, Color.BLACK);
        red.draw(pen, 1);
        pen.dispose();
        int besideTheFoot = (int) red.getOutline().getBounds().getMaxX() + 1;
        assertEquals(Color.BLACK.getRGB(), picture.getRGB(besideTheFoot, 149));
    }

    // PN09. The number is written on the head
    @Test
    void numberIsOnTheHead() {
        BufferedImage picture = painted(red);
        BufferedImage other = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = other.createGraphics();
        red.draw(pen, 4);
        pen.dispose();
        boolean different = false;
        for (int x = 85; x < 115; x++) {
            different = different || picture.getRGB(x, 95) != other.getRGB(x, 95);
        }
        assertTrue(different);
        // The foot has no number, so it stays the same
        assertEquals(picture.getRGB(100, 155), other.getRGB(100, 155));
        assertNotEquals(0, picture.getRGB(100, 155));
    }
}
