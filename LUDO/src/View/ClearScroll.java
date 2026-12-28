package View;

import javax.swing.BoundedRangeModel;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * A scroll area without a frame and without a background of its own, so the card or the background
 * picture behind it is always seen. The bar comes only when the content does not fit.
 */
public class ClearScroll extends JScrollPane {

    private static final long serialVersionUID = 1L;

    // How far one turn of the mouse wheel moves the content
    private static final int WHEEL_STEP = 16;

    // How far the content could move to the side the last time it was checked
    private int farthestBefore;

    /**
     * Makes a scroll area that moves up and down, and also to the sides when the content may be wider.
     */
    public ClearScroll(JComponent content, boolean toTheSidesToo) {
        super(content, VERTICAL_SCROLLBAR_AS_NEEDED,
                toTheSidesToo ? HORIZONTAL_SCROLLBAR_AS_NEEDED : HORIZONTAL_SCROLLBAR_NEVER);
        setBorder(new Padding(0, 0, 0, 0));
        setOpaque(false);
        getViewport().setOpaque(false);
        getVerticalScrollBar().setUnitIncrement(WHEEL_STEP);
        getHorizontalScrollBar().getModel().addChangeListener(event -> startAtTheStartOfTheLine());
    }

    // In Hebrew and Arabic a line starts on the right, and there Java counts the bar from the right too.
    // So when the content gets a new width the bar goes back to 0, and after that the player moves it freely.
    private void startAtTheStartOfTheLine() {
        BoundedRangeModel sides = getHorizontalScrollBar().getModel();
        int farthest = sides.getMaximum() - sides.getExtent();
        if (farthest != farthestBefore) {
            farthestBefore = farthest;
            if (!getComponentOrientation().isLeftToRight()) {
                SwingUtilities.invokeLater(() -> sides.setValue(0));
            }
        }
    }
}