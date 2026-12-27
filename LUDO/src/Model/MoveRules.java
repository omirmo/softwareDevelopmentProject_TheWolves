package Model;

import java.util.ArrayList;
import java.util.List;

/**
 * The movement rules with the dice are these.
 *
 * 1. A piece in the castle can leave only when the step die shows 6, and then it goes to the start square of its color.
 * 2. A piece on a track walks forward by the step die times the multiplier, and a piece on its home path by the step die only.
 * 3. A move that would go past the finish is not allowed, so a piece reaches the finish only with the exact number of steps.
 * 4. A finished piece cant move any longer.
 * 5. Pieces that can walk all their steps come first. Only when no piece can, a piece that a block stops early may move.
 *
 * The moves themselves, with captures and blocks, are done by the PieceMove classes.
 */
public class MoveRules {

    // Every level has a board of a different length, so the rules ask the board where the finish is
    private final Board board;
    // The moves need every player, because the pieces of the others can block or be captured
    private final List<Player> players;

    public MoveRules(Board board, List<Player> players) {
        if (board == null) {
            throw new IllegalArgumentException("The move rules need the board of the game.");
        }
        if (players == null) {
            throw new IllegalArgumentException("The move rules need the players of the game.");
        }
        this.board = board;
        this.players = List.copyOf(players);
    }

    /**
     * How many steps this piece walks with this roll. The multiplier die counts only on the
     * shared tracks, a piece on its home path walks by the step die alone, see FR DICE 3.
     */
    public int getStepsFor(GamePiece piece, DiceRollResult roll) {
        if (piece.isOnBoard() && board.isHomePathPosition(piece.getRoutePosition())) {
            return roll.getStepDiceValue();
        }
        return roll.getStepsForPieceOnBoard();
    }

    /**
     * The move this roll gives this piece, or null when the piece cannot use the roll at all.
     */
    public PieceMove createMove(GamePiece piece, DiceRollResult roll) {
        // if given information is bad - throw exception
        if (piece == null || roll == null) {
            throw new IllegalArgumentException("Checking a move needs a piece and a roll.");
        }
        if (piece.isInCastle()) {
            if (roll.allowsLeavingCastle()) {
                return new LeaveCastleMove(board, players, piece);
            }
            return null;
        }
        if (piece.isFinished()) {
            return null;
        }
        return new ForwardMove(board, players, piece, getStepsFor(piece, roll));
    }

    /**
     * True when the piece can walk at least one step with this roll.
     */
    public boolean canMove(GamePiece piece, DiceRollResult roll) {
        PieceMove move = createMove(piece, roll);
        return move != null && move.canMoveAtAll();
    }

    /**
     * The route position where this piece would stop with this roll, without moving anything.
     * It uses the same move as a real move, so a Double Block on the way stops the piece in front
     * of it here too. A piece that cannot use the roll gives NOT_ON_ROUTE. The game screen shows
     * this place before the player chooses, see the landing preview in our SRS.
     */
    public int findLandingPosition(GamePiece piece, DiceRollResult roll) {
        PieceMove move = createMove(piece, roll);
        if (move == null || !move.canMoveAtAll()) {
            return GamePiece.NOT_ON_ROUTE;
        }
        return move.findTargetPosition();
    }

    /**
     * Finds the pieces the player may choose. If a Double Block of another player is in the
     * way, the player must choose a piece that can walk all its steps. Only when no piece
     * can do that, the blocked pieces may move and stop in front of the block, see FR CAPT 4.
     */
    public List<GamePiece> findLegalPieces(Player player, DiceRollResult roll) {
        List<GamePiece> fullMoves = new ArrayList<>();
        List<GamePiece> shortMoves = new ArrayList<>();
        for (GamePiece piece : player.getPieces()) {
            PieceMove move = createMove(piece, roll);
            if (move == null) {
                continue;
            }
            if (move.canCompleteFullMove()) {
                fullMoves.add(piece);
            } else if (move.canMoveAtAll()) {
                shortMoves.add(piece);
            }
        }
        if (!fullMoves.isEmpty()) {
            return List.copyOf(fullMoves);
        }
        return List.copyOf(shortMoves);
    }

    /**
     * Moves the piece with a given roll and tells what happened on the way.
     * A piece in the castle goes to its start square, and a piece on the board walks forward.
     */
    public MoveResult applyMove(GamePiece piece, DiceRollResult roll) {
        PieceMove move = createMove(piece, roll);
        if (move == null || !move.canMoveAtAll()) {
            throw new IllegalArgumentException(piece + " cannot move with a roll of " + roll.getStepsForPieceOnBoard() + ".");
        }
        return move.perform();
    }
}
