package View;

import Model.AppSettings;
import Model.DiceRollResult;
import Model.DiceType;
import Model.DifficultyLevel;
import Model.GameSession;
import Model.Language;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the dots on the dice and of the throw of the dice onto the board.
 *
 * The tests ask the board which dice fly and stop the throw by hand, so they never wait for the
 * timer and no window is opened. How the throw looks was checked by hand in the running game.
 * Every test method checks one thing only, and every test turns the animations back on at the end.
 */
public class DiceAnimationTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private final DiceRollResult boostRoll = DiceRollResult.withMultiplierDice(5, DiceType.BOOST, 2);

    @AfterEach
    void animationsOn() {
        BoardOptions.setAnimations(new AppSettings(null), true);
    }

    // DA01. Every face has as many dots as its number
    @Test
    void faceHasItsNumberOfDots() {
        for (int face = 1; face <= 6; face++) {
            assertEquals(face, DicePanel.dotsOf(face).size());
        }
    }

    // DA02. The face 1 has its one dot in the middle
    @Test
    void oneDotInTheMiddle() {
        assertEquals(new Point2D.Double(0.5, 0.5), DicePanel.dotsOf(1).get(0));
    }

    // DA03. All dots of a face are inside the die and never on top of each other
    @Test
    void dotsInsideAndApart() {
        for (int face = 1; face <= 6; face++) {
            List<Point2D.Double> dots = DicePanel.dotsOf(face);
            for (Point2D.Double dot : dots) {
                assertTrue(dot.x > 0 && dot.x < 1 && dot.y > 0 && dot.y < 1);
            }
            assertEquals(dots.size(), new HashSet<>(dots).size());
        }
    }

    // DA04. A die has no face 0 and no face 7
    @Test
    void noFaceOutsideOneToSix() {
        assertThrows(IllegalArgumentException.class, () -> DicePanel.dotsOf(0));
        assertThrows(IllegalArgumentException.class, () -> DicePanel.dotsOf(7));
    }

    // DA05. A roll throws the dice onto the board
    @Test
    void rollThrowsTheDice() {
        BoardPanel board = new BoardPanel();

        board.throwDice(boostRoll);

        assertTrue(board.isMoving());
        assertEquals(2, board.getThrownDice().size());
    }

    // DA06. Every die flies with the real result of the roll, so it stops on it
    @Test
    void thrownDiceCarryTheResult() {
        BoardPanel board = new BoardPanel();

        board.throwDice(boostRoll);

        assertEquals(5, board.getThrownDice().get(0).getFace());
        assertEquals(2, board.getThrownDice().get(1).getFace());
    }

    // DA07. With the animations off nothing flies
    @Test
    void noThrowWhenAnimationsAreOff() {
        BoardOptions.setAnimations(new AppSettings(null), false);
        BoardPanel board = new BoardPanel();

        board.throwDice(boostRoll);

        assertFalse(board.isMoving());
    }

    // DA08. When the throw is over the board stands still and tells it one time
    @Test
    void endOfTheThrowIsReported() {
        BoardPanel board = new BoardPanel();
        int[] reports = {0};
        board.setStillListener(() -> reports[0]++);
        board.throwDice(boostRoll);

        board.finishThrow();

        assertFalse(board.isMoving());
        assertEquals(1, reports[0]);
    }

    // DA09. A new roll while the dice still fly throws the new roll
    @Test
    void newRollReplacesTheThrow() {
        BoardPanel board = new BoardPanel();
        board.throwDice(boostRoll);
        DiceRollResult next = DiceRollResult.stepDiceOnly(3);

        board.throwDice(next);

        assertSame(next, board.getThrownRoll());
        assertEquals(1, board.getThrownDice().size());
    }

    // DA10. The place of the dice on the card shows the result of the roll
    @Test
    void cardShowsTheResult() {
        DicePanel dice = new DicePanel();

        dice.showRoll(boostRoll);

        assertEquals(5, dice.getShownStepFace());
        assertEquals(2, dice.getShownMultiplierFace());
    }

    // DA11. A roll of the step die alone shows no second die on the card
    @Test
    void stepDieAloneShowsOneDie() {
        DicePanel dice = new DicePanel();
        dice.showRoll(boostRoll);

        dice.showRoll(DiceRollResult.stepDiceOnly(4));

        assertEquals(0, dice.getShownMultiplierFace());
    }

    // DA12. The animations choice is saved and read again the next time the game starts
    @Test
    void animationsChoiceIsKept() {
        File settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        BoardOptions.setAnimations(new AppSettings(settingsFile), false);
        BoardOptions.setAnimations(new AppSettings(null), true);

        BoardOptions.load(new AppSettings(settingsFile));

        assertFalse(BoardOptions.isAnimations());
    }

    // DA13. In every language the words of a roll with two dice stand beside the dice. Under them the
    // Roll dice button would hide the words.
    @Test
    void wordsStandBesideTheDice() {
        BoardOptions.setAnimations(new AppSettings(null), false);
        try {
            for (Language language : Language.values()) {
                Texts.setLanguage(language);
                GameSession game = new GameSession(DifficultyLevel.HARD,
                        List.of(new Player("Dana", PlayerColor.GREEN), new Player("Omer", PlayerColor.BLUE)), new Random(4));
                game.rollDice();
                GamePanel gamePanel = new GamePanel();
                TextDirection.applyTo(gamePanel);
                gamePanel.showGameState(game);
                gamePanel.setSize(1200, 680);
                // The second time the lines of the words already know how wide they are
                layOut(gamePanel);
                layOut(gamePanel);
                DicePanel dice = find(gamePanel, DicePanel.class);
                Container row = dice.getParent();
                Container words = (Container) row.getComponent(1);
                assertFalse(words.getBounds().intersects(dice.getBounds()), language.toString());
                assertTrue(dice.getHeight() >= dice.getPreferredSize().height, language.toString());
                // Every line of the words is seen whole
                for (Component part : words.getComponents()) {
                    if (part instanceof NoteText) {
                        // The place is remembered first, because asking for the needed height may change it
                        Rectangle place = part.getBounds();
                        assertTrue(place.width > 100 && place.height >= part.getPreferredSize().height, language.toString());
                        assertTrue(place.y >= 0 && place.y + place.height <= row.getHeight(), language.toString());
                    }
                }
            }
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }

    // Gives every part its place, like the window does
    private static void layOut(Container container) {
        container.invalidate();
        container.doLayout();
        for (Component part : container.getComponents()) {
            if (part instanceof Container) {
                layOut((Container) part);
            }
        }
    }

    private static <T> T find(Container container, Class<T> kind) {
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                return kind.cast(part);
            }
            T inside = part instanceof Container ? find((Container) part, kind) : null;
            if (inside != null) {
                return inside;
            }
        }
        return null;
    }
}
