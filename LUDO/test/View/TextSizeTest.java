package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import java.awt.Font;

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
}
