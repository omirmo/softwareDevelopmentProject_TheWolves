package View;

import javax.swing.border.AbstractBorder;
import java.awt.Component;
import java.awt.Insets;

/**
 * An empty space around a component that grows with the window, like the text does, see UiScale.
 * The usual empty border of Swing keeps its first size, so in full screen everything stood too close.
 */
public class Padding extends AbstractBorder {

    private static final long serialVersionUID = 1L;

    private final int top;
    private final int left;
    private final int bottom;
    private final int right;

    public Padding(int top, int left, int bottom, int right) {
        this.top = top;
        this.left = left;
        this.bottom = bottom;
        this.right = right;
    }

    @Override
    public Insets getBorderInsets(Component component, Insets insets) {
        insets.set(UiScale.px(top), UiScale.px(left), UiScale.px(bottom), UiScale.px(right));
        return insets;
    }
}
