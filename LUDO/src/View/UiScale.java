package View;

import java.awt.Dimension;

/**
 * Makes the text and the fixed sizes of the screens grow with the window, see FR UI 1 in our SRS.
 *
 * The screens were drawn for a window of 1200 by 680 pixels. On a big or 4K screen in full screen
 * the window is two or three times bigger, but the text stayed at its small size in the middle.
 * Now every font, every fixed size and the height of the table rows are multiplied by a factor.
 * The factor is 1 for the window size we designed for and grows with the window, up to 3.
 *
 * Every component remembers its first font and sizes, so the factor is always used on the first
 * values and the text never grows twice when the window changes many times.
 */
public final class UiScale {

    // The window size the screens were designed for
    public static final int DESIGN_WIDTH = 1200;
    public static final int DESIGN_HEIGHT = 680;
    // A Full HD screen, the screen size where the start window has the design size
    public static final int FULL_HD_WIDTH = 1920;
    public static final int FULL_HD_HEIGHT = 1080;
    // The text never grows more than three times, so it still fits on the screen
    public static final float MAX_FACTOR = 3f;

    // Nobody should create an object of this class, it only has static methods
    private UiScale() {
    }

    /**
     * The factor for a window of this size. It is 1 for the design size and for smaller windows,
     * so a small window never gets smaller text, and it is never more than 3.
     * The smaller of the two directions decides, so a wide but low window does not overflow.
     */
    public static float factorFor(int windowWidth, int windowHeight) {
        float byWidth = windowWidth / (float) DESIGN_WIDTH;
        float byHeight = windowHeight / (float) DESIGN_HEIGHT;
        return keepInRange(Math.min(byWidth, byHeight));
    }

    /**
     * How much bigger this screen is than a Full HD screen. It is 1 for Full HD and smaller
     * screens and 2 for a 4K screen.
     */
    public static float screenFactor(int screenWidth, int screenHeight) {
        float byWidth = screenWidth / (float) FULL_HD_WIDTH;
        float byHeight = screenHeight / (float) FULL_HD_HEIGHT;
        return keepInRange(Math.min(byWidth, byHeight));
    }

    /**
     * The size the window starts with on this screen. It is the design size times the screen factor,
     * so the game looks the same on every screen, but never more than nine tenths of the screen.
     */
    public static Dimension startSize(int screenWidth, int screenHeight) {
        float factor = screenFactor(screenWidth, screenHeight);
        int width = Math.min(Math.round(DESIGN_WIDTH * factor), screenWidth * 9 / 10);
        int height = Math.min(Math.round(DESIGN_HEIGHT * factor), screenHeight * 9 / 10);
        return new Dimension(Math.max(width, DESIGN_WIDTH * 3 / 4), Math.max(height, DESIGN_HEIGHT * 3 / 4));
    }

    // A factor below 1 or above 3 is moved to the nearest end
    private static float keepInRange(float factor) {
        return Math.max(1f, Math.min(MAX_FACTOR, factor));
    }
}
