package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of the landing preview in the model, the place where a piece would stop if the
 * player chose it now. The game screen glows that square, so it must follow the real move rules,
 * also in front of a Double Block and at the finish, and it must never move anything.
 * Every test method checks one thing only and has its own ID.
 */
class LandingPreviewTest {

    private Board board;
    private Player dana;
    private Player omer;
    private GamePiece firstPiece;

    @BeforeEach
    void createPlayers() {
        // The fixed seed keeps the random squares of the board the same in every run
        board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        dana = new Player("Dana", PlayerColor.GREEN);
        omer = new Player("Omer", PlayerColor.BLUE);
        firstPiece = dana.getPieces().get(0);
    }

    // A game where the dice show the given faces in their order and Dana plays first
    private GameSession gameWithDice(int... faces) {
        return new GameSession(List.of(dana, omer), new ScriptedDice(faces), board, new QuestionBank(List.of()));
    }

    // Puts a piece on the board at the given route position, as if it had already walked there
    private static void placeOnRoute(GamePiece piece, int routePosition) {
        piece.moveFromCastleToStartTile();
        if (routePosition > 0) {
            piece.moveForwardOnRoute(routePosition);
        }
    }

    // Puts two pieces of Omer on the square where a green piece stands at this route position
    private void placeBlockOfOmer(int greenRoutePosition) {
        Square square = board.getSquareOnRoute(PlayerColor.GREEN, greenRoutePosition);
        int bluePosition = board.getRoute(PlayerColor.BLUE).indexOf(square);
        placeOnRoute(omer.getPieces().get(0), bluePosition);
        placeOnRoute(omer.getPieces().get(1), bluePosition);
    }

    // LP01. Before the roll no piece has a landing place yet
    @Test
    void noLandingPlaceBeforeTheRoll() {
        GameSession game = gameWithDice(6);

        assertEquals(GamePiece.NOT_ON_ROUTE, game.getLandingPositionOf(firstPiece));
    }

    // LP02. With a 6 a piece in the castle would land on its start square, route position 0
    @Test
    void sixShowsTheStartSquare() {
        GameSession game = gameWithDice(6);
        game.rollDice();

        assertEquals(0, game.getLandingPositionOf(firstPiece));
    }

    // LP03. A piece on the track would land the rolled number of squares further
    @Test
    void pieceOnTheTrackShowsTheSquareAfterTheSteps() {
        placeOnRoute(firstPiece, 5);
        GameSession game = gameWithDice(3);
        game.rollDice();

        assertEquals(8, game.getLandingPositionOf(firstPiece));
    }

    // LP04. A piece of another player never shows a landing place for the current player
    @Test
    void pieceOfAnotherPlayerHasNoLandingPlace() {
        placeOnRoute(omer.getPieces().get(0), 5);
        placeOnRoute(firstPiece, 5);
        GameSession game = gameWithDice(3);
        game.rollDice();

        assertEquals(GamePiece.NOT_ON_ROUTE, game.getLandingPositionOf(omer.getPieces().get(0)));
    }

    // LP05. A piece that cannot use the roll, here one in the castle without a 6, shows nothing
    @Test
    void pieceThatCannotUseTheRollHasNoLandingPlace() {
        placeOnRoute(firstPiece, 5);
        GameSession game = gameWithDice(3);
        game.rollDice();

        assertEquals(GamePiece.NOT_ON_ROUTE, game.getLandingPositionOf(dana.getPieces().get(1)));
    }

    // LP06. A Double Block two squares ahead stops a roll of 4, so the piece lands right in front of it
    @Test
    void doubleBlockMovesTheLandingInFrontOfIt() {
        placeOnRoute(firstPiece, 5);
        placeBlockOfOmer(7);
        GameSession game = gameWithDice(4);
        game.rollDice();

        assertEquals(6, game.getLandingPositionOf(firstPiece));
    }

    // LP07. The exact number of steps to the finish shows the finish position
    @Test
    void exactRollShowsTheFinish() {
        placeOnRoute(firstPiece, board.getFinishPosition() - 3);
        GameSession game = gameWithDice(3);
        game.rollDice();

        assertEquals(board.getFinishPosition(), game.getLandingPositionOf(firstPiece));
    }

    // LP08. Asking for the landing place leaves the piece where it was
    @Test
    void askingDoesNotMoveThePiece() {
        placeOnRoute(firstPiece, 5);
        GameSession game = gameWithDice(3);
        game.rollDice();
        game.getLandingPositionOf(firstPiece);

        assertEquals(5, firstPiece.getRoutePosition());
    }

    // LP09. After the move the roll is used, so the piece shows no landing place any more
    @Test
    void noLandingPlaceAfterTheMove() {
        placeOnRoute(firstPiece, 5);
        GameSession game = gameWithDice(3, 2);
        game.rollDice();
        game.movePiece(firstPiece);

        assertEquals(GamePiece.NOT_ON_ROUTE, game.getLandingPositionOf(firstPiece));
    }

    // LP10. The move rules give no landing place for a roll that would go past the finish
    @Test
    void rollPastTheFinishHasNoLandingPlace() {
        placeOnRoute(firstPiece, board.getFinishPosition() - 2);
        MoveRules moveRules = new MoveRules(board, List.of(dana, omer));

        assertEquals(GamePiece.NOT_ON_ROUTE, moveRules.findLandingPosition(firstPiece, DiceRollResult.stepDiceOnly(5)));
    }

    // Dice that show the given faces in their order. The first player is always the first of the list.
    private static class ScriptedDice extends Random {
        private final int[] faces;
        private int next = 0;

        ScriptedDice(int... faces) {
            this.faces = faces;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }

        @Override
        public int nextInt(int origin, int bound) {
            return faces[next++];
        }
    }
}
