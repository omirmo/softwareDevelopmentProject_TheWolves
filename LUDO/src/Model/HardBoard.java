package Model;

import java.util.Random;

/**
 * The Hard board. It is the Medium board with one more ring of 72 squares around it.
 *
 * A piece walks three rings before its home path, and every color has an arrow on each ring.
 * Hard has 12 safe squares, 9 question squares and 3 surprise squares. Only BoardFactory
 * creates it, so the class is package private.
 */
class HardBoard extends Board {

    // The spec says the outer ring of the Hard board adds 72 squares around the Medium ring
    static final int OUTER_RING_SQUARES = 72;

    HardBoard(Random random) {
        super(DifficultyLevel.HARD);
        addCrossRing();
        addSquareRing(MediumBoard.OUTER_RING_SQUARES);
        addSquareRing(OUTER_RING_SQUARES);
        finishBoard(random);
    }
}
