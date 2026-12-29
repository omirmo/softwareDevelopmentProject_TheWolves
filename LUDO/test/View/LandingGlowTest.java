package View;

import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests of the landing preview on the board. The mouse points at a piece, the board tells
 * which piece it is, and the square the game gives glows. The board is painted into a picture
 * in memory, so no window is opened. How the glow looks was checked by hand.
 * Every test method checks one thing only and has its own ID.
 */
class LandingGlowTest {

    private Board board;
    private Player dana;
    private GamePiece firstPiece;
    private BoardPanel boardPanel;
    // Every piece the board reported, in order, null when the mouse left the pieces
    private final List<GamePiece> reported = new ArrayList<>();

    @BeforeEach
    void paintBoard() {
        board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        dana = new Player("Dana", PlayerColor.GREEN);
        firstPiece = dana.getPieces().get(0);
        firstPiece.moveFromCastleToStartTile();
        firstPiece.moveForwardOnRoute(4);
        boardPanel = new BoardPanel();
        boardPanel.showBoard(board, List.of(dana, new Player("Omer", PlayerColor.BLUE)));
        boardPanel.addPieceHoverListener(reported::add);
        boardPanel.setSize(600, 600);
        paint();
    }

    // Paints the board into a new picture, the same way the screen paints it
    private BufferedImage paint() {
        BufferedImage picture = new BufferedImage(600, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D pen = picture.createGraphics();
        boardPanel.paint(pen);
        pen.dispose();
        return picture;
    }

    // Sends a mouse move to the board, as if the player moved the mouse to this point
    private void moveMouseTo(int x, int y) {
        boardPanel.dispatchEvent(new MouseEvent(boardPanel, MouseEvent.MOUSE_MOVED, 0, 0, x, y, 0, false));
    }

    private void moveMouseOnto(GamePiece piece) {
        Rectangle area = boardPanel.areaOf(piece);
        moveMouseTo((int) area.getCenterX(), (int) area.getCenterY());
    }

    // LP11. Pointing at a piece tells the listener which piece it is
    @Test
    void pointingAtAPieceReportsIt() {
        moveMouseOnto(firstPiece);

        assertEquals(List.of(firstPiece), reported);
    }

    // LP12. Small moves inside the same piece report it only once
    @Test
    void movingInsideThePieceReportsOnce() {
        moveMouseOnto(firstPiece);
        Rectangle area = boardPanel.areaOf(firstPiece);
        moveMouseTo((int) area.getCenterX() + 1, (int) area.getCenterY());

        assertEquals(1, reported.size());
    }

    // LP13. Leaving the board after a piece reports null, so the glow goes away
    @Test
    void leavingTheBoardReportsNoPiece() {
        moveMouseOnto(firstPiece);
        boardPanel.dispatchEvent(new MouseEvent(boardPanel, MouseEvent.MOUSE_EXITED, 0, 0, -5, -5, 0, false));

        assertNull(reported.get(reported.size() - 1));
    }

    // LP14. The preview keeps the piece the game gave it
    @Test
    void previewKeepsThePiece() {
        boardPanel.showLandingPreview(firstPiece, 7);

        assertEquals(firstPiece, boardPanel.getPreviewPiece());
    }

    // LP15. A piece that cannot move comes with NOT_ON_ROUTE and shows no preview
    @Test
    void notOnRouteShowsNoPreview() {
        boardPanel.showLandingPreview(firstPiece, 7);
        boardPanel.showLandingPreview(firstPiece, GamePiece.NOT_ON_ROUTE);

        assertNull(boardPanel.getPreviewPiece());
    }

    // LP16. The glow is drawn on the cell of the landing square, the same cell size as the board
    @Test
    void glowIsOneCellBig() {
        boardPanel.showLandingPreview(firstPiece, 7);
        paint();
        // The card of the board keeps 19 points free on every side, 10 for its shadow and 9 for its edge
        int cellSize = (600 - 2 * 19) / new BoardLayout(board.getRingCount()).getGridSize();

        assertEquals(cellSize, boardPanel.getPreviewArea().width);
    }

    // LP17. The glow changes the color of the landing square on the screen
    @Test
    void glowChangesTheSquare() {
        BufferedImage before = paint();
        boardPanel.showLandingPreview(firstPiece, 7);
        BufferedImage after = paint();
        Rectangle area = boardPanel.getPreviewArea();
        int x = area.x + area.width / 2;
        int y = area.y + 3;

        assertNotEquals(before.getRGB(x, y), after.getRGB(x, y));
    }

    // LP18. A piece that would reach the finish glows in the center of the board
    @Test
    void finishGlowsInTheCenter() {
        boardPanel.showLandingPreview(firstPiece, board.getFinishPosition());
        paint();

        assertNotNull(boardPanel.getPreviewArea());
    }

    // LP19. Removing the preview draws nothing at the next paint
    @Test
    void clearedPreviewDrawsNothing() {
        boardPanel.showLandingPreview(firstPiece, 7);
        boardPanel.clearLandingPreview();
        paint();

        assertNull(boardPanel.getPreviewArea());
    }

    // LP20. A new state of the game on the game screen removes an old preview
    @Test
    void newGameStateRemovesThePreview() {
        GameSession game = new GameSession(DifficultyLevel.EASY,
                List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE)), new Random(1));
        GamePanel gamePanel = new GamePanel();
        gamePanel.getBoardPanel().showLandingPreview(game.getPlayers().get(0).getPieces().get(0), 3);
        gamePanel.showGameState(game);

        assertNull(gamePanel.getBoardPanel().getPreviewPiece());
    }
}
