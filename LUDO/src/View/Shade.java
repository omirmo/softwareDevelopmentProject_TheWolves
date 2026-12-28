package View;

import java.awt.Color;

/**
 * The colors of our design, every one with a light kind and a dark kind.
 *
 * All the screens, the buttons and the lists ask their colors from here every time they paint.
 * So when the player changes between the light look and the dark look, everything on the screen
 * changes its color at once, also in the middle of a game.
 */
public enum Shade {
    // The card that holds the content of a screen
    CARD(new Color(255, 254, 250), new Color(16, 36, 68)),
    CARD_BORDER(new Color(236, 232, 224), new Color(44, 68, 106)),
    // The boxes inside a card, like a text field or a list
    FIELD(new Color(246, 244, 240), new Color(29, 53, 90)),
    FIELD_BORDER(new Color(222, 220, 215), new Color(54, 80, 120)),
    // The text, and the quieter text of the notes
    TEXT(new Color(20, 45, 82), new Color(238, 243, 252)),
    MUTED(new Color(84, 97, 122), new Color(172, 188, 214)),
    // The blue of the chosen things and of the important button, it gets darker toward its bottom
    ACCENT_TOP(new Color(36, 108, 224), new Color(36, 108, 224)),
    ACCENT_BOTTOM(new Color(19, 76, 190), new Color(19, 80, 196)),
    // Blue text and blue lines on a card
    ACCENT_TEXT(new Color(24, 88, 200), new Color(126, 178, 250)),
    // The red of the buttons that delete or stop something
    DANGER(new Color(196, 40, 52), new Color(255, 142, 150)),
    // The chosen row of a table, and the row of the player whose turn it is
    CHOSEN_ROW(new Color(222, 237, 255), new Color(34, 74, 122)),
    TURN_ROW(new Color(255, 243, 202), new Color(74, 61, 33)),
    // The gold of the first place and of the sun
    GOLD(new Color(158, 94, 8), new Color(250, 200, 96)),
    SUN(new Color(253, 197, 77), new Color(253, 197, 77)),
    // A switch that is off
    SWITCH_OFF(new Color(150, 166, 184), new Color(92, 112, 144));

    private final Color light;
    private final Color dark;

    Shade(Color light, Color dark) {
        this.light = light;
        this.dark = dark;
    }

    /**
     * The color in the look that is used now.
     */
    public Color get() {
        return get(Look.isDark());
    }

    public Color get(boolean darkLook) {
        return darkLook ? dark : light;
    }
}
