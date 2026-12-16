package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the boards of the three levels and of BoardFactory, the Factory Method that builds them.
 *
 * The special squares are placed at random, so the fixture gives the factory a Random with a fixed
 * seed. That way the same boards are built in every run. Every test method checks one thing only.
 */
class BoardTest {

    private Board easyBoard;
    private Board mediumBoard;
    private Board hardBoard;

    // The fixture, a new board of every level before every test
    @BeforeEach
    void createBoards() {
        easyBoard = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        mediumBoard = BoardFactory.createBoard(DifficultyLevel.MEDIUM, new Random(1));
        hardBoard = BoardFactory.createBoard(DifficultyLevel.HARD, new Random(1));
    }

    // BT01. The factory builds an EasyBoard for the Easy level
    @Test
    void factoryBuildsAnEasyBoard() {
        assertEquals(EasyBoard.class, easyBoard.getClass());
    }

    // BT02. The factory builds a MediumBoard for the Medium level
    @Test
    void factoryBuildsAMediumBoard() {
        assertEquals(MediumBoard.class, mediumBoard.getClass());
    }

    // BT03. The factory builds a HardBoard for the Hard level
    @Test
    void factoryBuildsAHardBoard() {
        assertEquals(HardBoard.class, hardBoard.getClass());
    }

    // BT04. The factory cannot build a board without a level
    @Test
    void factoryNeedsALevel() {
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.createBoard(null, new Random(1)));
    }

    // BT05. The factory cannot build a board without a random source
    @Test
    void factoryNeedsARandomSource() {
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.createBoard(DifficultyLevel.EASY, null));
    }

    // BT06. Easy has one track
    @Test
    void easyBoardHasOneTrack() {
        assertEquals(1, easyBoard.getRingCount());
    }

    // BT07. The track of Easy has 52 squares
    @Test
    void easyTrackHas52Squares() {
        assertEquals(52, easyBoard.getRing(0).size());
    }

    // BT08. Hard has three tracks
    @Test
    void hardBoardHasThreeTracks() {
        assertEquals(3, hardBoard.getRingCount());
    }

    // BT09. The second track of Hard has 64 squares
    @Test
    void secondHardTrackHas64Squares() {
        assertEquals(64, hardBoard.getRing(1).size());
    }

    // BT10. The outer track of Hard has 72 squares
    @Test
    void outerHardTrackHas72Squares() {
        assertEquals(72, hardBoard.getRing(2).size());
    }

    // BT11. Medium has 8 safe squares
    @Test
    void mediumHasEightSafeSquares() {
        assertEquals(8, mediumBoard.countTrackSquaresOfType(SquareType.SAFE));
    }

    // BT12. Medium has 8 arrow squares
    @Test
    void mediumHasEightArrows() {
        assertEquals(8, mediumBoard.countTrackSquaresOfType(SquareType.ARROW));
    }

    // BT13. Medium has 6 question squares
    @Test
    void mediumHasSixQuestionSquares() {
        assertEquals(6, mediumBoard.countTrackSquaresOfType(SquareType.QUESTION));
    }

    // BT14. Medium has 2 surprise squares
    @Test
    void mediumHasTwoSurpriseSquares() {
        assertEquals(2, mediumBoard.countTrackSquaresOfType(SquareType.SURPRISE));
    }

    // BT15. Hard has 3 question squares of the easy question level
    @Test
    void hardHasThreeEasyQuestionSquares() {
        assertEquals(3, hardBoard.countQuestionSquares(QuestionDifficulty.EASY));
    }

    // BT16. Hard has 3 question squares of the hard question level
    @Test
    void hardHasThreeHardQuestionSquares() {
        assertEquals(3, hardBoard.countQuestionSquares(QuestionDifficulty.HARD));
    }

    // BT17. On Easy a piece walks 51 squares of the cross and then the 5 squares of its home path
    @Test
    void easyFinishIsAtPosition56() {
        assertEquals(51 + Board.HOME_PATH_SQUARES, easyBoard.getFinishPosition());
    }

    // BT18. On Medium the green route starts on the green start square
    @Test
    void greenRouteStartsOnTheGreenStartSquare() {
        assertSame(mediumBoard.getStartSquare(PlayerColor.GREEN), mediumBoard.getSquareOnRoute(PlayerColor.GREEN, 0));
    }

    // BT19. On Hard the red route starts on the red start square
    @Test
    void redRouteStartsOnTheRedStartSquare() {
        assertSame(hardBoard.getStartSquare(PlayerColor.RED), hardBoard.getSquareOnRoute(PlayerColor.RED, 0));
    }

    // BT20. The longest route, green on Hard, never walks over the same square twice
    @Test
    void hardRouteHasNoSquareTwice() {
        List<Square> route = hardBoard.getRoute(PlayerColor.GREEN);

        assertEquals(route.size(), new HashSet<>(route).size());
    }

    // BT21. The square right before the finish is on the home path
    @Test
    void lastSquareBeforeTheFinishIsOnTheHomePath() {
        assertEquals(true, mediumBoard.isHomePathPosition(mediumBoard.getFinishPosition() - 1));
    }

    // BT22. The fifth square before the finish is the first square of the home path
    @Test
    void fifthSquareBeforeTheFinishIsOnTheHomePath() {
        int position = mediumBoard.getFinishPosition() - Board.HOME_PATH_SQUARES;

        assertEquals(true, mediumBoard.isHomePathPosition(position));
    }

    // BT23. The sixth square before the finish is still on the shared track
    @Test
    void sixthSquareBeforeTheFinishIsNotOnTheHomePath() {
        int position = mediumBoard.getFinishPosition() - Board.HOME_PATH_SQUARES - 1;

        assertEquals(false, mediumBoard.isHomePathPosition(position));
    }

    // BT24. There is no square before the start of a route
    @Test
    void squareBeforeTheStartIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> easyBoard.getSquareOnRoute(PlayerColor.GREEN, -1));
    }

    // BT25. There is no square at or after the finish
    @Test
    void squareAtTheFinishIsAnError() {
        int finish = easyBoard.getFinishPosition();

        assertThrows(IllegalArgumentException.class, () -> easyBoard.getSquareOnRoute(PlayerColor.GREEN, finish));
    }

    // BT26. A safe square protects a piece from being captured
    @Test
    void safeSquareProtects() {
        assertEquals(true, SquareType.SAFE.isProtected());
    }

    // BT27. A question square does not protect a piece
    @Test
    void questionSquareDoesNotProtect() {
        assertEquals(false, SquareType.QUESTION.isProtected());
    }
}
