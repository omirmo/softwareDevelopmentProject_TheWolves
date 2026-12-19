package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the rules of the question management, in Question, QuestionManager and the
 * reading of the question database.
 *
 * Before every test JUnit gives a new empty folder, and the database in it gets one easy question.
 * Every test method checks one thing only.
 */
class QuestionManagerTest {

    @TempDir
    File testFolder;

    private QuestionDatabase database;
    private QuestionManager manager;
    // The one question that every test starts with
    private Question firstQuestion;
    private static final List<String> ANSWERS = List.of("Model View Controller", "Many Visual Classes",
            "Main View Code", "Make Very Clear");

    @BeforeEach
    void createDatabaseWithOneQuestion() {
        database = new QuestionDatabase(new File(testFolder, "questions.db"));
        manager = new QuestionManager(database);
        firstQuestion = manager.addQuestion("What does MVC stand for?", ANSWERS, 0, QuestionDifficulty.EASY);
    }

    // Writes a row straight into the database, the way another program could
    private void writeRow(String level, String text, int correctAnswer) throws SQLException {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO questions (level, text, answer1, answer2, answer3, answer4, correct_answer) "
                    + "VALUES ('" + level + "', '" + text + "', 'a', 'b', 'c', 'd', " + correctAnswer + ")");
        }
    }

    // QM01. Two answers that differ only by capital letters are the same answer, so the question is refused
    @Test
    void answersDifferingByCapitalsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Question(0, "Which city is in France?",
                List.of("Paris", "paris", "Rome", "Oslo"), 0, QuestionDifficulty.EASY));
    }

    // QM02. Two answers that differ only by a second space are the same answer, so the question is refused
    @Test
    void answersDifferingBySpacesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Question(0, "Which city is in the USA?",
                List.of("New York", "New  York", "Rome", "Oslo"), 0, QuestionDifficulty.EASY));
    }

    // QM03. Spaces at the ends of an answer are removed before it is saved
    @Test
    void spacesAroundAnAnswerAreRemoved() {
        Question question = new Question(0, "Which city is in Italy?", List.of(" Rome ", "Paris", "Oslo", "Bern"),
                0, QuestionDifficulty.EASY);

        assertEquals("Rome", question.getOptions().get(0));
    }

    // QM04. The same question text in other capital letters is refused
    @Test
    void sameTextInCapitalsIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.addQuestion("WHAT DOES MVC STAND FOR?", ANSWERS, 0, QuestionDifficulty.MEDIUM));
    }

    // QM05. The same question text with two spaces between words is refused
    @Test
    void sameTextWithTwoSpacesIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.addQuestion("What does  MVC stand for?", ANSWERS, 0, QuestionDifficulty.MEDIUM));
    }

    // QM06. The same question text with a space before the question mark is refused
    @Test
    void sameTextWithSpaceBeforeQuestionMarkIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> manager.addQuestion("What does MVC stand for ?", ANSWERS, 0, QuestionDifficulty.MEDIUM));
    }

    // QM07. A question with a new text is saved
    @Test
    void newTextIsSaved() {
        manager.addQuestion("What does SRS stand for?", ANSWERS, 0, QuestionDifficulty.MEDIUM);

        assertEquals(2, database.countQuestions());
    }

    // QM08. A question may keep its own text when it is edited
    @Test
    void questionMayKeepItsOwnText() {
        Question changed = manager.updateQuestion(firstQuestion.getId(), "What does MVC stand for?", ANSWERS, 1,
                QuestionDifficulty.EASY);

        assertEquals(1, changed.getCorrectOptionIndex());
    }

    // QM09. A row with a correct answer of 7 is skipped, and the good question is still read
    @Test
    void brokenRowIsSkipped() throws SQLException {
        writeRow("EASY", "A broken question", 7);

        assertEquals(1, database.loadAllQuestions().size());
    }

    // QM10. The skipped row is counted, so the screen can tell the administrator
    @Test
    void brokenRowIsCounted() throws SQLException {
        writeRow("EASY", "A broken question", 7);
        database.loadAllQuestions();

        assertEquals(1, database.getSkippedRowCount());
    }

    // QM11. A level written with a space at its end is still read as that level
    @Test
    void levelWithASpaceIsStillRead() throws SQLException {
        writeRow("hard ", "A question with a careless level", 1);

        assertEquals(QuestionDifficulty.HARD, database.loadAllQuestions().get(1).getDifficulty());
    }

    // QM12. The only easy question cannot move to another level
    @Test
    void lastQuestionOfALevelCannotMove() {
        assertThrows(IllegalArgumentException.class, () -> manager.updateQuestion(firstQuestion.getId(),
                "What does MVC stand for?", ANSWERS, 0, QuestionDifficulty.HARD));
    }

    // QM13. A bank of only 30 questions cannot lose one more
    @Test
    void bankKeepsAtLeast30Questions() {
        for (int number = 2; number <= QuestionManager.MIN_QUESTIONS; number++) {
            manager.addQuestion("Question number " + number + "?", ANSWERS, 0, QuestionDifficulty.values()[number % 3]);
        }

        assertThrows(IllegalArgumentException.class, () -> manager.deleteQuestion(firstQuestion.getId()));
    }

    // QM14. A new database is filled with all 54 questions that come with the game
    @Test
    void newDatabaseGetsAllQuestionsOfTheGame() {
        QuestionDatabase newDatabase = new QuestionDatabase(new File(testFolder, "new.db"));
        newDatabase.fillWhenEmpty(QuestionBank.readInitialQuestions());

        assertEquals(54, newDatabase.countQuestions());
    }

    // QM15. A database of an older version of the game got the first 48 questions, so it gets the six newer ones once,
    // and a first question that the administrator deleted there stays deleted
    @Test
    void olderDatabaseGetsTheNewerQuestions() throws SQLException {
        QuestionDatabase olderDatabase = new QuestionDatabase(new File(testFolder, "older.db"));
        olderDatabase.fillWhenEmpty(QuestionBank.readInitialQuestions().subList(0, 48));
        olderDatabase.deleteQuestion(olderDatabase.loadAllQuestions().get(0).getId());
        markAsOlderVersion(olderDatabase);

        olderDatabase.fillWhenEmpty(QuestionBank.readInitialQuestions());

        assertEquals(53, olderDatabase.countQuestions());
    }

    // QM16. A question of the game that the administrator deleted does not come back when the game starts again
    @Test
    void deletedQuestionOfTheGameStaysDeleted() {
        QuestionDatabase newDatabase = new QuestionDatabase(new File(testFolder, "new.db"));
        newDatabase.fillWhenEmpty(QuestionBank.readInitialQuestions());
        newDatabase.deleteQuestion(newDatabase.loadAllQuestions().get(53).getId());

        newDatabase.fillWhenEmpty(QuestionBank.readInitialQuestions());

        assertEquals(53, newDatabase.countQuestions());
    }

    // QM17. A database that the question management of an older version made before any game got no
    // questions of the game, so it gets all of them next to the question of the administrator
    @Test
    void olderDatabaseWithoutTheQuestionsOfTheGameGetsAllOfThem() {
        QuestionDatabase adminFirst = new QuestionDatabase(new File(testFolder, "admin-first.db"));
        new QuestionManager(adminFirst).addQuestion("Which pattern do the surprises of our game use?",
                List.of("Strategy", "Singleton", "Builder", "Adapter"), 0, QuestionDifficulty.EASY);
        adminFirst.fillWhenEmpty(QuestionBank.readInitialQuestions());

        assertEquals(55, adminFirst.countQuestions());
    }

    // Writes 0 as the user version of the file, like a database of the game before this version
    private static void markAsOlderVersion(QuestionDatabase database) throws SQLException {
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA user_version = 0");
        }
    }

    // QM18. Two answers that differ only by a no break space of a word processor are the same answer
    @Test
    void answersDifferingByANoBreakSpaceAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Question(0, "Which city is in Norway?",
                List.of("Oslo", "Oslo\u00A0", "Rome", "Paris"), 0, QuestionDifficulty.EASY));
    }
}