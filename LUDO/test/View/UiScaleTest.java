package View;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of UiScale, the class that makes the screens grow with the window.
 *
 * Before every test there is a new label with a font of size 12 inside two panels,
 * the same way the labels of our screens sit inside panels.
 * Every test method checks one thing only.
 * The class is public so the suite in the Model package can run it.
 */
public class UiScaleTest {

    private static final Font FIRST_FONT = new Font("Dialog", Font.PLAIN, 12);

    private JPanel outerPanel;
    private JPanel innerPanel;
    private JLabel label;

    @BeforeEach
    void createLabelInsidePanels() {
        label = new JLabel("Roll the dice");
        label.setFont(FIRST_FONT);
        innerPanel = new JPanel();
        innerPanel.add(label);
        outerPanel = new JPanel();
        outerPanel.add(innerPanel);
    }

    // UI01. A window of the design size has the factor 1
    @Test
    void designSizeHasFactorOne() {
        assertEquals(1f, UiScale.factorFor(1200, 680));
    }

    // UI02. A window smaller than the design size also has the factor 1, so its text never gets smaller
    @Test
    void smallWindowIsNotMadeSmaller() {
        assertEquals(1f, UiScale.factorFor(600, 340));
    }

    // UI03. A window twice as wide and twice as high has the factor 2
    @Test
    void doubleWindowHasFactorTwo() {
        assertEquals(2f, UiScale.factorFor(2400, 1360));
    }

    // UI04. A wide but low window is decided by its height, so the screens do not overflow
    @Test
    void wideLowWindowIsDecidedByHeight() {
        assertEquals(1f, UiScale.factorFor(3600, 680));
    }

    // UI05. A very big window never has a factor above 3
    @Test
    void factorNeverPassesThree() {
        assertEquals(3f, UiScale.factorFor(10000, 10000));
    }

    // UI06. A 4K screen is twice a Full HD screen
    @Test
    void fourKScreenHasFactorTwo() {
        assertEquals(2f, UiScale.screenFactor(3840, 2160));
    }

    // UI07. On a Full HD screen the window starts with the design size
    @Test
    void fullHdStartsWithDesignSize() {
        assertEquals(new Dimension(1200, 680), UiScale.startSize(1920, 1080));
    }

    // UI08. On a 4K screen the window starts twice as big, so it looks the same as on Full HD
    @Test
    void fourKStartsTwiceAsBig() {
        assertEquals(new Dimension(2400, 1360), UiScale.startSize(3840, 2160));
    }

    // UI09. On a small screen the window starts at nine tenths of the screen and not bigger
    @Test
    void smallScreenStartsInsideTheScreen() {
        assertEquals(new Dimension(921, 540), UiScale.startSize(1024, 600));
    }
}
