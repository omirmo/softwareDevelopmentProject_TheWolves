package View;

import Model.AppSettings;
import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the walk of a piece that jumps square by square, and of finding which pieces walked.
 *
 * The tests move real pieces of the model and ask the walk where the piece is after some time, so they
 * never wait for the timer and no window is opened. How the walk looks was checked by hand.
 * Every test method checks one thing only.
 */
public class WalkAnimationTest {

    private final Player red = new Player("Dana", PlayerColor.RED);
    private final GamePiece redPiece = red.getPieces().get(0);

    // The finish of a board that is longer than every walk of these tests
    private static final int FAR_FINISH = 100;

    private PieceWalk walk(int from, int to) {
        return new PieceWalk(new BoardChanges.Walk(redPiece, from, to), FAR_FINISH, 0);
    }

    // The highest point of the piece in its first jump, counted in squares
    private static double highestPoint(PieceWalk walk) {
        double highest = 0;
        for (int millis = 0; millis < walk.getEndMillis(); millis++) {
            highest = Math.max(highest, walk.momentAt(millis).height);
        }
        return highest;
    }

    // WK01. A walk forward passes every square up to the new one
    @Test
    void forwardSteps() {
        assertEquals(List.of(3, 4, 5, 6), PieceWalk.stopsBetween(3, 6, FAR_FINISH));
    }

    // WK02. A walk back passes the squares going down
    @Test
    void backwardSteps() {
        assertEquals(List.of(6, 5, 4, 3), PieceWalk.stopsBetween(6, 3, FAR_FINISH));
    }

    // WK03. A walk into the finish passes the last squares of the home path and ends in the finish
    @Test
    void stepsIntoTheFinish() {
        assertEquals(List.of(97, 98, 99, BoardChanges.FINISHED),
                PieceWalk.stopsBetween(97, BoardChanges.FINISHED, FAR_FINISH));
    }

    // WK04. The piece stands on every square in order and ends on the new square
    @Test
    void walkTouchesEverySquareInOrder() {
        PieceWalk walk = walk(10, 14);
        List<Integer> touched = new ArrayList<>();
        for (int jump = 0; jump < 4; jump++) {
            PieceWalk.Moment moment = walk.momentAt(jump * PieceWalk.JUMP_MILLIS);
            assertEquals(0, moment.height);
            touched.add(walk.getStops().get(moment.stop));
        }
        PieceWalk.Moment end = walk.momentAt(walk.getEndMillis());
        touched.add(walk.getStops().get(end.stop + 1));

        assertEquals(List.of(10, 11, 12, 13, 14), touched);
        assertEquals(1, end.part);
    }

    // WK05. Even the longest walk of the Hard board, 30 squares, ends in time
    @Test
    void longWalkStaysShort() {
        assertTrue(walk(0, 30).getEndMillis() <= PieceWalk.MOST_MILLIS);
    }

    // WK06. A walk across rings on the Medium board passes squares of both rings
    @Test
    void walkAcrossRings() {
        Board board = BoardFactory.createBoard(DifficultyLevel.MEDIUM, new Random(1));
        int lastOuter = 0;
        while (board.getSquareOnRoute(PlayerColor.RED, lastOuter + 1).getRingNumber() == 1) {
            lastOuter++;
        }
        Set<Integer> ringsPassed = new HashSet<>();
        for (int position : PieceWalk.stopsBetween(lastOuter - 2, lastOuter + 3, board.getFinishPosition())) {
            ringsPassed.add(board.getSquareOnRoute(PlayerColor.RED, position).getRingNumber());
        }

        assertEquals(Set.of(0, 1), ringsPassed);
    }

    // WK07. A piece that moved along the board is found as one walk with its two positions
    @Test
    void movedPieceWalks() {
        redPiece.moveFromCastleToStartTile();
        redPiece.moveForwardOnRoute(5);
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.moveForwardOnRoute(6);

        List<BoardChanges.Walk> walks = BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red)));

        assertEquals(1, walks.size());
        assertEquals(5, walks.get(0).from);
        assertEquals(11, walks.get(0).to);
    }

    // WK08. A piece that leaves the castle makes one long jump to its start square
    @Test
    void leavingTheCastleIsOneJump() {
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.moveFromCastleToStartTile();
        BoardChanges.Walk change = BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red))).get(0);

        assertEquals(List.of(BoardChanges.IN_CASTLE, 0), new PieceWalk(change, FAR_FINISH, 0).getStops());
    }

    // WK09. A captured piece makes one long jump back to its castle
    @Test
    void captureIsOneJump() {
        redPiece.moveFromCastleToStartTile();
        redPiece.moveForwardOnRoute(5);
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.sendBackToCastle();
        BoardChanges.Walk change = BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red))).get(0);

        assertTrue(change.isSentHome());
        assertEquals(List.of(5, BoardChanges.IN_CASTLE), new PieceWalk(change, FAR_FINISH, 0).getStops());
    }

    // WK10. A piece moved back after a wrong answer walks back
    @Test
    void movedBackWalksBack() {
        redPiece.moveFromCastleToStartTile();
        redPiece.moveForwardOnRoute(8);
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.moveBackwardOnRoute(3);

        BoardChanges.Walk walk = BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red))).get(0);

        assertEquals(8, walk.from);
        assertEquals(5, walk.to);
    }

    // WK11. When nothing moved there is no change and no walk
    @Test
    void nothingMovedNoChange() {
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));

        assertFalse(BoardChanges.anyChange(before, BoardChanges.picture(List.of(red))));
    }

    // WK12. In the middle of a jump the piece is high above the board
    @Test
    void pieceJumpsHigh() {
        assertTrue(highestPoint(walk(10, 14)) > 0.9);
    }

    // WK13. The jump out of the castle is much higher than a jump to the next square
    @Test
    void longJumpIsHigher() {
        assertTrue(highestPoint(walk(BoardChanges.IN_CASTLE, 0)) > 2 * highestPoint(walk(10, 14)));
    }

    // WK14. A gift that brings a piece far to the finish is one jump, and not a very long walk
    @Test
    void farGiftIsOneJump() {
        assertEquals(List.of(20, BoardChanges.FINISHED), walk(20, BoardChanges.FINISHED).getStops());
    }

    // A board in memory with a red piece on the square 5 of its way and a blue one
    private BoardPanel boardWith(Board board, Player blue) {
        redPiece.moveFromCastleToStartTile();
        redPiece.moveForwardOnRoute(5);
        BoardPanel panel = new BoardPanel();
        panel.setSize(600, 600);
        panel.showBoard(board, List.of(red, blue));
        return panel;
    }

    private static void paint(BoardPanel panel) {
        BufferedImage picture = new BufferedImage(600, 600, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        panel.paint(pen);
        pen.dispose();
    }

    // WK15. The captured piece waits until the other piece arrives, and only then it jumps home
    @Test
    void capturedPieceWaits() {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        Player blue = new Player("Omer", PlayerColor.BLUE);
        blue.getPieces().get(0).moveFromCastleToStartTile();
        BoardPanel panel = boardWith(board, blue);
        redPiece.moveForwardOnRoute(3);
        blue.getPieces().get(0).sendBackToCastle();
        panel.showBoard(board, List.of(red, blue));

        List<PieceWalk> walks = panel.getWalks();
        assertEquals(redPiece, walks.get(0).getPiece());
        assertTrue(walks.get(1).isWaiting(walks.get(0).getEndMillis() - 1));
        assertFalse(walks.get(1).isWaiting(walks.get(0).getEndMillis()));
        panel.finishWalks();
    }

    // WK16. The walk starts at the old place of the piece, and after it the piece stands at the new one
    @Test
    void walkGoesFromTheOldPlaceToTheNew() {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        Player blue = new Player("Omer", PlayerColor.BLUE);
        BoardPanel panel = boardWith(board, blue);
        paint(panel);
        Rectangle old = panel.areaOf(redPiece);
        redPiece.moveForwardOnRoute(6);
        panel.showBoard(board, List.of(red, blue));
        assertTrue(panel.isMoving());
        panel.finishWalks();
        assertFalse(panel.isMoving());
        paint(panel);

        assertFalse(old.intersects(panel.areaOf(redPiece)));
    }

    // WK17. With the animations off the piece stands on its new square at once
    @Test
    void withoutAnimationsNothingWalks() {
        BoardOptions.setAnimations(new AppSettings(null), false);
        try {
            Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
            Player blue = new Player("Omer", PlayerColor.BLUE);
            BoardPanel panel = boardWith(board, blue);
            redPiece.moveForwardOnRoute(6);
            panel.showBoard(board, List.of(red, blue));

            assertFalse(panel.isMoving());
        } finally {
            BoardOptions.setAnimations(new AppSettings(null), true);
        }
    }

    // WK18. Even the highest jump on the upper edge of the board stays inside the panel
    @Test
    void highJumpStaysInsideThePanel() {
        Board board = BoardFactory.createBoard(DifficultyLevel.HARD, new Random(1));
        Player green = new Player("Noa", PlayerColor.GREEN);
        BoardPanel panel = new BoardPanel();
        panel.setSize(600, 600);
        panel.showBoard(board, List.of(green));
        paint(panel);
        green.getPieces().get(0).moveFromCastleToStartTile();
        panel.showBoard(board, List.of(green));
        PieceWalk walk = panel.getWalks().get(0);
        for (int millis = 0; millis <= walk.getEndMillis(); millis += 50) {
            panel.setWalkMillis(millis);
            paint(panel);
            assertTrue(panel.areaOf(green.getPieces().get(0)).y >= 0, "after " + millis);
        }
        panel.finishWalks();
    }

    // WK19. In every jump the piece comes down one time, so a walk of 4 squares has 4 landings in order
    @Test
    void everyJumpHasOneLanding() {
        PieceWalk walk = walk(10, 14);
        List<Integer> landings = new ArrayList<>();
        for (int jump = 0; jump <= 4; jump++) {
            landings.add(walk.countLandings(jump * PieceWalk.JUMP_MILLIS));
        }

        assertEquals(List.of(0, 1, 2, 3, 4), landings);
    }

    // WK20. The landing counts when the piece touches the square, and not while it is still in the air
    @Test
    void landingCountsOnTheGround() {
        PieceWalk walk = walk(10, 14);
        int millis = 0;
        while (walk.countLandings(millis) == 0) {
            millis++;
        }

        assertEquals(0, walk.momentAt(millis).height, 0.001);
        assertTrue(walk.momentAt(millis - 5).height > 0);
    }

    // WK21. A piece that still waits for its turn has no landing yet
    @Test
    void waitingPieceHasNoLanding() {
        PieceWalk late = new PieceWalk(new BoardChanges.Walk(redPiece, 10, 14), FAR_FINISH, 1000);

        assertEquals(0, late.countLandings(1000));
    }

    // Moves the red piece on the board of these tests and writes down every step the board tells about
    private List<Boolean> stepsOfAWalk(int squares, int millisBetweenPictures) {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        Player blue = new Player("Omer", PlayerColor.BLUE);
        BoardPanel panel = boardWith(board, blue);
        List<Boolean> steps = new ArrayList<>();
        panel.setStepListener(steps::add);
        redPiece.moveForwardOnRoute(squares);
        panel.showBoard(board, List.of(red, blue));
        int end = panel.getWalks().get(0).getEndMillis();
        for (int millis = 0; millis < end; millis += millisBetweenPictures) {
            panel.reportLandings(millis);
        }
        panel.reportLandings(end);
        panel.finishWalks();
        return steps;
    }

    // WK22. The board tells about every square of the walk, and only the last one is the last square
    @Test
    void boardTellsEveryStep() {
        assertEquals(List.of(false, false, false, true), stepsOfAWalk(4, 16));
    }

    // WK23. On a very slow computer the landings that passed together are told one time
    @Test
    void slowComputerTellsOnce() {
        assertEquals(List.of(true), stepsOfAWalk(4, 100000));
    }

    // WK24. A captured piece that jumps home is heard too, after the piece that captured it
    @Test
    void capturedPieceIsHeardToo() {
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        Player blue = new Player("Omer", PlayerColor.BLUE);
        blue.getPieces().get(0).moveFromCastleToStartTile();
        BoardPanel panel = boardWith(board, blue);
        List<Boolean> steps = new ArrayList<>();
        panel.setStepListener(steps::add);
        redPiece.moveForwardOnRoute(2);
        blue.getPieces().get(0).sendBackToCastle();
        panel.showBoard(board, List.of(red, blue));
        for (int millis = 0; millis <= panel.getWalks().get(1).getEndMillis(); millis += 10) {
            panel.reportLandings(millis);
        }
        panel.finishWalks();

        assertEquals(List.of(false, false, true), steps);
    }
}
