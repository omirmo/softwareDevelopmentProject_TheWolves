package Model;

import java.util.List;

/**
 * Identifies the current's player turn, who's next, and in general the turn order of the game:
 * The first player is chosen at random when the game is created. 
 * After that the turns go around in the order the players were entered in the setup screen, 
 * and after the last player the first one plays again. 
 * The order never changes during the game.
 */
public class TurnOrder {
	// i'm hungry
    private final List<Player> players;
    private int currentPlayerIndex;

    public TurnOrder(List<Player> players, Player firstPlayer) {
        if (players == null || players.isEmpty()) { //if illegal input: throws exception
            throw new IllegalArgumentException("The turn order needs at least one player.");
        }
        int firstPlayerIndex = players.indexOf(firstPlayer); //first player is a random player, this is set in Model/GameSession from what i see
        
        if (firstPlayerIndex < 0) { // if amount of players is illegal: throws exception
            throw new IllegalArgumentException("The first player must be one of the players of the game.");
        }
        this.players = List.copyOf(players);
        this.currentPlayerIndex = firstPlayerIndex; 
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public Player getNextPlayer() {
        return players.get(indexAfter(currentPlayerIndex));
    }

    public void moveToNextPlayer() {
        currentPlayerIndex = indexAfter(currentPlayerIndex);
    }

    // The remainder brings us back to the first player after the last one
    private int indexAfter(int playerIndex) {
        return (playerIndex + 1) % players.size();
    }
}
