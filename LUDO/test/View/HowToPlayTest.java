package View;

import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of the How to play screen, which explains the rules of the game.
 *
 * The screen is built without a window. The tests check that every part of the rules has its
 * title and its text in all three languages, that Hebrew and Arabic read well, that the
 * Back button works, and that the main menu has a How to Play button. Every test method checks
 * one thing only, and every test puts English back at the end.
 */
public class HowToPlayTest {

    private HowToPlayPanel screen;

    @BeforeEach
    void buildScreen() {
        Texts.setLanguage(Language.ENGLISH);
        screen = new HowToPlayPanel();
    }

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // The names of the parts whose title or text is missing in the chosen language.
    // Texts.get gives back the name itself when a language has no text for it.
    private static List<String> missingTexts() {
        List<String> missing = new ArrayList<>();
        for (String part : HowToPlayPanel.PARTS) {
            for (String name : new String[] {"howTo." + part + ".title", "howTo." + part + ".text"}) {
                if (Texts.get(name).equals(name)) {
                    missing.add(name);
                }
            }
        }
        return missing;
    }

    // Adds the texts of the labels and of the text areas of this part of the screen and of the parts inside it
    private static void collectTexts(Component part, List<String> texts) {
        if (part instanceof JLabel) {
            texts.add(((JLabel) part).getText());
        } else if (part instanceof JTextArea) {
            texts.add(((JTextArea) part).getText());
        }
        if (part instanceof Container) {
            for (Component inside : ((Container) part).getComponents()) {
                collectTexts(inside, texts);
            }
        }
    }

    // Every button of this part of the screen and of the parts inside it, in the order they stand
    private static void collectButtons(Component part, List<JButton> buttons) {
        if (part instanceof JButton) {
            buttons.add((JButton) part);
        }
        if (part instanceof Container) {
            for (Component inside : ((Container) part).getComponents()) {
                collectButtons(inside, buttons);
            }
        }
    }

    // The How to Play button of this main menu
    private static JButton howToPlayButtonOf(MainMenuPanel menu) {
        List<JButton> buttons = new ArrayList<>();
        collectButtons(menu, buttons);
        for (JButton button : buttons) {
            if (button.getText().equals(Texts.get("menu.howToPlay"))) {
                return button;
            }
        }
        return null;
    }

    // The scroll bar that moves the rules up and down, which stands inside the card of the screen
    private static JScrollBar scrollBarOf(Container container) {
        for (Component part : container.getComponents()) {
            if (part instanceof JScrollPane) {
                return ((JScrollPane) part).getVerticalScrollBar();
            }
            JScrollBar inside = part instanceof Container ? scrollBarOf((Container) part) : null;
            if (inside != null) {
                return inside;
            }
        }
        return null;
    }

    // HP01. The screen shows the eight parts of the rules
    @Test
    void eightPartsOfTheRules() {
        assertEquals(8, screen.getPartTexts().size());
    }

    // HP02. Every part has a title and a text in English
    @Test
    void everyPartHasEnglishTexts() {
        assertEquals(List.of(), missingTexts());
    }

    // HP03. Every part has a title and a text in Hebrew
    @Test
    void everyPartHasHebrewTexts() {
        Texts.setLanguage(Language.HEBREW);
        assertEquals(List.of(), missingTexts());
    }

    // HP04. Every part has a title and a text in Arabic
    @Test
    void everyPartHasArabicTexts() {
        Texts.setLanguage(Language.ARABIC);
        assertEquals(List.of(), missingTexts());
    }

    // HP05. The first part is the goal of the game, in the text of the chosen language
    @Test
    void firstPartIsTheGoal() {
        assertEquals(Texts.get("howTo.goal.text"), screen.getPartTexts().get(0).getText());
    }

    // HP06. The rules can be read but not typed in
    @Test
    void rulesCannotBeTypedIn() {
        List<Boolean> editable = new ArrayList<>();
        for (JTextArea partText : screen.getPartTexts()) {
            if (partText.isEditable()) {
                editable.add(Boolean.TRUE);
            }
        }
        assertEquals(List.of(), editable);
    }

    // HP07. A click on Back tells the controller, which then shows the main menu
    @Test
    void backButtonTellsItsListener() {
        int[] clicks = {0};
        screen.addBackListener(event -> clicks[0]++);
        screen.getBackButton().doClick();
        assertEquals(1, clicks[0]);
    }

    // HP08. The screen in Hebrew has no English word left, every title and text is translated
    @Test
    void hebrewScreenHasNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        List<String> texts = new ArrayList<>();
        collectTexts(new HowToPlayPanel(), texts);
        List<String> english = new ArrayList<>();
        for (String text : texts) {
            if (text.matches("(?s).*[A-Za-z].*")) {
                english.add(text);
            }
        }
        assertEquals(List.of(), english);
    }

    // HP09. The rules in Arabic use the font of the labels, which keeps the Arabic letters joined
    @Test
    void arabicRulesUseTheLabelFont() {
        Texts.setLanguage(Language.ARABIC);
        JTextArea firstPart = new HowToPlayPanel().getPartTexts().get(0);
        assertEquals(UIManager.getFont("Label.font").getFamily(), firstPart.getFont().getFamily());
    }

    // HP10. The second button of the main menu is How to Play, right after New Game
    @Test
    void howToPlayIsTheSecondMenuButton() {
        List<JButton> buttons = new ArrayList<>();
        collectButtons(new MainMenuPanel(), buttons);
        // The switch of the look has no words, so it is not one of the buttons of the column
        buttons.removeIf(button -> button.getText().isEmpty());
        assertEquals(Texts.get("menu.howToPlay"), buttons.get(1).getText());
    }

    // HP11. A click on How to Play tells the controller, which then shows the rules
    @Test
    void howToPlayButtonTellsItsListener() {
        MainMenuPanel menu = new MainMenuPanel();
        int[] clicks = {0};
        menu.addHowToPlayListener(event -> clicks[0]++);
        howToPlayButtonOf(menu).doClick();
        assertEquals(1, clicks[0]);
    }

    // HP12. The How to Play button is as wide as the other buttons of the menu
    @Test
    void howToPlayButtonHasTheMenuWidth() {
        List<JButton> buttons = new ArrayList<>();
        collectButtons(new MainMenuPanel(), buttons);
        for (JButton button : buttons) {
            // The switch of the look has no words, so it is not one of the buttons of the column
            if (!button.getText().isEmpty()) {
                assertEquals(howToPlayButtonOf(new MainMenuPanel()).getMaximumSize(), button.getMaximumSize());
            }
        }
    }

    // HP13. A screen that was scrolled down opens again at the first part of the rules
    @Test
    void screenOpensAgainAtTheTop() {
        screen.setSize(600, 300);
        screen.validate();
        scrollBarOf(screen).setValue(200);
        screen.showFromTheTop();
        assertEquals(0, scrollBarOf(screen).getValue());
    }
}
