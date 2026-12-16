package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
