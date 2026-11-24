package Model;

import java.util.Random;

/**
 * The Easy board, a cross of 52 squares like the Easy picture in the spec.
 *
 * The start squares sit on the cross itself. Easy has four safe squares and no question
 * or surprise squares. Only BoardFactory creates it, so the class is package private.
 */
class EasyBoard extends Board {

    EasyBoard(Random random) {
        super(DifficultyLevel.EASY);
        addCrossRing();
        finishBoard(random);
    }
}
