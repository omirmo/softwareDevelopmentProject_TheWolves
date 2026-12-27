package View;

import Model.AppSettings;
import Model.Language;
import Model.PlayerColor;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.Box;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Shape;
import java.io.File;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the colorblind mode, its colors, its shapes and the check box that turns it on.
 *
 * The tests read colors and shapes and use a settings file in a new folder, no window is opened.
 * How the board looks was checked by hand in the running game.
 * Every test method checks one thing only, and every test turns the mode off at the end.
 */
public class ColorblindTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    @AfterEach
    void colorblindOff() {
        BoardOptions.setColorblind(new AppSettings(null), false);
    }

    // CB01. Without the mode the pieces keep the colors of our prototype
    @Test
    void normalColorsWithoutTheMode() {
        assertEquals(new Color(46, 158, 79), ColorPalette.colorFor(PlayerColor.GREEN));
    }

    // CB02. With the mode the pieces get the colorblind shades
    @Test
    void colorblindColorsWithTheMode() {
        BoardOptions.setColorblind(new AppSettings(null), true);

        assertEquals(ColorPalette.colorblindColorFor(PlayerColor.GREEN), ColorPalette.colorFor(PlayerColor.GREEN));
    }

    // CB03. Every two colorblind shades are far apart, so no two players look alike
    @Test
    void colorblindShadesAreFarApart() {
        PlayerColor[] colors = PlayerColor.values();
        for (int first = 0; first < colors.length; first++) {
            for (int second = first + 1; second < colors.length; second++) {
                Color one = ColorPalette.colorblindColorFor(colors[first]);
                Color two = ColorPalette.colorblindColorFor(colors[second]);
                double distance = Math.sqrt(Math.pow(one.getRed() - two.getRed(), 2)
                        + Math.pow(one.getGreen() - two.getGreen(), 2) + Math.pow(one.getBlue() - two.getBlue(), 2));
                assertTrue(distance > 100, colors[first] + " and " + colors[second] + " are too close");
            }
        }
    }

    // CB04. Every color has its own shape
    @Test
    void everyColorHasItsOwnShape() {
        Set<ColorMarks.Mark> marks = EnumSet.noneOf(ColorMarks.Mark.class);
        for (PlayerColor color : PlayerColor.values()) {
            marks.add(ColorMarks.markFor(color));
        }

        assertEquals(PlayerColor.values().length, marks.size());
    }

    // CB05. Every shape is drawn around its middle point, so the number of the piece sits inside it
    @Test
    void shapeIsAroundItsMiddle() {
        for (PlayerColor color : PlayerColor.values()) {
            Shape shape = ColorMarks.shapeFor(color, 50, 50, 30);

            assertTrue(shape.contains(50, 50), color + " does not hold its middle");
        }
    }

    // CB06. A shape is about as wide as asked, never much bigger
    @Test
    void shapeKeepsItsSize() {
        for (PlayerColor color : PlayerColor.values()) {
            double width = ColorMarks.shapeFor(color, 50, 50, 30).getBounds2D().getWidth();

            assertTrue(width >= 25 && width <= 36, color + " is " + width + " wide");
        }
    }

    // CB07. The choice is saved and read again the next time the game starts
    @Test
    void choiceIsKeptAfterRestart() {
        File settingsFile = new File(testFolder, AppSettings.FILE_NAME);
        BoardOptions.setColorblind(new AppSettings(settingsFile), true);
        BoardOptions.setColorblind(new AppSettings(null), false);

        BoardOptions.load(new AppSettings(settingsFile));

        assertTrue(BoardOptions.isColorblind());
    }

    // CB08. A new player starts without the mode
    @Test
    void offWhenNothingWasSaved() {
        BoardOptions.load(new AppSettings(new File(testFolder, AppSettings.FILE_NAME)));

        assertFalse(BoardOptions.isColorblind());
    }

    // CB09. The check box of the Board tab turns the mode on and saves it
    @Test
    void checkBoxTurnsTheModeOn() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));
        BoardSettingsSection tab = new BoardSettingsSection(new FakeContext(settings));
        JCheckBox box = findCheckBox(tab);
        assertNotNull(box);

        box.doClick();

        assertTrue(BoardOptions.isColorblind());
        assertTrue(settings.getBoolean(BoardOptions.COLORBLIND, false));
    }

    // The first check box inside the tab, which is the colorblind one
    private static JCheckBox findCheckBox(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof JCheckBox) {
                return (JCheckBox) child;
            }
            if (child instanceof Container) {
                JCheckBox found = findCheckBox((Container) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // A settings window context without a real window, it only gives the settings file
    static class FakeContext implements SettingsContext {
        private final AppSettings settings;

        FakeContext(AppSettings settings) {
            this.settings = settings;
        }

        @Override
        public AppSettings getSettings() {
            return settings;
        }

        @Override
        public boolean isGameRunning() {
            return true;
        }

        @Override
        public void rebuildScreens() {
            throw new IllegalStateException("The board tab never makes the screens again.");
        }
    }

    // CB10. In Hebrew every choice of the Board tab starts on the right, like the rest of the window
    @Test
    void boardTabStartsOnTheRightInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        try {
            AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));
            assertLinesEndOnTheRight(new BoardSettingsSection(new FakeContext(settings)));
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }

    // Lays the tab out like the window does and checks that every line of its column ends at the
    // right edge, the place where a line starts in Hebrew and Arabic
    private static void assertLinesEndOnTheRight(JPanel tab) {
        tab.setSize(500, 400);
        tab.doLayout();
        Container column = (Container) tab.getComponent(0);
        column.doLayout();
        for (Component line : column.getComponents()) {
            if (!(line instanceof Box.Filler)) {
                assertEquals(column.getWidth(), line.getX() + line.getWidth());
            }
        }
    }
}
