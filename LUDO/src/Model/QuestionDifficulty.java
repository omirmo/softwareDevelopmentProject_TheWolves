package Model;

import java.util.Locale;

/**
 * The three levels of questions and how far an answer moves the piece.
 *
 * The spec gives every question square one of these levels. A correct answer moves the
 * piece forward by the steps of its level and a wrong answer moves it back by the same
 * number, so easy is 1 step, medium is 2 steps and hard is 3 steps.
 *
 * This is not the difficulty of the game. A Medium game has question squares of all three
 * question levels.
 */
public enum QuestionDifficulty {
    EASY(1),
    MEDIUM(2),
    HARD(3);

    private final int stepsForAnswer;

    QuestionDifficulty(int stepsForAnswer) {
        this.stepsForAnswer = stepsForAnswer;
    }

    /**
     * The name in the chosen language, taken from the texts files.
     */
    public String getDisplayName() {
        return Texts.get("questionLevel." + name().toLowerCase(Locale.ROOT));
    }

    /**
     * the reward / punishment in terms of steps forwards or backwards
     */
    public int getStepsForAnswer() {
        return stepsForAnswer;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
