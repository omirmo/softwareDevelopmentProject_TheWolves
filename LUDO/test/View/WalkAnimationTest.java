package View;

import Model.Board;
import Model.BoardFactory;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.Test;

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
 * Unit tests of the walk of a piece square by square, and of finding which pieces walked.
 *
 * The tests move real pieces of the model and run the frames of a walk by hand, so they never
 * wait for the timer and no window is opened. How the walk looks was checked by hand.
 * Every test method checks one thing only.
 */
public class WalkAnimationTest {

    private final Player red = new Player("Dana", PlayerColor.RED);
    private final GamePiece redPiece = red.getPieces().get(0);

    // The route positions a walk shows, frame after frame, without the same position twice in a row
    private static List<Integer> positionsShown(PieceWalk walk) {
        List<Integer> shown = new ArrayList<>();
        shown.add(walk.currentPosition());
        while (walk.nextFrame()) {
            if (walk.currentPosition() != shown.get(shown.size() - 1)) {
                shown.add(walk.currentPosition());
            }
        }
        return shown;
    }

    // WK01. A walk forward passes every square after the start, up to the new square
    @Test
    void forwardSteps() {
        assertEquals(List.of(4, 5, 6), PieceWalk.stepsBetween(3, 6));
    }

    // WK02. A walk back passes the squares going down
    @Test
    void backwardSteps() {
        assertEquals(List.of(5, 4, 3), PieceWalk.stepsBetween(6, 3));
    }

    // WK03. A piece that did not move has no steps
    @Test
    void noStepsWithoutMove() {
        assertTrue(PieceWalk.stepsBetween(4, 4).isEmpty());
    }

    // WK04. The walk shows every square in order and ends on the new square
    @Test
    void walkShowsEverySquareInOrder() {
        assertEquals(List.of(11, 12, 13, 14), positionsShown(new PieceWalk(redPiece, 10, 14)));
    }

    // WK05. Even the longest walk of the Hard board, 30 squares, ends within the most frames
    @Test
    void longWalkStaysShort() {
        PieceWalk walk = new PieceWalk(redPiece, 0, 30);
        int frames = 1;
        while (walk.nextFrame()) {
            frames++;
        }

        assertTrue(frames <= PieceWalk.MOST_FRAMES, "the walk took " + frames + " frames");
        assertEquals(30, walk.currentPosition());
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
        for (int position : positionsShown(new PieceWalk(redPiece, lastOuter - 2, lastOuter + 3))) {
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

    // WK08. A piece that leaves the castle does not walk, it shows on its start square at once
    @Test
    void leavingTheCastleIsNoWalk() {
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.moveFromCastleToStartTile();

        assertTrue(BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red))).isEmpty());
    }

    // WK09. A captured piece goes back to its castle at once, without a walk
    @Test
    void captureIsNoWalk() {
        redPiece.moveFromCastleToStartTile();
        redPiece.moveForwardOnRoute(5);
        Map<GamePiece, Integer> before = BoardChanges.picture(List.of(red));
        redPiece.sendBackToCastle();

        assertTrue(BoardChanges.walksBetween(before, BoardChanges.picture(List.of(red))).isEmpty());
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
}
