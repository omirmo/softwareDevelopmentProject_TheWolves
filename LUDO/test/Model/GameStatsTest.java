package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of GameStats, the statistics of the saved games in the history screen.
 *
 * Most tests use the same four games. Dana wins two of them, once written as DANA, Noa wins one
 * and Omer wins one. Every test method checks one thing only.
 */
class GameStatsTest {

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
}
