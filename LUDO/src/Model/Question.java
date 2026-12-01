package Model;

import java.util.List;

/**
 * One multiple choice question of the question bank.
 *
 * A question has:
 *   - text, 
 *   - four different answers, 
 *   - one correct answer (out of the 4 answers)
 *   - and the question itself (duh)
 *   - difficulty level
 */
public final class Question {

    public static final int OPTION_COUNT = 4;

    private final int id;
    private final String text;
    private final List<String> options;
    private final int correctOptionIndex;
    private final QuestionDifficulty difficulty;

    /**
     * The correct option index counts from 0, so 0 is the first answer.
     */
    public Question(int id, String text, List<String> options, int correctOptionIndex, QuestionDifficulty difficulty) {
    	// as usual: check for invalid input etc and throw exceptions as needed, lastly if all "tests" passed then set the variables themselves 
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question " + id + " has no text.");
        }
        if (options == null || options.size() != OPTION_COUNT) {
            throw new IllegalArgumentException("Question " + id + " must have exactly " + OPTION_COUNT + " answers.");
        }
        for (int index = 0; index < OPTION_COUNT; index++) {
            String option = options.get(index);
            if (option == null || option.isBlank()) {
                throw new IllegalArgumentException("Question " + id + " has an empty answer.");
            }
            // Two equal answers would make the question unfair, so every answer must be different
            if (options.subList(0, index).contains(option)) {
                throw new IllegalArgumentException("Question " + id + " has the same answer twice.");
            }
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= OPTION_COUNT) {
            throw new IllegalArgumentException("Question " + id + " must mark one of its four answers as correct.");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Question " + id + " needs a question level.");
        }
        this.id = id;
        this.text = text.trim();
        this.options = List.copyOf(options);
        this.correctOptionIndex = correctOptionIndex;
        this.difficulty = difficulty;
    }

    
    // getters and toString:
    public int getId() {
        return id;
    }
    public String getText() {
        return text;
    }
    public List<String> getOptions() {  // returns all 4 possible answers to the question
        return options;
    }
    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }
    public String getCorrectOption() {
        return options.get(correctOptionIndex);
    }
    public QuestionDifficulty getDifficulty() {
        return difficulty;
    }
    public boolean isCorrect(int optionIndex) {
        return optionIndex == correctOptionIndex;
    }

    @Override
    public String toString() {
        return difficulty + " question " + id;
    }
}
