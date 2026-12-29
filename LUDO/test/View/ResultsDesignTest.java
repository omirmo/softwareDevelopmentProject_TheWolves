package View;

import Model.DifficultyLevel;
import Model.Player;
import Model.PlayerColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the results screen and of the How to play screen of our design.
 *
 * No window is opened. Every test method checks one thing only.
 */
public class ResultsDesignTest {

    private ResultsPanel results;

    @BeforeEach
    void showResults() {
        results = new ResultsPanel();
        results.showResults(DifficultyLevel.EASY, "00:05:00", List.of(new Player("Dana", PlayerColor.GREEN),
                new Player("Omer", PlayerColor.YELLOW), new Player("Maya", PlayerColor.RED)));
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

    // How many labels have an icon of this kind
    private static int iconsOf(Container screen, Class<? extends Icon> kind) {
        int count = 0;
        for (JLabel label : partsOf(screen, JLabel.class)) {
            if (kind.isInstance(label.getIcon())) {
                count++;
            }
        }
        return count;
    }

    // RD01. Every player has a dot in the color of the player, which has the sign of the color blind mode too
    @Test
    void everyPlayerHasAColorDot() {
        assertEquals(3, iconsOf(results, ColorDot.class));
    }

    // RD02. Only the winner has a star
    @Test
    void onlyTheWinnerHasAStar() {
        assertEquals(1, iconsOf(results, LineIcon.class));
    }

    // RD03. The ranking of the next game takes the place of the one before it
    @Test
    void nextGameReplacesTheRanking() {
        results.showResults(DifficultyLevel.HARD, "00:15:00", List.of(new Player("Tom", PlayerColor.BLUE),
                new Player("Omer", PlayerColor.YELLOW)));
        assertEquals(2, iconsOf(results, ColorDot.class));
    }

    // RD04. The results stand inside a card
    @Test
    void resultsStandInACard() {
        assertEquals(1, partsOf(results, CardPanel.class).size());
    }

    // RD05. Every part of the rules has an icon of its own
    @Test
    void everyPartOfTheRulesHasAnIcon() {
        assertEquals(HowToPlayPanel.PARTS.length, iconsOf(new HowToPlayPanel(), LineIcon.class));
    }

    // RD06. The rules stand inside a card, with the switch of the look at the top of the screen
    @Test
    void rulesStandInACard() {
        HowToPlayPanel rules = new HowToPlayPanel();
        assertEquals(1, partsOf(rules, CardPanel.class).size());
        assertEquals(1, partsOf(rules, ThemeSwitch.class).size());
    }
}
