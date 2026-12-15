package Model;

/**
 * The summary of one nickname over all the saved games, see FR HIST 5.
 *
 * We have no player accounts, so this is our profile of a player. Games of the same nickname
 * count together, without caring about small and capital letters.
 */
public final class PlayerSummary {

    private final String nickname;
    private final int gamesPlayed;
    private final int wins;
    // The sum of all places, used to find the average place
    private final int placeSum;

    public PlayerSummary(String nickname, int gamesPlayed, int wins, int placeSum) {
        this.nickname = nickname;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.placeSum = placeSum;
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

    /**
     * The average place of the nickname, or 0 when the nickname has no saved games.
     */
    public double getAveragePlace() {
        if (gamesPlayed == 0) {
            return 0;
        }
        return (double) placeSum / gamesPlayed;
    }
}
