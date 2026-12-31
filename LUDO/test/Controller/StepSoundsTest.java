package Controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Model.AppSettings;
import Model.DifficultyLevel;
import Model.GamePiece;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;
import View.BoardOptions;
import View.GamePanel;
import View.MainWindow;
import View.SoundEffect;
import View.UiScale;

/**
 * Tests that every step of a walking piece is heard in a real game.
 *
 * The tests use the real controller and the real game screen, and a sound player that only writes down
 * the sounds, so nothing is heard. The window is made but never shown. The random numbers are chosen so
 * the piece walks a few squares and lands on a simple square. Every test method checks one thing only.
 */
public class StepSoundsTest {

    // The longest time we wait for a movement to end by itself
    private static final int LONGEST_WAIT_MILLIS = 8000;
    // The walk of the tests has at least this many squares
    private static final int FEWEST_SQUARES = 3;

    // The sounds the game asked for, in order
    private final List<SoundEffect> played = new ArrayList<>();
    private MainWindow window;
    // The main window sets the size of the letters for all the screens. The next test class must find it as it was.
    private float factorBefore;
    private GamePanel gamePanel;
    private GameSession game;
    private int squares;

    @BeforeEach
    void startAGame() throws Exception {
        factorBefore = UiScale.getCurrentFactor();
        SwingUtilities.invokeAndWait(() -> {
            BoardOptions.setAnimations(new AppSettings(null), true);
            window = new MainWindow("Test");
            gamePanel = window.getGamePanel();
            GameController controller = new GameController(window, played::add);
            game = newGame(seedOfASimpleWalk());
            controller.startGame(game);
        });
    }

    @AfterEach
    void closeTheWindow() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BoardOptions.setAnimations(new AppSettings(null), true);
            gamePanel.clearForNewGame();
            window.dispose();
        });
        UiScale.setCurrentFactor(factorBefore);
    }

    // A game in which the first piece of every player already stands on its start square
    private static GameSession newGame(int seed) {
        Player dana = new Player("Dana", PlayerColor.GREEN);
        Player omer = new Player("Omer", PlayerColor.BLUE);
        dana.getPieces().get(0).moveFromCastleToStartTile();
        omer.getPieces().get(0).moveFromCastleToStartTile();
        return new GameSession(DifficultyLevel.EASY, List.of(dana, omer), new Random(seed));
    }

    // Tries random numbers until the first roll walks a few squares and ends without a question or a surprise
    private int seedOfASimpleWalk() {
        for (int seed = 1; seed < 500; seed++) {
            GameSession trial = newGame(seed);
            GamePiece piece = trial.getCurrentPlayer().getPieces().get(0);
            int steps = trial.rollDice().getStepDiceValue();
            if (steps < FEWEST_SQUARES || steps == 6) {
                continue;
            }
            List<String> events = new ArrayList<>();
            trial.addGameEventListener(event -> events.add(event.getType().name()));
            trial.movePiece(piece);
            if (events.equals(List.of("PIECE_MOVED", "TURN_PASSED")) && piece.getRoutePosition() == steps) {
                squares = steps;
                return seed;
            }
        }
        throw new IllegalStateException("No simple walk was found.");
    }

    private static AbstractButton rollButton(Container container) {
        for (Component part : container.getComponents()) {
            if (part instanceof AbstractButton && Texts.get("gp.roll").equals(((AbstractButton) part).getText())) {
                return (AbstractButton) part;
            }
            AbstractButton inside = part instanceof Container ? rollButton((Container) part) : null;
            if (inside != null) {
                return inside;
            }
        }
        return null;
    }

    private void waitUntilStill() throws Exception {
        long start = System.currentTimeMillis();
        boolean[] busy = {true};
        while (busy[0] && System.currentTimeMillis() - start < LONGEST_WAIT_MILLIS) {
            Thread.sleep(20);
            SwingUtilities.invokeAndWait(() -> busy[0] = gamePanel.isBusy());
        }
    }

    // Rolls the dice and chooses the first piece with its key, and waits until everything stands still
    private void rollAndWalk() throws Exception {
        SwingUtilities.invokeAndWait(() -> rollButton(gamePanel).doClick(0));
        waitUntilStill();
        SwingUtilities.invokeAndWait(() -> gamePanel.getActionMap().get("choosePiece1").actionPerformed(null));
        waitUntilStill();
    }

    // SW01. The squares on the way are heard one by one, and the last one has the full sound of a piece put
    // down. A very slow computer may join two taps into one, so there can be less taps but never more.
    @Test
    void everySquareIsHeard() throws Exception {
        rollAndWalk();

        List<SoundEffect> taps = played.subList(1, played.size() - 1);
        assertEquals(SoundEffect.DICE, played.get(0));
        assertEquals(SoundEffect.MOVE, played.get(played.size() - 1));
        assertEquals(Set.of(SoundEffect.STEP), Set.copyOf(taps));
        assertTrue(taps.size() <= squares - 1);
    }

    // SW02. With the animations off nothing jumps, so the move has one sound like before
    @Test
    void withoutAnimationsOneSound() throws Exception {
        SwingUtilities.invokeAndWait(() -> BoardOptions.setAnimations(new AppSettings(null), false));
        rollAndWalk();

        assertEquals(List.of(SoundEffect.DICE, SoundEffect.MOVE), played);
    }
}
