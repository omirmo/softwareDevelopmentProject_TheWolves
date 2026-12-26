package View;

import Model.Language;
import Model.Texts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.ComponentOrientation;
import java.awt.Font;
import java.awt.font.TextAttribute;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests of TextDirection, the rule that labels, popups and windows follow the direction
 * of the language, left to right in English and right to left in Hebrew and Arabic.
 *
 * The rule lives in the font and in the parts of the screen, so the tests only make fonts and panels
 * and read their settings, no window is opened. How the screens look was checked by hand.
 * Every test method checks one thing only, and every test puts English back at the end.
 * The class is public so the suite in the Model package can run it.
 */
public class TextDirectionTest {

    // The font of a label of the Windows look
    private static final Font LABEL_FONT = new Font("Tahoma", Font.PLAIN, 11);

    @AfterEach
    void backToEnglish() {
        Texts.setLanguage(Language.ENGLISH);
        TextDirection.useDirectionOfLanguage();
    }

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

    // TD04. In Hebrew the font of the labels runs from right to left
    @Test
    void hebrewLabelFontRunsRightToLeft() {
        Texts.setLanguage(Language.HEBREW);
        Font font = TextDirection.forLanguage(LABEL_FONT);

        assertEquals(TextAttribute.RUN_DIRECTION_RTL, font.getAttributes().get(TextAttribute.RUN_DIRECTION));
    }

    // TD05. In English the font of the labels still runs from left to right
    @Test
    void englishLabelFontRunsLeftToRight() {
        Font font = TextDirection.forLanguage(LABEL_FONT);

        assertEquals(TextAttribute.RUN_DIRECTION_LTR, font.getAttributes().get(TextAttribute.RUN_DIRECTION));
    }

    // TD06. In Arabic a panel and the button inside it are turned from right to left
    @Test
    void arabicPanelTurnsRightToLeft() {
        Texts.setLanguage(Language.ARABIC);
        JPanel panel = new JPanel();
        JButton button = new JButton("x");
        panel.add(button);
        TextDirection.applyTo(panel);

        assertEquals(ComponentOrientation.RIGHT_TO_LEFT, button.getComponentOrientation());
    }

    // TD07. In English the windows run from left to right
    @Test
    void englishOrientationIsLeftToRight() {
        assertEquals(ComponentOrientation.LEFT_TO_RIGHT, TextDirection.orientation());
    }

    // TD08. In Hebrew the Yes button of the popups says yes in Hebrew
    @Test
    void hebrewPopupYesButton() {
        Texts.setLanguage(Language.HEBREW);
        TextDirection.useDirectionOfLanguage();

        assertEquals("כן", UIManager.getString("OptionPane.yesButtonText"));
    }
}
