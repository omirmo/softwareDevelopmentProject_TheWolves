package Model;

import java.util.List;

/**
 * A piece on the board walks back, after a wrong answer or because of a surprise.
 *
 * A piece that would go back past its own start square stops on it, because a backward
 * move never sends a piece to the castle, see FR MOVE 8. Captures and blocks work the same
 * way as when walking forward, see FR CAPT 1 and FR CAPT 4.
 *
 * A piece on its home path never walks back, so it never goes back out to the shared track.
 * The course staff answered so, and the home path has no question or surprise squares.
 */
public class BackwardMove extends PieceMove {

    private final int steps;

    public BackwardMove(Board board, List<Player> players, GamePiece piece, int steps) {
        super(board, players, piece);
        this.steps = steps;
    }

    // A piece that already stands on its start square has nowhere to go back to,
    // and a piece on its home path stays on it
    @Override
    protected boolean isAllowedToStart() {
        return piece.isOnBoard() && steps >= 1 && piece.getRoutePosition() > 0
                && !board.isHomePathPosition(piece.getRoutePosition());
    }

    @Override
    protected int getStartPosition() {
        return piece.getRoutePosition();
    }

    @Override
    protected int getWantedPosition() {
        return Math.max(0, piece.getRoutePosition() - steps);
    }

    @Override
    protected int stepFrom(int position) {
        return position - 1;
    }

    @Override
    protected void putPieceOn(int position) {
        piece.moveBackwardOnRoute(piece.getRoutePosition() - position);
    }
}