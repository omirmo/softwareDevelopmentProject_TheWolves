package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.GameStats;
import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of the Statistics tab of the game history screen.
 *
 * The screen is built without a window and gets four games. Dana wins two of them, once written
 * as DANA, Noa wins one and Omer wins one. The parts of the screen are found among its components.
 * Every test method checks one thing only, and every test puts English back at the end.
 */
public class StatisticsTabTest {

    private static final LocalDateTime END_TIME = LocalDateTime.of(2026, 12, 10, 18, 30, 5);

    private GameHistoryPanel panel;
    private List<GameRecord> fourGames;

    @BeforeEach
    void createScreen() {
        Texts.setLanguage(Language.ENGLISH);
        fourGames = List.of(
                new GameRecord(1, DifficultyLevel.EASY, END_TIME, List.of("Dana", "Omer"), "00:10:00"),
                new GameRecord(2, DifficultyLevel.MEDIUM, END_TIME, List.of("Omer", "Noa", "dana"), "00:20:00"),
                new GameRecord(3, DifficultyLevel.HARD, END_TIME, List.of("Noa", "Omer"), "01:30:00"),
                new GameRecord(4, DifficultyLevel.EASY, END_TIME, List.of("DANA", "Noa"), "00:15:30"));
        panel = new GameHistoryPanel();
        panel.showGames(fourGames, 0);
        panel.showStatistics(GameStats.of(fourGames));
    }

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
    }

    // Every part of this kind inside the container, in the order of the screen
    private static <T> List<T> findAll(Container container, Class<T> kind) {
        List<T> found = new ArrayList<>();
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part)) {
                found.add(kind.cast(part));
            }
            if (part instanceof Container) {
                found.addAll(findAll((Container) part, kind));
            }
        }
        return found;
    }

    // A new screen in this language with these games
    private void showScreen(Language language, List<GameRecord> games) {
        Texts.setLanguage(language);
        panel = new GameHistoryPanel();
        panel.showGames(games, 0);
        panel.showStatistics(GameStats.of(games));
    }

    // The label of the statistics tab that has exactly this text
    private JLabel labelWithText(String text) {
        for (JLabel label : statsLabels()) {
            if (text.equals(label.getText())) {
                return label;
            }
        }
        return null;
    }

    private JTabbedPane tabs() {
        return findAll(panel, JTabbedPane.class).get(0);
    }

    // The table of the statistics is the second table of the screen, after the table of the games
    private JTable statsTable() {
        return findAll(panel, JTable.class).get(1);
    }

    // The labels of the statistics tab, the line of all the games comes first and the levels second
    private List<JLabel> statsLabels() {
        return findAll((Container) tabs().getComponentAt(1), JLabel.class);
    }

    // ST24. The history screen has two tabs, the games and the statistics
    @Test
    void historyHasTwoTabs() {
        assertEquals(2, tabs().getTabCount());
    }

    // ST25. The second tab is called Statistics
    @Test
    void secondTabIsStatistics() {
        assertEquals("Statistics", tabs().getTitleAt(1));
    }

    // ST26. The statistics table has one row for every player, Dana in all her writings is one
    @Test
    void oneRowForEveryPlayer() {
        assertEquals(3, statsTable().getRowCount());
    }

    // ST27. The player with the most wins is in the first row
    @Test
    void mostWinsInTheFirstRow() {
        assertEquals("Dana", statsTable().getValueAt(0, 0));
    }

    // ST28. The share of wins is kept as a number, two wins in three games is 67
    @Test
    void winRateIsKeptAsNumber() {
        assertEquals(67, statsTable().getValueAt(0, 3));
    }

    // ST29. The share of wins is shown with a percent sign
    @Test
    void winRateIsShownWithPercent() {
        JTable table = statsTable();
        JLabel cell = (JLabel) table.prepareRenderer(table.getCellRenderer(0, 3), 0, 3);

        assertEquals("67%", cell.getText());
    }

    // ST30. The first line has the number of games and the average game time
    @Test
    void overallLineHasGamesAndAverageTime() {
        assertEquals("Games played 4, average game time 00:33:53", statsLabels().get(0).getText());
    }

    // ST31. The second line has the games of every level
    @Test
    void levelsLineHasEveryLevel() {
        assertEquals("Easy 2     Medium 1     Hard 1", statsLabels().get(1).getText());
    }

    // ST32. Opening the history again with one game leaves only its two players in the table
    @Test
    void newStatisticsReplaceTheOldRows() {
        List<GameRecord> oneGame = List.of(fourGames.get(0));
        panel.showStatistics(GameStats.of(oneGame));

        assertEquals(2, statsTable().getRowCount());
    }

    // ST33. A click on the Wins title sorts the fewest wins first
    @Test
    void winsColumnSorts() {
        statsTable().getRowSorter().toggleSortOrder(2);

        assertEquals(1, statsTable().getValueAt(0, 2));
    }

    // ST34. The players sort without caring about capital letters, so adam comes before Zed
    @Test
    void playersSortWithoutCapitalLetters() {
        showScreen(Language.ENGLISH, List.of(
                new GameRecord(1, DifficultyLevel.EASY, END_TIME, List.of("Zed", "adam"), "00:10:00")));
        statsTable().getRowSorter().toggleSortOrder(0);

        assertEquals("adam", statsTable().getValueAt(0, 0));
    }

    // ST35. The share of wins sorts as a number, so 100 comes after 67 and not before it like text
    @Test
    void winRateSortsAsNumber() {
        showScreen(Language.ENGLISH, List.of(
                new GameRecord(1, DifficultyLevel.EASY, END_TIME, List.of("Zohar", "Noa"), "00:10:00"),
                new GameRecord(2, DifficultyLevel.EASY, END_TIME, List.of("Dana", "Omer"), "00:10:00"),
                new GameRecord(3, DifficultyLevel.EASY, END_TIME, List.of("Dana", "Omer"), "00:10:00"),
                new GameRecord(4, DifficultyLevel.EASY, END_TIME, List.of("Omer", "Dana"), "00:10:00")));
        statsTable().getRowSorter().toggleSortOrder(3);

        assertEquals(100, statsTable().getValueAt(3, 3));
    }

    // ST36. With no saved games the tab shows the message that there are no statistics yet
    @Test
    void noGamesShowTheMessage() {
        showScreen(Language.ENGLISH, List.of());

        assertEquals(true, labelWithText(Texts.get("stats.empty")).isVisible());
    }

    // ST37. With saved games the message is hidden and the table is shown
    @Test
    void gamesHideTheMessage() {
        assertEquals(false, labelWithText(Texts.get("stats.empty")).isVisible());
    }

    // ST38. The titles of the statistics columns are in Hebrew, here Wins
    @Test
    void columnTitlesAreInHebrew() {
        showScreen(Language.HEBREW, fourGames);

        assertEquals("\u05e0\u05d9\u05e6\u05d7\u05d5\u05e0\u05d5\u05ea", statsTable().getColumnName(2));
    }

    // ST39. In Hebrew the column of the players stands on the right side of the table
    @Test
    void playersColumnIsOnTheRightInHebrew() {
        showScreen(Language.HEBREW, fourGames);
        TextDirection.applyTo(panel);
        JTable table = statsTable();
        table.setSize(500, 200);
        table.doLayout();
        Rectangle playerCell = table.getCellRect(0, 0, true);

        assertEquals(table.getWidth(), playerCell.x + playerCell.width);
    }

    // ST40. The statistics tab is called by its Arabic name in Arabic
    @Test
    void tabTitleIsInArabic() {
        showScreen(Language.ARABIC, fourGames);

        assertEquals("\u0627\u0644\u0625\u062d\u0635\u0627\u0626\u064a\u0627\u062a", tabs().getTitleAt(1));
    }
}
