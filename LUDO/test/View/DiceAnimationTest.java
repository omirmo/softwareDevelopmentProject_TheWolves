package View;

import Model.AppSettings;
import Model.DiceRollResult;
import Model.DiceType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.geom.Point2D;
import java.io.File;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the drawn dice and their short roll.
 *
 * The tests read the faces the dice show and stop the roll by hand, so they never wait for the
 * timer and no window is opened. How the dice look was checked by hand in the running game.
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

    // DA05. A new roll makes the dice roll for a moment
    @Test
    void newRollStartsRolling() {
        DicePanel dice = new DicePanel();

        dice.showRoll(boostRoll);

        assertTrue(dice.isRolling());
    }

    // DA06. When the roll is over the dice show the real result
    @Test
    void rollStopsOnTheResult() {
        DicePanel dice = new DicePanel();
        dice.showRoll(boostRoll);

        dice.finishRolling();

        assertEquals(5, dice.getShownStepFace());
        assertEquals(2, dice.getShownMultiplierFace());
    }

    // DA07. With the animations off the result shows at once
    @Test
    void noRollingWhenAnimationsAreOff() {
        BoardOptions.setAnimations(new AppSettings(null), false);
        DicePanel dice = new DicePanel();

        dice.showRoll(boostRoll);

        assertFalse(dice.isRolling());
        assertEquals(5, dice.getShownStepFace());
    }

    // DA08. The screen shows the same roll again after every click, that does not roll the dice again
    @Test
    void sameRollDoesNotRollAgain() {
        DicePanel dice = new DicePanel();
        dice.showRoll(boostRoll);
        dice.finishRolling();

        dice.showRoll(boostRoll);

        assertFalse(dice.isRolling());
    }

    // DA09. A new roll while the dice still roll jumps straight to the new result
    @Test
    void newRollWhileRollingJumpsToIt() {
        DicePanel dice = new DicePanel();
        dice.showRoll(boostRoll);

        dice.showRoll(DiceRollResult.stepDiceOnly(3));

        assertFalse(dice.isRolling());
        assertEquals(3, dice.getShownStepFace());
    }

    // DA10. A roll of the step die alone shows no second die
    @Test
    void stepDieAloneShowsOneDie() {
        DicePanel dice = new DicePanel();
        dice.showRoll(DiceRollResult.stepDiceOnly(4));
        dice.finishRolling();

        assertEquals(0, dice.getShownMultiplierFace());
    }

    // DA11. While it rolls, the Boost die only shows the faces it really has, 1 to 3
    @Test
    void boostDieRollsOnlyItsFaces() {
        for (int tryNumber = 0; tryNumber < 50; tryNumber++) {
            DicePanel dice = new DicePanel();
            dice.showRoll(boostRoll);
            int face = dice.getShownMultiplierFace();
            dice.finishRolling();

            assertTrue(face >= 1 && face <= 3, "the Boost die showed " + face);
        }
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
}
