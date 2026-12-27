package View;

import Model.AppSettings;
import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import Model.Square;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the marks on the board, the shields of the Double Blocks and the short marks of a move.
 *
 * The tests move real pieces on a real board of the model, no window is opened.
 * How the marks look was checked by hand in the running game.
 * Every test method checks one thing only, and every test turns the marks back on at the end.
 */
public class BoardMarksTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private final Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
    private final Player blue = new Player("Omri", PlayerColor.BLUE);
    private final Player red = new Player("Dana", PlayerColor.RED);
    private final List<Player> players = List.of(blue, red);

    @AfterEach
    void marksOn() {
        BoardOptions.setMarks(new AppSettings(null), true);
    }

    // The square a piece stands on
    private Square squareOf(GamePiece piece) {
        return board.getSquareOnRoute(piece.getOwnerColor(), piece.getRoutePosition());
    }

    // MK01. Two pieces of one player on one square are a Double Block in the color of that player
    @Test
    void twoPiecesMakeABlock() {
        blue.getPieces().get(0).moveFromCastleToStartTile();
        blue.getPieces().get(1).moveFromCastleToStartTile();

        Map<Square, PlayerColor> blocks = BoardMarks.findBlocks(board, players);

        assertEquals(Map.of(squareOf(blue.getPieces().get(0)), PlayerColor.BLUE), blocks);
    }

    // MK02. One piece alone is no block
    @Test
    void onePieceIsNoBlock() {
        blue.getPieces().get(0).moveFromCastleToStartTile();

        assertTrue(BoardMarks.findBlocks(board, players).isEmpty());
    }

    // MK03. Pieces of two players on one square are no block
    @Test
    void twoPlayersAreNoBlock() {
        GamePiece bluePiece = blue.getPieces().get(0);
        bluePiece.moveFromCastleToStartTile();
        GamePiece redPiece = red.getPieces().get(0);
        redPiece.moveFromCastleToStartTile();
        // The red piece walks around the board until it stands on the blue start square
        while (squareOf(redPiece) != squareOf(bluePiece)) {
            redPiece.moveForwardOnRoute(1);
        }

        assertTrue(BoardMarks.findBlocks(board, players).isEmpty());
    }

    // MK04. The pieces waiting in the castle make no block
    @Test
    void castleIsNoBlock() {
        assertTrue(BoardMarks.findBlocks(board, players).isEmpty());
    }

    // MK05. Two pieces on one square of their home path get no shield, nobody else can come there
    @Test
    void homePathGetsNoShield() {
        for (int index = 0; index < 2; index++) {
            GamePiece piece = blue.getPieces().get(index);
            piece.moveFromCastleToStartTile();
            piece.moveForwardOnRoute(board.getFinishPosition() - 2);
        }

        assertTrue(BoardMarks.findBlocks(board, players).isEmpty());
    }

    // MK06. A piece that moved gets a ring on the square where it landed
    @Test
    void movedPieceGetsARing() {
        GamePiece piece = red.getPieces().get(0);
        piece.moveFromCastleToStartTile();
        Map<GamePiece, Integer> before = BoardChanges.picture(players);
        piece.moveForwardOnRoute(4);

        List<BoardMarks.EventMark> marks = BoardMarks.marksBetween(board, before, BoardChanges.picture(players));

        assertEquals(1, marks.size());
        assertEquals(BoardMarks.Kind.LANDED, marks.get(0).kind);
        assertEquals(squareOf(piece), marks.get(0).square);
    }

    // MK07. A captured piece gets a cross on the square it was sent home from
    @Test
    void capturedPieceGetsACross() {
        GamePiece piece = red.getPieces().get(0);
        piece.moveFromCastleToStartTile();
        piece.moveForwardOnRoute(4);
        Square lastSquare = squareOf(piece);
        Map<GamePiece, Integer> before = BoardChanges.picture(players);
        piece.sendBackToCastle();

        BoardMarks.EventMark mark = BoardMarks.marksBetween(board, before, BoardChanges.picture(players)).get(0);

        assertEquals(BoardMarks.Kind.SENT_HOME, mark.kind);
        assertEquals(lastSquare, mark.square);
        assertEquals(PlayerColor.RED, mark.color);
    }

    // MK08. A piece that leaves the castle gets a ring on its start square
    @Test
    void leavingTheCastleGetsARing() {
        Map<GamePiece, Integer> before = BoardChanges.picture(players);
        red.getPieces().get(0).moveFromCastleToStartTile();

        BoardMarks.EventMark mark = BoardMarks.marksBetween(board, before, BoardChanges.picture(players)).get(0);

        assertEquals(board.getStartSquare(PlayerColor.RED), mark.square);
    }

    // MK09. A short mark starts strong, fades evenly and is gone at the end of its life
    @Test
    void markFadesAway() {
        assertEquals(BoardMarks.FIRST_ALPHA, BoardMarks.alphaAt(0));
        assertEquals(BoardMarks.FIRST_ALPHA / 2, BoardMarks.alphaAt(BoardMarks.LIFE_MILLIS / 2));
        assertEquals(0, BoardMarks.alphaAt(BoardMarks.LIFE_MILLIS));
    }

    // MK10. The marks choice is saved and read again the next time the game starts
    @Test
    void marksChoiceIsKept() {
        File settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        BoardOptions.setMarks(new AppSettings(settingsFile), false);
        BoardOptions.setMarks(new AppSettings(null), true);

        BoardOptions.load(new AppSettings(settingsFile));

        assertFalse(BoardOptions.isMarks());
    }
}
