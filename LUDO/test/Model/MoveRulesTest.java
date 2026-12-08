package Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @BeforeEach
    void createPlayer() {
        // A new player for every test, so all four pieces start in the castle
        player = new Player("Dana", PlayerColor.GREEN);
        firstPiece = player.getPieces().get(0);
        moveRules = new MoveRules(board, List.of(player, opponent));
    }

    // Puts a piece on the board at the given route position, as if it had already walked there
    private static void placeOnRoute(GamePiece piece, int routePosition) {
        piece.moveFromCastleToStartTile();
        if (routePosition > 0) {
            piece.moveForwardOnRoute(routePosition);
        }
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
}