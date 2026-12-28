package View;

import Model.AppSettings;
import Model.PlayerColor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of CardPanel, ScreenHeader, ShadeLabel and ThemeSwitch, the parts from which the
 * screens of our design are made.
 *
 * The tests paint into a picture in memory, no window is opened. Every test method checks one thing
 * only, and every test puts back the look that Java had before it.
 */
public class CardsTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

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

    private static BufferedImage painted(JComponent component, int width, int height) {
        component.setSize(width, height);
        BufferedImage picture = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        component.paint(pen);
        pen.dispose();
        return picture;
    }

    private static boolean contains(Container container, Class<?> kind) {
        for (Component part : container.getComponents()) {
            if (kind.isInstance(part) || part instanceof Container && contains((Container) part, kind)) {
                return true;
            }
        }
        return false;
    }

    // CP01. The middle of a card has the color of the cards and its corner is clear
    @Test
    void cardHasRoundCorners() {
        BufferedImage card = painted(new CardPanel(new BorderLayout(), 20), 300, 200);

        assertEquals(Shade.CARD.get().getRGB(), card.getRGB(150, 100));
        assertTrue(card.getRGB(0, 0) >>> 24 < 20);
    }

    // CP02. A card changes its color with the look at once
    @Test
    void cardFollowsTheLook() {
        CardPanel card = new CardPanel(new BorderLayout(), 20);
        Look.setDarkColors(true);

        assertEquals(Shade.CARD.get(true).getRGB(), painted(card, 300, 200).getRGB(150, 100));
    }

    // CP03. The background never makes a card see through, because the text on it must stay easy to read
    @Test
    void cardStaysOnABackground() {
        CardPanel holder = new CardPanel(new BorderLayout(), 0);
        CardPanel card = new CardPanel(new BorderLayout(), 20);
        holder.add(card);
        BackdropPanel.setPanelsSeeThrough(holder, true);

        assertEquals(Shade.CARD.get().getRGB(), painted(card, 300, 200).getRGB(150, 100));
    }

    // CP04. The header of a screen has the logo, the title and the switch between light and dark
    @Test
    void headerHasLogoTitleAndSwitch() {
        ScreenHeader header = new ScreenHeader("Game setup", new JLabel("extra"));

        assertTrue(contains(header, BrandMark.class));
        assertTrue(contains(header, JLabel.class));
        assertTrue(contains(header, ThemeSwitch.class));
    }

    // CP05. The switch changes to dark and saves it, and the next click changes back to light
    @Test
    void switchChangesAndSavesTheLook() {
        AppSettings settings = new AppSettings(new File(testFolder, AppSettings.FILE_NAME));

        ThemeSwitch.changeLook(settings);
        assertTrue(Look.isDark());
        assertTrue(Look.isDarkSaved(settings));
        ThemeSwitch.changeLook(settings);
        assertFalse(Look.isDark());
        assertFalse(Look.isDarkSaved(settings));
    }

    // CP06. The switch looks different in the two looks and its tool tip says what a click does
    @Test
    void switchShowsTheLook() {
        ThemeSwitch themeSwitch = new ThemeSwitch();
        int light = painted(themeSwitch, 86, 40).getRGB(8, 20);
        String lightTip = themeSwitch.getToolTipText();
        Look.setDarkColors(true);

        assertEquals(Shade.SUN.get().getRGB(), light);
        assertNotEquals(light, painted(themeSwitch, 86, 40).getRGB(8, 20));
        assertNotEquals(lightTip, themeSwitch.getToolTipText());
    }

    // CP07. A label with a color of the design follows the look at once
    @Test
    void shadeLabelFollowsTheLook() {
        ShadeLabel label = new ShadeLabel("note", Shade.MUTED);
        Look.setDarkColors(true);

        assertEquals(Shade.MUTED.get(true), label.getForeground());
    }

    // CP08. A long note goes on in the next line, so it gets higher and never wider
    @Test
    void longNoteGoesOnInTheNextLine() {
        NoteText shortNote = new NoteText("word", Shade.MUTED, 200);
        NoteText longNote = new NoteText("word ".repeat(60), Shade.MUTED, 200);

        assertEquals(shortNote.getPreferredSize().width, longNote.getPreferredSize().width);
        assertTrue(longNote.getPreferredSize().height >= 3 * shortNote.getPreferredSize().height);
    }

    // CP09. The dot of a color has the color of the pieces, and it is pale in a row that is not used
    @Test
    void dotHasTheColorOfThePlayer() {
        BufferedImage picture = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        JLabel row = new JLabel();
        new ColorDot(PlayerColor.RED, 20).paintIcon(row, pen, 0, 0);
        assertEquals(ColorPalette.colorFor(PlayerColor.RED).getRGB(), picture.getRGB(10, 10));

        BufferedImage pale = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        pen = pale.createGraphics();
        row.setEnabled(false);
        new ColorDot(PlayerColor.RED, 20).paintIcon(row, pen, 0, 0);
        pen.dispose();
        assertEquals(110, pale.getRGB(10, 10) >>> 24);
    }

    // CP10. The dots under the letters of the last line of an Arabic note are not cut
    @Test
    void lastLineOfAnArabicNoteIsWhole() {
        NoteText note = new NoteText("\u0641\u064A", Shade.TEXT, 200);
        note.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        note.setFont(note.getFont().deriveFont(15f));
        int height = note.getPreferredSize().height;
        note.setSize(200, height);
        int seen = paintedPixels(note);
        // The same note in a much higher place shows everything it has
        note.setSize(200, height + 40);

        assertEquals(paintedPixels(note), seen);
    }

    // How many pixels of a picture the component paints
    private static int paintedPixels(JComponent component) {
        BufferedImage picture = new BufferedImage(component.getWidth(), component.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        component.paint(pen);
        pen.dispose();
        int count = 0;
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                count += picture.getRGB(x, y) >>> 24 == 0 ? 0 : 1;
            }
        }
        return count;
    }
}