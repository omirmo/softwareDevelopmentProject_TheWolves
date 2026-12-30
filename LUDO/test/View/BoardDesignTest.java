package View;

import Model.DifficultyLevel;
import Model.GamePiece;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the drawing of the board of our design, the card under it, the castles and the
 * pieces that stand in them.
 *
 * The tests paint into a picture in memory, no window is opened. Every test method checks one thing
 * only, and every test goes back to the light look at its end.
 */
public class BoardDesignTest {

    private GameSession game;
    private BoardPanel boardPanel;

    @BeforeEach
    void makeABoard() {
        game = new GameSession(DifficultyLevel.HARD, List.of(new Player("Dana", PlayerColor.GREEN),
                new Player("Omer", PlayerColor.YELLOW)), new Random(7));
        boardPanel = new BoardPanel();
        boardPanel.setSize(800, 640);
        boardPanel.showBoard(game.getBoard(), game.getPlayers());
    }

    @AfterEach
    void backToLight() {
        Look.setDarkColors(false);
    }

    private BufferedImage painted() {
        BufferedImage picture = new BufferedImage(800, 640, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        boardPanel.paint(pen);
        pen.dispose();
        return picture;
    }

    // BD01. The background of the game shows around the card of the board
    @Test
    void backgroundShowsAroundTheBoard() {
        BufferedImage picture = painted();
        assertEquals(0, picture.getRGB(5, 320) >>> 24);
        assertEquals(0, picture.getRGB(795, 320) >>> 24);
    }

    // BD02. The whole board of the largest level is inside the panel
    @Test
    void everyPieceIsInsideThePanel() {
        painted();
        for (Player player : game.getPlayers()) {
            for (GamePiece piece : player.getPieces()) {
                assertTrue(new Rectangle(0, 0, 800, 640).contains(boardPanel.areaOf(piece)));
            }
        }
    }

    // BD03. A piece in the castle stands there in the color of its player
    @Test
    void pieceHasTheColorOfItsPlayer() {
        BufferedImage picture = painted();
        Rectangle area = boardPanel.areaOf(game.getPlayers().get(0).getPieces().get(0));
        Color body = new Color(picture.getRGB((int) area.getCenterX(), (int) area.getCenterY() + area.height / 8));
        Color green = ColorPalette.colorFor(PlayerColor.GREEN);
        assertTrue(Math.abs(body.getGreen() - green.getGreen()) < 30);
        assertTrue(body.getGreen() > body.getRed() + 60);
    }

    // BD04. The board changes to the dark look at once, without a new game
    @Test
    void boardFollowsTheLook() {
        painted();
        List<GamePiece> pieces = game.getPlayers().get(0).getPieces();
        // The place between the four waiting pieces is the inside of the castle
        Rectangle first = boardPanel.areaOf(pieces.get(0));
        Rectangle last = boardPanel.areaOf(pieces.get(3));
        int x = (int) (first.getCenterX() + last.getCenterX()) / 2;
        int y = (int) (first.getCenterY() + last.getCenterY()) / 2;

        assertEquals(Shade.CARD.get(false).getRGB(), painted().getRGB(x, y));
        Look.setDarkColors(true);
        assertEquals(Shade.CARD.get(true).getRGB(), painted().getRGB(x, y));
    }

    // BD05. A color in the middle of black and white is grey
    @Test
    void mixIsBetweenTwoColors() {
        assertEquals(new Color(128, 128, 128), BoardPanel.mix(Color.BLACK, Color.WHITE, 0.5));
        assertEquals(Color.RED, BoardPanel.mix(Color.RED, Color.BLUE, 0));
    }

    // BD06. The gift is easy to see on the squares of both looks
    @Test
    void giftIsEasyToSee() {
        for (boolean dark : new boolean[] {false, true}) {
            Look.setDarkColors(dark);
            assertTrue(LookTest.contrast(BoardPanel.surpriseColor(), Look.colors().getSquare()) >= 3);
        }
    }
}
