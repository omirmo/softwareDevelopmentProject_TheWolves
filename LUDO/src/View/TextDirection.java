package View;

import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.Map;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Keeps English sentences that hold a Hebrew nickname in the right order on the screen.
 *
 * A Swing label decides the direction of its text by the first letter it finds.
 * When a sentence starts with a Hebrew nickname, the label thinks the whole sentence
 * is Hebrew and shows it from right to left, so the English words come out reversed.
 *
 * The fix tells the fonts of the labels and the popups that every line runs from left to right.
 * The Hebrew nickname inside a line still shows correctly from right to left.
 * An earlier version put an invisible mark at the start of every line instead, but Tahoma,
 * the font of the Windows look, draws that mark as a small sign over the first letter.
 *
 * The message list and the players list are text areas, they already show these lines correctly.
 */
public final class TextDirection {

    // The fonts of the labels and of the text inside the popups
    private static final String[] FONT_KEYS = {"Label.font", "OptionPane.messageFont"};

    // Nobody creates an object of this class, it only holds the methods below
    private TextDirection() {
    }

    /**
     * Makes every label and every popup of the game run from left to right.
     * The start of the game calls it once, after the look of the game is chosen and before any
     * window is made. Every label then gets this font, and the bold and bigger fonts made from it
     * keep the rule too.
     */
    public static void useLeftToRightInLabels() {
        for (String fontKey : FONT_KEYS) {
            Font font = UIManager.getFont(fontKey);
            if (font != null) {
                UIManager.put(fontKey, new FontUIResource(leftToRight(font)));
            }
        }
    }

    /**
     * The same font, with the rule that its lines run from left to right.
     */
    static Font leftToRight(Font font) {
        return font.deriveFont(Map.of(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_LTR));
    }
}
