package View;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Unit tests of the way one die flies onto the board.
 *
 * The tests ask where the die is and how it is turned at a given time, so they never wait and no
 * window is opened. Every test method checks one thing only.
 */
public class DiceThrowTest {

    private static final Point2D.Double START = new Point2D.Double(1.1, 0.7);
    private static final Point2D.Double STOP = new Point2D.Double(0.5, 0.5);

    private static DiceThrow throwOf(int face, long chance) {
        return new DiceThrow(face, 6, Color.WHITE, Color.BLACK, START, STOP, new Random(chance));
    }

    // TH01. The die always stops on the result of the roll, for every face and many throws
    @Test
    void stopsOnTheResult() {
        for (int face = 1; face <= 6; face++) {
            for (int chance = 0; chance < 50; chance++) {
                assertEquals(face, DiceCube.faceOnTop(throwOf(face, chance).turnAt(DiceThrow.MOVE_MILLIS)));
            }
        }
    }

    // TH02. After it stopped the die does not turn any more, so everybody can read it
    @Test
    void liesStillAfterTheMove() {
        DiceThrow die = throwOf(3, 1);
        assertEquals(3, DiceCube.faceOnTop(die.turnAt(DiceThrow.WHOLE_MILLIS)));
        assertEquals(0, die.heightAt(DiceThrow.WHOLE_MILLIS));
        assertEquals(STOP, die.placeAt(DiceThrow.WHOLE_MILLIS));
    }

    // TH03. On the way the die shows other faces too, so it really turns
    @Test
    void showsOtherFacesOnTheWay() {
        DiceThrow die = throwOf(6, 2);
        Set<Integer> seen = new HashSet<>();
        for (int millis = 0; millis <= DiceThrow.MOVE_MILLIS; millis += 10) {
            seen.add(DiceCube.faceOnTop(die.turnAt(millis)));
        }
        assertTrue(seen.size() >= 3, "only the faces " + seen);
    }

    // TH04. The throw starts high above the board at the side of the card
    @Test
    void startsHighAtTheSide() {
        DiceThrow die = throwOf(1, 3);
        assertTrue(die.heightAt(0) > 2);
        assertEquals(START, die.placeAt(0));
    }

    // TH05. The die touches the board and jumps up again, and every jump is lower than the one before
    @Test
    void everyJumpIsLower() {
        DiceThrow die = throwOf(2, 4);
        double last = Double.MAX_VALUE;
        double highest = 0;
        int jumps = 0;
        for (int millis = 0; millis <= DiceThrow.MOVE_MILLIS; millis++) {
            double height = die.heightAt(millis);
            assertTrue(height >= 0);
            // A height close to zero after a jump means that the die touched the board
            if (height < 0.03 && highest > 0.05) {
                assertTrue(highest < last);
                last = highest;
                highest = 0;
                jumps++;
            }
            highest = Math.max(highest, height);
        }
        assertTrue(jumps >= 3, "only " + jumps + " jumps");
    }

    // TH06. The die only comes closer to its place and never goes back
    @Test
    void neverGoesBack() {
        DiceThrow die = throwOf(4, 5);
        double last = Double.MAX_VALUE;
        for (int millis = 0; millis <= DiceThrow.MOVE_MILLIS; millis += 10) {
            double left = die.placeAt(millis).distance(STOP);
            assertTrue(left <= last);
            last = left;
        }
    }
}
