package View;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Rectangle;

/**
 * Holds one card in the middle of a scroll area, on the setup screen and on the results screen.
 *
 * When the card fits, this panel is always exactly as big as the scroll area, so the card is really in
 * the middle. Before, the scroll area could remember an old place from a small window, and in Hebrew
 * and Arabic the card then stood at the side of a full screen window. Only when the card does not fit,
 * the panel is as big as the card and the player can scroll.
 */
class CardInTheMiddle extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;
    // How far one click on the arrow of the scroll bar moves the card
    private static final int STEP = 16;

    CardInTheMiddle(JComponent card) {
        // GridBagLayout with a single child keeps that child centered
        super(new GridBagLayout());
        add(card);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent().getWidth() >= getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() >= getPreferredSize().height;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return STEP;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }
}
