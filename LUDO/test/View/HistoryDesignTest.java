package View;

import Model.DifficultyLevel;
import Model.GameRecord;
import Model.Texts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the game history screen of our design, with the list of the players that chooses
 * which games are shown and the count of the games.
 *
 * No window is opened. Every test method checks one thing only.
 */
public class HistoryDesignTest {

    private GameHistoryPanel screen;

    @BeforeEach
    void showThreeGames() {
        screen = new GameHistoryPanel();
        screen.showGames(List.of(game(1, "Dana", "Yossi"), game(2, "Maya", "dana"), game(3, "Yossi", "Maya")), 0);
        screen.showNicknames(List.of("Dana", "Maya", "Yossi"));
    }

    private static GameRecord game(int id, String first, String second) {
        return new GameRecord(id, DifficultyLevel.EASY, LocalDateTime.of(2026, 11, id, 18, 0), List.of(first, second),
                "00:10:00");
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

    private JTable gamesTable() {
        return partsOf(screen, JTable.class).get(0);
    }

    private void choosePlayer(int placeInTheList) {
        partsOf(screen, JComboBox.class).get(0).setSelectedIndex(placeInTheList);
    }

    private boolean shows(String text) {
        for (JLabel label : partsOf(screen, JLabel.class)) {
            if (text.equals(label.getText())) {
                return true;
            }
        }
        return false;
    }

    // HD01. The list of the players starts with all the players
    @Test
    void listStartsWithAllPlayers() {
        assertEquals(Texts.get("history.allPlayers"), partsOf(screen, JComboBox.class).get(0).getItemAt(0));
    }

    // HD02. All the players are not one nickname, so there is no summary of a player to show
    @Test
    void allPlayersIsNotANickname() {
        assertNull(screen.getChosenNickname());
    }

    // HD03. With all the players the table shows every game
    @Test
    void allGamesAreShownFirst() {
        assertEquals(3, gamesTable().getRowCount());
    }

    // HD04. A chosen player sees only the games of this player, and a small letter makes no difference
    @Test
    void chosenPlayerSeesOnlyOwnGames() {
        choosePlayer(1);
        assertEquals(2, gamesTable().getRowCount());
    }

    // HD05. Going back to all the players brings back every game
    @Test
    void allPlayersBringsBackEveryGame() {
        choosePlayer(1);
        choosePlayer(0);
        assertEquals(3, gamesTable().getRowCount());
    }

    // HD06. The count at the end of the line is the number of the games in the table
    @Test
    void countFollowsTheTable() {
        assertTrue(shows(Texts.get("history.countMany", 3)));
        choosePlayer(1);
        assertTrue(shows(Texts.get("history.countMany", 2)));
    }

    // HD07. One game is counted with its own words
    @Test
    void oneGameHasItsOwnWords() {
        screen.showGames(List.of(game(1, "Dana", "Yossi")), 0);
        assertTrue(shows(Texts.get("history.countOne", 1)));
    }

    // HD08. The note about broken rows takes a place only when there are broken rows
    @Test
    void noteIsHiddenWithoutBrokenRows() {
        assertFalse(noteIsVisible(0));
        assertTrue(noteIsVisible(2));
    }

    private boolean noteIsVisible(int brokenRows) {
        screen.showGames(List.of(game(1, "Dana", "Yossi")), brokenRows);
        for (JLabel label : partsOf(screen, JLabel.class)) {
            if (Texts.get("history.brokenRows", brokenRows).equals(label.getText())) {
                return label.isVisible();
            }
        }
        return false;
    }
}
