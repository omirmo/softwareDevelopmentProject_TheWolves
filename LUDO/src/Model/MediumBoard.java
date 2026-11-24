package Model;

import java.util.Random;

/**
 * The Medium board. It is the Easy cross with one more ring of 64 squares around it.
 *
 * The start squares move to the four outer corners, and every color gets a second arrow on
 * the outer ring that leads to the cross. Medium has 8 safe squares, 6 question squares and
 * 2 surprise squares. Only BoardFactory creates it, so the class is package private.
 */
class MediumBoard extends Board {

    // The spec says the extra ring of the Medium board adds 64 squares
    static final int OUTER_RING_SQUARES = 64;

    MediumBoard(Random random) {
        super(DifficultyLevel.MEDIUM);
        addCrossRing();
        addSquareRing(OUTER_RING_SQUARES);
        finishBoard(random);
    }
}
