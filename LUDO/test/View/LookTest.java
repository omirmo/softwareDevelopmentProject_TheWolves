package View;

import Model.AppSettings;
import Model.Language;
import Model.PlayerColor;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of Look, the light and the dark colors of the game.
 *
 * Besides the colors themselves, the tests check that text and pieces stay easy to see in both
 * looks, with the contrast ratio of the accessibility guide WCAG. How the dark screens look was
 * checked by hand. Every test method checks one thing only, and every test puts the light colors
 * and the look of Java back, so the other test classes never see the dark look.
 */
public class LookTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    // The look of Java before the test
    private LookAndFeel lookBefore;

    @BeforeEach
    void rememberLook() {
        lookBefore = UIManager.getLookAndFeel();
    }

    @AfterEach
    void backToLight() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        MetalLookAndFeel.setCurrentTheme(new OceanTheme());
        UIManager.put("swing.boldMetal", null);
        UIManager.setLookAndFeel(lookBefore);
    }

    // How bright a color looks to the eye, from 0 for black to 1 for white, as WCAG counts it
    private static double brightness(Color color) {
        return 0.2126 * channel(color.getRed()) + 0.7152 * channel(color.getGreen()) + 0.0722 * channel(color.getBlue());
    }

    private static double channel(int value) {
        double part = value / 255.0;
        return part <= 0.03928 ? part / 12.92 : Math.pow((part + 0.055) / 1.055, 2.4);
    }

    // The contrast ratio of WCAG, from 1 for the same color to 21 for black on white
    private static double contrast(Color first, Color second) {
        double lighter = Math.max(brightness(first), brightness(second));
        double darker = Math.min(brightness(first), brightness(second));
        return (lighter + 0.05) / (darker + 0.05);
    }

    // LK01. The board of the light look stands on the color of the cards of our design
    @Test
    void lightBoardHasTheColorOfTheCards() {
        assertEquals(Shade.CARD.get(false), Look.LIGHT.getBoardBackground());
        assertEquals(Shade.CARD.get(true), Look.DARK.getBoardBackground());
    }

    // LK02. The game starts in the light look
    @Test
    void lightLookAtTheStart() {
        assertSame(Look.LIGHT, Look.colors());
    }

    // LK03. After choosing dark, the board asks the dark colors
    @Test
    void darkColorsAfterChoosingDark() {
        Look.setDarkColors(true);

        assertTrue(Look.isDark());
        assertSame(Look.DARK, Look.colors());
    }

    // LK04. Text on the dark screens is very easy to read, at least the ratio 7 of WCAG level AAA
    @Test
    void darkTextIsEasyToRead() {
        assertTrue(contrast(Look.DARK.getText(), Look.DARK.getPanel()) >= 7);
    }

    // LK05. Every player color stands out on the dark area around the board, at least the ratio 3 of WCAG for shapes
    @Test
    void playerColorsStandOutOnDark() {
        for (PlayerColor color : PlayerColor.values()) {
            assertTrue(contrast(ColorPalette.colorFor(color), Look.DARK.getBoardBackground()) >= 3, color.name());
        }
    }

    // LK06. The ring around a piece that may move is very easy to see on the squares of both looks
    @Test
    void ringShowsOnTheSquares() {
        assertTrue(contrast(Look.LIGHT.getRing(), Look.LIGHT.getSquare()) >= 7);
        assertTrue(contrast(Look.DARK.getRing(), Look.DARK.getSquare()) >= 7);
    }

    // LK07. The star of a safe square is easy to see on a dark square
    @Test
    void starShowsOnDarkSquare() {
        assertTrue(contrast(Look.DARK.getSymbol(), Look.DARK.getSquare()) >= 3);
    }

    // LK08. A game that never saved the choice starts in the light look
    @Test
    void noSavedChoiceGivesLight() {
        assertFalse(Look.isDarkSaved(new AppSettings(new File(testFolder, "settings.properties"))));
    }

    // LK09. Choosing dark in the Look tab saves it and uses it at once, without making the screens again,
    // so a running game goes on
    @Test
    void choosingDarkSavesAndIsUsedAtOnce() {
        AppSettings settings = new AppSettings(new File(testFolder, "settings.properties"));
        FakeSettingsContext context = new FakeSettingsContext(settings);

        LookSettingsSection.chooseDark(context, true);

        assertTrue(Look.isDarkSaved(new AppSettings(new File(testFolder, "settings.properties"))));
        assertTrue(Look.isDark());
        assertEquals(0, context.rebuildCount);
    }

    // LK10. The dark theme of Metal fills text fields with a dark blue and writes in a light color
    @Test
    void darkThemeOfMetal() {
        Look.DarkTheme theme = new Look.DarkTheme();

        assertTrue(contrast(theme.getUserTextColor(), theme.getWindowBackground()) >= 7);
    }

    // LK11. The text color of each look, used also for the game over text, is easy to read on its own screens
    @Test
    void textOfEveryLookIsEasyToRead() {
        assertTrue(contrast(Look.LIGHT.getText(), Look.LIGHT.getPanel()) >= 7);
        Look.setDarkColors(true);
        assertTrue(contrast(Look.colors().getText(), Look.colors().getPanel()) >= 7);
    }

    /**
     * A settings context without windows. It only counts how often the screens were asked to be made again.
     */
    static class FakeSettingsContext implements SettingsContext {
        private final AppSettings settings;
        int rebuildCount = 0;

        FakeSettingsContext(AppSettings settings) {
            this.settings = settings;
        }

        @Override
        public AppSettings getSettings() {
            return settings;
        }

        @Override
        public boolean isGameRunning() {
            return false;
        }

        @Override
        public void rebuildScreens() {
            rebuildCount++;
        }
    }

    // LK12. In Hebrew every row of the Look tab starts on the right, like the rest of the window
    @Test
    void lookTabStartsOnTheRightInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        try {
            AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));
            assertLinesEndOnTheRight(new LookSettingsSection(new FakeSettingsContext(settings)));
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }

    // LK13. Text, notes and red words are easy to read on the cards and in the boxes of both looks
    @Test
    void wordsReadOnCardsAndBoxes() {
        for (boolean dark : new boolean[] {false, true}) {
            for (Shade words : new Shade[] {Shade.TEXT, Shade.MUTED, Shade.DANGER, Shade.ACCENT_TEXT, Shade.GOLD}) {
                assertTrue(contrast(words.get(dark), Shade.CARD.get(dark)) >= 4.5, words + " on a card, dark " + dark);
                assertTrue(contrast(words.get(dark), Shade.FIELD.get(dark)) >= 4.5, words + " in a box, dark " + dark);
            }
        }
    }

    // LK14. White words are easy to read on the blue of a chosen button, at its lighter top too
    @Test
    void whiteReadsOnTheBlueButton() {
        assertTrue(contrast(Color.WHITE, Shade.ACCENT_TOP.get(false)) >= 4.5);
        assertTrue(contrast(Color.WHITE, Shade.ACCENT_BOTTOM.get(false)) >= 4.5);
    }

    // LK15. The text is easy to read on the row of the player whose turn it is and on a chosen row
    @Test
    void textReadsOnMarkedRows() {
        for (boolean dark : new boolean[] {false, true}) {
            assertTrue(contrast(Shade.TEXT.get(dark), Shade.TURN_ROW.get(dark)) >= 4.5);
            assertTrue(contrast(Shade.TEXT.get(dark), Shade.CHOSEN_ROW.get(dark)) >= 4.5);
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
