package Model;

/**
 * One of the four pieces that belong to a player.
 *
 * A piece knows the color of its owner and its own number from 1 to 4, so we can tell
 * pieces apart on the screen and in the rules. It also remembers its stage, which is the
 * castle, the board or the finish, and while it is on the board it remembers how far it
 * walked along its route.
 *
 * The route position counts steps from the start square of the owner. Position 0 is the
 * start square itself. The board class knows which square every position is.
 *
 * The piece refuses changes that can never happen in the game, like finishing straight
 * from the castle. Deciding whether a move is allowed by the dice is the job of the game
 * rules, not of the piece.
 */
public class GamePiece {

    // A piece that is in the castle or already finished has no square on the route,
    // so we use this value for its route position
    public static final int NOT_ON_ROUTE = -1;

    private final PlayerColor ownerColor;
    private final int pieceNumber;
    private PieceLocation location;
    private int routePosition;

    // The constructor is package private on purpose. Only Player creates pieces, which
    // makes sure that a piece always belongs to exactly one player of the same color.
    GamePiece(PlayerColor ownerColor, int pieceNumber) {
        if (ownerColor == null) {
            throw new IllegalArgumentException("A game piece must have an owner color.");
        }
        if (pieceNumber < 1 || pieceNumber > Player.PIECES_PER_PLAYER) //PIECES_PER_PLAYER instead of 4 to ensure flexibility
        	{
            throw new IllegalArgumentException(
                    "A piece number must be between 1 and " + Player.PIECES_PER_PLAYER + ", but it was " + pieceNumber + ".");
        }
        this.ownerColor = ownerColor;
        this.pieceNumber = pieceNumber;
        this.location = PieceLocation.IN_CASTLE;
        this.routePosition = NOT_ON_ROUTE;
    }

    public PlayerColor getOwnerColor() {
        return ownerColor;
    }

    public int getPieceNumber() {
        return pieceNumber;
    }

    public PieceLocation getLocation() {
        return location;
    }

    /**
     * How many steps the piece walked from its start square. It is NOT_ON_ROUTE while the
     * piece is in the castle or finished.
     */
    public int getRoutePosition() {
        return routePosition;
    }

    public boolean isInCastle() {
        return location == PieceLocation.IN_CASTLE;
    }

    public boolean isOnBoard() {
        return location == PieceLocation.ON_BOARD;
    }

    public boolean isFinished() {
        return location == PieceLocation.FINISHED;
    }

    /**
     * Takes the piece out of the castle and puts it on the start square of its owner.
     */
    public void moveFromCastleToStartTile() {
        requireLocation(PieceLocation.IN_CASTLE, "Only a piece that is in the castle can move to the start square.");
        location = PieceLocation.ON_BOARD;
        routePosition = 0;
    }

    /**
     * Moves the piece forward along its route by the given number of steps.
     * The game rules check first that the move does not go past the finish.
     */
    public void moveForwardOnRoute(int steps) {
        requireLocation(PieceLocation.ON_BOARD, "Only a piece that is on the board can move forward.");
        if (steps < 1) {
            throw new IllegalArgumentException("A piece must move at least one step, but it was asked to move " + steps + ".");
        }
        routePosition += steps;
    }

    /**
     * Moves the piece back along its route by the given number of steps. A wrong answer or a
     * surprise can do this. The rules make sure the piece never goes back past its start
     * square, because a backward move never sends a piece to the castle, see FR MOVE 8.
     */
    public void moveBackwardOnRoute(int steps) {
        requireLocation(PieceLocation.ON_BOARD, "Only a piece that is on the board can move back.");
        if (steps < 1) {
            throw new IllegalArgumentException("A piece must move back at least one step, but it was asked to move " + steps + ".");
        }
        if (routePosition - steps < 0) {
            throw new IllegalArgumentException("A piece cannot move back past its start square.");
        }
        routePosition -= steps;
    }

    /**
     * Sends the piece back to its castle. A capture does this, and so does the surprise
     * Back to the castle.
     */
    public void sendBackToCastle() {
        requireLocation(PieceLocation.ON_BOARD, "Only a piece that is on the board can be sent back to the castle.");
        location = PieceLocation.IN_CASTLE;
        routePosition = NOT_ON_ROUTE;
    }

    /**
     * Marks that the piece reached the finish in the middle of the board.
     */
    public void moveIntoFinalHome() {
        requireLocation(PieceLocation.ON_BOARD, "Only a piece that is on the board can reach the finish.");
        location = PieceLocation.FINISHED;
        routePosition = NOT_ON_ROUTE;
    }

    // We throw IllegalStateException and not IllegalArgumentException because nothing is
    // wrong with the arguments here. The piece is simply in the wrong stage for this action.
    private void requireLocation(PieceLocation expectedLocation, String errorMessage) {
        if (location != expectedLocation) {
            throw new IllegalStateException(errorMessage);
        }
    }

    @Override
    public String toString() {
        // The name of the piece in the chosen language, like Red piece 2, it is used in the game messages
        return Texts.get("piece.name", ownerColor.getDisplayName(), pieceNumber);
    }
}
