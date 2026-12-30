package View;

import Model.AppSettings;
import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the text size the player can choose in the Look tab, see TextSize and UiScale.
 *
 * Before every test there is a label with a font of size 10, the size of the text before it grows.
 * Every test method checks one thing only, and every test puts the normal text size back,
 * so the other test classes never see bigger text.
 * The class is public so the suite in the Model package can run it.
 */
public class TextSizeTest {

    private static final Font FIRST_FONT = new Font("Dialog", Font.PLAIN, 10);

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    private JLabel label;
    // A main window or a small window a test made, closed after the test
    private JFrame mainWindow;
    private JDialog smallWindow;

    @BeforeEach
    void createLabel() {
        label = new JLabel("Roll the dice");
        label.setFont(FIRST_FONT);
    }

    // The text size and the factor are shared, so every test leaves them back at 1
    @AfterEach
    void putNormalSizeBack() {
        TextSize.setCurrent(TextSize.NORMAL);
        UiScale.setTextFactor(1f);
        UiScale.setCurrentFactor(1f);
        if (mainWindow != null) {
            mainWindow.dispose();
        }
        if (smallWindow != null) {
            smallWindow.dispose();
        }
    }

    // TS01. The game starts with the normal text size, the number 1
    @Test
    void normalTextSizeAtTheStart() {
        assertEquals(1f, UiScale.getTextFactor());
    }

    // TS02. With a bigger text size a window of the design size gets that number as its factor
    @Test
    void biggerTextInTheDesignSize() {
        UiScale.setTextFactor(1.2f);

        assertEquals(1.2f, UiScale.factorFor(1200, 680), 0.001f);
    }

    // TS03. A window smaller than the design size also gets the bigger text
    @Test
    void biggerTextInASmallWindow() {
        UiScale.setTextFactor(1.2f);

        assertEquals(1.2f, UiScale.factorFor(900, 600), 0.001f);
    }

    // TS04. The text size multiplies the growth with the window, a double window gets twice the number
    @Test
    void biggerTextInADoubleWindow() {
        UiScale.setTextFactor(1.4f);

        assertEquals(2.8f, UiScale.factorFor(2400, 1360), 0.001f);
    }

    // TS05. With the biggest text in a very big window the factor still never passes 3
    @Test
    void factorStillNeverPassesThree() {
        UiScale.setTextFactor(1.4f);

        assertEquals(UiScale.MAX_FACTOR, UiScale.factorFor(4800, 2720));
    }

    // TS06. A text size below the normal size is refused
    @Test
    void smallerThanNormalIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> UiScale.setTextFactor(0.5f));
    }

    // TS07. Scaling the main window again after a new text size makes its text bigger right away
    @Test
    void mainWindowTextGrowsRightAway() {
        mainWindow = new JFrame();
        mainWindow.getContentPane().add(label);
        mainWindow.setSize(1200, 680);
        UiScale.setTextFactor(1.2f);

        UiScale.rescaleMainWindow(mainWindow);

        assertEquals(12f, label.getFont().getSize2D(), 0.01f);
    }

    // TS08. Scaling the main window again keeps its new factor for the small windows that open later
    @Test
    void mainWindowKeepsItsNewFactor() {
        mainWindow = new JFrame();
        mainWindow.setSize(1200, 680);
        UiScale.setTextFactor(1.4f);

        UiScale.rescaleMainWindow(mainWindow);

        assertEquals(1.4f, UiScale.getCurrentFactor(), 0.001f);
    }

    // TS09. A small window that is open, like the settings window, grows with the factor of the main window
    @Test
    void smallWindowTextGrowsRightAway() {
        smallWindow = new JDialog();
        smallWindow.getContentPane().add(label);
        UiScale.setCurrentFactor(1.5f);

        UiScale.rescaleSmallWindow(smallWindow);

        assertEquals(15f, label.getFont().getSize2D(), 0.01f);
    }

    // TS10. Choosing a bigger text twice does not make the text grow two times
    @Test
    void sameTextSizeTwiceDoesNotGrowTwice() {
        mainWindow = new JFrame();
        mainWindow.getContentPane().add(label);
        mainWindow.setSize(1200, 680);
        UiScale.setTextFactor(1.2f);

        UiScale.rescaleMainWindow(mainWindow);
        UiScale.rescaleMainWindow(mainWindow);

        assertEquals(12f, label.getFont().getSize2D(), 0.01f);
    }

    // TS11. The Look tab offers three sizes, from the normal one to the biggest
    @Test
    void threeSizesInOrder() {
        assertEquals(List.of(TextSize.NORMAL, TextSize.LARGE, TextSize.LARGEST), List.of(TextSize.values()));
    }

    // TS12. The normal size keeps the text as big as it always was
    @Test
    void normalSizeKeepsTheText() {
        assertEquals(1f, TextSize.NORMAL.getFactor());
    }

    // TS13. The biggest size still fits the game screen at the design size, the messages keep two lines
    @Test
    void biggestSizeStillFits() {
        assertEquals(1.3f, TextSize.LARGEST.getFactor());
    }

    // TS14. A saved short name gives back its size
    @Test
    void shortNameGivesItsSize() {
        assertEquals(TextSize.LARGE, TextSize.fromCode("large"));
    }

    // TS15. An unknown short name, for example from a changed file, gives the normal size
    @Test
    void unknownNameGivesNormal() {
        assertEquals(TextSize.NORMAL, TextSize.fromCode("huge"));
    }

    // TS16. A game that never saved a text size starts with the normal size
    @Test
    void nothingSavedGivesNormal() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));

        assertEquals(TextSize.NORMAL, TextSize.saved(settings));
    }

    // TS17. A saved text size is read back the next time the game starts
    @Test
    void savedSizeComesBack() {
        new AppSettings(new File(testFolder, AppSettings.FILE_NAME)).set(TextSize.SETTING, "largest");

        assertEquals(TextSize.LARGEST, TextSize.saved(new AppSettings(new File(testFolder, AppSettings.FILE_NAME))));
    }

    // TS18. Using a text size gives its number to UiScale
    @Test
    void usingASizeGivesItsNumber() {
        TextSize.setCurrent(TextSize.LARGE);

        assertEquals(1.15f, UiScale.getTextFactor());
    }

    // TS19. Using no text size is refused
    @Test
    void noSizeIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> TextSize.setCurrent(null));
    }

    // TS20. The sizes are called small, medium and large, in Hebrew too
    @Test
    void sizeNamesInHebrew() {
        Texts.setLanguage(Language.HEBREW);
        try {
            assertEquals("קטן", TextSize.NORMAL.toString());
            assertEquals("בינוני", TextSize.LARGE.toString());
            assertEquals("גדול", TextSize.LARGEST.toString());
        } finally {
            Texts.setLanguage(Language.ENGLISH);
        }
    }

    // TS21. Choosing a text size in the Look tab saves it for the next game
    @Test
    void choosingASizeSavesIt() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));

        LookSettingsSection.chooseTextSize(new LookTest.FakeSettingsContext(settings), TextSize.LARGE);

        assertEquals(TextSize.LARGE, TextSize.saved(new AppSettings(new File(testFolder, AppSettings.FILE_NAME))));
    }

    // TS22. Choosing a text size in the Look tab uses it right away
    @Test
    void choosingASizeUsesIt() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));

        LookSettingsSection.chooseTextSize(new LookTest.FakeSettingsContext(settings), TextSize.LARGEST);

        assertEquals(TextSize.LARGEST, TextSize.current());
    }

    // TS23. A new text size does not make the screens again, so it can change during a game
    @Test
    void choosingASizeKeepsTheScreens() {
        LookTest.FakeSettingsContext context =
                new LookTest.FakeSettingsContext(new AppSettings(new File(testFolder, AppSettings.FILE_NAME)));

        LookSettingsSection.chooseTextSize(context, TextSize.LARGE);

        assertEquals(0, context.rebuildCount);
    }

    // TS24. The start of the game uses the saved text size before any screen is made
    @Test
    void startUsesTheSavedSize() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));
        settings.set(TextSize.SETTING, "largest");

        LookSettingsSection.applySaved(settings);

        assertEquals(1.3f, UiScale.getTextFactor());
    }

    // TS25. The Look tab shows the text size used now in its text size box
    @Test
    void lookTabShowsTheSizeUsedNow() {
        TextSize.setCurrent(TextSize.LARGE);
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));

        LookSettingsSection tab = new LookSettingsSection(new LookTest.FakeSettingsContext(settings));

        assertEquals(TextSize.LARGE, findTextSizeBox(tab).getSelectedItem());
    }

    // Looks through the tab for the box that lists the text sizes
    private static JComboBox<?> findTextSizeBox(Container container) {
        for (Component inside : container.getComponents()) {
            if (inside instanceof JComboBox && ((JComboBox<?>) inside).getItemAt(0) instanceof TextSize) {
                return (JComboBox<?>) inside;
            }
            if (inside instanceof Container) {
                JComboBox<?> found = findTextSizeBox((Container) inside);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
