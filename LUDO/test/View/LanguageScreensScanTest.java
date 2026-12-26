package View;

import Model.DifficultyLevel;
import Model.Language;
import Model.Player;
import Model.PlayerColor;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scans the screens in Hebrew for English words that were left without a translation.
 *
 * Every screen is built without a window in Hebrew, and every text on it is collected, the texts
 * of the labels, the buttons, the text areas, the lists and the titles of the table columns.
 * A Hebrew screen should have no English letter at all, the nicknames in the tests are Hebrew too.
 * Every test method checks one screen only, and every test puts English back at the end.
 */
public class LanguageScreensScanTest {

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // Adds every text of this part of the screen and of the parts inside it
    private static void collectTexts(Component part, List<String> texts) {
        if (part instanceof JLabel) {
            texts.add(((JLabel) part).getText());
        } else if (part instanceof AbstractButton) {
            texts.add(((AbstractButton) part).getText());
        } else if (part instanceof JTextComponent) {
            texts.add(((JTextComponent) part).getText());
        } else if (part instanceof JComboBox) {
            JComboBox<?> list = (JComboBox<?>) part;
            for (int index = 0; index < list.getItemCount(); index++) {
                texts.add(String.valueOf(list.getItemAt(index)));
            }
        } else if (part instanceof JTable) {
            JTable table = (JTable) part;
            for (int column = 0; column < table.getColumnCount(); column++) {
                texts.add(table.getColumnName(column));
            }
        }
        if (part instanceof Container) {
            for (Component inside : ((Container) part).getComponents()) {
                collectTexts(inside, texts);
            }
        }
    }

    // The texts of the screen that still have an English letter in them
    private static List<String> englishTextsOn(Component screen) {
        List<String> texts = new ArrayList<>();
        collectTexts(screen, texts);
        List<String> english = new ArrayList<>();
        for (String text : texts) {
            if (text != null && text.matches("(?s).*[A-Za-z].*")) {
                english.add(text);
            }
        }
        return english;
    }

    // LW01. The main menu in Hebrew has no English text
    @Test
    void mainMenuHasNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        assertEquals(List.of(), englishTextsOn(new MainMenuPanel()));
    }

    // LW02. The game setup screen in Hebrew has no English text, also in its lists
    @Test
    void gameSetupHasNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        assertEquals(List.of(), englishTextsOn(new GameSetupPanel()));
    }

    // LW03. The game screen in Hebrew has no English text
    @Test
    void gameScreenHasNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        assertEquals(List.of(), englishTextsOn(new GamePanel()));
    }

    // LW04. The results screen in Hebrew has no English text
    @Test
    void resultsHaveNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        ResultsPanel results = new ResultsPanel();
        results.showResults(DifficultyLevel.MEDIUM, "00:12:00",
                List.of(new Player("דנה", PlayerColor.RED), new Player("עומר", PlayerColor.BLUE)));
        assertEquals(List.of(), englishTextsOn(results));
    }

    // LW05. The history and the question management screens in Hebrew have no English text
    @Test
    void historyAndQuestionManagementHaveNoEnglish() {
        Texts.setLanguage(Language.HEBREW);
        List<String> english = englishTextsOn(new GameHistoryPanel());
        english.addAll(englishTextsOn(new QuestionManagementPanel()));
        assertEquals(List.of(), english);
    }
}
