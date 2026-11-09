package Model;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * One Ludo game, from the moment the players are set up.
 *
 * When it is created it checks the setup rules, so an invalid game can never exist. Then
 * it prepares the starting state. All pieces are in their castles, the board is built,
 * a random player is chosen to start and the game clock starts running.
 */
public class GameSession {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;

    private final DifficultyLevel difficultyLevel;
    private final List<Player> players;
    private final Board board;
    private final Player firstPlayer;
    private final GameClock gameClock;

    /**
     * Creates a new game. The random source is used to choose the first player, and tests
     * can pass a fake one to control it.
     */
    public GameSession(DifficultyLevel difficultyLevel, List<Player> players, Random random) {
        if (difficultyLevel == null) {
            throw new IllegalArgumentException("Please choose a difficulty level.");
        }
        if (random == null) {
            throw new IllegalArgumentException("A game needs a source of random numbers.");
        }
        checkPlayersAreValid(players);
        this.difficultyLevel = difficultyLevel;
        // We copy the list so that changing the list of the caller later cannot change our game
        this.players = List.copyOf(players);
        this.board = new Board(difficultyLevel);
        // The SRS says the first player is chosen at random and then the order stays fixed
        this.firstPlayer = this.players.get(random.nextInt(this.players.size()));
        this.gameClock = new GameClock(System.currentTimeMillis());
    }

    private static void checkPlayersAreValid(List<Player> players) {
        if (players == null) {
            throw new IllegalArgumentException("A game needs a list of players.");
        }
        if (players.size() < MIN_PLAYERS || players.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "A game needs between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " players, but got " + players.size() + ".");
        }
        // Set.add returns false when the value is already in the set, which is how we spot a repeat
        Set<PlayerColor> colorsInUse = new HashSet<>();
        Set<String> nicknamesInUse = new HashSet<>();
        for (Player player : players) {
            if (player == null) {
                throw new IllegalArgumentException("One of the players is missing.");
            }
            if (!colorsInUse.add(player.getColor())) {
                throw new IllegalArgumentException(
                        "Each player must have a different color, but " + player.getColor().getDisplayName() + " was chosen twice.");
            }
            // Dana and dana count as the same nickname, so we compare them in lower case
            if (!nicknamesInUse.add(player.getNickname().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "Each player must have a different nickname, but " + player.getNickname() + " was used twice.");
            }
        }
    }

    public DifficultyLevel getDifficultyLevel() {
        return difficultyLevel;
    }

    /**
     * Returns the players in the order they were entered. The list is read only.
     */
    public List<Player> getPlayers() {
        return players;
    }

    public int getPlayerCount() {
        return players.size();
    }

    public Board getBoard() {
        return board;
    }

    public Player getFirstPlayer() {
        return firstPlayer;
    }

    /**
     * The game time as text in the HH MM SS form of the SRS.
     */
    public String getElapsedTimeText() {
        return GameClock.formatAsClock(gameClock.getElapsedSeconds(System.currentTimeMillis()));
    }
}