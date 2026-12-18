package Model;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    // The game had 48 questions before the six questions on architectures were added
    private static final int QUESTIONS_OF_THE_FIRST_VERSION = 48;
    // How many rows the last reading skipped because they were not valid questions
    private int skippedRowCount = 0;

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
     * A file that is not a working database, for example after a crash while saving, is moved
     * away under a new name and a new database is created in its place, see AVL 3 in our SRS.
     * The caller then fills the new database with the questions that come with the game.
     */
    public static QuestionDatabase openDefault() {
        File databaseFile = DataFolder.getFile(DATABASE_FILE);
        try {
            QuestionDatabase database = new QuestionDatabase(databaseFile);
            // Reading once shows if the file really works
            database.countQuestions();
            return database;
        } catch (IllegalStateException brokenFile) {
            File keptCopy = DataFolder.getFile("questions-broken-" + System.currentTimeMillis() + ".db");
            if (!databaseFile.renameTo(keptCopy)) {
                throw new IllegalStateException("The question database is broken. Please close the game and delete "
                        + databaseFile.getPath(), brokenFile);
            }
            return new QuestionDatabase(databaseFile);
        }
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

    /**
     * Reads every question of the database, ordered by its id.
     * A row that is not a valid question is skipped and counted, so one bad row never stops a new
     * game or the question screens. The count of the last reading is in getSkippedRowCount.
     */
    public List<Question> loadAllQuestions() {
        List<Question> questions = new ArrayList<>();
        int skipped = 0;
        try (Connection connection = connect(); Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT * FROM questions ORDER BY id")) {
            while (rows.next()) {
                Question question = readQuestion(rows);
                if (question == null) {
                    skipped++;
                } else {
                    questions.add(question);
                }
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The questions could not be read from the database.", databaseError);
        }
        skippedRowCount = skipped;
        return questions;
    }

    /**
     * How many rows the last call of loadAllQuestions skipped because they were not valid questions.
     */
    public int getSkippedRowCount() {
        return skippedRowCount;
    }

    // Turns the current row of the result into a question object, or null when the row is not a
    // valid question, for example a correct answer of 7 or two equal answers
    private static Question readQuestion(ResultSet row) throws SQLException {
        int id = row.getInt("id");
        try {
            List<String> answers = new ArrayList<>();
            for (int answer = 1; answer <= Question.OPTION_COUNT; answer++) {
                answers.add(row.getString("answer" + answer));
            }
            QuestionDifficulty level = QuestionDifficulty.valueOf(row.getString("level").trim().toUpperCase(Locale.ROOT));
            return new Question(id, row.getString("text"), answers, row.getInt("correct_answer") - 1, level);
        } catch (IllegalArgumentException | NullPointerException badRow) {
            return null;
        }
    }

    /**
     * Saves a new question and returns the id the database gave it.
     */
    public int addQuestion(Question question) {
        try (Connection connection = connect()) {
            return insertQuestion(connection, question);
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The question could not be saved.", databaseError);
        }
    }

    /**
     * Fills an empty database with the questions that come with the game.
     * A database that already has questions keeps the changes of the administrator. It only gets the
     * questions that were added to the game after the version that made it, see addLaterQuestions.
     * All the questions are saved together, so a failure in the middle saves none of them.
     */
    public void fillWhenEmpty(List<Question> initialQuestions) {
        if (countQuestions() > 0) {
            addLaterQuestions(initialQuestions);
            return;
        }
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                for (Question question : initialQuestions) {
                    insertQuestion(connection, question);
                }
                saveReceivedCount(connection, initialQuestions.size());
                connection.commit();
            } catch (SQLException saveError) {
                connection.rollback();
                throw saveError;
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The first questions could not be saved in the database.", databaseError);
        }
    }

    /**
     * A database of an older version of the game got only the questions the game had then.
     * The questions that were added to the game later are added once, unless a question with the
     * same text is already there. The file then remembers how many questions of the game it got,
     * so a question that the administrator deletes later never comes back.
     */
    private void addLaterQuestions(List<Question> initialQuestions) {
        try (Connection connection = connect()) {
            List<String> textsInDatabase = readComparableTexts(connection);
            int received = Math.min(readReceivedCount(connection), initialQuestions.size());
            // A file of an older version has 0 there. It got the first 48 questions, unless the question
            // management made it before any game was played, then it never got the questions of the game.
            if (received == 0 && hasAnyOf(textsInDatabase, initialQuestions)) {
                received = Math.min(QUESTIONS_OF_THE_FIRST_VERSION, initialQuestions.size());
            }
            if (received == initialQuestions.size()) {
                return;
            }
            connection.setAutoCommit(false);
            try {
                for (Question question : initialQuestions.subList(received, initialQuestions.size())) {
                    if (!textsInDatabase.contains(Question.comparableText(question.getText()))) {
                        insertQuestion(connection, question);
                    }
                }
                saveReceivedCount(connection, initialQuestions.size());
                connection.commit();
            } catch (SQLException saveError) {
                connection.rollback();
                throw saveError;
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The new questions of the game could not be saved in the database.",
                    databaseError);
        }
    }

    // The texts of all the questions in the file, the way the checks for repeats see them
    private static List<String> readComparableTexts(Connection connection) throws SQLException {
        List<String> texts = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT text FROM questions")) {
            while (rows.next()) {
                texts.add(Question.comparableText(rows.getString(1)));
            }
        }
        return texts;
    }

    // True when one of the first questions of the game is in the file
    private static boolean hasAnyOf(List<String> textsInDatabase, List<Question> initialQuestions) {
        int firstCount = Math.min(QUESTIONS_OF_THE_FIRST_VERSION, initialQuestions.size());
        for (Question question : initialQuestions.subList(0, firstCount)) {
            if (textsInDatabase.contains(Question.comparableText(question.getText()))) {
                return true;
            }
        }
        return false;
    }

    // How many questions of the game this file got. SQLite keeps the number inside the file as its
    // user version, and a file of an older version of the game has 0 there.
    private static int readReceivedCount(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA user_version")) {
            return result.next() ? result.getInt(1) : 0;
        }
    }

    // Remembers in the file how many questions of the game it got
    private static void saveReceivedCount(Connection connection, int count) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA user_version = " + count);
        }
    }

    /**
     * Saves the new text, answers and level of a question that is already in the database.
     */
    public void updateQuestion(Question question) {
        String update = "UPDATE questions SET level = ?, text = ?, answer1 = ?, answer2 = ?, answer3 = ?, "
                + "answer4 = ?, correct_answer = ? WHERE id = ?";
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(update)) {
            statement.setString(1, question.getDifficulty().name());
            statement.setString(2, question.getText());
            for (int answer = 0; answer < Question.OPTION_COUNT; answer++) {
                statement.setString(3 + answer, question.getOptions().get(answer));
            }
            statement.setInt(7, question.getCorrectOptionIndex() + 1);
            statement.setInt(8, question.getId());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Question " + question.getId() + " is not in the database.");
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The question could not be changed.", databaseError);
        }
    }

    /**
     * Removes the question with this id from the database.
     */
    public void deleteQuestion(int questionId) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM questions WHERE id = ?")) {
            statement.setInt(1, questionId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Question " + questionId + " is not in the database.");
            }
        } catch (SQLException databaseError) {
            throw new IllegalStateException("The question could not be deleted.", databaseError);
        }
    }

    // Writes one question as a new row. The question marks are filled by JDBC, so a quote sign
    // inside a question cannot break the SQL command.
    private int insertQuestion(Connection connection, Question question) throws SQLException {
        String insert = "INSERT INTO questions (level, text, answer1, answer2, answer3, answer4, correct_answer) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, question.getDifficulty().name());
            statement.setString(2, question.getText());
            for (int answer = 0; answer < Question.OPTION_COUNT; answer++) {
                statement.setString(3 + answer, question.getOptions().get(answer));
            }
            // The table counts the answers from 1, like a player does
            statement.setInt(7, question.getCorrectOptionIndex() + 1);
            statement.executeUpdate();
            try (ResultSet newKey = statement.getGeneratedKeys()) {
                newKey.next();
                return newKey.getInt(1);
            }
        }
    }
}