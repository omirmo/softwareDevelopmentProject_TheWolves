package Model;

import java.util.ArrayList;
import java.util.List;

/**
 * The movement rules of iteration 1:
 *
 * 1. A piece in the castle can leave only when the step die shows 6, and then it goes to the start square of its color.
 * 2. A piece on the board walks forward along its route by the steps of the roll.
 * 3. A move that would go past the finish is not allowed, so a piece reaches the finish only with the exact number of steps. 
 * 4. A finished piece cant move any longer.
 *
 * Captures, blocks and the extra roll after a 6 are planned for iteration 2
 */
public class MoveRules {

    // Every level has a board of a different length, so the rules ask the board where the finish is
    private final Board board;

    public MoveRules(Board board) {
        if (board == null) {
            throw new IllegalArgumentException("The move rules need the board of the game.");
        }
        this.board = board;
    }

    public boolean canMove(GamePiece piece, DiceRollResult roll) {
    	// if given information is bad - throw exception
    	if (piece == null || roll == null) {
            throw new IllegalArgumentException("Checking a move needs a piece and a roll.");
        }
        if (piece.isInCastle()) {
            return roll.allowsLeavingCastle();
        }
        if (piece.isFinished()) {
            return false;
        }
        int steps = roll.getStepsForPieceOnBoard();
        // A multiplier factor of 0 on Medium and Hard gives zero steps, so the piece cannot move
        if (steps == 0) {
            return false;
        }
        // return true if the peice can move as long as its not moving too much (needs exact steps to finish the path or less than that)
        return (piece.getRoutePosition() + steps <= board.getFinishPosition());
    }

    /**
     * finds all legal pieces to move and adds them to the legalPieces list
     * by iterating over all of the player's pieces
     */
    public List<GamePiece> findLegalPieces(Player player, DiceRollResult roll) {
        List<GamePiece> legalPieces = new ArrayList<>();
        for (GamePiece piece : player.getPieces()) {
            if (canMove(piece, roll)) {
                legalPieces.add(piece);
            }
        }
        return List.copyOf(legalPieces);
    }

    /**
     * Moves the piece with a given roll. 
     * A piece in the castle goes to its start square, and a
     * piece on the board walks forward. Landing exactly on the finish position finishes it.
     */
    public void applyMove(GamePiece piece, DiceRollResult roll) {
        if (!canMove(piece, roll)) {
            throw new IllegalArgumentException(piece + " cannot move with a roll of " + roll.getStepsForPieceOnBoard() + ".");
        }
        if (piece.isInCastle()) {
            piece.moveFromCastleToStartTile();
            return;
        }
        int steps = roll.getStepsForPieceOnBoard();
        if (piece.getRoutePosition() + steps == board.getFinishPosition()) {
            piece.moveIntoFinalHome();
        } else {
            piece.moveForwardOnRoute(steps);
        }
    }
}
