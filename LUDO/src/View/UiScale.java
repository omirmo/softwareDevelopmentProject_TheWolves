package View;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import javax.swing.table.TableColumn;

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
 *
 * The player can also choose a bigger text size in the Look tab, see TextSize. Its number is
 * multiplied into the factor, so the text, and the boxes around it, are bigger in every window size.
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

    // The names under which a component keeps its first font and sizes
    private static final String FIRST_FONT = "wolf.firstFont";
    private static final String FIRST_PREFERRED_SIZE = "wolf.firstPreferredSize";
    private static final String FIRST_MAXIMUM_SIZE = "wolf.firstMaximumSize";
    private static final String FIRST_ROW_HEIGHT = "wolf.firstRowHeight";
    private static final String FIRST_TITLE_FONT = "wolf.firstTitleFont";
    private static final String FIRST_SPACE_SIZES = "wolf.firstSpaceSizes";
    // The first widest and wished widths of the columns of a table, kept under this name and the column number
    private static final String FIRST_COLUMN_WIDTHS = "wolf.firstColumnWidths";

    // The factor of the main window right now. The small windows that open on top of it use it too.
    private static float currentFactor = 1f;
    // The number of the text size the player chose, 1 for the normal size, see TextSize
    private static float textFactor = 1f;
    // The first fonts of the message popups, kept so they can be scaled again and again
    private static Font firstMessageFont;
    private static Font firstMessageButtonFont;

    // Nobody should create an object of this class, it only has static methods
    private UiScale() {
    }

    /**
     * The factor for a window of this size. It is 1 for the design size and for smaller windows,
     * so a small window never gets smaller text, and it is never more than 3.
     * The smaller of the two directions decides, so a wide but low window does not overflow.
     * The text size the player chose multiplies it, and still the factor never passes 3.
     */
    public static float factorFor(int windowWidth, int windowHeight) {
        float byWidth = windowWidth / (float) DESIGN_WIDTH;
        float byHeight = windowHeight / (float) DESIGN_HEIGHT;
        return keepInRange(keepInRange(Math.min(byWidth, byHeight)) * textFactor);
    }

    /**
     * The number of the text size the player chose, 1 for the normal size.
     */
    public static float getTextFactor() {
        return textFactor;
    }

    /**
     * Uses the number of a text size from now on, see TextSize. The windows that are open keep
     * their size until rescaleOpenWindows scales them again.
     */
    public static void setTextFactor(float factor) {
        if (factor < 1f) {
            throw new IllegalArgumentException("The text can only be made bigger than the normal size.");
        }
        textFactor = factor;
    }

    /**
     * Scales every open window again, right after the player chose another text size.
     * The main window gets the factor of its size, and every small window on top of it, like the
     * settings window, gets the same factor and its new size.
     */
    public static void rescaleOpenWindows() {
        for (Window window : Window.getWindows()) {
            if (window instanceof JFrame && window.isShowing()) {
                rescaleMainWindow((JFrame) window);
            }
        }
        for (Window window : Window.getWindows()) {
            if (window instanceof JDialog && window.isShowing()) {
                rescaleSmallWindow((JDialog) window);
            }
        }
    }

    /**
     * Scales the main window again with the factor of its size, the same way it does when it grows.
     */
    static void rescaleMainWindow(JFrame mainWindow) {
        float factor = factorFor(mainWindow.getWidth(), mainWindow.getHeight());
        setCurrentFactor(factor);
        apply(mainWindow.getContentPane(), factor);
        mainWindow.getContentPane().revalidate();
        mainWindow.repaint();
    }

    /**
     * Scales a small window again with the factor of the main window and makes it fit its new text.
     */
    static void rescaleSmallWindow(JDialog smallWindow) {
        apply(smallWindow.getContentPane(), currentFactor);
        smallWindow.pack();
        smallWindow.repaint();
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

    /**
     * The factor of the main window right now, for the small windows that open on top of it.
     */
    public static float getCurrentFactor() {
        return currentFactor;
    }

    /**
     * A length on the screen, like a gap or a round corner, in the size of the window right now.
     */
    public static int px(int length) {
        return Math.round(length * currentFactor);
    }

    /**
     * Remembers the factor of the main window and scales the message popups with it.
     * JOptionPane reads its fonts when a popup opens, so the next popup already has the new size.
     */
    public static void setCurrentFactor(float factor) {
        currentFactor = factor;
        if (firstMessageFont == null) {
            firstMessageFont = UIManager.getFont("OptionPane.messageFont");
            firstMessageButtonFont = UIManager.getFont("OptionPane.buttonFont");
        }
        if (firstMessageFont != null) {
            UIManager.put("OptionPane.messageFont", scaled(firstMessageFont, factor));
        }
        if (firstMessageButtonFont != null) {
            UIManager.put("OptionPane.buttonFont", scaled(firstMessageButtonFont, factor));
        }
    }

    /**
     * Scales the fonts and the fixed sizes of this component and of everything inside it.
     */
    public static void apply(Component component, float factor) {
        if (component instanceof JComponent) {
            scaleOne((JComponent) component, factor);
        }
        if (component instanceof Container) {
            for (Component inside : ((Container) component).getComponents()) {
                apply(inside, factor);
            }
        }
    }

    // Scales the font, the fixed sizes, the row height and the border title of one component
    private static void scaleOne(JComponent component, float factor) {
        // The empty spaces between buttons grow too, so a bigger menu keeps the same look.
        // A space has all three sizes set from the start, so it is scaled only here and
        // not again below, or it would grow by the factor two times.
        if (component instanceof Box.Filler) {
            Box.Filler space = (Box.Filler) component;
            Dimension[] first = (Dimension[]) remember(component, FIRST_SPACE_SIZES,
                    new Dimension[] {space.getMinimumSize(), space.getPreferredSize(), space.getMaximumSize()});
            space.changeShape(scaledUnlessHuge(first[0], factor), scaledUnlessHuge(first[1], factor),
                    scaledUnlessHuge(first[2], factor));
            return;
        }
        Font firstFont = (Font) remember(component, FIRST_FONT, component.getFont());
        if (firstFont != null) {
            component.setFont(scaled(firstFont, factor));
        }
        if (component.isPreferredSizeSet()) {
            Dimension first = (Dimension) remember(component, FIRST_PREFERRED_SIZE, component.getPreferredSize());
            component.setPreferredSize(scaled(first, factor));
        }
        if (component.isMaximumSizeSet() && !isHuge(component.getMaximumSize())) {
            Dimension first = (Dimension) remember(component, FIRST_MAXIMUM_SIZE, component.getMaximumSize());
            component.setMaximumSize(scaled(first, factor));
        }
        if (component instanceof JTable) {
            JTable table = (JTable) component;
            Integer firstHeight = (Integer) remember(component, FIRST_ROW_HEIGHT, table.getRowHeight());
            table.setRowHeight(Math.round(firstHeight * factor));
            // A column with a fixed width would cut its words in full screen, so its widths grow too
            for (int index = 0; index < table.getColumnCount(); index++) {
                TableColumn column = table.getColumnModel().getColumn(index);
                int[] firstWidths = (int[]) remember(component, FIRST_COLUMN_WIDTHS + index,
                        new int[] {column.getMaxWidth(), column.getPreferredWidth()});
                if (firstWidths[0] < Short.MAX_VALUE) {
                    column.setMaxWidth(Math.round(firstWidths[0] * factor));
                }
                column.setPreferredWidth(Math.round(firstWidths[1] * factor));
            }
        }
        Border border = component.getBorder();
        if (border instanceof TitledBorder) {
            TitledBorder titled = (TitledBorder) border;
            Font titleFont = titled.getTitleFont() != null ? titled.getTitleFont() : UIManager.getFont("TitledBorder.font");
            Font firstTitleFont = (Font) remember(component, FIRST_TITLE_FONT, titleFont);
            if (firstTitleFont != null) {
                titled.setTitleFont(scaled(firstTitleFont, factor));
            }
        }
    }

    // Keeps the first value of a component under this name and returns it.
    // The value is saved only the first time, later calls get the same first value back.
    private static Object remember(JComponent component, String name, Object value) {
        Object first = component.getClientProperty(name);
        if (first == null) {
            component.putClientProperty(name, value);
            first = value;
        }
        return first;
    }

    // Swing uses a very large size, 32767 or more, to mean no limit, so it is never scaled
    private static boolean isHuge(Dimension size) {
        return size.width >= Short.MAX_VALUE || size.height >= Short.MAX_VALUE;
    }

    // The same font, its size multiplied by the factor
    private static Font scaled(Font font, float factor) {
        return font.deriveFont(font.getSize2D() * factor);
    }

    // The same size, its width and height multiplied by the factor
    private static Dimension scaled(Dimension size, float factor) {
        return new Dimension(Math.round(size.width * factor), Math.round(size.height * factor));
    }

    // A space that may stretch without a limit keeps that limit, and only that side. A tall space
    // has no limit on its width but a fixed height, and the height must still grow with the rest.
    private static Dimension scaledUnlessHuge(Dimension size, float factor) {
        int width = size.width >= Short.MAX_VALUE ? size.width : Math.round(size.width * factor);
        int height = size.height >= Short.MAX_VALUE ? size.height : Math.round(size.height * factor);
        return new Dimension(width, height);
    }
}
