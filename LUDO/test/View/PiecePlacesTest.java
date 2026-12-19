package View;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the places of the pieces that share one square of the board.
 *
 * Two pieces of one player, or pieces of different players on a protected square, used to be
 * drawn almost on top of each other, so the player could not choose the lower one.
 * BoardPanel.placesInSquare now gives every piece its own place, and these tests check it
 * for every number of pieces a square can hold, from 1 to 16.
 * Every test method checks one thing only.
 * The class is public so the suite in the Model package can run it.
 */
public class PiecePlacesTest {

    // Four players with four pieces each, so a protected square can hold at most 16 pieces
    private static final int MOST_PIECES = 16;
    // Two numbers that differ less than this count as equal
    private static final double CLOSE = 1e-9;

    // The right moves of all the places, in their order
    private static List<Double> rightMoves(int count) {
        List<Double> moves = new ArrayList<>();
        for (BoardPanel.PiecePlace place : BoardPanel.placesInSquare(count)) {
            moves.add(place.right);
        }
        return moves;
    }

    // True when no two pieces of this number overlap. Two round pieces do not overlap when the
    // distance between their middles is at least half of one size plus half of the other.
    private static boolean noPiecesOverlap(int count) {
        List<BoardPanel.PiecePlace> places = BoardPanel.placesInSquare(count);
        for (int first = 0; first < places.size(); first++) {
            for (int second = first + 1; second < places.size(); second++) {
                BoardPanel.PiecePlace one = places.get(first);
                BoardPanel.PiecePlace other = places.get(second);
                double distance = Math.hypot(one.right - other.right, one.down - other.down);
                if (distance + CLOSE < one.size / 2 + other.size / 2) {
                    return false;
                }
            }
        }
        return true;
    }

    // True when every piece of this number stays inside its square, which goes from minus half to half
    private static boolean allPiecesInside(int count) {
        for (BoardPanel.PiecePlace place : BoardPanel.placesInSquare(count)) {
            double half = place.size / 2;
            if (Math.abs(place.right) + half > 0.5 + CLOSE || Math.abs(place.down) + half > 0.5 + CLOSE) {
                return false;
            }
        }
        return true;
    }

    // PP01. A piece alone on its square stands in the middle at its full size, as before
    @Test
    void lonePieceStandsInTheMiddle() {
        BoardPanel.PiecePlace place = BoardPanel.placesInSquare(1).get(0);

        assertEquals(List.of(0.0, 0.0, 0.7), List.of(place.right, place.down, place.size));
    }

    // PP02. Two pieces on one square stand side by side, one left and one right of the middle
    @Test
    void twoPiecesStandSideBySide() {
        assertEquals(List.of(-0.25, 0.25), rightMoves(2));
    }

    // PP03. Every number of pieces from 1 to 16 gets one place for every piece
    @Test
    void everyPieceGetsAPlace() {
        List<Integer> placesGiven = new ArrayList<>();
        List<Integer> piecesAsked = new ArrayList<>();
        for (int count = 1; count <= MOST_PIECES; count++) {
            piecesAsked.add(count);
            placesGiven.add(BoardPanel.placesInSquare(count).size());
        }

        assertEquals(piecesAsked, placesGiven);
    }

    // PP04. No two pieces that share a square overlap, for every number of pieces from 2 to 16
    @Test
    void piecesNeverOverlap() {
        boolean noOverlap = true;
        for (int count = 2; count <= MOST_PIECES; count++) {
            noOverlap = noOverlap && noPiecesOverlap(count);
        }

        assertEquals(true, noOverlap);
    }

    // PP05. Every piece stays inside its square, for every number of pieces from 1 to 16
    @Test
    void piecesStayInsideTheSquare() {
        boolean inside = true;
        for (int count = 1; count <= MOST_PIECES; count++) {
            inside = inside && allPiecesInside(count);
        }

        assertEquals(true, inside);
    }

    // PP06. A square with no piece at all has nothing to place, so it is refused
    @Test
    void noPiecesIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> BoardPanel.placesInSquare(0));
    }
}
