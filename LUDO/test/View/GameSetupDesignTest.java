package View;

import Model.DifficultyLevel;
import Model.Language;
import Model.PlayerColor;
import Model.Texts;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the game setup screen of our design and of SegmentedChoice, its row of buttons
 * from which one is chosen.
 *
 * No window is opened. Every test method checks one thing only.
 */
public class GameSetupDesignTest {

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

    private static void choose(Container screen, String text) {
        for (JToggleButton button : partsOf(screen, JToggleButton.class)) {
            if (button.getText().equals(text)) {
                button.doClick();
            }
        }
    }

    // SG01. The first value is chosen at the start, and a click chooses another one
    @Test
    void clickChoosesAValue() {
        SegmentedChoice<Integer> choice = new SegmentedChoice<>(List.of(2, 3, 4));
        assertEquals(2, choice.getSelected());
        choose(choice, "4");
        assertEquals(4, choice.getSelected());
    }

    // SG02. Only one button is chosen at a time
    @Test
    void onlyOneButtonIsChosen() {
        SegmentedChoice<Integer> choice = new SegmentedChoice<>(List.of(2, 3, 4));
        choose(choice, "3");
        choose(choice, "4");
        assertEquals(1, partsOf(choice, JToggleButton.class).stream().filter(JToggleButton::isSelected).count());
    }

    // SG03. The listener hears every choice of the player
    @Test
    void listenerHearsTheChoice() {
        SegmentedChoice<Integer> choice = new SegmentedChoice<>(List.of(2, 3, 4));
        int[] calls = {0};
        choice.addChoiceListener(() -> calls[0]++);
        choose(choice, "3");
        assertEquals(1, calls[0]);
    }

    // SG04. A choice without values makes no sense
    @Test
    void choiceNeedsValues() {
        assertThrows(IllegalArgumentException.class, () -> new SegmentedChoice<>(List.of()));
    }

    // SG05. The screen starts with two players on the Easy level, like before
    @Test
    void screenStartsWithTwoPlayersOnEasy() {
        GameSetupPanel setup = new GameSetupPanel();
        assertEquals(2, setup.getSelectedPlayerCount());
        assertEquals(DifficultyLevel.EASY, setup.getSelectedDifficultyLevel());
    }

    // SG06. The chosen level is the level the game gets
    @Test
    void chosenLevelIsUsed() {
        GameSetupPanel setup = new GameSetupPanel();
        choose(setup, DifficultyLevel.HARD.toString());
        assertEquals(DifficultyLevel.HARD, setup.getSelectedDifficultyLevel());
    }

    // SG07. Only the rows of the players who play can be filled in
    @Test
    void onlyTheUsedRowsAreOpen() {
        GameSetupPanel setup = new GameSetupPanel();
        choose(setup, "3");
        List<JTextField> fields = partsOf(setup, JTextField.class);
        assertTrue(fields.get(2).isEnabled());
        assertFalse(fields.get(3).isEnabled());
    }

    // SG08. Every color of the list has a dot in this color
    @Test
    void colorsHaveADot() {
        GameSetupPanel setup = new GameSetupPanel();
        for (JComboBox<?> box : partsOf(setup, JComboBox.class)) {
            if (box.getItemAt(0) instanceof PlayerColor) {
                @SuppressWarnings("unchecked")
                JComboBox<PlayerColor> colors = (JComboBox<PlayerColor>) box;
                JLabel line = (JLabel) colors.getRenderer().getListCellRendererComponent(
                        new JList<>(), PlayerColor.BLUE, 0, false, false);
                assertTrue(line.getIcon() instanceof ColorDot);
                return;
            }
        }
        throw new AssertionError("The screen has no list of colors.");
    }

    // The place of a part inside the screen, after every panel placed its parts
    private static Rectangle placeOf(GameSetupPanel setup, Component part) {
        return SwingUtilities.convertRectangle(part.getParent(), part.getBounds(), setup);
    }

    private static GameSetupPanel screenOfSize(int width, int height) {
        GameSetupPanel setup = new GameSetupPanel();
        setup.setSize(width, height);
        // Some panels know their size only after the panels around them, so the layout runs two times
        layOut(setup);
        layOut(setup);
        return setup;
    }

    // Without a window nobody asks the panels to place their parts, so the test does it
    private static void layOut(Container container) {
        container.doLayout();
        for (Component part : container.getComponents()) {
            if (part instanceof Container) {
                layOut((Container) part);
            }
        }
    }

    private static JButton startButton(GameSetupPanel setup) {
        for (JButton button : partsOf(setup, JButton.class)) {
            if (Texts.get("setup.start").equals(button.getText())) {
                return button;
            }
        }
        throw new AssertionError("The screen has no Start button.");
    }

    // SG09. In the smallest window, 900 by 600 and about 884 by 561 without its frame, the Start button is in sight
    @Test
    void startButtonIsInSightInTheSmallestWindow() {
        GameSetupPanel setup = screenOfSize(884, 561);
        assertTrue(new Rectangle(0, 0, 884, 561).contains(placeOf(setup, startButton(setup))));
    }

    // SG10. In the window the game starts with, about 1184 by 641 without its frame, nothing has to scroll
    @Test
    void nothingScrollsInTheStartWindow() {
        GameSetupPanel setup = screenOfSize(1184, 641);
        JScrollPane scroller = partsOf(setup, JScrollPane.class).get(0);
        Dimension needed = scroller.getViewport().getView().getPreferredSize();
        assertTrue(scroller.getViewport().getHeight() >= needed.height, needed + " in " + scroller.getViewport().getSize());
        assertTrue(scroller.getViewport().getWidth() >= needed.width);
    }

    // SG11. The avatars of the list are big, and they fit in the row
    @Test
    void avatarsAreBig() {
        GameSetupPanel setup = screenOfSize(1184, 641);
        assertTrue(Avatars.CHOICE_SIZE >= 44);
        for (JComboBox<?> box : partsOf(setup, JComboBox.class)) {
            assertTrue(box.getHeight() >= Avatars.CHOICE_SIZE + 6);
        }
    }

    // SG12. The mouse on every level explains it, with the numbers of the real board
    @Test
    void levelsAreExplained() {
        GameSetupPanel setup = new GameSetupPanel();
        for (DifficultyLevel level : DifficultyLevel.values()) {
            for (JToggleButton button : partsOf(setup, JToggleButton.class)) {
                if (button.getText().equals(level.toString())) {
                    assertTrue(button.getToolTipText().contains(GameSetupPanel.helpFor(level)));
                }
            }
        }
        assertTrue(GameSetupPanel.helpFor(DifficultyLevel.HARD)
                .contains(String.valueOf(DifficultyLevel.HARD.getQuestionTileCount())));
    }

    // SG13. The fault from a full screen window in Hebrew. The window was first small and then big, and the
    // card has to stand in the middle and not at the side.
    @Test
    void cardStandsInTheMiddleInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        try {
            GameSetupPanel setup = new GameSetupPanel();
            TextDirection.applyTo(setup);
            for (int width : new int[] {700, 1900}) {
                setup.setSize(width, 960);
                layOut(setup);
                layOut(setup);
            }
            Rectangle card = placeOf(setup, partsOf(setup, CardPanel.class).get(0));
            assertEquals(setup.getWidth() / 2.0, card.getCenterX(), 2);
            Rectangle rows = placeOf(setup, partsOf(setup, JScrollPane.class).get(0).getViewport().getView());
            assertEquals(setup.getWidth() / 2.0, rows.getCenterX(), 12);
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }
}
