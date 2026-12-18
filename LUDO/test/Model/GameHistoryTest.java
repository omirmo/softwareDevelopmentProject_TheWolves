package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 * Unit tests of GameHistory, the CSV file that keeps every finished game.
 *
 * Every test gets a new empty folder from JUnit, so the tests never touch the real history
 * of the game and never depend on each other. Every test method checks one thing only.
 */
class GameHistoryTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private File historyFile;
    private GameHistory history;
    private final Player dana = new Player("Dana", PlayerColor.RED);
    private final Player omer = new Player("Omer", PlayerColor.BLUE);
    private final Player noa = new Player("Noa", PlayerColor.GREEN);
    // A fixed end time, so the expected rows are always the same
    private final LocalDateTime endTime = LocalDateTime.of(2026, 12, 10, 18, 30, 5);
    // The UTF8 mark at the start of the file, as one character and as the three bytes in the file
    private static final String UTF8_MARK = String.valueOf((char) 0xFEFF);
    private static final byte[] UTF8_MARK_BYTES = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    @BeforeEach
    void createHistory() {
        historyFile = new File(testFolder, "history.csv");
        history = new GameHistory(historyFile);
    }

    // Reads the lines of the file the way a text editor shows them
    private List<String> fileLines() throws IOException {
        return Files.readAllLines(historyFile.toPath(), StandardCharsets.UTF_8);
    }

    // Saves a game of two players, so a test can start from a history with one game
    private GameRecord saveGameOfDanaAndOmer() {
        return history.saveFinishedGame(DifficultyLevel.EASY, List.of(dana, omer), "00:12:30", endTime);
    }

    // Saves the file again without the line break at the end of its last line, the way some editors do
    private void removeLastLineBreak() throws IOException {
        String text = Files.readString(historyFile.toPath(), StandardCharsets.UTF_8);
        Files.writeString(historyFile.toPath(), text.stripTrailing(), StandardCharsets.UTF_8);
    }

    // Saves a good game, a broken row and another good game
    private void saveTwoGamesWithABrokenRowBetween() throws IOException {
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(dana, omer, noa), "00:20:00", endTime);
        Files.writeString(historyFile.toPath(), "this row is broken\r\n", StandardCharsets.UTF_8,
                StandardOpenOption.APPEND);
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(noa, dana), "00:15:00", endTime);
    }

    // Three games. Dana wins the first, is third in the second and does not play the third.
    private List<GameRecord> threeGames() {
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(dana, omer), "00:10:00", endTime);
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(omer, noa, dana), "00:10:00", endTime);
        history.saveFinishedGame(DifficultyLevel.HARD, List.of(noa, omer), "00:10:00", endTime);
        return history.loadGames();
    }

    // GH01. Before the first game there is no file, and the history is simply empty
    @Test
    void missingFileMeansNoGames() {
        assertEquals(List.of(), history.loadGames());
    }

    // GH02. Reading a history that is not there skips no rows
    @Test
    void missingFileHasNoSkippedRows() {
        history.loadGames();

        assertEquals(0, history.getSkippedRowCount());
    }

    // GH03. The first game gets id 1
    @Test
    void firstSavedGameGetsIdOne() {
        assertEquals(1, saveGameOfDanaAndOmer().getGameId());
    }

    // GH04. A new file starts with the header of the course template
    @Test
    void newFileStartsWithTheHeaderOfTheTemplate() throws IOException {
        saveGameOfDanaAndOmer();

        assertEquals(UTF8_MARK + GameRecord.CSV_HEADER, fileLines().get(0));
    }

    // GH05. A second game gets the next id, 2
    @Test
    void secondGameGetsTheNextId() {
        saveGameOfDanaAndOmer();

        assertEquals(2, saveGameOfDanaAndOmer().getGameId());
    }

    // GH06. Saving a second game leaves the row of the first game exactly as it was
    @Test
    void secondGameDoesNotChangeTheFirstRow() throws IOException {
        saveGameOfDanaAndOmer();
        String firstRow = fileLines().get(1);

        saveGameOfDanaAndOmer();

        assertEquals(firstRow, fileLines().get(1));
    }

    // GH07. Two games give three lines, the header and one row for every game
    @Test
    void twoGamesGiveThreeLines() throws IOException {
        saveGameOfDanaAndOmer();
        saveGameOfDanaAndOmer();

        assertEquals(3, fileLines().size());
    }

    // GH08. A game of 2 players writes the row of the template with places 3 and 4 left empty
    @Test
    void twoPlayerGameLeavesTheLastTwoPlacesEmpty() throws IOException {
        history.saveFinishedGame(DifficultyLevel.MEDIUM, List.of(dana, omer), "01:05:04", endTime);

        assertEquals("1,medium,10/12/2026;18:30:05,Dana,Omer,,,01:05:04", fileLines().get(1));
    }

    // GH09. The valid games around a broken row are still read
    @Test
    void gamesAroundABrokenRowAreKept() throws IOException {
        saveTwoGamesWithABrokenRowBetween();

        assertEquals(2, history.loadGames().size());
    }

    // GH10. The broken row is counted, so the screen can say that a row was skipped
    @Test
    void brokenRowIsCounted() throws IOException {
        saveTwoGamesWithABrokenRowBetween();
        history.loadGames();

        assertEquals(1, history.getSkippedRowCount());
    }

    // GH11. A Hebrew nickname is saved in UTF8 and read back exactly as it was typed
    @Test
    void hebrewNicknameIsKeptExactly() {
        // The Hebrew name Dana, the file keeps it in UTF8
        Player hebrewDana = new Player("דנה", PlayerColor.YELLOW);
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(hebrewDana, omer), "00:10:00", endTime);

        assertEquals("דנה", history.loadGames().get(0).getRankedNicknames().get(0));
    }

    // GH12. The summary of Dana counts the 2 games she played
    @Test
    void summaryCountsTheGamesPlayed() {
        assertEquals(2, GameHistory.summarize(threeGames(), "Dana").getGamesPlayed());
    }

    // GH13. The summary of Dana counts her 1 win
    @Test
    void summaryCountsTheWins() {
        assertEquals(1, GameHistory.summarize(threeGames(), "Dana").getWins());
    }

    // GH14. Places 1 and 3 give Dana an average place of 2.0
    @Test
    void summaryGivesTheAveragePlace() {
        assertEquals(2.0, GameHistory.summarize(threeGames(), "Dana").getAveragePlace());
    }

    // GH15. The summary does not care about small and capital letters, dana and Dana are one player
    @Test
    void summaryIgnoresSmallAndCapitalLetters() {
        assertEquals(1, GameHistory.summarize(threeGames(), "dana").getWins());
    }

    // GH16. A nickname that never played gets zero games
    @Test
    void nicknameWithoutGamesHasZeroGames() {
        assertEquals(0, GameHistory.summarize(threeGames(), "Avi").getGamesPlayed());
    }

    // GH17. A nickname that never played gets an average place of zero, not a division by zero
    @Test
    void nicknameWithoutGamesHasAverageZero() {
        assertEquals(0.0, GameHistory.summarize(threeGames(), "Avi").getAveragePlace());
    }

    // GH18. The list of nicknames has every player once, in the order of the alphabet
    @Test
    void everyNicknameIsListedOnce() {
        assertEquals(List.of("Dana", "Noa", "Omer"), GameHistory.findNicknames(threeGames()));
    }

    // GH19. A row with too few columns is not a game of the template
    @Test
    void rowWithTooFewColumnsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> GameRecord.fromCsvRow("1,easy,10/12/2026;18:30:05,Dana"));
    }

    // GH20. A history file that is there but empty gets the header before the first game
    @Test
    void emptyFileGetsTheHeaderFirst() throws IOException {
        Files.writeString(historyFile.toPath(), "", StandardCharsets.UTF_8);

        saveGameOfDanaAndOmer();

        assertEquals(UTF8_MARK + GameRecord.CSV_HEADER, fileLines().get(0));
    }

    // GH21. The game saved into the empty file is read back as a game, not skipped as a header
    @Test
    void gameSavedIntoAnEmptyFileIsRead() throws IOException {
        Files.writeString(historyFile.toPath(), "", StandardCharsets.UTF_8);

        saveGameOfDanaAndOmer();

        assertEquals(1, history.loadGames().size());
    }

    // GH22. A game saved after a last line without a line break is not glued to that line
    @Test
    void lastLineWithoutLineBreakKeepsBothGames() throws IOException {
        saveGameOfDanaAndOmer();
        removeLastLineBreak();

        saveGameOfDanaAndOmer();

        assertEquals(2, history.loadGames().size());
    }

    // GH23. After a last line without a line break no row is broken
    @Test
    void lastLineWithoutLineBreakSkipsNoRows() throws IOException {
        saveGameOfDanaAndOmer();
        removeLastLineBreak();
        saveGameOfDanaAndOmer();

        history.loadGames();

        assertEquals(0, history.getSkippedRowCount());
    }

    // GH24. A file that holds only the UTF8 mark keeps the first game that is saved into it
    @Test
    void fileWithOnlyTheMarkKeepsTheFirstGame() throws IOException {
        Files.write(historyFile.toPath(), UTF8_MARK_BYTES);

        saveGameOfDanaAndOmer();

        assertEquals(1, history.loadGames().size());
    }

    // GH25. A file that holds only the UTF8 mark gets the header with one mark and not two
    @Test
    void fileWithOnlyTheMarkGetsOneMark() throws IOException {
        Files.write(historyFile.toPath(), UTF8_MARK_BYTES);

        saveGameOfDanaAndOmer();

        assertEquals(UTF8_MARK + GameRecord.CSV_HEADER, fileLines().get(0));
    }

    // GH26. The id of a broken row is never given again to a new game
    @Test
    void idOfBrokenRowIsNotGivenAgain() throws IOException {
        saveGameOfDanaAndOmer();
        Files.writeString(historyFile.toPath(), "7,easy,this row is broken\r\n", StandardCharsets.UTF_8,
                StandardOpenOption.APPEND);

        assertEquals(8, saveGameOfDanaAndOmer().getGameId());
    }

    // GH27. A file whose header was deleted still shows its first game
    @Test
    void fileWithoutHeaderShowsItsFirstGame() throws IOException {
        Files.writeString(historyFile.toPath(), "1,easy,10/12/2026;18:30:05,Dana,Omer,,,00:12:30\r\n",
                StandardCharsets.UTF_8);

        assertEquals(1, history.loadGames().size());
    }

    // GH28. A nickname that starts with an equals sign is refused, so Excel never runs it as a formula
    @Test
    void nicknameStartingWithEqualsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Player("=1+2", PlayerColor.RED));
    }

    // GH29. A nickname that starts with a minus is refused for the same reason
    @Test
    void nicknameStartingWithMinusIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Player("-Dana", PlayerColor.RED));
    }

    // GH30. A nickname that starts with an at sign is refused for the same reason
    @Test
    void nicknameStartingWithAtIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Player("@Dana", PlayerColor.RED));
    }

    // GH31. The same signs in the middle of a nickname are fine, because Excel only looks at the start
    @Test
    void signInTheMiddleOfNicknameIsFine() {
        assertEquals("Dana=1", new Player("Dana=1", PlayerColor.RED).getNickname());
    }

    // GH32. A day that does not exist, like the 31st of February, is refused and not moved to the 28th
    @Test
    void dayThatDoesNotExistIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> GameRecord.fromCsvRow("1,easy,31/02/2026;18:30:05,Dana,Omer,,,00:12:30"));
    }

    // GH33. The 29th of February of a leap year is a real day and is read as it is
    @Test
    void leapDayIsRead() {
        GameRecord game = GameRecord.fromCsvRow("1,easy,29/02/2028;18:30:05,Dana,Omer,,,00:12:30");

        assertEquals(LocalDateTime.of(2028, 2, 29, 18, 30, 5), game.getEndTime());
    }

    // GH34. A game length with 99 minutes is refused, because minutes go only up to 59
    @Test
    void gameLengthWithTooManyMinutesIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameRecord(1, DifficultyLevel.EASY, endTime, List.of("Dana", "Omer"), "00:99:00"));
    }

    // GH35. A game length with 99 seconds is refused, because seconds go only up to 59
    @Test
    void gameLengthWithTooManySecondsIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> new GameRecord(1, DifficultyLevel.EASY, endTime, List.of("Dana", "Omer"), "00:00:99"));
    }

    // GH36. A game of more than 99 hours is still saved and read back with its full length
    @Test
    void veryLongGameIsSavedAndRead() {
        history.saveFinishedGame(DifficultyLevel.EASY, List.of(dana, omer), "100:00:00", endTime);

        assertEquals("100:00:00", history.loadGames().get(0).getDuration());
    }

    // GH37. When a game is stopped, the player whose pieces got further gets the better place
    @Test
    void stoppedGameGivesTheFirstPlaceToTheFurthestPlayer() {
        GamePiece pieceOfNoa = noa.getPieces().get(0);
        pieceOfNoa.moveFromCastleToStartTile();
        pieceOfNoa.moveForwardOnRoute(5);

        assertSame(noa, GameSession.standingOf(List.of(dana, omer, noa), List.of()).get(0));
    }

    // GH38. A row with a byte that is not UTF8 is skipped, and the other games are still shown
    @Test
    void rowWithABadByteIsSkipped() throws IOException {
        saveGameOfDanaAndOmer();
        Files.write(historyFile.toPath(), new byte[] {'2', ',', 'e', 'a', 's', 'y', ',', (byte) 0xFF, '\r', '\n'},
                StandardOpenOption.APPEND);

        assertEquals(1, history.loadGames().size());
    }

    // GH39. A row with an empty place before a filled place is not a real game, so it is refused
    @Test
    void rowWithAGapInThePlacesIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> GameRecord.fromCsvRow("4,easy,10/12/2026;18:30:05,Dana,,Noa,,00:10:00"));
    }

    // GH40. A row with the same nickname in two places is not a real game, so it is refused
    @Test
    void rowWithTheSameNicknameTwiceIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> GameRecord.fromCsvRow("4,easy,10/12/2026;18:30:05,Dana,dana,,,00:10:00"));
    }

    // GH41. A file that holds only an empty line gets the header of the template as its first line
    @Test
    void fileWithOnlyALineBreakGetsTheHeaderFirst() throws IOException {
        Files.writeString(historyFile.toPath(), "\r\n", StandardCharsets.UTF_8);
        saveGameOfDanaAndOmer();

        assertEquals(UTF8_MARK + GameRecord.CSV_HEADER, fileLines().get(0));
    }

    // GH42. A nickname with a double quote is refused, because it would break the cells of the history file
    @Test
    void nicknameWithADoubleQuoteIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Player("Da\"na", PlayerColor.RED));
    }
}
