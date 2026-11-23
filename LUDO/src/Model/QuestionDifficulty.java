package Model;

/**
 * The three levels of questions and how far an answer moves the piece.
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
     * the reward / punishment in terms of steps forwards or backwards
     */
    public int getStepsForAnswer() {
        return stepsForAnswer;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
