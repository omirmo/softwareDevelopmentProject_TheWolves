package Model;

import java.util.ArrayList;
import java.util.List;

/**
 * One move of one piece. This is the Template Method pattern.
 *
 * Every move in the game follows the same order. The piece walks square by square, it stops
 * in front of a Double Block of another player, it is put on its new place, and a single
 * piece of another player on an unprotected landing square is captured. That order is
 * written once, in the final method perform, so no kind of move can skip the block or the
 * capture rule, see FR MOVE 7 and FR QST 6.
 *
 * What differs between the kinds of moves is left to the subclasses. They say where the
 * piece starts and wants to go, which way one step goes, and how the piece is put on its
 * new place. ForwardMove is a normal move with the dice or a correct answer, BackwardMove is
 * a wrong answer or a surprise, and LeaveCastleMove brings a piece out with a 6.
 */
public abstract class PieceMove {

    protected final Board board;
    protected final GamePiece piece;
    private final List<Player> players;

    protected PieceMove(Board board, List<Player> players, GamePiece piece) {
        if (board == null || players == null || piece == null) {
            throw new IllegalArgumentException("A move needs the board, the players and the piece.");
        }
        this.board = board;
        this.players = List.copyOf(players);
        this.piece = piece;
    }

    /**
     * The template method. It is final, so the order of the steps is the same for every move.
     * A move that cannot take even one step throws an exception and changes nothing.
     */
    public final MoveResult perform() {
        if (!canMoveAtAll()) {
            throw new IllegalStateException(piece + " cannot move.");
        }
        int target = findTargetPosition();
        boolean stoppedBeforeBlock = target != getWantedPosition();
        putPieceOn(target);
        if (piece.isFinished()) {
            return new MoveResult(piece, null, null, false);
        }
        Square landingSquare = board.getSquareOnRoute(piece.getOwnerColor(), target);
        GamePiece capturedPiece = captureSingleOpponentOn(landingSquare);
        return new MoveResult(piece, landingSquare, capturedPiece, stoppedBeforeBlock);
    }

    /**
     * True when the piece can walk all the steps it wants without a block in the way.
     */
    public final boolean canCompleteFullMove() {
        return isAllowedToStart() && findTargetPosition() == getWantedPosition();
    }

    /**
     * True when the piece can walk at least one step, even if a block stops it early.
     */
    public final boolean canMoveAtAll() {
        return isAllowedToStart() && findTargetPosition() != getStartPosition();
    }

    /**
     * Walks square by square without moving anything and returns the route position where
     * the piece would stop. A Double Block of another player can be neither passed nor landed
     * on, so the piece stops right in front of it, also when it walks backward, see FR CAPT 4.
     */
    public final int findTargetPosition() {
        int position = getStartPosition();
        int wanted = getWantedPosition();
        while (position != wanted) {
            int next = stepFrom(position);
            // The finish is not a square, so nobody can block it
            if (next < board.getFinishPosition() && isBlockOfAnotherPlayer(board.getSquareOnRoute(piece.getOwnerColor(), next))) {
                return position;
            }
            position = next;
        }
        return position;
    }

    /**
     * True when two or more pieces of one other player stand on this square, see FR CAPT 3.
     * The pieces of the owner of the moving piece never block it.
     */
    public final boolean isBlockOfAnotherPlayer(Square square) {
        for (Player player : players) {
            if (player.getColor() == piece.getOwnerColor()) {
                continue;
            }
            if (countPiecesOn(player, square) >= 2) {
                return true;
            }
        }
        return false;
    }

    // A single piece of another player on an unprotected square goes back to its castle, see FR CAPT 1.
    // Protected squares, like a star or a start square, let pieces of different players share them.
    private GamePiece captureSingleOpponentOn(Square square) {
        if (square.isProtected()) {
            return null;
        }
        List<GamePiece> opponentPieces = new ArrayList<>();
        for (Player player : players) {
            if (player.getColor() == piece.getOwnerColor()) {
                continue;
            }
            for (GamePiece otherPiece : player.getPieces()) {
                if (isOn(otherPiece, square)) {
                    opponentPieces.add(otherPiece);
                }
            }
        }
        if (opponentPieces.size() != 1) {
            return null;
        }
        GamePiece capturedPiece = opponentPieces.get(0);
        capturedPiece.sendBackToCastle();
        return capturedPiece;
    }

    private int countPiecesOn(Player player, Square square) {
        int count = 0;
        for (GamePiece otherPiece : player.getPieces()) {
            if (isOn(otherPiece, square)) {
                count++;
            }
        }
        return count;
    }

    private boolean isOn(GamePiece otherPiece, Square square) {
        return otherPiece.isOnBoard() && board.getSquareOnRoute(otherPiece.getOwnerColor(), otherPiece.getRoutePosition()) == square;
    }

    /**
     * Checks that the piece is in the right stage for this kind of move.
     */
    protected abstract boolean isAllowedToStart();

    /**
     * The route position the piece starts from.
     */
    protected abstract int getStartPosition();

    /**
     * The route position the piece wants to reach if nothing stops it.
     */
    protected abstract int getWantedPosition();

    /**
     * The route position one step further in the direction of this move.
     */
    protected abstract int stepFrom(int position);

    /**
     * Puts the piece on the route position where the walk ended.
     */
    protected abstract void putPieceOn(int position);
}