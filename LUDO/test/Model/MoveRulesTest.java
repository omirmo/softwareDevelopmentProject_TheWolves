package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 * Unit tests of MoveRules, the class that decides which pieces may use a roll.
 *
 * Moving pieces is a high risk task in our SDP, so the tests look at the edges of the rules,
 * like leaving the castle and the last steps before the finish.
 * Every test method checks one thing only and has its own ID, so a failure points to one rule.
 */
class MoveRulesTest {

    // The board of an Easy game. The fixed seed keeps the random squares the same in every run.
    private final Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
    private MoveRules moveRules;
    private Player player;
    private final Player opponent = new Player("Omer", PlayerColor.BLUE);
    private GamePiece firstPiece;
    private GamePiece secondPiece;

    @BeforeEach
    void createPlayer() {
        // A new player for every test, so all four pieces start in the castle
        player = new Player("Dana", PlayerColor.GREEN);
        firstPiece = player.getPieces().get(0);
        secondPiece = player.getPieces().get(1);
        moveRules = new MoveRules(board, List.of(player, opponent));
    }

    // Puts a piece on the board at the given route position, as if it had already walked there
    private static void placeOnRoute(GamePiece piece, int routePosition) {
        piece.moveFromCastleToStartTile();
        if (routePosition > 0) {
            piece.moveForwardOnRoute(routePosition);
        }
    }

    // The first position from the given one where this square and the next squares are all regular,
    // so a test can walk there without meeting a question, surprise or arrow square
    private int findRegularStretch(int from, int length) {
        for (int start = from; start + length < board.getLastTrackPosition(); start++) {
            boolean allRegular = true;
            for (int position = start; position <= start + length; position++) {
                if (board.getSquareOnRoute(PlayerColor.GREEN, position).getType() != SquareType.REGULAR) {
                    allRegular = false;
                }
            }
            if (allRegular) {
                return start;
            }
        }
        throw new IllegalStateException("No regular stretch found on the test board.");
    }

    // Puts a piece of Omer on the square where a green piece would stand at this route position
    private void placeOpponentOnGreenSquare(GamePiece opponentPiece, int greenRoutePosition) {
        Square square = board.getSquareOnRoute(PlayerColor.GREEN, greenRoutePosition);
        placeOnRoute(opponentPiece, board.getRoute(PlayerColor.BLUE).indexOf(square));
    }

    // Puts Omer's Double Block a few squares in front of the green piece, which stands on a regular square.
    // Returns the route position of the green piece.
    private int placeBlockInFrontOfFirstPiece(int squaresAhead) {
        int start = findRegularStretch(1, 4);
        placeOnRoute(firstPiece, start);
        placeOpponentOnGreenSquare(opponent.getPieces().get(0), start + squaresAhead);
        placeOpponentOnGreenSquare(opponent.getPieces().get(1), start + squaresAhead);
        return start;
    }

    // MR01. A 5 is the highest roll that is not a 6, so the piece must stay in the castle
    @Test
    void pieceInTheCastleCannotLeaveWithAFive() {
        assertEquals(false, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(5)));
    }

    // MR02. A 6 lets a piece leave the castle
    @Test
    void pieceInTheCastleCanLeaveWithASix() {
        assertEquals(true, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(6)));
    }

    // MR03. The Boost die can give a factor of zero, but the 6 of the step die still opens the castle
    @Test
    void sixLetsAPieceLeaveTheCastleEvenWhenTheBoostFactorIsZero() {
        DiceRollResult sixWithZeroFactor = DiceRollResult.withMultiplierDice(6, DiceType.BOOST, 1);

        assertEquals(true, moveRules.canMove(firstPiece, sixWithZeroFactor));
    }

    // MR04. A piece that is already on the track can use the smallest roll, a 1
    @Test
    void pieceOnTheBoardCanMoveWithAOne() {
        placeOnRoute(firstPiece, 3);

        assertEquals(true, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(1)));
    }

    // MR05. A piece that is already on the track can use the biggest roll, a 6
    @Test
    void pieceOnTheBoardCanMoveWithASix() {
        placeOnRoute(firstPiece, 3);

        assertEquals(true, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(6)));
    }

    // MR06. Four squares before the finish, a roll of 4 lands exactly on it
    @Test
    void pieceMayLandExactlyOnTheFinish() {
        placeOnRoute(firstPiece, board.getFinishPosition() - 4);

        assertEquals(true, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(4)));
    }

    // MR07. Four squares before the finish, a roll of 5 would go past it, so the move is not allowed
    @Test
    void pieceMayNotGoPastTheFinish() {
        placeOnRoute(firstPiece, board.getFinishPosition() - 4);

        assertEquals(false, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(5)));
    }

    // MR08. A piece in the finish has ended its way and never moves again
    @Test
    void finishedPieceNeverMoves() {
        placeOnRoute(firstPiece, 0);
        firstPiece.moveIntoFinalHome();

        assertEquals(false, moveRules.canMove(firstPiece, DiceRollResult.stepDiceOnly(6)));
    }

    // MR09. All pieces in the castle and no 6, so the player has no legal piece at all
    @Test
    void withoutASixAndAllPiecesInTheCastleNoPieceIsLegal() {
        assertEquals(List.of(), moveRules.findLegalPieces(player, DiceRollResult.stepDiceOnly(5)));
    }

    // MR10. With a 6, the three pieces in the castle and the piece on the board are all legal
    @Test
    void withASixEveryPieceIsLegal() {
        placeOnRoute(firstPiece, 10);

        assertEquals(4, moveRules.findLegalPieces(player, DiceRollResult.stepDiceOnly(6)).size());
    }

    // MR11. A piece too close to the finish is left out while another piece can use the roll
    @Test
    void pieceTooCloseToTheFinishIsLeftOut() {
        placeOnRoute(firstPiece, board.getFinishPosition() - 2);
        placeOnRoute(secondPiece, 5);

        assertEquals(List.of(secondPiece), moveRules.findLegalPieces(player, DiceRollResult.stepDiceOnly(4)));
    }

    // MR12. A piece that can walk all its steps comes before a piece that a Double Block stops, see FR CAPT 4
    @Test
    void freePieceComesBeforeABlockedPiece() {
        int start = placeBlockInFrontOfFirstPiece(2);
        placeOnRoute(secondPiece, start + 5);

        assertEquals(List.of(secondPiece), moveRules.findLegalPieces(player, DiceRollResult.stepDiceOnly(3)));
    }

    // MR13. When no piece is free, the blocked piece may still move
    @Test
    void blockedPieceIsLegalWhenNoOtherPieceCanMove() {
        placeBlockInFrontOfFirstPiece(3);

        assertEquals(List.of(firstPiece), moveRules.findLegalPieces(player, DiceRollResult.stepDiceOnly(5)));
    }

    // MR14. The blocked piece stops right before the Double Block
    @Test
    void blockedPieceStopsRightBeforeTheBlock() {
        int start = placeBlockInFrontOfFirstPiece(3);

        moveRules.applyMove(firstPiece, DiceRollResult.stepDiceOnly(5));

        assertEquals(start + 2, firstPiece.getRoutePosition());
    }

    // MR15. The result of that move says that a block stopped the piece
    @Test
    void moveResultTellsThatABlockStoppedThePiece() {
        placeBlockInFrontOfFirstPiece(3);

        MoveResult result = moveRules.applyMove(firstPiece, DiceRollResult.stepDiceOnly(5));

        assertEquals(true, result.stoppedBeforeBlock());
    }

    // MR16. The rules cannot work without the board of the game
    @Test
    void rulesNeedTheBoard() {
        assertThrows(IllegalArgumentException.class, () -> new MoveRules(null, List.of(player)));
    }

    // MR17. The rules cannot work without the players of the game
    @Test
    void rulesNeedThePlayers() {
        assertThrows(IllegalArgumentException.class, () -> new MoveRules(board, null));
    }
}