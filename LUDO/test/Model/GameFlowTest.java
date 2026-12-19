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
}