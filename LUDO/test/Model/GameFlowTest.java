package Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests of the flow of a game around the surprises E2 and E5 and the end of a player.
 *
 * Before every test there is a new game of three players on an Easy board with a fixed seed.
 * The game gets an empty question bank, so the tests never open the real question database.
 * A listener keeps every event of the game, so a test can check what the players were told.
 * Every test method checks one thing only.
 */
class GameFlowTest {

    // How far the surprise E2 moves the chosen piece back in these tests
    private static final int STEPS_BACK = 3;
    // Where the piece of the other player stands before it is moved back
    private static final int START_POSITION = 10;

    private GameSession game;
    private Player chooser;
    private Player owner;
    private GamePiece pieceOfOwner;
    private final List<GameEvent> events = new ArrayList<>();

    @BeforeEach
    void createGameOfThree() {
        List<Player> players = List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE),
                new Player("Noa", PlayerColor.RED));
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        game = new GameSession(players, new Random(1), board, new QuestionBank(List.of()));
        game.addGameEventListener(events::add);
        chooser = game.getCurrentPlayer();
        owner = chooser == players.get(0) ? players.get(1) : players.get(0);
        pieceOfOwner = owner.getPieces().get(0);
    }

    // The types of all the events the game sent so far, in their order
    private List<GameEventType> eventTypes() {
        List<GameEventType> types = new ArrayList<>();
        for (GameEvent event : events) {
            types.add(event.getType());
        }
        return types;
    }

    // Brings all four pieces of the current player to the finish, the way the surprise E1 does
    private void finishAllPiecesOfChooser() {
        for (GamePiece piece : chooser.getPieces()) {
            piece.moveFromCastleToStartTile();
            game.finishPieceAtOnce(piece);
        }
    }

    // Puts a piece of the other player on the board and lets the chooser move it back with E2
    private void pushPieceOfOwnerBack() {
        pieceOfOwner.moveFromCastleToStartTile();
        pieceOfOwner.moveForwardOnRoute(START_POSITION);
        game.askToChooseOpponentPiece(STEPS_BACK, STEPS_BACK);
        events.clear();
        game.chooseOpponentPiece(pieceOfOwner);
    }

    // The first event of this type, or null when there is none
    private GameEvent firstEventOf(GameEventType type) {
        for (GameEvent event : events) {
            if (event.getType() == type) {
                return event;
            }
        }
        return null;
    }

    // GF01. The surprise E5 sends one message for the list and no second surprise popup
    @Test
    void missNextTurnSendsOneListMessage() {
        game.skipNextTurnOfCurrentPlayer();

        assertEquals(List.of(GameEventType.TURN_WILL_BE_SKIPPED), eventTypes());
    }

    // GF02. The surprise E5 still marks the player, who misses the next turn
    @Test
    void missNextTurnMarksThePlayer() {
        game.skipNextTurnOfCurrentPlayer();

        assertEquals(true, chooser.missesNextTurn());
    }

    // GF03. A player who got E5 and then finished has no turn left to miss, so the mark is cleared
    @Test
    void finishedPlayerHasNoTurnToMiss() {
        game.skipNextTurnOfCurrentPlayer();

        finishAllPiecesOfChooser();

        assertEquals(false, chooser.missesNextTurn());
    }

    // GF04. The player who finished gets the first place
    @Test
    void finishedPlayerGetsFirstPlace() {
        finishAllPiecesOfChooser();

        assertSame(chooser, game.getRanking().get(0));
    }

    // GF05. After E2 the message names the player who chose and the player whose piece moved back
    @Test
    void pushBackMessageNamesBothPlayers() {
        pushPieceOfOwnerBack();

        assertEquals(chooser.getNickname() + " moved " + pieceOfOwner + " of " + owner.getNickname()
                + " back " + STEPS_BACK + " squares.", firstEventOf(GameEventType.PIECE_MOVED).getMessage());
    }

    // GF06. The piece chosen for E2 moves back the steps it was given, half the die rounded up
    @Test
    void pushedPieceMovesBackTheSteps() {
        pushPieceOfOwnerBack();

        assertEquals(START_POSITION - STEPS_BACK, pieceOfOwner.getRoutePosition());
    }

    // GF07. After E2 the move of the chooser is over and the turn passed to the next player
    @Test
    void turnPassesAfterPushBack() {
        Player next = game.getNextPlayer();

        pushPieceOfOwnerBack();

        assertSame(next, game.getCurrentPlayer());
    }

    // GF08. A piece on its home path is not pushed back out to the shared track, so when it is the only
    // piece of the other players on the board the surprise E2 is cancelled
    @Test
    void pieceOnHomePathIsNotPushedBack() {
        pieceOfOwner.moveFromCastleToStartTile();
        pieceOfOwner.moveForwardOnRoute(game.getBoard().getLastTrackPosition() + 1);

        game.askToChooseOpponentPiece(STEPS_BACK, STEPS_BACK);

        assertEquals(List.of(GameEventType.SURPRISE_DRAWN), eventTypes());
    }

    // GF09. A 6 on the bonus roll of E6 after an earlier 6 gives one more roll, so two extra rolls are waiting
    @Test
    void bonusSixAfterASixKeepsBothExtraRolls() {
        List<Player> players = List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE));
        Board board = BoardFactory.createBoard(DifficultyLevel.EASY, new Random(1));
        GameSession scripted = new GameSession(players, new ScriptedDice(6, 6, 1), board, new QuestionBank(List.of()));
        scripted.rollDice();
        scripted.giveBonusUltraBoostRoll();
        scripted.movePiece(scripted.getCurrentPlayer().getPieces().get(0));
        scripted.rollDice();

        assertEquals(2, scripted.getExtraRollsWaiting());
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

    // GF10. A piece one square after its start moves back only that one square, and the message says so
    @Test
    void pushBackMessageSaysTheRealDistance() {
        pieceOfOwner.moveFromCastleToStartTile();
        pieceOfOwner.moveForwardOnRoute(1);
        game.askToChooseOpponentPiece(STEPS_BACK, STEPS_BACK);
        events.clear();
        game.chooseOpponentPiece(pieceOfOwner);

        assertEquals(chooser.getNickname() + " moved " + pieceOfOwner + " of " + owner.getNickname() + " back 1 square.",
                firstEventOf(GameEventType.PIECE_MOVED).getMessage());
    }
}