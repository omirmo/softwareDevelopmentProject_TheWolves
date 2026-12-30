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
 * Every test method checks one thing only, and every test puts the first background back.
 */
public class BackdropTest {

    // JUnit creates this folder before every test and deletes it after the test
    @TempDir
    File testFolder;

    @AfterEach
    void backToTheFirst() {
        Backdrop.setCurrent(Backdrop.FIRST);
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

    // BG01. The player can choose between the six backgrounds of our design
    @Test
    void sixBackgrounds() {
        assertEquals(6, Backdrop.values().length);
    }

    // BG02. The game starts with the game pieces, the background of our design
    @Test
    void gamePiecesAtTheStart() {
        assertEquals(Backdrop.WOOD, Backdrop.current());
    }

    // BG03. A saved short name gives its background, and an unknown name gives the first background
    @Test
    void savedNameGivesBackground() {
        assertEquals(Backdrop.SEA, Backdrop.fromCode("sea"));
        assertEquals(Backdrop.FIRST, Backdrop.fromCode("lava"));
    }

    // BG04. The titles of the screens stand on the upper part of the picture. The dark text of the light
    // look is easy to read there on every light background, at least the ratio 4.5 of WCAG
    @Test
    void titlesReadOnLightBackgrounds() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(averageContrast(titlePart(backdrop, false), Look.LIGHT.getText()) >= 4.5, backdrop.name());
        }
    }

    // BG05. The light text of the dark look is easy to read there on every dark background
    @Test
    void titlesReadOnDarkBackgrounds() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(averageContrast(titlePart(backdrop, true), Look.DARK.getText()) >= 4.5, backdrop.name());
        }
    }

    // The part of the painted background behind the title of a screen
    private static BufferedImage titlePart(Backdrop backdrop, boolean dark) {
        return painted(backdrop, dark).getSubimage(0, 0, 600, 60);
    }

    // BG06. Choosing a background in the Look tab saves it and uses it right away
    @Test
    void choosingBackgroundSavesIt() {
        AppSettings settings = new AppSettings(new File(testFolder, "settings.properties"));

        LookSettingsSection.chooseBackground(new LookTest.FakeSettingsContext(settings), Backdrop.STARS);

        assertEquals(Backdrop.STARS, Backdrop.current());
        assertEquals(Backdrop.STARS, Backdrop.saved(new AppSettings(new File(testFolder, "settings.properties"))));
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

    // BG08. The panels can be told to paint themselves again
    @Test
    void panelsPaintThemselvesAgain() {
        JPanel screen = new JPanel();
        JPanel row = new JPanel();
        screen.add(row);
        BackdropPanel.setPanelsSeeThrough(screen, true);

        BackdropPanel.setPanelsSeeThrough(screen, false);

        assertTrue(row.isOpaque());
    }

    // BG09. Lines and stars that make the title harder to read cover at most six parts in a hundred
    @Test
    void decorationsStaySmall() {
        for (Backdrop backdrop : Backdrop.values()) {
            assertTrue(hardToReadPart(titlePart(backdrop, false), Look.LIGHT.getText()) <= 0.06, backdrop.name() + " light");
            assertTrue(hardToReadPart(titlePart(backdrop, true), Look.DARK.getText()) <= 0.06, backdrop.name() + " dark");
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

    // BG11. Every background has its big and its little picture in both looks, only the plain one has none
    @Test
    void everyPictureIsThere() {
        for (Backdrop backdrop : Backdrop.values()) {
            for (boolean dark : new boolean[] {false, true}) {
                assertEquals(backdrop == Backdrop.PLAIN, backdrop.smallPicture(dark) == null, backdrop.name());
                BufferedImage plain = painted(Backdrop.PLAIN, dark);
                boolean samePicture = plain.getRGB(300, 390) == painted(backdrop, dark).getRGB(300, 390);
                assertEquals(backdrop == Backdrop.PLAIN, samePicture, backdrop.name());
            }
        }
    }

    // BG12. The picture covers the whole window also when the window is much wider or much higher than it
    @Test
    void pictureCoversEveryWindowShape() {
        for (int[] size : new int[][] {{900, 200}, {200, 900}}) {
            BufferedImage picture = new BufferedImage(size[0], size[1], BufferedImage.TYPE_INT_RGB);
            Graphics2D pen = picture.createGraphics();
            Backdrop.SEA.paint(pen, size[0], size[1], true);
            pen.dispose();
            int plain = Look.DARK.getPanel().getRGB();
            assertFalse(picture.getRGB(0, 0) == plain);
            assertFalse(picture.getRGB(size[0] - 1, size[1] - 1) == plain);
        }
    }
}
