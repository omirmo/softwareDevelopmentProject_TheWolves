package View;

import Model.AppSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of Backdrop and BackdropPanel, the backgrounds behind the screens.
 *
 * The tests paint every background into a picture in memory and check that text stays easy to
 * read on it, no window is opened. How the backgrounds look on the screens was checked by hand.
 * Every test method checks one thing only, and every test puts the plain background back.
 */
public class BackdropTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    @AfterEach
    void backToPlain() {
        Backdrop.setCurrent(Backdrop.PLAIN);
    }

    // Paints a background into a picture of 600 by 400 pixels
    private static BufferedImage painted(Backdrop backdrop, boolean dark) {
        BufferedImage picture = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D pen = picture.createGraphics();
        backdrop.paint(pen, 600, 400, dark);
        pen.dispose();
        return picture;
    }

    // How bright a color looks to the eye, from 0 for black to 1 for white, as WCAG counts it
    private static double brightness(int rgb) {
        Color color = new Color(rgb);
        return 0.2126 * channel(color.getRed()) + 0.7152 * channel(color.getGreen()) + 0.0722 * channel(color.getBlue());
    }

    private static double channel(int value) {
        double part = value / 255.0;
        return part <= 0.03928 ? part / 12.92 : Math.pow((part + 0.055) / 1.055, 2.4);
    }

    // The contrast ratio of WCAG between two brightness values, from 1 for the same to 21 for black on white
    private static double contrast(double first, double second) {
        return (Math.max(first, second) + 0.05) / (Math.min(first, second) + 0.05);
    }

    // The contrast ratio between a text color and the background as the eye sees it, its average brightness
    private static double averageContrast(BufferedImage picture, Color text) {
        double sum = 0;
        int count = 0;
        for (int y = 0; y < picture.getHeight(); y += 3) {
            for (int x = 0; x < picture.getWidth(); x += 3) {
                sum += brightness(picture.getRGB(x, y));
                count++;
            }
        }
        return contrast(sum / count, brightness(text.getRGB()));
    }

    // The part of the picture, from 0 to 1, where the text would be harder to read than the ratio 4.5 of WCAG.
    // Small stars and grain lines may be there, but only on a tiny part of the picture.
    private static double hardToReadPart(BufferedImage picture, Color text) {
        double textBrightness = brightness(text.getRGB());
        int hard = 0;
        int count = 0;
        for (int y = 0; y < picture.getHeight(); y += 3) {
            for (int x = 0; x < picture.getWidth(); x += 3) {
                if (contrast(brightness(picture.getRGB(x, y)), textBrightness) < 4.5) {
                    hard++;
                }
                count++;
            }
        }
        return hard / (double) count;
    }

    // BG01. The player can choose between four backgrounds
    @Test
    void fourBackgrounds() {
        assertEquals(4, Backdrop.values().length);
    }

    // BG02. The game starts with the plain background
    @Test
    void plainAtTheStart() {
        assertEquals(Backdrop.PLAIN, Backdrop.current());
    }

    // BG03. A saved short name gives its background, and an unknown name gives the plain background
    @Test
    void savedNameGivesBackground() {
        assertEquals(Backdrop.SEA, Backdrop.fromCode("sea"));
        assertEquals(Backdrop.PLAIN, Backdrop.fromCode("lava"));
    }

    // BG04. Black text is very easy to read on every light background, at least the ratio 7 of WCAG
    @Test
    void blackTextReadsOnLightBackgrounds() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(averageContrast(painted(backdrop, false), Color.BLACK) >= 7, backdrop.name());
        }
    }

    // BG05. The light text of the dark look is very easy to read on every dark background
    @Test
    void lightTextReadsOnDarkBackgrounds() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(averageContrast(painted(backdrop, true), Look.DARK.getText()) >= 7, backdrop.name());
        }
    }

    // BG06. Choosing a background in the Look tab saves it and uses it right away
    @Test
    void choosingBackgroundSavesIt() {
        AppSettings settings = new AppSettings(new File(testFolder, "settings.properties"));

        LookSettingsSection.chooseBackground(new LookTest.FakeSettingsContext(settings), Backdrop.WOOD);

        assertEquals(Backdrop.WOOD, Backdrop.current());
        assertEquals(Backdrop.WOOD, Backdrop.saved(new AppSettings(new File(testFolder, "settings.properties"))));
    }

    // BG07. With a background the panels inside become see through, but a label keeps its own setting
    @Test
    void panelsBecomeSeeThrough() {
        JPanel screen = new JPanel();
        JPanel row = new JPanel();
        JLabel label = new JLabel("text");
        label.setOpaque(true);
        row.add(label);
        screen.add(row);

        BackdropPanel.setPanelsSeeThrough(screen, true);

        assertFalse(row.isOpaque());
        assertTrue(label.isOpaque());
    }

    // BG08. Back to the plain background, the panels paint themselves again
    @Test
    void plainPaintsPanelsAgain() {
        JPanel screen = new JPanel();
        JPanel row = new JPanel();
        screen.add(row);
        BackdropPanel.setPanelsSeeThrough(screen, true);

        BackdropPanel.setPanelsSeeThrough(screen, false);

        assertTrue(row.isOpaque());
    }

    // BG09. Stars and grain lines that make text harder to read cover at most two parts in a hundred
    @Test
    void decorationsStaySmall() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(hardToReadPart(painted(backdrop, false), Color.BLACK) <= 0.02, backdrop.name() + " light");
            assertTrue(hardToReadPart(painted(backdrop, true), Look.DARK.getText()) <= 0.02, backdrop.name() + " dark");
        }
    }

    // BG10. The main window holds its screens in the panel that paints the background, and the
    // background the player chose is really seen behind a screen
    @Test
    void mainWindowPaintsTheChosenBackground() {
        BackdropPanel holder = MainWindow.newScreenHolder(new CardLayout());
        holder.add(new JPanel(), "screen");
        holder.setSize(600, 400);
        holder.doLayout();
        Backdrop.setCurrent(Backdrop.SEA);
        BufferedImage picture = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D pen = picture.createGraphics();
        holder.paint(pen);
        pen.dispose();

        assertEquals(painted(Backdrop.SEA, false).getRGB(300, 380), picture.getRGB(300, 380));
    }
}