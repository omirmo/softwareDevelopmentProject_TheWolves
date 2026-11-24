package Model;

import java.util.Random;

/**
 * Creates the board of a difficulty level. This is the Factory Method pattern.
 *
 * The game asks for a board of a level and gets back the abstract type Board. Which class is
 * really created, EasyBoard, MediumBoard or HardBoard, is decided only here. Those classes are
 * package private, so no other part of the game can create a board in a different way or
 * depend on one of them.
 *
 * Adding a new level later means one new board class and one new case here. GameSession,
 * the rules and the view keep working with Board as they are.
 */
public final class BoardFactory {

    // Nobody should create an object of this class, it only has the static factory method
    private BoardFactory() {
    }

    /**
     * Returns a new board of the chosen level. The random source places the safe, question
     * and surprise squares, so every game gets a different board.
     */
    public static Board createBoard(DifficultyLevel level, Random random) {
        if (level == null) {
            throw new IllegalArgumentException("Please choose a difficulty level.");
        }
        switch (level) {
            case EASY:
                return new EasyBoard(random);
            case MEDIUM:
                return new MediumBoard(random);
            case HARD:
                return new HardBoard(random);
            default:
                throw new IllegalArgumentException("There is no board for the level " + level + ".");
        }
    }
}
