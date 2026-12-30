package View;

import Model.Texts;

/**
 * Makes the short explanations that show when the mouse rests on something.
 *
 * Java shows such a text in one long line and in small letters. Here the text gets lines of a
 * comfortable width, letters that grow with the window, and the right direction for Hebrew and Arabic.
 */
final class HoverHelp {

    // The width of the lines and the size of the letters, in a window of the normal size
    private static final int LINE_WIDTH = 250;
    private static final int LETTER_SIZE = 13;

    // Nobody creates an object of this class, it only holds the method below
    private HoverHelp() {
    }

    /**
     * The explanation with its lines, ready for setToolTipText. No text gives no explanation.
     */
    static String of(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        String side = Texts.isRightToLeft() ? "right" : "left";
        // These three signs have a meaning of their own in the format of the text
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='width:" + UiScale.px(LINE_WIDTH) + "px; font-size:" + UiScale.px(LETTER_SIZE)
                + "px; padding:3px; text-align:" + side + "'>" + safe + "</div></html>";
    }
}
