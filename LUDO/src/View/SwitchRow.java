package View;

import javax.swing.JCheckBox;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

/**
 * A choice that is on or off, one whole line of a card. The name stands at the start of the line
 * and the switch at its end. A click anywhere on the line changes it, not only on the switch.
 */
public class SwitchRow extends JCheckBox {

    private static final long serialVersionUID = 1L;

    private static final int SMALLEST_GAP = 12;
    // While Swing asks how wide the line wants to be, the gap in its middle must be small
    private boolean measuring = false;

    public SwitchRow(String text, boolean on) {
        super(text, on);
        // The line brings its own switch, so it never depends on the icon that Swing would choose
        setIcon(new SwitchIcon(false));
        setFont(getFont().deriveFont(Font.BOLD, 15f));
        setHorizontalTextPosition(LEADING);
        setHorizontalAlignment(LEADING);
        setBorder(new Padding(0, 0, 0, 0));
        setOpaque(false);
    }

    // The gap between the name and the switch fills the rest of the line, so the switch is at its end
    @Override
    public int getIconTextGap() {
        // Swing asks once before the font is set, then any small gap is good enough
        if (measuring || getFont() == null || getWidth() == 0) {
            return SMALLEST_GAP;
        }
        Insets edge = getInsets();
        int words = getFontMetrics(getFont()).stringWidth(getText());
        int free = getWidth() - edge.left - edge.right - words - new SwitchIcon(false).getIconWidth();
        return Math.max(SMALLEST_GAP, free);
    }

    @Override
    public Dimension getPreferredSize() {
        measuring = true;
        try {
            return super.getPreferredSize();
        } finally {
            measuring = false;
        }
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
