package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of the game history screen in another language.
 *
 * The screen is built without a window, and the table is found among its parts.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class LanguageHistoryScreenTest {

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // The first table inside this part of the screen, or null when there is none
    private static JTable findTable(Container container) {
        for (Component part : container.getComponents()) {
            if (part instanceof JTable) {
                return (JTable) part;
            }
            if (part instanceof Container) {
                JTable inside = findTable((Container) part);
                if (inside != null) {
                    return inside;
                }
            }
        }
        return null;
    }

    // A history screen in Hebrew with a hard game, an easy game and a medium game
    private static JTable hebrewTableOfThreeGames() {
        Texts.setLanguage(Language.HEBREW);
        GameHistoryPanel panel = new GameHistoryPanel();
        LocalDateTime time = LocalDateTime.of(2026, 12, 10, 18, 30, 5);
        panel.showGames(List.of(
                new GameRecord(1, DifficultyLevel.HARD, time, List.of("Dana", "Omer"), "00:10:00"),
                new GameRecord(2, DifficultyLevel.EASY, time, List.of("Dana", "Omer"), "00:11:00"),
                new GameRecord(3, DifficultyLevel.MEDIUM, time, List.of("Dana", "Omer"), "00:12:00")), 0);
        return findTable(panel);
    }

    // LH01. The column titles of the history table are in Hebrew
    @Test
    void columnTitlesAreInHebrew() {
        JTable table = hebrewTableOfThreeGames();
        assertEquals("רמה", table.getColumnName(2));
    }

    // LH02. Sorting by the level column in Hebrew puts the easy game first and does not fail
    @Test
    void levelColumnSortsInHebrew() {
        JTable table = hebrewTableOfThreeGames();
        table.getRowSorter().toggleSortOrder(2);
        assertEquals(DifficultyLevel.EASY, table.getValueAt(0, 2));
    }

    // LH03. The level cell is shown with the Hebrew name of the level
    @Test
    void levelCellShowsHebrewName() {
        JTable table = hebrewTableOfThreeGames();
        assertEquals("קשה", table.getValueAt(0, 2).toString());
    }
}
