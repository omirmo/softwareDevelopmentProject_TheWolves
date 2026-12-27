package Model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The statistics of all the saved games, shown in the Statistics tab of the history screen.
 *
 * For every nickname it counts the games, the wins, the share of games won and the best place.
 * Nicknames are matched the same way as in the rest of the history, without caring about small
 * and capital letters, so Dana and dana are one player, see FR HIST 5.
 * The class only counts, it shows nothing, so the history screen just puts the numbers on the screen.
 */
public final class GameStats {

    /**
     * The numbers of one nickname over all the saved games.
     */
    public static final class PlayerStats {
        private final String nickname;
        private final int gamesPlayed;
        private final int wins;
        // The best place the nickname ever reached, 1 is the winner
        private final int bestPlace;

        PlayerStats(String nickname, int gamesPlayed, int wins, int bestPlace) {
            this.nickname = nickname;
            this.gamesPlayed = gamesPlayed;
            this.wins = wins;
            this.bestPlace = bestPlace;
        }

        public String getNickname() {
            return nickname;
        }

        public int getGamesPlayed() {
            return gamesPlayed;
        }

        public int getWins() {
            return wins;
        }

        public int getBestPlace() {
            return bestPlace;
        }

        /**
         * The share of the games this nickname won, as a whole percent, rounded.
         * Every nickname in the statistics played at least one game, so there is no division by zero.
         */
        public int getWinPercent() {
            return (int) Math.round(wins * 100.0 / gamesPlayed);
        }
    }

    private final List<GameRecord> games;
    private final List<PlayerStats> players;

    private GameStats(List<GameRecord> games) {
        this.games = List.copyOf(games);
        this.players = countPlayers(this.games);
    }

    /**
     * Counts the statistics of these games. The broken rows were already skipped by GameHistory,
     * so every game here is a real game.
     */
    public static GameStats of(List<GameRecord> games) {
        if (games == null) {
            throw new IllegalArgumentException("The statistics need a list of games.");
        }
        return new GameStats(games);
    }

    /**
     * Every nickname with its numbers. The most wins come first, then the higher share of wins,
     * then the nicknames in the order of the alphabet.
     */
    public List<PlayerStats> getPlayers() {
        return players;
    }

    // One line of numbers for every nickname of the games, found the same way as the list of nicknames
    private static List<PlayerStats> countPlayers(List<GameRecord> games) {
        List<PlayerStats> result = new ArrayList<>();
        for (String nickname : GameHistory.findNicknames(games)) {
            int gamesPlayed = 0;
            int wins = 0;
            int bestPlace = Integer.MAX_VALUE;
            for (GameRecord game : games) {
                int place = game.getPlaceOf(nickname);
                if (place > 0) {
                    gamesPlayed++;
                    bestPlace = Math.min(bestPlace, place);
                    if (place == 1) {
                        wins++;
                    }
                }
            }
            result.add(new PlayerStats(nickname, gamesPlayed, wins, bestPlace));
        }
        result.sort(Comparator.comparingInt(PlayerStats::getWins).reversed()
                .thenComparing(Comparator.comparingInt(PlayerStats::getWinPercent).reversed())
                .thenComparing(PlayerStats::getNickname, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(result);
    }
}
