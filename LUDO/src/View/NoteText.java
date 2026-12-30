package View;

import javax.swing.JTextArea;
import javax.swing.text.DefaultCaret;
import java.awt.Color;
import java.awt.Dimension;

/**
 * A short explanation on a card, like the rule of the nicknames. A long note goes on in the next
 * line at the end of a word, so it is never cut, whatever the language and the text size are.
 */
public class NoteText extends JTextArea {

    private static final long serialVersionUID = 1L;

    // Java makes the lines of Arabic a little too low, so the dots under the letters of the last line
    // need this free space under it
    static final int UNDER_LAST_LINE = 4;

    private final Shade shade;
    private final int lineWidth;

    /**
     * Makes a note with lines of this width, in points of a window of the normal size.
     */
    public NoteText(String text, Shade shade, int lineWidth) {
        super(text);
        this.shade = shade;
        this.lineWidth = lineWidth;
        setLineWrap(true);
        setWrapStyleWord(true);
        // The note is only read, so the keyboard and the mouse pass over it
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setBorder(new Padding(0, 0, UNDER_LAST_LINE, 0));
        // A note never scrolls the screen to itself, so a long screen always opens at its top
        ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
    }

    // The color is asked at every paint, so the note follows a change between light and dark at once
    @Override
    public Color getForeground() {
        return shade == null ? super.getForeground() : shade.get();
    }

    // The height a text needs depends on its width, so the text first gets its width and then tells its height
    @Override
    public Dimension getPreferredSize() {
        int width = UiScale.px(lineWidth);
        if (getWidth() != width) {
            setSize(width, Short.MAX_VALUE);
        }
        return new Dimension(width, super.getPreferredSize().height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Short.MAX_VALUE, getPreferredSize().height);
    }
}
