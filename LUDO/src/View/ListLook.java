package View;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;

/**
 * Draws the lists that open with a click, like the list of the colors, in a soft box with a small
 * arrow down. The box is the same as the box of a text field, see FieldLook.
 */
public class ListLook extends BasicComboBoxUI {

    // Swing calls this method by its name when it needs the class that draws a list
    public static ComponentUI createUI(JComponent component) {
        return new ListLook();
    }

    @Override
    protected void installDefaults() {
        super.installDefaults();
        comboBox.setOpaque(false);
        Padding.useUnlessChosen(comboBox, 5, 10, 5, 6);
    }

    // The arrow at the end of the box, without a frame of its own
    @Override
    protected JButton createArrowButton() {
        JButton arrow = new ArrowButton();
        arrow.setName("ComboBox.arrowButton");
        return arrow;
    }

    @Override
    public void paint(Graphics graphics, JComponent component) {
        FieldLook.paintBox(graphics, component, comboBox.isFocusOwner());
        paintCurrentValue(graphics, rectangleForCurrentValue(), false);
    }

    // The chosen item without a background of its own, so the soft box shows behind it
    @Override
    public void paintCurrentValue(Graphics graphics, Rectangle place, boolean hasFocus) {
        Component item = comboBox.getRenderer().getListCellRendererComponent(listBox, currentItem(), -1, false, false);
        item.setFont(comboBox.getFont());
        item.setEnabled(comboBox.isEnabled());
        item.setForeground(ButtonLook.withAlpha(Shade.TEXT.get(), comboBox.isEnabled() ? 255 : 110));
        boolean opaqueBefore = item.isOpaque();
        if (item instanceof JComponent) {
            ((JComponent) item).setOpaque(false);
        }
        currentValuePane.paintComponent(graphics, item, comboBox, place.x, place.y, place.width, place.height, true);
        // The open list uses the same component, and there the chosen row needs its own color again
        if (item instanceof JComponent) {
            ((JComponent) item).setOpaque(opaqueBefore);
        }
        item.setEnabled(true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object currentItem() {
        return comboBox.getSelectedItem();
    }

    @Override
    public void paintCurrentValueBackground(Graphics graphics, Rectangle place, boolean hasFocus) {
        // The box behind the item is already drawn
    }

    /**
     * The small arrow. It is only a drawing, the whole box opens the list.
     */
    private static class ArrowButton extends JButton {

        private static final long serialVersionUID = 1L;

        ArrowButton() {
            setBorder(BorderFactory.createEmptyBorder());
            setFocusable(false);
            setOpaque(false);
        }

        // The arrow never becomes a round button, also when the look changes
        @Override
        public void updateUI() {
            setUI(new BasicButtonUI());
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(UiScale.px(20), UiScale.px(20));
        }

        @Override
        public void paint(Graphics graphics) {
            int size = UiScale.px(14);
            LineIcon.draw(graphics, LineIcon.Sign.DOWN, (getWidth() - size) / 2.0, (getHeight() - size) / 2.0, size,
                    ButtonLook.withAlpha(Shade.TEXT.get(), getParent() == null || getParent().isEnabled() ? 255 : 110), false);
        }
    }
}
