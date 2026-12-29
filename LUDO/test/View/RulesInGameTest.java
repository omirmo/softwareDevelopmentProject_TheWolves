package View;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Controller.MainMenuController;
import Model.Texts;

/**
 * Tests of opening the rules in the middle of a game and going back to it.
 *
 * Many students who tried our prototype asked for the rules. They were only on the main menu, and a
 * player in a game had to leave the game to read them. The window is made but never shown.
 * Every test method checks one thing only.
 */
public class RulesInGameTest {

    private MainWindow window;
    // The main window sets the size of the letters for all the screens. The next test class must find it as it was.
    private float factorBefore;

    @BeforeEach
    void makeTheWindow() throws Exception {
        factorBefore = UiScale.getCurrentFactor();
        SwingUtilities.invokeAndWait(() -> {
            window = new MainWindow("Test");
            new MainMenuController(window);
        });
    }

    @AfterEach
    void closeTheWindow() throws Exception {
        SwingUtilities.invokeAndWait(window::dispose);
        UiScale.setCurrentFactor(factorBefore);
    }

    private static AbstractButton button(Container container, String textKey) {
        for (Component part : container.getComponents()) {
            if (part instanceof AbstractButton && Texts.get(textKey).equals(((AbstractButton) part).getText())) {
                return (AbstractButton) part;
            }
            if (part instanceof Container) {
                AbstractButton found = button((Container) part, textKey);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private void click(Container screen, String textKey) throws Exception {
        SwingUtilities.invokeAndWait(() -> button(screen, textKey).doClick(0));
    }

    // RG01. The Rules button of the game screen opens the rules
    @Test
    void rulesOpenFromTheGame() throws Exception {
        SwingUtilities.invokeAndWait(window::showGameScreen);
        click(window.getGamePanel(), "gp.rules");
        assertTrue(window.isShowingRules());
    }

    // RG02. Back leads to the running game again
    @Test
    void backLeadsToTheGame() throws Exception {
        SwingUtilities.invokeAndWait(window::showGameScreen);
        click(window.getGamePanel(), "gp.rules");
        click(window.getHowToPlayPanel(), "common.back");
        assertTrue(window.isShowingGame());
    }

    // RG03. When the rules were opened from the main menu, Back leads to the main menu like before
    @Test
    void backLeadsToTheMenu() throws Exception {
        click(window.getMainMenuPanel(), "menu.howToPlay");
        assertTrue(window.isShowingRules());
        click(window.getHowToPlayPanel(), "common.back");
        assertFalse(window.isShowingRules());
        assertFalse(window.isShowingGame());
    }

    // RG04. The Rules button never takes the keyboard, because Space must always roll the dice
    @Test
    void rulesButtonLeavesTheKeyboard() {
        assertFalse(button(window.getGamePanel(), "gp.rules").isFocusable());
    }
}
