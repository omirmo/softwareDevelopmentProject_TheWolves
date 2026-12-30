package View;

import Model.AppSettings;

import javax.swing.SwingUtilities;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.text.StyleContext;
import java.awt.Color;
import java.awt.Font;
import java.awt.Window;

/**
 * The light and the dark look of the game, see the Look tab of the settings window.
 *
 * Both looks use the Metal look of Java with our own colors, because the Windows look keeps its
 * own buttons and lists whatever colors we ask for. Metal paints every button, list and text field
 * in the colors of its theme, and Shade holds the colors of our design for both looks.
 *
 * The board is drawn by the game itself, so it asks the colors of the empty squares, the lines, the
 * stars and the ring of a piece from here. The colors of the players stay the same in both looks.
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
        private final Color ring;

        ColorSet(Color panel, Color text, Color boardBackground, Color square, Color line, Color symbol, Color ring) {
            this.panel = panel;
            this.text = text;
            this.boardBackground = boardBackground;
            this.square = square;
            this.line = line;
            this.symbol = symbol;
            this.ring = ring;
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

        // The ring around a piece that may move now, dark on the light board and white on the dark board
        public Color getRing() {
            return ring;
        }
    }

    // The colors come from our design. The empty squares are a little darker than the card around them.
    public static final ColorSet LIGHT = new ColorSet(new Color(253, 241, 227), Shade.TEXT.get(false),
            Shade.CARD.get(false), new Color(246, 244, 240), new Color(203, 209, 219), new Color(70, 84, 110),
            new Color(20, 30, 50));
    public static final ColorSet DARK = new ColorSet(new Color(13, 42, 91), Shade.TEXT.get(true),
            Shade.CARD.get(true), new Color(29, 53, 90), new Color(62, 88, 128), new Color(200, 212, 232),
            Color.WHITE);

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
     * open change with refreshOpenWindows, see choose.
     */
    public static void useDark(boolean darkLook) {
        setDarkColors(darkLook);
        try {
            // Metal writes the buttons in bold unless we ask for plain letters like the rest
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            MetalLookAndFeel.setCurrentTheme(darkLook ? new DarkTheme() : new LightTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
            useOurDrawings(UIManager.getLookAndFeelDefaults());
        } catch (UnsupportedLookAndFeelException noSuchLook) {
            // The buttons keep the look they have, only the board and the colors change
        }
    }

    /**
     * Saves the look the player chose, uses it and changes every open window to it at once.
     * The screens are not made again, so a running game just goes on in the new colors.
     */
    public static void choose(AppSettings settings, boolean darkLook) {
        settings.setBoolean(DARK_SETTING, darkLook);
        useDark(darkLook);
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
            window.repaint();
        }
    }

    // Tells Swing which of our classes draw its buttons and which icons the popups show
    private static void useOurDrawings(UIDefaults defaults) {
        // Inside a runnable JAR our classes come from their own loader, so Swing must be told which one
        defaults.put("ClassLoader", Look.class.getClassLoader());
        defaults.put("ButtonUI", ButtonLook.class.getName());
        defaults.put("TextFieldUI", FieldLook.class.getName());
        defaults.put("PasswordFieldUI", FieldLook.ForPasswords.class.getName());
        defaults.put("ComboBoxUI", ListLook.class.getName());
        defaults.put("TabbedPaneUI", TabsLook.class.getName());
        defaults.put("ScrollBarUI", BarLook.class.getName());
        defaults.put("SliderUI", BarLook.ForSliders.class.getName());
        defaults.put("CheckBox.icon", new SwitchIcon(false));
        defaults.put("RadioButton.icon", new SwitchIcon(true));
        // Text areas read better in the font of the labels than in the typewriter font of Java
        defaults.put("TextArea.font", new FontUIResource(font(Font.PLAIN, 13)));
        // Tables and scroll areas stand on the cards without old frames, with quiet lines between the rows
        defaults.put("ScrollPane.border", new BorderUIResource(new Padding(0, 0, 0, 0)));
        defaults.put("Table.scrollPaneBorder", new BorderUIResource(new Padding(0, 0, 0, 0)));
        defaults.put("Table.gridColor", new ColorUIResource(Shade.CARD_BORDER.get()));
        defaults.put("TableHeader.background", new ColorUIResource(Shade.FIELD.get()));
        defaults.put("TableHeader.foreground", new ColorUIResource(Shade.MUTED.get()));
        defaults.put("ComboBox.selectionBackground", new ColorUIResource(Shade.CHOSEN_ROW.get()));
        // The explanations under the mouse are easy to read in both looks. Java has other colors for a
        // part that is turned off, for example the row of a player who does not play, so we set them too.
        for (String kind : new String[] {"", "Inactive"}) {
            defaults.put("ToolTip.background" + kind, new ColorUIResource(Shade.FIELD.get()));
            defaults.put("ToolTip.foreground" + kind, new ColorUIResource(Shade.TEXT.get()));
        }
        defaults.put("OptionPane.questionIcon", new LineIcon(LineIcon.Sign.QUESTION, 34, Shade.ACCENT_TEXT.get()));
        defaults.put("OptionPane.informationIcon", new LineIcon(LineIcon.Sign.INFORMATION, 34, Shade.ACCENT_TEXT.get()));
        defaults.put("OptionPane.warningIcon", new LineIcon(LineIcon.Sign.WARNING, 34, Shade.GOLD.get()));
        defaults.put("OptionPane.errorIcon", new LineIcon(LineIcon.Sign.WARNING, 34, Shade.DANGER.get()));
    }

    /**
     * The font of the game in this style and size. Segoe UI is the font of Windows and it has the
     * Hebrew and the Arabic letters too. StyleContext adds the other fonts of the computer to it,
     * so a letter that Segoe UI does not have still shows. A computer without it gets the usual font of Java.
     */
    public static Font font(int style, int size) {
        return StyleContext.getDefaultStyleContext().getFont("Segoe UI", style, size);
    }

    /**
     * The part that is the same in both themes, the font of the texts. A theme gives Metal the
     * few colors from which it paints every button, list and text field.
     */
    abstract static class WolfTheme extends DefaultMetalTheme {

        private final boolean darkLook;

        WolfTheme(boolean darkLook) {
            this.darkLook = darkLook;
        }

        private ColorUIResource shade(Shade shade) {
            return new ColorUIResource(shade.get(darkLook));
        }

        private static FontUIResource textFont() {
            return new FontUIResource(font(Font.PLAIN, 13));
        }

        // The edges of a chosen button and the focus
        @Override
        protected ColorUIResource getPrimary1() {
            return shade(Shade.ACCENT_TEXT);
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return shade(Shade.CHOSEN_ROW);
        }

        // The background of chosen text and of a chosen row
        @Override
        protected ColorUIResource getPrimary3() {
            return shade(Shade.CHOSEN_ROW);
        }

        // The edges of buttons and boxes
        @Override
        protected ColorUIResource getSecondary1() {
            return shade(Shade.FIELD_BORDER);
        }

        // A pressed button and text that cannot be used now
        @Override
        protected ColorUIResource getSecondary2() {
            return shade(Shade.SWITCH_OFF);
        }

        // The background of the panels and of the buttons
        @Override
        protected ColorUIResource getSecondary3() {
            return shade(Shade.CARD);
        }

        // Metal writes text in its black
        @Override
        protected ColorUIResource getBlack() {
            return shade(Shade.TEXT);
        }

        // Metal fills text fields and lists with its white
        @Override
        protected ColorUIResource getWhite() {
            return shade(Shade.CARD);
        }

        @Override
        public FontUIResource getControlTextFont() {
            return textFont();
        }

        @Override
        public FontUIResource getSystemTextFont() {
            return textFont();
        }

        @Override
        public FontUIResource getUserTextFont() {
            return textFont();
        }

        @Override
        public FontUIResource getMenuTextFont() {
            return textFont();
        }
    }

    /**
     * The light theme of our design.
     */
    static final class LightTheme extends WolfTheme {

        LightTheme() {
            super(false);
        }

        @Override
        public String getName() {
            return "Wolf light";
        }
    }

    /**
     * The dark theme of our design.
     */
    static final class DarkTheme extends WolfTheme {

        DarkTheme() {
            super(true);
        }

        @Override
        public String getName() {
            return "Wolf dark";
        }
    }
}
