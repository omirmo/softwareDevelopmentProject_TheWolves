package View;

import Model.Texts;

import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.Map;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Turns the screens and the texts to the direction of the chosen language.
 *
 * English runs from left to right, Hebrew and Arabic run from right to left.
 *
 * A Swing label decides the direction of its text by the first letter it finds.
 * In English, a sentence that starts with a Hebrew nickname would then be shown from right to left,
 * so the English words would come out reversed. In Hebrew and Arabic, a sentence that starts with
 * an English nickname would be turned the other way. So the fonts of the labels and the popups get
 * the direction of the language, and a nickname in the other direction still shows correctly inside the line.
 * An earlier version put an invisible mark at the start of every line instead, but Tahoma,
 * the font of the Windows look, draws that mark as a small sign over the first letter.
 *
 * The windows are turned too, so in Hebrew and Arabic the buttons and the lists start on the right.
 * The board is painted by its own code, so it stays the same in every language.
 */
public final class TextDirection {

    // The fonts of the labels and of the text inside the popups
    private static final String[] FONT_KEYS = {"Label.font", "OptionPane.messageFont"};

    // The buttons of the popups, the name Swing uses for each and the name of its text in our texts files
    private static final String[][] POPUP_BUTTONS = {
            {"OptionPane.yesButtonText", "popup.yes"},
            {"OptionPane.noButtonText", "popup.no"},
            {"OptionPane.okButtonText", "popup.ok"},
            {"OptionPane.cancelButtonText", "common.cancel"}};

    // Nobody creates an object of this class, it only holds the methods below
    private TextDirection() {
    }

    /**
     * Gives every label and every popup of the game the direction of the chosen language,
     * and puts the texts of the language on the popup buttons.
     * It is called before the window is made, the first time and again after the language changes.
     * Every label then gets this font, and the bold and bigger fonts made from it keep the rule too.
     */
    public static void useDirectionOfLanguage() {
        for (String fontKey : FONT_KEYS) {
            Font font = UIManager.getFont(fontKey);
            if (font != null) {
                UIManager.put(fontKey, new FontUIResource(forLanguage(font)));
            }
        }
        for (String[] button : POPUP_BUTTONS) {
            UIManager.put(button[0], Texts.get(button[1]));
        }
    }

    /**
     * Right to left for Hebrew and Arabic, left to right for English.
     */
    public static ComponentOrientation orientation() {
        if (Texts.isRightToLeft()) {
            return ComponentOrientation.RIGHT_TO_LEFT;
        }
        return ComponentOrientation.LEFT_TO_RIGHT;
    }

    /**
     * Turns this window or part of a screen, with everything inside it, to the direction of the language.
     */
    public static void applyTo(Component component) {
        component.applyComponentOrientation(orientation());
    }

    /**
     * The same font, with the direction of the chosen language.
     */
    static Font forLanguage(Font font) {
        if (Texts.isRightToLeft()) {
            return font.deriveFont(Map.of(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_RTL));
        }
        return leftToRight(font);
    }

    /**
     * The same font, with the rule that its lines run from left to right.
     */
    static Font leftToRight(Font font) {
        return font.deriveFont(Map.of(TextAttribute.RUN_DIRECTION, TextAttribute.RUN_DIRECTION_LTR));
    }
}
