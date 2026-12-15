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

        assertEquals("﻿" + GameRecord.CSV_HEADER, fileLines().get(0));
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
        // The letters of the Hebrew name Dana, written as unicode escapes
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

        assertEquals("﻿" + GameRecord.CSV_HEADER, fileLines().get(0));
    }

    // GH21. The game saved into the empty file is read back as a game, not skipped as a header
    @Test
    void gameSavedIntoAnEmptyFileIsRead() throws IOException {
        Files.writeString(historyFile.toPath(), "", StandardCharsets.UTF_8);

        saveGameOfDanaAndOmer();

        assertEquals(1, history.loadGames().size());
    }
}
