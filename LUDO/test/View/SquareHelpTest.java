package View;

import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.Language;
import Model.Player;
import Model.PlayerColor;
import Model.Square;
import Model.SquareType;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the explanations of the squares that show when the mouse rests on the board.
 *
 * The board is painted into a picture in memory, no window is opened. Every test method checks one
 * thing only, and every test puts English back at the end.
 */
public class SquareHelpTest {

    private Board board;
    private BoardLayout layout;
    private SquareHelp help;

    @BeforeEach
    void makeAHardBoard() {
        Texts.setLanguage(Language.ENGLISH);

        board = BoardFactory.createBoard(DifficultyLevel.HARD, new Random(3));
        layout = new BoardLayout(board.getRingCount());
        help = new SquareHelp(board, layout);
    }

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    private String textAt(Point cell) {
        return help.textAt(cell.x, cell.y);
    }

    // SH01. Every square of every ring has the explanation of its own kind
    @Test
    void everyRingSquareIsExplained() {
        for (int ring = 0; ring < board.getRingCount(); ring++) {
            for (Square square : board.getRing(ring)) {
                assertEquals(Texts.get(SquareHelp.nameFor(square)), textAt(layout.getTrackCell(square)));
            }
        }
    }

    // SH02. The explanation of a question square says how many squares its level moves a piece
    @Test
    void questionSquareTellsItsSteps() {
        for (int ring = 0; ring < board.getRingCount(); ring++) {
            for (Square square : board.getRing(ring)) {
                if (square.getType() == SquareType.QUESTION) {
                    String steps = String.valueOf(square.getQuestionDifficulty().getStepsForAnswer());
                    assertTrue(textAt(layout.getTrackCell(square)).contains(steps));
                }
            }
        }
    }

    // SH03. Only the protected squares say that nobody is captured there
    @Test
    void protectedSquaresSaySo() {
        for (int ring = 0; ring < board.getRingCount(); ring++) {
            for (Square square : board.getRing(ring)) {
                boolean saysSo = textAt(layout.getTrackCell(square)).toLowerCase().contains("nobody is captured");
                assertEquals(square.isProtected(), saysSo, square.getType().name());
            }
        }
    }

    // SH04. The castles, the home paths and the finish are explained too
    @Test
    void otherPlacesAreExplained() {
        Point castle = layout.getCastleCorner(PlayerColor.RED);
        assertEquals(Texts.get("sq.castle"), help.textAt(castle.x + 3, castle.y + 3));
        assertEquals(Texts.get("sq.homePath"), textAt(layout.getHomePathCell(PlayerColor.BLUE, 0)));
        Point center = layout.getCenterCorner();
        assertEquals(Texts.get("sq.finish"), help.textAt(center.x + 1, center.y + 1));
    }

    // SH05. Beside the board there is nothing to explain
    @Test
    void nothingBesideTheBoard() {
        assertNull(help.textAt(-1, 4));
        assertNull(help.textAt(layout.getGridSize(), 4));
    }

    // SH06. After a change of the language the explanation has the new language
    @Test
    void explanationFollowsTheLanguage() {
        Point castle = layout.getCastleCorner(PlayerColor.RED);
        String english = textAt(castle);
        Texts.setLanguage(Language.HEBREW);
        assertFalse(english.equals(textAt(castle)));
    }

    // SH07. The board explains the square under the mouse, and explains nothing while a piece walks
    @Test
    void boardExplainsOnlyWhenStill() {
        Player red = new Player("Dana", PlayerColor.RED);
        BoardPanel panel = new BoardPanel();
        panel.setSize(600, 600);
        panel.showBoard(board, List.of(red));
        Graphics2D pen = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB).createGraphics();
        panel.paint(pen);
        pen.dispose();
        MouseEvent middle = new MouseEvent(panel, MouseEvent.MOUSE_MOVED, 0, 0, 300, 300, 0, false);
        assertNotNull(panel.getToolTipText(middle));
        assertTrue(panel.getToolTipText(middle).contains(Texts.get("sq.finish")));

        red.getPieces().get(0).moveFromCastleToStartTile();
        panel.showBoard(board, List.of(red));
        assertNull(panel.getToolTipText(middle));
        panel.finishWalks();
    }
}
