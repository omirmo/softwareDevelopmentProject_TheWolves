package Model;

/**
 * What happened during one move of a piece.
 *
 * The game uses it to tell the players what happened and to decide what comes next, for
 * example a question when the piece stopped on a question square. A result never changes
 * after it was created.
 */
public final class MoveResult {

    private final GamePiece piece;
    private final Square landingSquare;
    private final GamePiece capturedPiece;
    private final boolean stoppedBeforeBlock;

    /**
     * The landing square is null when the piece reached the finish, because the finish is not
     * a square. The captured piece is null when nothing was captured.
     */
    public MoveResult(GamePiece piece, Square landingSquare, GamePiece capturedPiece, boolean stoppedBeforeBlock) {
        if (piece == null) {
            throw new IllegalArgumentException("A move result needs the piece that moved.");
        }
        this.piece = piece;
        this.landingSquare = landingSquare;
        this.capturedPiece = capturedPiece;
        this.stoppedBeforeBlock = stoppedBeforeBlock;
    }

    public GamePiece getPiece() {
        return piece;
    }

    /**
     * The square where the piece stopped, or null when it reached the finish.
     */
    public Square getLandingSquare() {
        return landingSquare;
    }

    public boolean reachedFinish() {
        return piece.isFinished();
    }

    public boolean capturedAPiece() {
        return capturedPiece != null;
    }

    /**
     * The piece of another player that went back to its castle, or null.
     */
    public GamePiece getCapturedPiece() {
        return capturedPiece;
    }

    /**
     * True when a Double Block of another player stopped the piece before it walked all its steps.
     */
    public boolean stoppedBeforeBlock() {
        return stoppedBeforeBlock;
    }
}