package Model;

import java.util.List;

/**
 * A piece on the board walks forward, with the dice or after a correct answer.
 *
 * It can never go past the finish, so a piece reaches the finish only with the exact number
 * of steps, see FR MOVE 4 and FR MOVE 5. Landing exactly on the finish finishes the piece.
 */
public class ForwardMove extends PieceMove {

    private final int steps;

    public ForwardMove(Board board, List<Player> players, GamePiece piece, int steps) {
        super(board, players, piece);
        this.steps = steps;
    }

    @Override
    protected boolean isAllowedToStart() {
        return piece.isOnBoard() && steps >= 1 && piece.getRoutePosition() + steps <= board.getFinishPosition();
    }

    @Override
    protected int getStartPosition() {
        return piece.getRoutePosition();
    }

    @Override
    protected int getWantedPosition() {
        return piece.getRoutePosition() + steps;
    }

    @Override
    protected int stepFrom(int position) {
        return position + 1;
    }

    @Override
    protected void putPieceOn(int position) {
        if (position == board.getFinishPosition()) {
            piece.moveIntoFinalHome();
        } else {
            piece.moveForwardOnRoute(position - piece.getRoutePosition());
        }
    }
}