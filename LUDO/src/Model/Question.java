package Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One multiple choice question of the question bank.
 *
 * A question has:
 *   - text, 
 *   - four different answers, 
 *   - one correct answer (out of the 4 answers)
 *   - and the question itself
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
        if (text == null || comparableText(text).isEmpty()) {
            throw new IllegalArgumentException("The question has no text.");
        }
        if (options == null || options.size() != OPTION_COUNT) {
            throw new IllegalArgumentException("A question must have exactly " + OPTION_COUNT + " answers.");
        }
        // The answers are kept without spaces at their ends, like the question text
        List<String> trimmedOptions = new ArrayList<>();
        List<String> comparedOptions = new ArrayList<>();
        for (int index = 0; index < OPTION_COUNT; index++) {
            String option = options.get(index);
            if (option == null || comparableText(option).isEmpty()) {
                throw new IllegalArgumentException("Every one of the four answers needs a text.");
            }
            // Two equal answers would make the question unfair, so every answer must be different.
            // Paris and paris, or New York with one space and with two spaces, are the same answer.
            String compared = comparableText(option);
            if (comparedOptions.contains(compared)) {
                throw new IllegalArgumentException("The question has the same answer twice.");
            }
            comparedOptions.add(compared);
            trimmedOptions.add(option.trim());
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= OPTION_COUNT) {
            throw new IllegalArgumentException("One of the four answers must be marked as correct.");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("The question needs a level, easy, medium or hard.");
        }
        this.id = id;
        this.text = text.trim();
        this.options = List.copyOf(trimmedOptions);
        this.correctOptionIndex = correctOptionIndex;
        this.difficulty = difficulty;
    }

    /**
     * The text the way the checks for repeats see it. Capital letters, spaces at the ends, two spaces
     * in a row and a space before a question mark, a period, an exclamation mark or a comma do not make
     * two texts different. Every kind of space counts, also the no break space of a word processor.
     */
    public static String comparableText(String text) {
        String oneSpace = text.replaceAll("[\\s\\p{Z}]+", " ").strip();
        String noSpaceBeforeSign = oneSpace.replaceAll(" ([?.!,])", "$1");
        return noSpaceBeforeSign.toLowerCase(Locale.ROOT);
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