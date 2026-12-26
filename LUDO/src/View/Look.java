package View;

import Model.AppSettings;

import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;

/**
 * The light and the dark look of the game, see the Look tab of the settings window.
 *
 * The light look is the normal look of Windows. The dark look uses the Metal look of Java with
 * our own dark colors, because the Windows look keeps its light buttons and lists whatever colors
 * we ask for. Metal paints every button, list and text field in the colors of its theme.
 *
 * The board is drawn by the game itself, so it asks colors for the empty squares, the lines and
 * the stars from here. The colors of the players stay the same in both looks, and the empty
 * squares in the dark look stay grey enough that the black ring around a piece is easy to see.
 */
public final class Look {

    // The name of the saved choice in AppSettings
    public static final String DARK_SETTING = "look.dark";

    /**
     * The colors of one look.
     */
    public static final class ColorSet {
        private final Color panel;
        private final Color text;
        private final Color boardBackground;
        private final Color square;
        private final Color line;
        private final Color symbol;

        ColorSet(Color panel, Color text, Color boardBackground, Color square, Color line, Color symbol) {
            this.panel = panel;
            this.text = text;
            this.boardBackground = boardBackground;
            this.square = square;
            this.line = line;
            this.symbol = symbol;
        }

        // The background of the screens
        public Color getPanel() {
            return panel;
        }

        // The color of the text on the screens
        public Color getText() {
            return text;
        }

        // The area of the board panel around the board itself
        public Color getBoardBackground() {
            return boardBackground;
        }

        // An empty square of the board and the inside of a castle
        public Color getSquare() {
            return square;
        }

        // The lines between the squares
        public Color getLine() {
            return line;
        }

        // The star of a safe square
        public Color getSymbol() {
            return symbol;
        }
    }

    // The light look keeps the colors the board always had
    public static final ColorSet LIGHT = new ColorSet(new Color(240, 240, 240), Color.BLACK, Color.WHITE,
            Color.WHITE, new Color(120, 130, 140), Color.DARK_GRAY);
    public static final ColorSet DARK = new ColorSet(new Color(43, 45, 48), new Color(230, 232, 235),
            new Color(43, 45, 48), new Color(112, 118, 126), new Color(56, 60, 66), new Color(240, 242, 245));

    // True while the dark look is used
    private static boolean dark = false;

    // Nobody creates an object of this class, it only holds the methods below
    private Look() {
    }

    public static boolean isDark() {
        return dark;
    }

    /**
     * The colors of the look that is used now.
     */
    public static ColorSet colors() {
        return dark ? DARK : LIGHT;
    }

    /**
     * Only remembers which colors to use, without changing the look of the buttons.
     * The tests use it, the game uses useDark.
     */
    static void setDarkColors(boolean darkLook) {
        dark = darkLook;
    }

    /**
     * True when the player chose the dark look last time. A missing or broken choice gives the light look.
     */
    public static boolean isDarkSaved(AppSettings settings) {
        return settings.getBoolean(DARK_SETTING, false);
    }

    /**
     * Turns the dark look on or off for every window made from now on. Windows that are already
     * open keep their look, so the settings window makes the screens again right after it.
     */
    public static void useDark(boolean darkLook) {
        setDarkColors(darkLook);
        try {
            if (darkLook) {
                // Metal writes the buttons in bold unless we ask for plain letters like the rest
                UIManager.put("swing.boldMetal", Boolean.FALSE);
                MetalLookAndFeel.setCurrentTheme(new DarkTheme());
                UIManager.setLookAndFeel(new MetalLookAndFeel());
            } else {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException noSuchLook) {
            // The buttons keep the look they have, only the board and the colors change
        }
    }

    /**
     * The dark colors of the Metal look. Metal reads every color of a button, a list or a text
     * field from these few colors.
     */
    static final class DarkTheme extends DefaultMetalTheme {

        @Override
        public String getName() {
            return "Wolf dark";
        }

        // The edges of a chosen button and the focus
        @Override
        protected ColorUIResource getPrimary1() {
            return new ColorUIResource(120, 160, 210);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return new ColorUIResource(80, 110, 150);
        }

        // The background of chosen text and of a chosen row
        @Override
        protected ColorUIResource getPrimary3() {
            return new ColorUIResource(62, 92, 132);
        }

        // The edges of buttons and boxes
        @Override
        protected ColorUIResource getSecondary1() {
            return new ColorUIResource(110, 114, 120);
        }

        // A pressed button and text that cannot be used now
        @Override
        protected ColorUIResource getSecondary2() {
            return new ColorUIResource(120, 124, 130);
        }

        // The background of the screens and of the buttons
        @Override
        protected ColorUIResource getSecondary3() {
            return new ColorUIResource(DARK.getPanel());
        }

        // Metal writes text in its black, so in the dark look its black is a light grey
        @Override
        protected ColorUIResource getBlack() {
            return new ColorUIResource(DARK.getText());
        }

        // Metal fills text fields and lists with its white, so in the dark look its white is almost black
        @Override
        protected ColorUIResource getWhite() {
            return new ColorUIResource(30, 31, 34);
        }
    }
}