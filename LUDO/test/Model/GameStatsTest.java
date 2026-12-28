package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of GameStats, the statistics of the saved games in the history screen.
 *
 * Most tests use the same four games. Dana wins two of them, once written as DANA, Noa wins one
 * and Omer wins one. Two games are on the Easy level, one on Medium and one on Hard.
 * The tests that read a history file get a new empty folder from JUnit. Every test method checks one thing only.
 */
class GameStatsTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    // A fixed end time, the statistics never look at it
    private static final LocalDateTime END_TIME = LocalDateTime.of(2026, 12, 10, 18, 30, 5);

    private GameStats fourGames;

    // One saved game with these nicknames by place
    private static GameRecord game(int id, DifficultyLevel level, String duration, String... nicknames) {
        return new GameRecord(id, level, END_TIME, List.of(nicknames), duration);
    }

    @BeforeEach
    void createFourGames() {
        fourGames = GameStats.of(List.of(
                game(1, DifficultyLevel.EASY, "00:10:00", "Dana", "Omer"),
                game(2, DifficultyLevel.MEDIUM, "00:20:00", "Omer", "Noa", "dana"),
                game(3, DifficultyLevel.HARD, "01:30:00", "Noa", "Omer"),
                game(4, DifficultyLevel.EASY, "00:15:30", "DANA", "Noa")));
    }

    // ST01. With no saved games there are no players in the statistics
    @Test
    void noGamesGiveNoPlayers() {
        assertEquals(List.of(), GameStats.of(List.of()).getPlayers());
    }

    // ST02. The statistics cannot be counted without a list of games
    @Test
    void missingListIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> GameStats.of(null));
    }

    // ST03. One game of two players gives two players
    @Test
    void oneGameGivesItsTwoPlayers() {
        GameStats stats = GameStats.of(List.of(game(1, DifficultyLevel.EASY, "00:10:00", "Dana", "Omer")));

        assertEquals(2, stats.getPlayers().size());
    }

    // ST04. In one game the winner comes first in the statistics
    @Test
    void winnerOfOneGameComesFirst() {
        GameStats stats = GameStats.of(List.of(game(1, DifficultyLevel.EASY, "00:10:00", "Omer", "Dana")));

        assertEquals("Omer", stats.getPlayers().get(0).getNickname());
    }

    // ST05. Dana, dana and DANA are one player, so the four games have three players
    @Test
    void nicknamesInOtherLettersAreOnePlayer() {
        assertEquals(3, fourGames.getPlayers().size());
    }

    // ST06. Dana played three games, also the ones written in other letters
    @Test
    void gamesOfANicknameCountInEveryWriting() {
        assertEquals(3, fourGames.getPlayers().get(0).getGamesPlayed());
    }

    // ST07. Dana won two games
    @Test
    void winsAreCounted() {
        assertEquals(2, fourGames.getPlayers().get(0).getWins());
    }

    // ST08. Two wins in three games is 66.7 percent, rounded to 67
    @Test
    void winPercentIsRounded() {
        assertEquals(67, fourGames.getPlayers().get(0).getWinPercent());
    }

    // ST09. A player who never won has the best place it reached. Noa was third and comes second by the alphabet
    @Test
    void bestPlaceOfAPlayerWhoNeverWon() {
        GameStats stats = GameStats.of(List.of(game(1, DifficultyLevel.EASY, "00:10:00", "Dana", "Omer", "Noa")));

        assertEquals(3, stats.getPlayers().get(1).getBestPlace());
    }

    // ST10. A player who never won has a win percent of zero
    @Test
    void playerWhoNeverWonHasZeroPercent() {
        GameStats stats = GameStats.of(List.of(game(1, DifficultyLevel.EASY, "00:10:00", "Dana", "Omer")));

        assertEquals(0, stats.getPlayers().get(1).getWinPercent());
    }

    // ST11. Noa and Omer both won once in three games, so the alphabet puts Noa before Omer
    @Test
    void sameWinsAreOrderedByTheAlphabet() {
        assertEquals("Noa", fourGames.getPlayers().get(1).getNickname());
    }

    // ST12. The player keeps the first way its nickname was written in the history
    @Test
    void nicknameKeepsItsFirstWriting() {
        assertEquals("Dana", fourGames.getPlayers().get(0).getNickname());
    }

    // ST13. With the same wins the higher share of wins comes first, one win in one game beats one in two
    @Test
    void higherShareOfWinsComesFirst() {
        GameStats stats = GameStats.of(List.of(
                game(1, DifficultyLevel.EASY, "00:10:00", "Zohar", "Adi"),
                game(2, DifficultyLevel.EASY, "00:10:00", "Adi", "Noa")));

        assertEquals("Zohar", stats.getPlayers().get(0).getNickname());
    }

    // ST14. With no saved games the count of games is zero
    @Test
    void noGamesCountZero() {
        assertEquals(0, GameStats.of(List.of()).getGameCount());
    }

    // ST15. The four games are counted
    @Test
    void gamesAreCounted() {
        assertEquals(4, fourGames.getGameCount());
    }

    // ST16. Two of the four games were played on the Easy level
    @Test
    void gamesOnEasyAreCounted() {
        assertEquals(2, fourGames.getGamesOn(DifficultyLevel.EASY));
    }

    // ST17. One of the four games was played on the Hard level
    @Test
    void gamesOnHardAreCounted() {
        assertEquals(1, fourGames.getGamesOn(DifficultyLevel.HARD));
    }

    // ST18. With no saved games the average game time is zero
    @Test
    void noGamesHaveZeroAverageTime() {
        assertEquals("00:00:00", GameStats.of(List.of()).getAverageDuration());
    }

    // ST19. The four games last 8130 seconds together, 2032.5 on average, rounded to 00:33:53
    @Test
    void averageTimeOfFourGames() {
        assertEquals("00:33:53", fourGames.getAverageDuration());
    }

    // ST20. One second and two seconds give 1.5 seconds, rounded up to two
    @Test
    void averageTimeRoundsHalfUp() {
        GameStats stats = GameStats.of(List.of(
                game(1, DifficultyLevel.EASY, "00:00:01", "Dana", "Omer"),
                game(2, DifficultyLevel.EASY, "00:00:02", "Dana", "Omer")));

        assertEquals("00:00:02", stats.getAverageDuration());
    }

    // ST21. A game of more than 99 hours keeps all the digits of its hours
    @Test
    void averageTimeOverNinetyNineHours() {
        GameStats stats = GameStats.of(List.of(game(1, DifficultyLevel.HARD, "123:04:05", "Dana", "Omer")));

        assertEquals("123:04:05", stats.getAverageDuration());
    }

    // ST22. A game time of a million hours or more cannot be real, so only the other game counts
    @Test
    void impossibleTimeIsLeftOutOfTheAverage() {
        GameStats stats = GameStats.of(List.of(
                game(1, DifficultyLevel.EASY, "00:10:00", "Dana", "Omer"),
                game(2, DifficultyLevel.EASY, "1234567:00:00", "Dana", "Omer")));

        assertEquals("00:10:00", stats.getAverageDuration());
    }

    // ST23. A broken row of the history file is skipped and never counted as a game
    @Test
    void brokenRowsOfTheFileAreNotCounted() throws IOException {
        File historyFile = new File(testFolder, "history.csv");
        Files.writeString(historyFile.toPath(), GameRecord.CSV_HEADER + "\r\n"
                + "1,easy,10/12/2026;18:30:05,Dana,Omer,,,00:10:00\r\n"
                + "this row is broken\r\n"
                + "2,hard,10/12/2026;19:30:05,Omer,Dana,,,00:20:00\r\n", StandardCharsets.UTF_8);

        assertEquals(2, GameStats.of(new GameHistory(historyFile).loadGames()).getGameCount());
    }
}
