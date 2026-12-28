package View;

import javax.swing.JLabel;
import java.awt.Color;

/**
 * A label in one of the colors of our design, like the quiet color of a note.
 * It asks the color every time it paints, so it follows a change between light and dark at once.
 */
public class ShadeLabel extends JLabel {

    private static final long serialVersionUID = 1L;

    private final Shade shade;

    public ShadeLabel(String text, Shade shade) {
        super(text);
        this.shade = shade;
    }

    @Override
    public Color getForeground() {
        // Swing asks once before our own field is set, then the usual color is good enough
        return shade == null ? super.getForeground() : shade.get();
    }
}
