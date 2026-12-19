package Model;

import java.util.ArrayList;
import java.util.List;

/**
 * A participant in one Ludo game.
 *
 * Every player enters a nickname, gets a color that no other player has, and gets four
 * pieces of that color that start in the castle. This class checks the rules of a single
 * nickname. The rules that compare players with each other, like two players with the
 * same color, are checked by GameSession, because only the game sees all the players.
 *
 * This is the player inside one game only. It is not a user account and has no login.
 */
public class Player {

    public static final int PIECES_PER_PLAYER = 4;

    // The SRS allows nicknames of 1 to 15 characters, see FR SETUP 2
    public static final int MAX_NICKNAME_LENGTH = 15;
    // Excel reads a cell that starts with one of these signs as a formula and may run it
    public static final String FORMULA_SIGNS = "=+-@";

    private final String nickname;
    private final PlayerColor color;
    private final List<GamePiece> pieces;
    // Set by the surprise E5. The game skips the next turn of the player and then clears it.
    private boolean missesNextTurn = false;

    public Player(String nickname, PlayerColor color) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("Please enter a nickname for every player.");
        }
        if (color == null) {
            throw new IllegalArgumentException("Every player must choose a color.");
        }
        // We trim so that a name typed with extra spaces is the same name without them
        String trimmedNickname = nickname.trim();
        if (trimmedNickname.length() > MAX_NICKNAME_LENGTH) {
            throw new IllegalArgumentException("The nickname " + trimmedNickname + " is too long. A nickname can have at most "
                    + MAX_NICKNAME_LENGTH + " characters.");
        }
        // The game history is saved in a CSV file where a comma separates the columns,
        // so a comma inside a nickname would break the saved row
        if (trimmedNickname.contains(",")) {
            throw new IllegalArgumentException("The nickname " + trimmedNickname + " has a comma. Please choose a nickname without commas.");
        }
        // A double quote starts a quoted cell in a CSV file, so Excel would join the cells after it
        if (trimmedNickname.contains("\"")) {
            throw new IllegalArgumentException("The nickname " + trimmedNickname + " has a double quote. "
                    + "Please choose a nickname without double quotes.");
        }
        // The history file is often opened in Excel. A nickname that starts with an equals sign,
        // a plus, a minus or an at sign would be read there as a formula, and a formula can run
        // commands on the computer of whoever opens the file. So such a nickname is not allowed.
        if (FORMULA_SIGNS.indexOf(trimmedNickname.charAt(0)) >= 0) {
            throw new IllegalArgumentException("The nickname " + trimmedNickname + " starts with "
                    + trimmedNickname.charAt(0) + ". A nickname cannot start with = + - or @.");
        }
        this.nickname = trimmedNickname;
        this.color = color;
        this.pieces = createPieces(color);
    }
        //create 4 pieces at the dame color as the player
    private static List<GamePiece> createPieces(PlayerColor color) {
        List<GamePiece> createdPieces = new ArrayList<>();
        for (int pieceNumber = 1; pieceNumber <= PIECES_PER_PLAYER; pieceNumber++) {
            createdPieces.add(new GamePiece(color, pieceNumber));
        }
        // List.copyOf gives us a list that nobody can add to or remove from (read-only),
        // so a player always keeps exactly the same four pieces
        return List.copyOf(createdPieces);
    }

    public String getNickname() {
        return nickname;
    }

    public PlayerColor getColor() {
        return color;
    }

    /**
     * Returns the four pieces of the player. The list itself is read only, but the pieces
     * inside it can still change their place when the game rules move them.
     */
    public List<GamePiece> getPieces() {
        return pieces;
    }

    public boolean missesNextTurn() {
        return missesNextTurn;
    }

    public void setMissesNextTurn(boolean missesNextTurn) {
        this.missesNextTurn = missesNextTurn;
    }

    public int countPiecesInCastle() {
        int piecesInCastle = 0;
        for (GamePiece piece : pieces) {
            if (piece.isInCastle()) {
                piecesInCastle++;
            }
        }
        return piecesInCastle;
    }

    /**
     * True when all four pieces reached the finish.
     */
    public boolean hasFinishedAllPieces() {
        return countFinishedPieces() == PIECES_PER_PLAYER;
    }

    public int countFinishedPieces() {
        int finishedPieces = 0;
        for (GamePiece piece : pieces) {
            if (piece.isFinished()) {
                finishedPieces++;
            }
        }
        return finishedPieces;
    }

    @Override
    public String toString() {
        return nickname + " with " + color.getDisplayName();
    }
}