package View;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests of the red frame around a field that was left empty in the question window.
 *
 * The fields are painted into a picture in memory, no window is opened. Every test method checks one
 * thing only, and every test puts back the look that Java had before it.
 */
public class MissingMarkTest {

    private LookAndFeel lookBefore;
    private JTextField field;

    @BeforeEach
    void makeAField() {
        lookBefore = UIManager.getLookAndFeel();
        Look.useDark(false);
        field = new JTextField(20);
        field.setSize(200, 40);
        MissingMark.clearWhenTyping(field, field);
    }

    @AfterEach
    void backToTheOldLook() throws UnsupportedLookAndFeelException {
        Look.setDarkColors(false);
        UIManager.setLookAndFeel(lookBefore);
    }

    // The color of the frame in the middle of the upper edge
    private static int frameColor(JComponent box) {
        BufferedImage picture = new BufferedImage(box.getWidth(), box.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        box.paint(pen);
        pen.dispose();
        return picture.getRGB(box.getWidth() / 2, 0);
    }

    // MF01. An empty field gets a red frame
    @Test
    void emptyFieldIsRed() {
        assertTrue(MissingMark.update(field, field));
        assertEquals(Shade.DANGER.get().getRGB(), frameColor(field));
    }

    // MF02. Only spaces are the same as an empty field
    @Test
    void onlySpacesAreEmpty() {
        field.setText("   ");
        assertTrue(MissingMark.update(field, field));
    }

    // MF03. A field with a text stays as it was
    @Test
    void filledFieldIsNotRed() {
        int before = frameColor(field);
        field.setText("Scrum");
        assertFalse(MissingMark.update(field, field));
        assertEquals(before, frameColor(field));
    }

    // MF04. The red frame goes away as soon as something is typed
    @Test
    void typingTakesTheFrameAway() {
        MissingMark.update(field, field);
        field.setText("S");
        assertFalse(MissingMark.isOn(field));
    }

    // MF05. The box of the question text gets the red frame too
    @Test
    void questionBoxIsRed() {
        JTextArea text = new JTextArea(3, 20);
        TextBox box = new TextBox(text);
        box.setSize(200, 80);
        MissingMark.update(text, box);
        assertEquals(Shade.DANGER.get().getRGB(), frameColor(box));
    }

    // MF06. The red frame is easy to see on the card in the light look and in the dark look
    @Test
    void frameIsEasyToSee() {
        for (boolean dark : new boolean[] {false, true}) {
            assertTrue(LookTest.contrast(Shade.DANGER.get(dark), Shade.CARD.get(dark)) >= 3);
            assertTrue(LookTest.contrast(Shade.DANGER.get(dark), Shade.FIELD.get(dark)) >= 3);
        }
    }
}
