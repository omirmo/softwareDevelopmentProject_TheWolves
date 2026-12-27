package View;

import Model.AppSettings;

/**
 * The choices of the Board tab of the settings window, kept while the game runs.
 *
 * The board reads these choices every time it paints, so a change shows at once, also in the
 * middle of a game. Every choice is saved in AppSettings too, so the game remembers it next time.
 */
public final class BoardOptions {

    // The names of the choices in the settings file
    static final String COLORBLIND = "board.colorblind";
    static final String ANIMATIONS = "board.animations";

    // Colors that people with color blindness can tell apart, and a shape for every color
    private static boolean colorblind = false;
    // The dice roll for a moment and the pieces walk square by square
    private static boolean animations = true;

    // Nobody creates an object of this class, it only holds the choices
    private BoardOptions() {
    }

    /**
     * Reads the saved choices. The start of the game calls it once, through the Board tab.
     */
    public static void load(AppSettings settings) {
        colorblind = settings.getBoolean(COLORBLIND, false);
        animations = settings.getBoolean(ANIMATIONS, true);
    }

    public static boolean isColorblind() {
        return colorblind;
    }

    public static boolean isAnimations() {
        return animations;
    }

    /**
     * Turns the animations on or off and saves the choice.
     */
    public static void setAnimations(AppSettings settings, boolean on) {
        animations = on;
        settings.setBoolean(ANIMATIONS, on);
    }

    /**
     * Turns the colorblind mode on or off and saves the choice.
     */
    public static void setColorblind(AppSettings settings, boolean on) {
        colorblind = on;
        settings.setBoolean(COLORBLIND, on);
    }
}
