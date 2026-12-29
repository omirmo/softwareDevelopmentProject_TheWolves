package Controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.AbstractButton;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Model.AppSettings;
import Model.DifficultyLevel;
import Model.GameSession;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;
import View.AvatarView;
import View.BoardOptions;
import View.GamePanel;
import View.MainWindow;
import View.UiScale;

/**
 * Tests that the turn on the screen ends only when the movement ends.
 *
 * The fault was found by hand. All pieces were in the castle and the roll was not a six, so the game
 * passed the turn at once, and the avatar and the name changed while the dice were still rolling.
 *
 * The tests use the real controller and the real game screen. The window is made but never shown.
 * The random numbers are chosen so the first roll is not a six. Every test method checks one thing only.
 */
public class TurnWaitsForAnimationTest {

    // The longest time we wait for a throw to end by itself, the real throw takes about one and a half seconds
    private static final int LONGEST_WAIT_MILLIS = 8000;

    private MainWindow window;
    // The main window sets the size of the letters for all the screens. The next test class must find it as it was.
    private float factorBefore;
    private GamePanel gamePanel;
    private GameSession game;
    private Player firstPlayer;

    @BeforeEach
    void startAGame() throws Exception {
        factorBefore = UiScale.getCurrentFactor();
        SwingUtilities.invokeAndWait(() -> {
            BoardOptions.setAnimations(new AppSettings(null), true);
            window = new MainWindow("Test");
            gamePanel = window.getGamePanel();
            GameController controller = new GameController(window);
            game = gameWithoutASixAtTheStart();
            firstPlayer = game.getCurrentPlayer();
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

    // Tries random numbers until the first roll of the game is not a six, so nobody can leave the castle
    private static GameSession gameWithoutASixAtTheStart() {
        for (int seed = 1; seed < 100; seed++) {
            if (!newGame(seed).rollDice().allowsLeavingCastle()) {
                return newGame(seed);
            }
        }
        throw new IllegalStateException("Every first roll was a six.");
    }

    private static GameSession newGame(int seed) {
        Player dana = new Player("Dana", PlayerColor.GREEN);
        dana.setAvatarNumber(1);
        Player omer = new Player("Omer", PlayerColor.BLUE);
        omer.setAvatarNumber(2);
        return new GameSession(DifficultyLevel.EASY, List.of(dana, omer), new Random(seed));
    }

    private static <C extends Component> List<C> partsOf(Container container, Class<C> kind) {
        List<C> parts = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                parts.add(kind.cast(part));
            }
            if (part instanceof Container) {
                parts.addAll(partsOf((Container) part, kind));
            }
        }
        return parts;
    }

    private AbstractButton button(String textKey) {
        for (AbstractButton button : partsOf(gamePanel, AbstractButton.class)) {
            if (Texts.get(textKey).equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("No button " + textKey);
    }

    // The first avatar of the game screen is the big one of the player whose turn it is
    private int avatarOfTheTurn() {
        return partsOf(gamePanel, AvatarView.class).get(0).getAvatarNumber();
    }

    private void roll() throws Exception {
        SwingUtilities.invokeAndWait(() -> button("gp.roll").doClick(0));
    }

    private void waitUntilStill() throws Exception {
        long start = System.currentTimeMillis();
        boolean[] busy = {true};
        while (busy[0] && System.currentTimeMillis() - start < LONGEST_WAIT_MILLIS) {
            Thread.sleep(20);
            SwingUtilities.invokeAndWait(() -> busy[0] = gamePanel.isBusy());
        }
    }

    // WA01. While the dice fly the game already passed the turn, but the screen still shows the player who rolled
    @Test
    void avatarStaysWhileTheDiceFly() throws Exception {
        roll();

        assertNotSame(firstPlayer, game.getCurrentPlayer());
        assertTrue(gamePanel.isBusy());
        assertEquals(firstPlayer.getAvatarNumber(), avatarOfTheTurn());
    }

    // WA02. When the dice stopped the avatar of the next player shows
    @Test
    void avatarChangesAfterTheDiceStopped() throws Exception {
        roll();
        waitUntilStill();

        assertEquals(game.getCurrentPlayer().getAvatarNumber(), avatarOfTheTurn());
        assertNotSame(firstPlayer, game.getCurrentPlayer());
    }

    // WA03. The messages do not tell the result before the dice show it
    @Test
    void messagesWaitForTheDice() throws Exception {
        String before = partsOf(gamePanel, JTextArea.class).stream().map(JTextArea::getText).reduce("", String::concat);
        roll();
        String during = partsOf(gamePanel, JTextArea.class).stream().map(JTextArea::getText).reduce("", String::concat);
        assertEquals(before, during);
    }

    // WA04. Nobody can roll again while the dice fly
    @Test
    void rollButtonIsOffWhileTheDiceFly() throws Exception {
        roll();

        assertFalse(button("gp.roll").isEnabled());
    }

    // WA05. With the animations off the turn passes at once, like before
    @Test
    void noWaitWithoutAnimations() throws Exception {
        SwingUtilities.invokeAndWait(() -> BoardOptions.setAnimations(new AppSettings(null), false));
        roll();

        assertFalse(gamePanel.isBusy());
        assertEquals(game.getCurrentPlayer().getAvatarNumber(), avatarOfTheTurn());
    }

    // WA06. Steps that wait for the end of the movement are done in the order they came
    @Test
    void stepsKeepTheirOrder() throws Exception {
        List<String> done = new ArrayList<>();
        roll();
        SwingUtilities.invokeAndWait(() -> {
            gamePanel.whenStill(() -> done.add("first"));
            gamePanel.whenStill(() -> done.add("second"));
            assertEquals(List.of(), done);
        });
        waitUntilStill();

        assertEquals(List.of("first", "second"), done);
    }
}
