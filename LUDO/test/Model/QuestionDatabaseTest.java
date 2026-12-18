package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of QuestionDatabase, the encrypted file that keeps the questions and the password.
 *
 * Every test gets a new empty folder from JUnit, so no test sees the file of another test.
 * Every test method checks one thing only.
 */
class QuestionDatabaseTest {

    @TempDir
    File testFolder;

    private File databaseFile;
    // The first bytes of every plain SQLite file, an encrypted file never starts with them
    private static final String PLAIN_SQLITE_START = "SQLite format 3";

    @BeforeEach
    void chooseFile() {
        databaseFile = new File(testFolder, "questions.db");
        // A replaced file of an earlier test must not be reported in this test
        QuestionDatabase.takeReplacedCopy();
    }

    // A question of the easy level with four answers, the first answer is the right one
    private static Question question(String text) {
        return new Question(0, text, List.of("One", "Two", "Three", "Four"), 0, QuestionDifficulty.EASY);
    }

    // Reads the first 15 bytes of the file as text
    private String fileStart() throws IOException {
        try (InputStream input = new FileInputStream(databaseFile)) {
            return new String(input.readNBytes(PLAIN_SQLITE_START.length()), StandardCharsets.ISO_8859_1);
        }
    }

    // Makes a plain database file the way the older versions of the game made it, with one question
    private void makeOldPlainFile() throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE questions (id INTEGER PRIMARY KEY AUTOINCREMENT, level TEXT NOT NULL, "
                    + "text TEXT NOT NULL, answer1 TEXT NOT NULL, answer2 TEXT NOT NULL, answer3 TEXT NOT NULL, "
                    + "answer4 TEXT NOT NULL, correct_answer INTEGER NOT NULL)");
            statement.execute("INSERT INTO questions (level, text, answer1, answer2, answer3, answer4, correct_answer) "
                    + "VALUES ('EASY', 'What is a unit test?', 'a', 'b', 'c', 'd', 1)");
        }
    }

    // QD01. The file of the game is encrypted, so it does not start like a plain SQLite file
    @Test
    void fileIsEncrypted() throws IOException {
        new QuestionDatabase(databaseFile).addQuestion(question("What is a review?"));

        assertNotEquals(PLAIN_SQLITE_START, fileStart());
    }

    // QD02. A program without the key cannot read the file, this is what keeps DB Browser out
    @Test
    void fileCannotBeReadWithoutTheKey() {
        new QuestionDatabase(databaseFile).addQuestion(question("What is a review?"));

        assertThrows(SQLException.class, () -> {
            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
                 Statement statement = connection.createStatement()) {
                statement.executeQuery("SELECT COUNT(*) FROM questions");
            }
        });
    }

    // QD03. A Hebrew question comes back from the encrypted file exactly as it was saved
    @Test
    void hebrewQuestionComesBackTheSame() {
        QuestionDatabase database = new QuestionDatabase(databaseFile);
        database.addQuestion(question("מה זה מבחן יחידה?"));

        assertEquals("מה זה מבחן יחידה?", database.loadAllQuestions().get(0).getText());
    }

    // QD04. A plain file of an older version of the game keeps its question after it is opened
    @Test
    void oldPlainFileKeepsItsQuestions() throws SQLException {
        makeOldPlainFile();

        assertEquals(1, new QuestionDatabase(databaseFile).countQuestions());
    }

    // QD05. A plain file of an older version of the game is encrypted when it is opened
    @Test
    void oldPlainFileIsEncrypted() throws SQLException, IOException {
        makeOldPlainFile();
        new QuestionDatabase(databaseFile);

        assertNotEquals(PLAIN_SQLITE_START, fileStart());
    }

    // QD06. A file that is not a database at all is replaced by a new empty database
    @Test
    void brokenFileIsReplacedByAnEmptyDatabase() throws IOException {
        Files.writeString(databaseFile.toPath(), "this is not a database, only some text");

        assertEquals(0, QuestionDatabase.openOrReplace(databaseFile).countQuestions());
    }

    // QD07. The broken file is kept under a new name, so nothing is lost
    @Test
    void brokenFileIsKeptAsACopy() throws IOException {
        Files.writeString(databaseFile.toPath(), "this is not a database, only some text");
        QuestionDatabase.openOrReplace(databaseFile);

        assertEquals("questions-broken-", QuestionDatabase.takeReplacedCopy().getName().substring(0, 17));
    }

    // QD08. A working file is never replaced
    @Test
    void workingFileIsNotReplaced() {
        new QuestionDatabase(databaseFile).addQuestion(question("What is a review?"));
        QuestionDatabase.openOrReplace(databaseFile);

        assertNull(QuestionDatabase.takeReplacedCopy());
    }

    // QD09. The SQLite answer busy means another program holds the file
    @Test
    void busyAnswerMeansAnotherProgram() {
        IllegalStateException error = new IllegalStateException("not opened", new SQLException("busy", null, 5));

        assertEquals(true, QuestionDatabase.isHeldByAnotherProgram(error));
    }

    // QD10. The SQLite answer not a database means a broken file, not another program
    @Test
    void notADatabaseAnswerIsNotAnotherProgram() {
        IllegalStateException error = new IllegalStateException("not opened",
                new SQLException("not a database", null, QuestionDatabase.NOT_A_DATABASE));

        assertEquals(false, QuestionDatabase.isHeldByAnotherProgram(error));
    }

    // QD11. While another program holds the file, opening it gives a message and does not replace it
    @Test
    void fileHeldByAnotherProgramIsNotReplaced() throws SQLException {
        QuestionDatabase database = new QuestionDatabase(databaseFile);
        database.addQuestion(question("What is a review?"));
        try (Connection otherProgram = database.connect(); Statement statement = otherProgram.createStatement()) {
            // An exclusive transaction keeps every other connection out until it ends
            statement.execute("BEGIN EXCLUSIVE");

            assertThrows(IllegalStateException.class, () -> QuestionDatabase.openOrReplace(databaseFile));
        }
    }

    // QD12. An old plain file that another program is reading is not taken for a broken file, the user is
    // asked to close that program
    @Test
    void oldPlainFileReadByAnotherProgramIsNotBroken() throws SQLException {
        makeOldPlainFile();
        String message = null;
        try (Connection otherProgram = DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
             Statement statement = otherProgram.createStatement()) {
            // A reading transaction keeps the file shared, so nobody can change it until it ends
            statement.execute("BEGIN");
            statement.executeQuery("SELECT COUNT(*) FROM questions").close();
            try {
                QuestionDatabase.openOrReplace(databaseFile);
            } catch (IllegalStateException problem) {
                message = problem.getMessage();
            }
        }

        assertEquals("The question database is open in another program. Please close that program and try again.",
                message);
    }

    // QD13. A file that breaks while the game runs is reported at once to the one who listens
    @Test
    void replacedFileIsReportedAtOnce() throws IOException {
        Files.writeString(databaseFile.toPath(), "this is not a database, only some text");
        List<File> reported = new ArrayList<>();
        QuestionDatabase.whenFileIsReplaced(reported::add);
        try {
            QuestionDatabase.openOrReplace(databaseFile);
        } finally {
            QuestionDatabase.whenFileIsReplaced(null);
        }

        assertEquals(1, reported.size());
    }
}
