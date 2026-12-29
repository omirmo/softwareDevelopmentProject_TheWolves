package View;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JTextArea;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests of the box in which the text of a question is typed.
 *
 * The box is painted into a picture in memory, no window is opened. Every test method checks one thing only.
 */
public class TextBoxTest {

    private JTextArea textArea;
    private TextBox box;

    @BeforeEach
    void makeABox() {
        textArea = new JTextArea(3, 20);
        box = new TextBox(textArea);
        box.setSize(200, 80);
    }

    private BufferedImage painted() {
        BufferedImage picture = new BufferedImage(200, 80, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pen = picture.createGraphics();
        box.paint(pen);
        pen.dispose();
        return picture;
    }

    // TB01. The box has the color of the other text fields
    @Test
    void boxHasTheColorOfAField() {
        assertEquals(Shade.FIELD.get().getRGB(), painted().getRGB(100, 40));
    }

    // TB02. The corners of the box are round, so the very corner stays clear
    @Test
    void cornersAreRound() {
        assertEquals(0, painted().getRGB(0, 0) >>> 24);
    }

    // TB03. The text that is typed stands inside the box
    @Test
    void textStandsInTheBox() {
        assertSame(textArea, box.getViewport().getView());
    }
}
