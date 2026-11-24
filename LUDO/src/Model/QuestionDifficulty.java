package Model;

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
    EASY("Easy", 1),
    MEDIUM("Medium", 2),
    HARD("Hard", 3);

    private final String displayName;
    private final int stepsForAnswer;

    QuestionDifficulty(String displayName, int stepsForAnswer) {
        this.displayName = displayName;
        this.stepsForAnswer = stepsForAnswer;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * How many steps a correct answer moves the piece forward, and a wrong answer moves it back.
     */
    public int getStepsForAnswer() {
        return stepsForAnswer;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
