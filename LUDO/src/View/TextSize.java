package View;

import Model.AppSettings;
import Model.Texts;

/**
 * The text sizes the player can choose in the Look tab of the settings window.
 *
 * Players who see less well can make all the text of the game bigger. Every size has a number,
 * and the text of every screen and popup is multiplied by it, on top of the growth with the
 * window that UiScale already does. The buttons, tables and boxes grow with their text, so
 * nothing is cut. The player sees them as small, medium and large. The small one is the size the
 * game always had, and in the code and in the saved choices it is still called normal.
 */
public enum TextSize {
    NORMAL("normal", 1f),
    LARGE("large", 1.15f),
    LARGEST("largest", 1.3f);

    // The name of the saved choice in AppSettings
    public static final String SETTING = "look.textSize";

    // The size used now. The start of the game sets the saved one.
    private static TextSize current = NORMAL;

    private final String code;
    private final float factor;

    TextSize(String code, float factor) {
        this.code = code;
        this.factor = factor;
    }

    /**
     * The short name that is saved, like large.
     */
    public String getCode() {
        return code;
    }

    /**
     * How many times bigger the text is than the normal size.
     */
    public float getFactor() {
        return factor;
    }

    /**
     * The name of the size in the language of the screens.
     */
    @Override
    public String toString() {
        return Texts.get("look.textSize." + code);
    }

    public static TextSize current() {
        return current;
    }

    /**
     * Uses this size from now on. UiScale multiplies every text with its number,
     * the screens that are open grow when they are scaled again.
     */
    public static void setCurrent(TextSize size) {
        if (size == null) {
            throw new IllegalArgumentException("Please choose a text size.");
        }
        current = size;
        UiScale.setTextFactor(size.getFactor());
    }

    /**
     * The size of a saved short name. A missing or unknown name gives the normal size.
     */
    public static TextSize fromCode(String code) {
        for (TextSize size : values()) {
            if (size.code.equals(code)) {
                return size;
            }
        }
        return NORMAL;
    }

    /**
     * The size the player saved, or the normal size when nothing was saved.
     */
    public static TextSize saved(AppSettings settings) {
        return fromCode(settings.get(SETTING, NORMAL.code));
    }
}
