package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the lines of the settings window of our design, SwitchRow and SettingsColumn.
 *
 * The tests paint into a picture in memory, no window is opened. Every test method checks one thing
 * only, and every test puts back the look that Java had before it.
 */
public class SettingsDesignTest {

    private LookAndFeel lookBefore;

    @BeforeEach
    void useOurLook() {
        lookBefore = UIManager.getLookAndFeel();
        Look.useDark(false);
    }

    @AfterEach
    void backToTheOldLook() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        UIManager.setLookAndFeel(lookBefore);
    }

    private static BufferedImage painted(SwitchRow row) {
        row.setSize(400, 30);
        BufferedImage picture = new BufferedImage(400, 30, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        row.paint(pen);
        pen.dispose();
        return picture;
    }

    // True when the blue of a switch that is on is found between these two columns of the picture
    private static boolean blueBetween(BufferedImage picture, int from, int to) {
        for (int x = from; x < to; x++) {
            if (picture.getRGB(x, 15) == Shade.ACCENT_TOP.get().getRGB()) {
                return true;
            }
        }
        return false;
    }

    // SD01. The switch stands at the end of the line, far from the name
    @Test
    void switchIsAtTheEnd() {
        BufferedImage picture = painted(new SwitchRow("Dark mode", true));
        assertTrue(blueBetween(picture, 358, 400));
        assertEquals(0, picture.getRGB(250, 15) >>> 24);
    }

    // SD02. In Hebrew and Arabic the end of the line is on the left
    @Test
    void switchIsOnTheLeftInHebrew() {
        SwitchRow row = new SwitchRow("Dark mode", true);
        row.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        assertTrue(blueBetween(painted(row), 0, 42));
    }

    // SD03. A wide line does not ask for more width than its name and its switch need
    @Test
    void wideLineStaysModest() {
        SwitchRow row = new SwitchRow("Dark mode", true);
        int before = row.getPreferredSize().width;
        row.setSize(900, 30);
        assertEquals(before, row.getPreferredSize().width);
        assertTrue(before < 200);
    }

    // SD04. The name of a list knows its list, so a screen reader can say it
    @Test
    void nameKnowsItsList() {
        SettingsColumn column = new SettingsColumn();
        JLabel name = SettingsColumn.newName("Text size");
        JLabel choice = new JLabel("list");
        choice.setForeground(Color.BLACK);
        column.addChoice(name, choice);
        assertEquals(choice, name.getLabelFor());
    }
}
