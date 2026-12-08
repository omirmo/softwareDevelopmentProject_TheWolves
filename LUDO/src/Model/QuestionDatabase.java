package Model;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The SQLite database that keeps the questions of the game.
 *
 * The database is one file, questions.db, inside the data folder of the game.
 * It has one table called questions with one row for every question.
 * The SQLite driver is the jar in the lib folder, and Java talks to it with JDBC.
 *
 * Every method opens its own connection and closes it at the end, so the file is never
 * left open and a crash cannot keep it locked.
 */
public class QuestionDatabase {

    public static final String DATABASE_FILE = "questions.db";

    // The table has the question, its four answers, the number of the correct answer from 1 to 4
    // and the level, written as EASY, MEDIUM or HARD
    private static final String CREATE_QUESTION_TABLE = "CREATE TABLE IF NOT EXISTS questions ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "level TEXT NOT NULL, "
            + "text TEXT NOT NULL, "
            + "answer1 TEXT NOT NULL, "
            + "answer2 TEXT NOT NULL, "
            + "answer3 TEXT NOT NULL, "
            + "answer4 TEXT NOT NULL, "
            + "correct_answer INTEGER NOT NULL)";

    // The address JDBC uses to open the database file
    private final String connectionAddress;

    /**
     * Opens the database in the given file. A missing file and a missing table are created.
     */
    public QuestionDatabase(File databaseFile) {
        if (databaseFile == null) {
            throw new IllegalArgumentException("The question database needs a file.");
        }
        this.connectionAddress = "jdbc:sqlite:" + databaseFile.getAbsolutePath();
        createTablesIfMissing();
    }

    /**
     * Opens the database file of the game, inside the data folder.
     */
    public static QuestionDatabase openDefault() {
        return new QuestionDatabase(DataFolder.getFile(DATABASE_FILE));
    }

    // Every method gets a new connection here and closes it when it is done
    Connection connect() throws SQLException {
        return DriverManager.getConnection(connectionAddress);
    }

    private void createTablesIfMissing() {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_QUESTION_TABLE);
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The question database could not be opened.", databaseError);
        }
    }

    /**
     * How many questions the database holds, of all levels together.
     */
    public int countQuestions() {
        try (Connection connection = connect(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM questions")) {
            result.next();
            return result.getInt(1);
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The questions could not be counted.", databaseError);
        }
    }
}
