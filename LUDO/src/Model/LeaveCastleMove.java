package Model;

import java.util.List;

/**
 * A piece leaves the castle with a 6 and goes to the start square of its color.
 *
 * It is a move of one step, from the castle to route position 0. If two or more pieces of
 * another player stand on that start square, their Double Block keeps the piece in the
 * castle, see FR MOVE 1. A single piece of another player there is not captured, because
 * the start square is protected, so both pieces stay.
 */
public class LeaveCastleMove extends PieceMove {

    public LeaveCastleMove(Board board, List<Player> players, GamePiece piece) {
        super(board, players, piece);
    }

    @Override
    protected boolean isAllowedToStart() {
        return piece.isInCastle();
    }

    @Override
    protected int getStartPosition() {
        return GamePiece.NOT_ON_ROUTE;
    }

    @Override
    protected int getWantedPosition() {
        return 0;
    }

    @Override
    protected int stepFrom(int position) {
        return position + 1;
    }

    @Override
    protected void putPieceOn(int position) {
        piece.moveFromCastleToStartTile();
    }
}
