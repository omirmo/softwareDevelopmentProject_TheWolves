package View;

import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.font.TextAttribute;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of TextDirection, the rule that labels and popups run from left to right.
 *
 * The rule lives in the font, so the tests only make fonts and read their settings,
 * no window is opened. How a Hebrew nickname looks on the screen was checked by hand.
 * Every test method checks one thing only.
 * The class is public so the suite in the Model package can run it.
 */
public class TextDirectionTest {

    // The font of a label of the Windows look
    private static final Font LABEL_FONT = new Font("Tahoma", Font.PLAIN, 11);

    // TD01. The font of the labels runs from left to right
    @Test
    void labelFontRunsLeftToRight() {
        Font font = TextDirection.leftToRight(LABEL_FONT);

        assertEquals(TextAttribute.RUN_DIRECTION_LTR, font.getAttributes().get(TextAttribute.RUN_DIRECTION));
    }

    // TD02. The font keeps its size
    @Test
    void labelFontKeepsItsSize() {
        assertEquals(11f, TextDirection.leftToRight(LABEL_FONT).getSize2D());
    }

    // TD03. A bold and bigger font made from it later, like the turn label, still runs from left to right
    @Test
    void boldBiggerFontKeepsTheRule() {
        Font turnLabelFont = TextDirection.leftToRight(LABEL_FONT).deriveFont(Font.BOLD, 20f);

        assertEquals(TextAttribute.RUN_DIRECTION_LTR, turnLabelFont.getAttributes().get(TextAttribute.RUN_DIRECTION));
    }
}
