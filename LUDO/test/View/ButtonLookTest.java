package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Color;
import java.awt.ComponentOrientation;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of ButtonLook, LineIcon and Padding, the buttons and the icons of our design.
 *
 * The tests paint into a picture in memory, no window is opened. Every test method checks one thing
 * only, and every test puts back the look that Java had before it.
 */
public class ButtonLookTest {

    private LookAndFeel lookBefore;

    @BeforeEach
    void useOurLook() {
        lookBefore = UIManager.getLookAndFeel();
        Look.useDark(false);
    }

    @AfterEach
    void backToTheOldLook() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        UiScale.setCurrentFactor(1f);
        UIManager.setLookAndFeel(lookBefore);
    }

    private static BufferedImage painted(JButton button) {
        button.setSize(120, 40);
        BufferedImage picture = new BufferedImage(120, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        button.paint(pen);
        pen.dispose();
        return picture;
    }

    // The number of points of a sign that are not clear
    private static int paintedPoints(BufferedImage picture) {
        int count = 0;
        for (int y = 0; y < picture.getHeight(); y++) {
            for (int x = 0; x < picture.getWidth(); x++) {
                if (picture.getRGB(x, y) >>> 24 > 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static BufferedImage sign(LineIcon.Sign sign, ComponentOrientation direction) {
        JButton button = new JButton();
        button.setComponentOrientation(direction);
        BufferedImage picture = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        new LineIcon(sign, 48).paintIcon(button, pen, 0, 0);
        pen.dispose();
        return picture;
    }

    // BL01. Every normal button of the game is drawn by our class
    @Test
    void buttonsUseOurDrawing() {
        assertTrue(new JButton("Back").getUI() instanceof ButtonLook);
    }

    // BL02. The corner of a button is clear, so the background shows around its round end
    @Test
    void cornerOfButtonIsClear() {
        assertEquals(0, painted(new JButton("Back")).getRGB(0, 0) >>> 24);
    }

    // BL03. An important button is blue and a normal one has the color of the cards
    @Test
    void importantButtonIsBlue() {
        JButton important = ButtonLook.style(new JButton(""), ButtonLook.Kind.IMPORTANT, null);

        Color blue = new Color(painted(important).getRGB(60, 20));
        assertTrue(blue.getBlue() > 180 && blue.getRed() < 60);
        assertEquals(Shade.CARD.get().getRGB(), painted(new JButton("")).getRGB(60, 20));
    }

    // BL04. The words of a button that stops or deletes are red, and white on an important one
    @Test
    void wordsHaveTheColorOfTheKind() {
        JButton danger = ButtonLook.style(new JButton("Delete"), ButtonLook.Kind.DANGER, LineIcon.Sign.TRASH);
        JButton important = ButtonLook.style(new JButton("Start"), ButtonLook.Kind.IMPORTANT, LineIcon.Sign.PLAY);

        assertEquals(Shade.DANGER.get(), ButtonLook.wordsColor(danger));
        assertEquals(Color.WHITE, ButtonLook.wordsColor(important));
    }

    // BL05. The words of a button that cannot be used now are paler
    @Test
    void wordsOfDisabledButtonArePale() {
        JButton button = new JButton("Start");
        button.setEnabled(false);

        assertTrue(ButtonLook.wordsColor(button).getAlpha() < 255);
    }

    // BL06. A button follows a change of the look at once, without making it again
    @Test
    void buttonFollowsTheLook() {
        JButton button = new JButton("");
        Look.setDarkColors(true);

        assertEquals(Shade.CARD.get(true).getRGB(), painted(button).getRGB(60, 20));
    }

    // BL07. Every sign really draws something
    @Test
    void everySignDrawsSomething() {
        for (LineIcon.Sign sign : LineIcon.Sign.values()) {
            assertTrue(paintedPoints(sign(sign, ComponentOrientation.LEFT_TO_RIGHT)) > 40, sign.name());
        }
    }

    // BL08. Every sign stays inside its box, so nothing of it is cut
    @Test
    void everySignStaysInItsBox() {
        for (LineIcon.Sign sign : LineIcon.Sign.values()) {
            BufferedImage wide = new BufferedImage(88, 88, BufferedImage.TYPE_INT_ARGB);
            Graphics2D pen = wide.createGraphics();
            LineIcon.draw(pen, sign, 20, 20, 48, Color.BLACK, false);
            pen.dispose();
            assertEquals(paintedPoints(wide), paintedPoints(wide.getSubimage(19, 19, 50, 50)), sign.name());
        }
    }

    // BL09. Back points the other way in Hebrew and Arabic, and Play stays as it is
    @Test
    void backTurnsAround() {
        int middleRow = 24;
        BufferedImage left = sign(LineIcon.Sign.BACK, ComponentOrientation.LEFT_TO_RIGHT);
        BufferedImage right = sign(LineIcon.Sign.BACK, ComponentOrientation.RIGHT_TO_LEFT);

        for (int x = 0; x < 48; x++) {
            assertEquals(left.getRGB(x, middleRow) >>> 24, right.getRGB(47 - x, middleRow) >>> 24, 12);
        }
        assertFalse(left.getRGB(14, 17) == right.getRGB(14, 17));
        assertEquals(sign(LineIcon.Sign.PLAY, ComponentOrientation.LEFT_TO_RIGHT).getRGB(20, 24),
                sign(LineIcon.Sign.PLAY, ComponentOrientation.RIGHT_TO_LEFT).getRGB(20, 24));
    }

    // BL10. The icons and the empty space around the words grow with the window
    @Test
    void iconsAndSpacesGrow() {
        LineIcon icon = new LineIcon(LineIcon.Sign.GEAR, 16);
        Padding padding = new Padding(8, 18, 8, 18);
        UiScale.setCurrentFactor(2f);

        assertEquals(32, icon.getIconWidth());
        assertEquals(36, padding.getBorderInsets(new JButton()).left);
    }
}
