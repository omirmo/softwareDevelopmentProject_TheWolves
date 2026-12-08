package Model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * All the questions of one game and which of them were already shown.
 *
 * The questions come from the question database. The file questions.txt next to this class holds the
 * questions that fill the database the first time, saved in UTF8 so both hebrew and english work
 *
 * Every game gets its own bank, so a question is not repeated until all the questions of its level were shown in this game
 */
public class QuestionBank {
    // The name of the question file inside the Model package of the JAR
    public static final String QUESTION_FILE = "questions.txt";

    // The parts of a line are split by this sign, because a question never needs it
    private static final String PART_SEPARATOR = "\\|";
    private static final int PARTS_PER_LINE = 3 + Question.OPTION_COUNT;

    private final List<Question> questions;
    // The ids of the questions this game already showed
    private final Set<Integer> shownQuestionIds = new HashSet<>();

    public QuestionBank(List<Question> questions) {
        if (questions == null) {
            throw new IllegalArgumentException("A question bank needs a list of questions.");
        }
        this.questions = List.copyOf(questions);
    }

    /**
     * Builds the bank of a new game from the question database.
     * The first time the game runs, the questions that come with the game are saved in the
     * database first, so the database is never empty. Every new game reads the database again,
     * so the changes of the administrator count from the next game, see FR ADMIN 7.
     */
    public static QuestionBank loadDefault() {
        QuestionDatabase database = QuestionDatabase.openDefault();
        database.fillWhenEmpty(readInitialQuestions());
        return new QuestionBank(database.loadAllQuestions());
    }

    /**
     * Reads the questions that come with the game, from the file questions.txt inside the game.
     * They fill the question database the first time the game runs.
     */
    public static List<Question> readInitialQuestions() {
        InputStream input = QuestionBank.class.getResourceAsStream(QUESTION_FILE);
        if (input == null) {
            throw new IllegalStateException("The question file is missing from the game.");
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException readError) {
            throw new IllegalStateException("The question file could not be read.", readError);
        }
        return fromLines(lines).questions;
    }

    /**
     * Builds a bank from the lines of a question file. 
     * A line that is not a valid question stops the loading with a message that says which line it is.
     */
    public static QuestionBank fromLines(List<String> lines) {
        List<Question> questions = new ArrayList<>();
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            // A file saved by Notepad may start with an invisible byte order mark, we remove it
            String cleanLine = line.replace("\uFEFF", "").trim();
            if (cleanLine.isEmpty()) {
                continue;
            }
            questions.add(parseLine(cleanLine, lineNumber));
        }
        return new QuestionBank(questions);
    }

    private static Question parseLine(String line, int lineNumber) {
        String[] parts = line.split(PART_SEPARATOR);
        if (parts.length != PARTS_PER_LINE) {
            throw new IllegalArgumentException("Line " + lineNumber + " of the question file does not have "
                    + PARTS_PER_LINE + " parts.");
        }
        try {
            QuestionDifficulty difficulty = QuestionDifficulty.valueOf(parts[0].trim().toUpperCase(Locale.ROOT));
            List<String> options = new ArrayList<>();
            for (int index = 0; index < Question.OPTION_COUNT; index++) {
                options.add(parts[2 + index].trim());
            }
            int correctNumber = Integer.parseInt(parts[PARTS_PER_LINE - 1].trim());
            return new Question(lineNumber, parts[1], options, correctNumber - 1, difficulty);
        } catch (IllegalArgumentException wrongPart) {
            // NumberFormatException is also an IllegalArgumentException, so a wrong number lands here too
            throw new IllegalArgumentException("Line " + lineNumber + " of the question file is not a valid question. "
                    + wrongPart.getMessage(), wrongPart);
        }
    }

    public int countQuestions(QuestionDifficulty difficulty) {
        return questionsOfLevel(difficulty).size();
    }

    public int countAllQuestions() {
        return questions.size();
    }

    /**
     * Chooses a random question of the level that was not shown yet in this game. 
     * When every question of the level was shown, they can all be chosen again. 
     * Returns null when the bank has no question of this level at all
     */
    public Question drawQuestion(QuestionDifficulty difficulty, Random random) {
        List<Question> ofLevel = questionsOfLevel(difficulty);
        if (ofLevel.isEmpty()) {
            return null;
        }
        List<Question> notShown = new ArrayList<>();
        for (Question question : ofLevel) {
            if (!shownQuestionIds.contains(question.getId())) {
                notShown.add(question);
            }
        }
        if (notShown.isEmpty()) {
            for (Question question : ofLevel) {
                shownQuestionIds.remove(question.getId());
            }
            notShown = ofLevel;
        }
        Question chosen = notShown.get(random.nextInt(notShown.size()));
        shownQuestionIds.add(chosen.getId());
        return chosen;
    }

    private List<Question> questionsOfLevel(QuestionDifficulty difficulty) {
        List<Question> ofLevel = new ArrayList<>();
        for (Question question : questions) {
            if (question.getDifficulty() == difficulty) {
                ofLevel.add(question);
            }
        }
        return ofLevel;
    }
}
