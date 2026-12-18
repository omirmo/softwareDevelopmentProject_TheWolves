package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import Model.Question;
import Model.QuestionDatabase;
import Model.QuestionDifficulty;
import Model.QuestionManager;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}